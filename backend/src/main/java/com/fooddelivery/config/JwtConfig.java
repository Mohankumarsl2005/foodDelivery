package com.fooddelivery.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** JWT settings bound from application.yml (prefix "jwt"). */
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /** HMAC-SHA signing secret. Must be at least 32 bytes for HS256. */
    private String secret;

    /** Access-token lifetime in milliseconds. */
    private long expiration = 900_000;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpiration() {
        return expiration;
    }

    public void setExpiration(long expiration) {
        this.expiration = expiration;
    }
}
