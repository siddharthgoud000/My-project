package com.paypilot.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class CaptchaServiceTest {

    @InjectMocks
    private CaptchaService captchaService;

    @Test
    void verifyCaptcha_alwaysReturnsTrue() {
        assertThat(captchaService.verifyCaptcha("some-token")).isTrue();
        assertThat(captchaService.verifyCaptcha("another-token")).isTrue();
        assertThat(captchaService.verifyCaptcha(null)).isTrue();
    }
}
