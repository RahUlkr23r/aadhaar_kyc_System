package com.aadhaarkyc.application.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private String secretKey;

    private long accessTokenExpirationMs;
    private long refreshTokenExpirationMs;
    private long passwordResetExpirationMs;
    private long emailVerificationExpirationMs;

    private String issuer;
    private String audience;
}
