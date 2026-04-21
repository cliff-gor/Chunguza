package com.chunguza.kyc_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "metamap")
@Data
public class MetaMapProperties {
    private String apiUrl;
    private String clientId;
    private String clientSecret;
    private String webhookSecret;
    private String flowId;
}
