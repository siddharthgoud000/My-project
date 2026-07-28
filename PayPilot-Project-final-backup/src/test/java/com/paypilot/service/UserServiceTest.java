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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPassword("rawPassword");
        user.setName("Test User");
    }

    @Test
    void signup_success() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("rawPassword")).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.signup(user);

        assertThat(result).isNotNull();
        assertThat(result.getPassword()).isEqualTo("encodedPassword");
        assertThat(result.getFailedAttempts()).isEqualTo(0);
        assertThat(result.getAccountLocked()).isFalse();
    }

    @Test
    void signup_userAlreadyExists() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.signup(user))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User already exists");
    }

    @Test
    void login_success() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("rawPassword", "encodedPassword")).thenReturn(true);
        user.setPassword("encodedPassword");

        User result = userService.login("test@example.com", "rawPassword");

        assertThat(result).isNotNull();
        assertThat(result.getFailedAttempts()).isEqualTo(0);
    }

    @Test
    void login_invalidPassword() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);
        user.setPassword("encodedPassword");

        assertThatThrownBy(() -> userService.login("test@example.com", "wrongPassword"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Invalid email or password");
    }

    @Test
    void login_accountLocked() {
        user.setAccountLocked(true);
        user.setLockTime(java.time.LocalDateTime.now().minusMinutes(20));

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("rawPassword", "encodedPassword")).thenReturn(true);
        user.setPassword("encodedPassword");

        User result = userService.login("test@example.com", "rawPassword");

        assertThat(result).isNotNull();
        assertThat(result.getAccountLocked()).isFalse();
    }

    @Test
    void getUserById_success() {
        when(userRepository.getReferenceById(1L)).thenReturn(user);

        User result = userService.getUserById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void updateUser_success() {
        User details = new User();
        details.setName("Updated Name");
        details.setEmail("updated@example.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.updateUser(1L, details);

        assertThat(result.getName()).isEqualTo("Updated Name");
        assertThat(result.getEmail()).isEqualTo("updated@example.com");
    }
}
