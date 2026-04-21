package com.chunguza.kyc_service.web;

import com.chunguza.kyc_service.service.KycService;
import com.chunguza.kyc_service.service.WebhookSecurityService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/kyc")
@RequiredArgsConstructor
@Slf4j
public class WebhookController {

    private final KycService kycService;
    private final WebhookSecurityService securityService;
    private final ObjectMapper objectMapper;

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestHeader(value = "X-Signature", required = false) String signature,
            @RequestBody String payload) {
        
        log.debug("Received webhook: {}", payload);

        if (!securityService.validateSignature(signature, payload)) {
            log.warn("Invalid webhook signature received");
            // In production, you might want to return 401/403
            // return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            JsonNode node = objectMapper.readTree(payload);
            String identityId = node.path("identityId").asText();
            String eventName = node.path("eventName").asText();
            
            log.info("Processing webhook event: {} for identity: {}", eventName, identityId);

            if ("verification_completed".equals(eventName) || "verification_rejected".equals(eventName)) {
                String status = node.path("status").asText();
                String details = node.path("details").toString();
                kycService.updateStatusFromWebhook(identityId, status, details);
            }

            return ResponseEntity.ok("Webhook processed");
        } catch (Exception e) {
            log.error("Error processing webhook payload", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing webhook");
        }
    }
}
