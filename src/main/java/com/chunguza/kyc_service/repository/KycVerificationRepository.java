package com.chunguza.kyc_service.repository;

import com.chunguza.kyc_service.domain.KycVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KycVerificationRepository extends JpaRepository<KycVerification, Long> {
    Optional<KycVerification> findByUserId(String userId);
    Optional<KycVerification> findByMetamapIdentityId(String metamapIdentityId);
}
