package org.unipi.adopet.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Settings of the sign-in tokens. Every API server must use the same secret. */
@ConfigurationProperties("adopet.jwt")
public record JwtProperties(String secret, Duration accessTtl, Duration refreshTtl, boolean secureCookies) {

    public JwtProperties {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("JWT_SECRET must have at least 32 characters");
        }
    }
}
