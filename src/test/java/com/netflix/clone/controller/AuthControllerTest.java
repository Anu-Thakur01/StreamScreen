package com.netflix.clone.controller;

import com.netflix.clone.dto.request.LoginRequest;
import com.netflix.clone.dto.request.UserRequest;
import com.netflix.clone.dto.response.LoginResponse;
import com.netflix.clone.dto.response.MessageResponse;
import com.netflix.clone.exception.AccountDeactivatedException;
import com.netflix.clone.exception.BadCredentialsException;
import com.netflix.clone.exception.EmailAlreadyExistsException;
import com.netflix.clone.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void loginReturnsTokenForValidCredentials() {
        LoginRequest request = new LoginRequest();
        request.setEmail("testuser3@example.com");
        request.setPassword("Password123!");
        LoginResponse loginResponse = new LoginResponse("jwt-token", request.getEmail(), "Test User", "USER");
        when(authService.login(request)).thenReturn(loginResponse);

        var response = authController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("jwt-token", response.getBody().getToken());
        assertEquals(request.getEmail(), response.getBody().getEmail());
        assertEquals("Test User", response.getBody().getFullname());
        assertEquals("USER", response.getBody().getRole());
        verify(authService).login(request);
    }

    @Test
    void loginRejectsInvalidCredentials() {
        LoginRequest request = new LoginRequest();
        request.setEmail("testuser3@example.com");
        request.setPassword("wrong-password");
        when(authService.login(request)).thenThrow(new BadCredentialsException("Invalid email or password"));

        assertThrows(BadCredentialsException.class, () -> authController.login(request));
    }

    @Test
    void signupCreatesUserAndReturnsSafeResponse() {
        UserRequest request = new UserRequest();
        request.setEmail("testuser2@example.com");
        request.setPassword("Password123!");
        request.setFullname("Test User");
        MessageResponse message = new MessageResponse("Registration successful");
        when(authService.signup(request)).thenReturn(message);

        var response = authController.signup(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(message, response.getBody());
        verify(authService).signup(request);
    }

    @Test
    void signupRejectsExistingEmail() {
        UserRequest request = new UserRequest();
        request.setEmail("testuser2@example.com");
        when(authService.signup(request)).thenThrow(new EmailAlreadyExistsException("Email already exists"));

        assertThrows(EmailAlreadyExistsException.class, () -> authController.signup(request));
    }

    @Test
    void loginPropagatesDeactivatedAccount() {
        LoginRequest request = new LoginRequest();
        request.setEmail("testuser3@example.com");
        request.setPassword("Password123!");
        when(authService.login(request)).thenThrow(new AccountDeactivatedException("Account is deactivated"));

        assertThrows(AccountDeactivatedException.class, () -> authController.login(request));
    }
}