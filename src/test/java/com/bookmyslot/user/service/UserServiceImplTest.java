package com.bookmyslot.user.service;

import com.bookmyslot.user.dto.RegisterRequest;
import com.bookmyslot.user.dto.RegisterResponse;
import com.bookmyslot.user.entity.Role;
import com.bookmyslot.user.entity.User;
import com.bookmyslot.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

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
}