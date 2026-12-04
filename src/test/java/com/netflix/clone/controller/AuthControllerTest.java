package com.netflix.clone.controller;

import com.netflix.clone.dao.UserRepository;
import com.netflix.clone.dto.request.LoginRequest;
import com.netflix.clone.dto.request.UserRequest;
import com.netflix.clone.dto.response.LoginResponse;
import com.netflix.clone.dto.response.UserResponse;
import com.netflix.clone.entity.User;
import com.netflix.clone.enums.Role;
import com.netflix.clone.exception.BadCredentialsException;
import com.netflix.clone.exception.EmailAlreadyExistsException;
import com.netflix.clone.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthController authController;

    @Test
    void loginReturnsTokenForValidCredentials() {
        LoginRequest request = new LoginRequest();
        request.setEmail("testuser3@example.com");
        request.setPassword("Password123!");

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword("Password123!");
        user.setFullName("Test User");
        user.setRole(Role.USER);
        user.setActive(true);

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken(request.getEmail(), "USER")).thenReturn("jwt-token");

        var response = authController.login(request);
        LoginResponse loginResponse = response.getBody();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("jwt-token", loginResponse.getToken());
        assertEquals(request.getEmail(), loginResponse.getEmail());
        assertEquals("Test User", loginResponse.getFullname());
        assertEquals("USER", loginResponse.getRole());
    }

    @Test
    void loginRejectsInvalidCredentials() {
        LoginRequest request = new LoginRequest();
        request.setEmail("testuser3@example.com");
        request.setPassword("wrong-password");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class, () -> authController.login(request));
    }

    @Test
    void signupCreatesUserAndReturnsSafeResponse() {
        UserRequest request = new UserRequest();
        request.setEmail("testuser2@example.com");
        request.setPassword("Password123!");
        request.setFullname("Test User");
        request.setRole("USER");
        request.setActive(true);

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1L);
            return savedUser;
        });

        var response = authController.signup(request);
        UserResponse userResponse = response.getBody();

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("testuser2@example.com", userResponse.getEmail());
        assertEquals("Test User", userResponse.getFullname());
        assertEquals("USER", userResponse.getRole());
        assertTrue(userResponse.isActive());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void signupRejectsExistingEmail() {
        UserRequest request = new UserRequest();
        request.setEmail("testuser2@example.com");
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> authController.signup(request));
    }
}