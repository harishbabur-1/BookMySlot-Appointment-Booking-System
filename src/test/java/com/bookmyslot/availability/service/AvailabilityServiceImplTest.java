
package com.bookmyslot.availability.service;

import com.bookmyslot.availability.dto.AvailabilityRequest;
import com.bookmyslot.availability.dto.AvailabilityResponse;
import com.bookmyslot.availability.entity.Availability;
import com.bookmyslot.availability.entity.SlotStatus;
import com.bookmyslot.availability.repository.AvailabilityRepository;
import com.bookmyslot.service.entity.Service;
import com.bookmyslot.service.repository.ServiceRepository;
import com.bookmyslot.user.entity.Role;
import com.bookmyslot.user.entity.User;
import com.bookmyslot.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceImplTest {

    @Mock
    private AvailabilityRepository availabilityRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AvailabilityServiceImpl availabilityService;

    private User provider;
    private Service service;
    private Availability availability;
    private AvailabilityRequest request;

    private final LocalDateTime start = LocalDateTime.now().plusDays(2);
    private final LocalDateTime end = LocalDateTime.now().plusDays(2).plusHours(1);

    @BeforeEach
    void setUp() {
        provider = new User();
        provider.setId(1L);
        provider.setEmail("provider@example.com");
        provider.setRole(Role.PROVIDER);

        service = new Service();
        service.setId(1L);
        service.setProvider(provider);

        availability = new Availability();
        availability.setId(1L);
        availability.setStartTime(start);
        availability.setEndTime(end);
        availability.setStatus(SlotStatus.AVAILABLE);
        availability.setService(service);

        request = new AvailabilityRequest();
        request.setStartTime(start);
        request.setEndTime(end);
    }

    @Test
    void createAvailability_shouldCreateSuccessfully() {
        when(userRepository.findByEmail("provider@example.com"))
                .thenReturn(Optional.of(provider));
        when(serviceRepository.findById(1L))
                .thenReturn(Optional.of(service));
        when(availabilityRepository
                .existsByServiceIdAndStartTimeLessThanAndEndTimeGreaterThan(
                        1L, end, start))
                .thenReturn(false);
        when(availabilityRepository.save(any(Availability.class)))
                .thenAnswer(invocation -> {
                    Availability saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        AvailabilityResponse response = availabilityService.createAvailability(
                1L, request, "provider@example.com"
        );

        assertEquals(1L, response.getId());
        assertEquals(1L, response.getServiceId());
        assertEquals(SlotStatus.AVAILABLE, response.getStatus());

        verify(availabilityRepository).save(any(Availability.class));
    }

    @Test
    void createAvailability_shouldRejectAnotherProvider() {
        User anotherProvider = new User();
        anotherProvider.setId(2L);
        anotherProvider.setEmail("another@example.com");

        when(userRepository.findByEmail("another@example.com"))
                .thenReturn(Optional.of(anotherProvider));
        when(serviceRepository.findById(1L))
                .thenReturn(Optional.of(service));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.createAvailability(
                        1L, request, "another@example.com"
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(availabilityRepository, never()).save(any());
    }

    @Test
    void createAvailability_shouldRejectInvalidTimeRange() {
        request.setStartTime(end);
        request.setEndTime(start);

        when(userRepository.findByEmail("provider@example.com"))
                .thenReturn(Optional.of(provider));
        when(serviceRepository.findById(1L))
                .thenReturn(Optional.of(service));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.createAvailability(
                        1L, request, "provider@example.com"
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(availabilityRepository, never()).save(any());
    }

    @Test
    void createAvailability_shouldRejectOverlappingSlot() {
        when(userRepository.findByEmail("provider@example.com"))
                .thenReturn(Optional.of(provider));
        when(serviceRepository.findById(1L))
                .thenReturn(Optional.of(service));
        when(availabilityRepository
                .existsByServiceIdAndStartTimeLessThanAndEndTimeGreaterThan(
                        1L, end, start))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.createAvailability(
                        1L, request, "provider@example.com"
                )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(availabilityRepository, never()).save(any());
    }

    @Test
    void getAvailabilityByService_shouldReturnSlots() {
        when(serviceRepository.existsById(1L)).thenReturn(true);
        when(availabilityRepository.findByServiceId(1L))
                .thenReturn(List.of(availability));

        List<AvailabilityResponse> responses =
                availabilityService.getAvailabilityByService(1L);

        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).getServiceId());
    }

    @Test
    void getAvailabilityByService_shouldThrowWhenServiceNotFound() {
        when(serviceRepository.existsById(1L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.getAvailabilityByService(1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void deleteAvailability_shouldDeleteOwnedAvailableSlot() {
        when(availabilityRepository.findById(1L))
                .thenReturn(Optional.of(availability));

        availabilityService.deleteAvailability(
                1L, 1L, "provider@example.com"
        );

        verify(availabilityRepository).delete(availability);
    }

    @Test
    void deleteAvailability_shouldRejectDifferentServiceId() {
        when(availabilityRepository.findById(1L))
                .thenReturn(Optional.of(availability));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.deleteAvailability(
                        2L, 1L, "provider@example.com"
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(availabilityRepository, never()).delete(any());
    }

    @Test
    void deleteAvailability_shouldRejectAnotherProvider() {
        when(availabilityRepository.findById(1L))
                .thenReturn(Optional.of(availability));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.deleteAvailability(
                        1L, 1L, "another@example.com"
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(availabilityRepository, never()).delete(any());
    }

    @Test
    void deleteAvailability_shouldRejectBookedSlot() {
        availability.setStatus(SlotStatus.BOOKED);

        when(availabilityRepository.findById(1L))
                .thenReturn(Optional.of(availability));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.deleteAvailability(
                        1L, 1L, "provider@example.com"
                )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(availabilityRepository, never()).delete(any());
    }
}
