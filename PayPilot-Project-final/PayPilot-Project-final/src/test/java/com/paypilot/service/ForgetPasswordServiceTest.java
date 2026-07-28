package com.paypilot.service;

import com.paypilot.entity.PasswordResetToken;
import com.paypilot.entity.User;
import com.paypilot.repository.TokenRepository;
import com.paypilot.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ForgetPasswordServiceTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private TokenRepository tokenRepo;

    @Mock
    private EmailService emailService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ForgetPasswordService forgetPasswordService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPassword("oldPassword");
    }

    @Test
    void generateAndSendOTP_success() {
        when(userRepo.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        forgetPasswordService.generateAndSendOTP("test@example.com");

        verify(emailService).send(eq("test@example.com"), eq("Password Reset OTP"), any(String.class));
    }

    @Test
    void generateAndSendOTP_userNotFound() {
        when(userRepo.findByEmail("test@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> forgetPasswordService.generateAndSendOTP("test@example.com"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");
    }

    @Test
    void verifyOtpAndReset_success() {
        PasswordResetToken token = new PasswordResetToken();
        token.setId(1L);
        token.setUserId(1L);
        token.setOTP("123456");
        token.setExpiryDate(java.time.LocalDateTime.now().plusMinutes(10));

        when(userRepo.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(tokenRepo.findByUserIdOrderByExpiryDateDesc(1L)).thenReturn(Arrays.asList(token));
        when(passwordEncoder.encode("newPassword")).thenReturn("encodedPassword");
        when(userRepo.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try {
            java.lang.reflect.Field field = forgetPasswordService.getClass().getDeclaredField("currEmail");
            field.setAccessible(true);
            field.set(forgetPasswordService, "test@example.com");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        forgetPasswordService.verifyOtpAndReset("test@example.com", "123456", "newPassword");

        verify(userRepo).save(any(User.class));
    }

    @Test
    void verifyOtpAndReset_invalidOtp() {
        when(userRepo.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(tokenRepo.findByUserIdOrderByExpiryDateDesc(1L)).thenReturn(Arrays.asList());

        assertThatThrownBy(() -> forgetPasswordService.verifyOtpAndReset("test@example.com", "123456", "newPassword"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("No OTP found");
    }
}
