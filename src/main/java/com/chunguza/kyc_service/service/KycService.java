package com.chunguza.kyc_service.service;

import com.chunguza.kyc_service.domain.KycStatus;
import com.chunguza.kyc_service.domain.KycVerification;
import com.chunguza.kyc_service.dto.VerificationResponse;
import com.chunguza.kyc_service.repository.KycVerificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class KycService {

    private final KycVerificationRepository repository;
    private final MetaMapClientService metaMapClient;

    @Transactional
    public KycVerification startVerification(String userId, String country, String documentType, Resource frontFile) {
        log.info("Starting verification for user: {}", userId);

        // Check if there is an existing verification
        KycVerification verification = repository.findByUserId(userId)
                .orElse(KycVerification.builder()
                        .userId(userId)
                        .status(KycStatus.PENDING)
                        .build());

        // Create verification in MetaMap
        VerificationResponse mmResponse = metaMapClient.createVerification(userId);
        String identityId = mmResponse.getIdentity();

        verification.setMetamapIdentityId(identityId);
        verification.setStatus(KycStatus.PENDING);
        
        // Save initial state
        verification = repository.save(verification);

        // Upload front page
        metaMapClient.sendInput(identityId, "document-photo", country, documentType, "front", frontFile);

        log.info("Initial input sent for user: {}. Identity ID: {}", userId, identityId);

        return verification;
    }

    public KycVerification getStatus(String userId) {
        return repository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("No verification found for user: " + userId));
    }

    @Transactional
    public void updateStatusFromWebhook(String identityId, String status, String details) {
        KycVerification verification = repository.findByMetamapIdentityId(identityId)
                .orElseThrow(() -> new RuntimeException("No verification found for identity: " + identityId));

        log.info("Updating verification {} status to {} from webhook", identityId, status);

        if ("verified".equalsIgnoreCase(status)) {
            verification.setStatus(KycStatus.VERIFIED);
        } else if ("rejected".equalsIgnoreCase(status)) {
            verification.setStatus(KycStatus.REJECTED);
        } else {
            verification.setStatus(KycStatus.REVIEW_NEEDED);
        }

        verification.setDetails(details);
        repository.save(verification);
    }
}
