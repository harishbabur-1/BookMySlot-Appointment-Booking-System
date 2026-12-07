package com.bookmyslot.auth.controller;

import com.bookmyslot.security.SecurityConfig;
import com.bookmyslot.security.JwtService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.bookmyslot.user.dto.LoginRequest;
import com.bookmyslot.user.dto.LoginResponse;
import com.bookmyslot.user.dto.RegisterRequest;
import com.bookmyslot.user.dto.RegisterResponse;
import com.bookmyslot.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void register_shouldReturn201() throws Exception {

        RegisterResponse response = new RegisterResponse(
                1L,
                "Harish",
                "harish@example.com",
                "CUSTOMER"
        );

        when(userService.register(any(RegisterRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Harish",
                                    "email": "harish@example.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Harish"))
                .andExpect(jsonPath("$.email").value("harish@example.com"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    void register_shouldReturn400ForInvalidEmail() throws Exception {

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Harish",
                                    "email": "invalid-email",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_shouldReturn200Ok() throws Exception {

        LoginResponse response = new LoginResponse(
                "my valid token" ,
                "Bearer"
        );

        when(userService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(
                        """
                        {
                            "email" : "harish@example.com" ,
                            "password" : "1234567"
                        }
                        """
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("my valid token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));

        verify(userService).login(any(LoginRequest.class));
    }

    @Test
    void login_shouldReturn401ForInvalidEmailOrPassword() throws Exception {

        when(userService.login(any(LoginRequest.class))).thenThrow(new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        ));

        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email" : "harish@example.com" ,
                            "password" : "1234567"
                        }
                        """)
                ).andExpect(status().isUnauthorized());
        verify(userService).login(any(LoginRequest.class));

    }

    @Test
    void login_shouldReturn400ForInvalidEmail() throws Exception {

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "invalid-email",
                                "password": "1234567"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(userService, never()).login(any(LoginRequest.class));
    }
}