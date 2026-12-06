package com.bookmyslot.user.service;

import com.bookmyslot.security.JwtService;
import com.bookmyslot.user.dto.LoginRequest;
import java.util.Optional;

import com.bookmyslot.user.dto.LoginResponse;
import com.bookmyslot.user.dto.RegisterRequest;
import com.bookmyslot.user.dto.RegisterResponse;
import com.bookmyslot.user.entity.Role;
import com.bookmyslot.user.entity.User;
import com.bookmyslot.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Slf4j
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void register_shouldSaveCustomerSuccessfully() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Harish");
        request.setEmail("harish@example.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("harish@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(1L);
                    return user;
                });

        RegisterResponse response = userService.register(request);

        assertEquals(1L, response.getId());
        assertEquals("Harish", response.getName());
        assertEquals("harish@example.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("encodedPassword", savedUser.getPassword());
        assertEquals(Role.CUSTOMER, savedUser.getRole());

        verify(passwordEncoder).encode("password123");
    }

    @Test
    void register_shouldThrowExceptionWhenEmailAlreadyExists() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Harish");
        request.setEmail("harish@example.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("harish@example.com"))
                .thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> userService.register(request)
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void login_shouldReturnTokenSucessfully() {

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("harish@example.com");
        loginRequest.setPassword("1234567");

        User user= new User();
        user.setEmail("harish@example.com");
        user.setPassword("1234567");

        when(userRepository.findByEmail("harish@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(loginRequest.getPassword(), user.getPassword()))
                .thenReturn(true);

        when(jwtService.generateToken(user.getEmail()))
                .thenReturn("my token is 123");

        LoginResponse response = userService.login(loginRequest);

        assertEquals("my token is 123" , response.getToken());
        assertEquals("Bearer" , response.getTokenType());

        verify(userRepository).findByEmail(loginRequest.getEmail());
        verify(passwordEncoder).matches(loginRequest.getPassword(), user.getPassword());
        verify(jwtService).generateToken(user.getEmail());
    }

    @Test
    void login_shouldThrows401ExceptionOnInvalidEmail() {

        LoginRequest request = new LoginRequest();
        request.setEmail("harish@example.com");
        request.setPassword("1234567");

        when(userRepository.findByEmail(request.getEmail()))
                .thenReturn(Optional.empty());

        ResponseStatusException exception= assertThrows(ResponseStatusException.class ,
                ()-> userService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED , exception.getStatusCode());

        verify(passwordEncoder , never()).matches(any(String.class),any(String.class));
        verify(userRepository).findByEmail(request.getEmail());
    }

    @Test
    void login_shouldThrows401ExceptionOnInvalidPassword() {

        LoginRequest request = new LoginRequest();
        request.setEmail("harish@example.com");
        request.setPassword("wrongPassword");

        User user = new User();
        user.setEmail("harish@example.com");
        user.setPassword("encodedCorrectPassword");

        when(userRepository.findByEmail(request.getEmail()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(request.getPassword(),user.getPassword()))
                .thenReturn(false);

        ResponseStatusException exception= assertThrows(ResponseStatusException.class ,
                ()-> userService.login(request));

        assertEquals(HttpStatus.UNAUTHORIZED , exception.getStatusCode());

        verify(passwordEncoder ).matches(any(String.class),any(String.class));
        verify(userRepository).findByEmail(request.getEmail());
        verify(jwtService, never()).generateToken(anyString());
    }
    }