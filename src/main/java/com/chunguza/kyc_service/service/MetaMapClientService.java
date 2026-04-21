package com.chunguza.kyc_service.service;

import com.chunguza.kyc_service.config.MetaMapProperties;
import com.chunguza.kyc_service.dto.VerificationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MetaMapClientService {

    private final MetaMapProperties properties;
    private final MetaMapAuthService authService;
    private final RestTemplate restTemplate;

    public VerificationResponse createVerification(String userId) {
        String url = properties.getApiUrl() + "/v2/verifications";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(authService.getAccessToken());
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("flowId", properties.getFlowId());
        // MetaMap metadata can be used to track the local userId
        Map<String, String> metadata = new HashMap<>();
        metadata.put("userId", userId);
        body.put("metadata", metadata);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        return restTemplate.postForObject(url, request, VerificationResponse.class);
    }

    public void sendInput(String identityId, String inputType, String country, String documentType, String page, Resource file) {
        String url = properties.getApiUrl() + "/v2/identities/" + identityId + "/send-input";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(authService.getAccessToken());
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        
        // Input metadata
        Map<String, Object> input = new HashMap<>();
        input.put("inputType", inputType);
        input.put("group", 0);
        Map<String, Object> data = new HashMap<>();
        data.put("type", documentType);
        data.put("country", country);
        data.put("page", page);
        input.put("data", data);

        // MetaMap expects an array of inputs
        body.add("inputs", new Object[]{input});
        body.add("document", file);

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

        restTemplate.postForLocation(url, request);
    }
}
