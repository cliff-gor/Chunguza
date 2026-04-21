package com.chunguza.kyc_service.dto;

import lombok.Data;

@Data
public class VerificationResponse {
    private String identity;
    private String flow;
}
