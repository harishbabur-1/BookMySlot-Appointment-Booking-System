
package com.bookmyslot.availability.controller;

import com.bookmyslot.availability.dto.AvailabilityRequest;
import com.bookmyslot.availability.dto.AvailabilityResponse;
import com.bookmyslot.availability.entity.SlotStatus;
import com.bookmyslot.availability.service.AvailabilityService;
import com.bookmyslot.security.JwtService;
import com.bookmyslot.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AvailabilityController.class)
@Import(SecurityConfig.class)
class AvailabilityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvailabilityService availabilityService;

    @MockitoBean
    private JwtService jwtService;

    private AvailabilityResponse response() {
        return new AvailabilityResponse(
                1L,
                1L,
                LocalDateTime.now().plusDays(2),
                LocalDateTime.now().plusDays(2).plusHours(1),
                SlotStatus.AVAILABLE
        );
    }

    @Test
    void createAvailability_shouldReturn201() throws Exception {
        when(availabilityService.createAvailability(
                eq(1L), any(AvailabilityRequest.class), eq("provider@example.com")
        )).thenReturn(response());

        mockMvc.perform(post("/services/1/availability")
                        .with(user("provider@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "startTime": "2027-01-10T10:00:00",
                                  "endTime": "2027-01-10T11:00:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void createAvailability_shouldReturn400ForInvalidRequest() throws Exception {
        mockMvc.perform(post("/services/1/availability")
                        .with(user("provider@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "startTime": null,
                                  "endTime": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(availabilityService, never())
                .createAvailability(any(), any(), any());
    }

    @Test
    void getAvailability_shouldReturn200() throws Exception {
        when(availabilityService.getAvailabilityByService(1L))
                .thenReturn(List.of(response()));

        mockMvc.perform(get("/services/1/availability")
                        .with(user("customer@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));
    }

    @Test
    void deleteAvailability_shouldReturn204() throws Exception {
        doNothing().when(availabilityService)
                .deleteAvailability(1L, 1L, "provider@example.com");

        mockMvc.perform(delete("/services/1/availability/1")
                        .with(user("provider@example.com")))
                .andExpect(status().isNoContent());

        verify(availabilityService)
                .deleteAvailability(1L, 1L, "provider@example.com");
    }
}
