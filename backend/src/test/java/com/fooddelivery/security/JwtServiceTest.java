package com.fooddelivery.security;

import com.fooddelivery.auth.security.JwtService;
import com.fooddelivery.config.JwtConfig;

import io.jsonwebtoken.JwtException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        JwtConfig config = new JwtConfig();
        config.setSecret("unit-test-secret-key-that-is-long-enough-32b");
        config.setExpiration(900_000L);
        jwtService = new JwtService(config);

        userDetails = org.springframework.security.core.userdetails.User
                .withUsername("customer@example.com")
                .password("encoded")
                .roles("CUSTOMER")
                .build();
    }

    @Test
    void generateAndValidateToken() {
        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertEquals("customer@example.com", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));
        assertFalse(jwtService.isTokenValid(token,
                org.springframework.security.core.userdetails.User
                        .withUsername("other@example.com").password("x").roles("CUSTOMER").build()));
    }

    @Test
    void expiredTokensAreInvalid() {
        JwtConfig config = new JwtConfig();
        config.setSecret("unit-test-secret-key-that-is-long-enough-32b");
        config.setExpiration(-1_000L); // already expired
        JwtService expiredService = new JwtService(config);

        String token = expiredService.generateToken(userDetails);
        // expired tokens are rejected at parse time, before any claim comparison
        assertThrows(JwtException.class,
                () -> expiredService.isTokenValid(token, userDetails));
    }

    @Test
    void garbageTokensAreRejected() {
        assertThrows(JwtException.class, () -> jwtService.extractUsername("not-a-token"));
    }
}
