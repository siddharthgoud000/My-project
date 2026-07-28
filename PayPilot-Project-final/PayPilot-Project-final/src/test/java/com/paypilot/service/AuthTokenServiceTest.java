package com.paypilot.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class AuthTokenServiceTest {

    @InjectMocks
    private AuthTokenService authTokenService;

    @Test
    void generateToken_createsValidToken() {
        String token = authTokenService.generateToken(1L);

        assertThat(token).isNotNull();
        assertThat(authTokenService.validateToken(token)).isEqualTo(1L);
    }

    @Test
    void generateToken_replacesPreviousToken() {
        String token1 = authTokenService.generateToken(1L);
        String token2 = authTokenService.generateToken(1L);

        assertThat(authTokenService.validateToken(token1)).isNull();
        assertThat(authTokenService.validateToken(token2)).isEqualTo(1L);
    }

    @Test
    void validateToken_invalidToken() {
        assertThat(authTokenService.validateToken("invalid-token")).isNull();
    }

    @Test
    void validateToken_nullToken() {
        assertThat(authTokenService.validateToken(null)).isNull();
    }

    @Test
    void invalidateToken_removesToken() {
        String token = authTokenService.generateToken(1L);
        authTokenService.invalidateToken(1L);

        assertThat(authTokenService.validateToken(token)).isNull();
    }
}
