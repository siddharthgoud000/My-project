package com.paypilot.service;

import com.paypilot.entity.User;
import com.paypilot.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RegistrationOtpServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private RegistrationOtpService registrationOtpService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void initiateRegistration_userAlreadyExists() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> {
            Map<String, Object> userData = Map.of(
                    "email", "test@example.com",
                    "name", "Test",
                    "password", "pass",
                    "panNumber", "ABCDE1234F",
                    "bankAccountNumber", "123456789",
                    "ifscCode", "IFSC001",
                    "bankingPartner", "BankName"
            );
            registrationOtpService.initiateRegistration(userData);
        }).isInstanceOf(RuntimeException.class).hasMessage("User already exists with this email");
    }

    @Test
    void initiateRegistration_sendsOtp() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        java.util.Map<String, Object> userData = new java.util.HashMap<>();
        userData.put("email", "test@example.com");
        userData.put("name", "Test");
        userData.put("password", "pass");
        userData.put("panNumber", "ABCDE1234F");
        userData.put("bankAccountNumber", "123456789");
        userData.put("ifscCode", "IFSC001");
        userData.put("bankingPartner", "BankName");

        registrationOtpService.initiateRegistration(userData);

        verify(emailService).send(eq("test@example.com"), any(String.class), any(String.class));
    }

    @Test
    void completeRegistration_noRegistrationInProgress() {
        assertThatThrownBy(() -> registrationOtpService.completeRegistration("test@example.com", "123456"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("No registration in progress for this email");
    }
}
