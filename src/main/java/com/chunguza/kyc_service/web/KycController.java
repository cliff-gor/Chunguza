package com.chunguza.kyc_service.web;

import com.chunguza.kyc_service.domain.KycVerification;
import com.chunguza.kyc_service.service.KycService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/kyc")
@RequiredArgsConstructor
public class KycController {

    private final KycService kycService;

    @PostMapping("/upload")
    public ResponseEntity<KycVerification> uploadDocument(
            @RequestParam String userId,
            @RequestParam String country,
            @RequestParam String documentType,
            @RequestPart("front") MultipartFile frontFile) {
        
        KycVerification verification = kycService.startVerification(userId, country, documentType, frontFile.getResource());
        return ResponseEntity.ok(verification);
    }

    @GetMapping("/status/{userId}")
    public ResponseEntity<KycVerification> getStatus(@PathVariable String userId) {
        return ResponseEntity.ok(kycService.getStatus(userId));
    }
}
