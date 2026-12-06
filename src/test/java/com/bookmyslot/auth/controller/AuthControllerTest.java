package com.bookmyslot.auth.controller;

import com.bookmyslot.security.SecurityConfig;
import com.bookmyslot.user.dto.RegisterRequest;
import com.bookmyslot.user.dto.RegisterResponse;
import com.bookmyslot.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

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
}