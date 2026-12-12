package com.fooddelivery.auth;

import com.fooddelivery.auth.dto.AuthResponse;
import com.fooddelivery.auth.dto.LoginRequest;
import com.fooddelivery.auth.security.CustomUserDetailsService;
import com.fooddelivery.auth.security.JwtService;
import com.fooddelivery.auth.service.AuthService;
import com.fooddelivery.config.JwtConfig;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private AuthenticationManager authenticationManager;
    private CustomUserDetailsService userDetailsService;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        authenticationManager = mock(AuthenticationManager.class);
        userDetailsService = mock(CustomUserDetailsService.class);

        JwtConfig jwtConfig = new JwtConfig();
        jwtConfig.setSecret("test-secret-key-that-is-long-enough-32ch");
        jwtConfig.setExpiration(900_000L);
        jwtService = new JwtService(jwtConfig);

        authService = new AuthService(
                authenticationManager, userDetailsService, jwtService, jwtConfig);
    }

    @Test
    void login_shouldReturnTokenForValidCredentials() {
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername("customer@example.com")
                .password("encoded")
                .roles("CUSTOMER")
                .build();

        when(userDetailsService.loadUserByUsername("customer@example.com"))
                .thenReturn(userDetails);

        AuthResponse response = authService.login(
                new LoginRequest("  customer@example.com ", "password123"));

        assertNotNull(response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900L, response.expiresIn());
        assertEquals("customer@example.com",
                jwtService.extractUsername(response.accessToken()));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void login_shouldRejectBadCredentials() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("customer@example.com", "wrong")));

        verify(userDetailsService, never()).loadUserByUsername(Mockito.anyString());
    }
}
