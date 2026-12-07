
package com.bookmyslot.service.controller;

import com.bookmyslot.security.JwtService;
import com.bookmyslot.security.SecurityConfig;
import com.bookmyslot.service.dto.ServiceRequest;
import com.bookmyslot.service.dto.ServiceResponse;
import com.bookmyslot.service.service.ServiceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ServiceController.class)
@Import(SecurityConfig.class)
class ServiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServiceService serviceService;

    @MockitoBean
    private JwtService jwtService;

    private ServiceResponse response() {
        return new ServiceResponse(
                1L,
                "Consultation",
                "General consultation",
                new BigDecimal("500.00"),
                1L
        );
    }

    @Test
    void createService_shouldReturn201() throws Exception {
        when(serviceService.createService(
                any(ServiceRequest.class), eq("provider@example.com")
        )).thenReturn(response());

        mockMvc.perform(post("/services")
                        .with(user("provider@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Consultation",
                                  "description": "General consultation",
                                  "price": 500.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Consultation"));
    }

    @Test
    void createService_shouldReturn400ForInvalidRequest() throws Exception {
        mockMvc.perform(post("/services")
                        .with(user("provider@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "description": "General consultation",
                                  "price": 0
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(serviceService, never())
                .createService(any(ServiceRequest.class), any());
    }

    @Test
    void getAllServices_shouldReturn200() throws Exception {
        when(serviceService.getAllServices()).thenReturn(List.of(response()));

        mockMvc.perform(get("/services")
                        .with(user("customer@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Consultation"));
    }

    @Test
    void getServiceById_shouldReturn200() throws Exception {
        when(serviceService.getServiceById(1L)).thenReturn(response());

        mockMvc.perform(get("/services/1")
                        .with(user("customer@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void updateService_shouldReturn200() throws Exception {
        when(serviceService.updateService(
                eq(1L), any(ServiceRequest.class), eq("provider@example.com")
        )).thenReturn(response());

        mockMvc.perform(put("/services/1")
                        .with(user("provider@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Consultation",
                                  "description": "General consultation",
                                  "price": 500.00
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Consultation"));
    }

    @Test
    void deleteService_shouldReturn204() throws Exception {
        doNothing().when(serviceService)
                .deleteService(1L, "provider@example.com");

        mockMvc.perform(delete("/services/1")
                        .with(user("provider@example.com")))
                .andExpect(status().isNoContent());

        verify(serviceService).deleteService(1L, "provider@example.com");
    }
}
