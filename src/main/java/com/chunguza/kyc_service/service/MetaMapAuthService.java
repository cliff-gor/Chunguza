package com.chunguza.kyc_service.service;

import com.chunguza.kyc_service.config.MetaMapProperties;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class MetaMapAuthService {

    private final MetaMapProperties properties;
    private final RestTemplate restTemplate;

    private String cachedToken;
    private LocalDateTime expiryTime;

    public String getAccessToken() {
        if (cachedToken != null && expiryTime != null && LocalDateTime.now().isBefore(expiryTime)) {
            return cachedToken;
        }
        return refreshAccessToken();
    }

    private synchronized String refreshAccessToken() {
        // Double-check after acquiring lock
        if (cachedToken != null && expiryTime != null && LocalDateTime.now().isBefore(expiryTime)) {
            return cachedToken;
        }

        log.info("Refreshing MetaMap access token");
        String url = properties.getApiUrl() + "/oauth";

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(properties.getClientId(), properties.getClientSecret());
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "client_credentials");

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<TokenResponse> response = restTemplate.postForEntity(url, request, TokenResponse.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            TokenResponse tokenResponse = response.getBody();
            cachedToken = tokenResponse.getAccess_token();
            // Subtract buffer for safety
            expiryTime = LocalDateTime.now().plusSeconds(tokenResponse.getExpires_in() - 60);
            return cachedToken;
        } else {
            throw new RuntimeException("Failed to authenticate with MetaMap");
        }
    }

    @Data
    private static class TokenResponse {
        private String access_token;
        private long expires_in;
    }
}
