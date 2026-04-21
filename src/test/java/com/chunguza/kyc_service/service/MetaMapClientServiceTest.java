package com.chunguza.kyc_service.service;

import com.chunguza.kyc_service.dto.VerificationResponse;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@WireMockTest(httpPort = 8089)
class MetaMapClientServiceTest {

    @Autowired
    private MetaMapClientService metaMapClient;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("metamap.api-url", () -> "http://localhost:8089");
    }

    @BeforeEach
    void setup() {
        // Mock Auth
        stubFor(post(urlEqualTo("/oauth"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"access_token\": \"mock-token\", \"expires_in\": 3600}")));
    }

    @Test
    void testCreateVerification() {
        stubFor(post(urlEqualTo("/v2/verifications"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"identity\": \"mock-id\", \"flow\": \"mock-flow\"}")));

        VerificationResponse response = metaMapClient.createVerification("user-123");

        assertNotNull(response);
        assertEquals("mock-id", response.getIdentity());
    }

    @Test
    void testSendInput() {
        stubFor(post(urlMatching("/v2/identities/mock-id/send-input"))
                .willReturn(aResponse().withStatus(200)));

        ByteArrayResource resource = new ByteArrayResource("test-image".getBytes());
        
        assertDoesNotThrow(() -> 
            metaMapClient.sendInput("mock-id", "document-photo", "KE", "national-id", "front", resource)
        );
    }
}
