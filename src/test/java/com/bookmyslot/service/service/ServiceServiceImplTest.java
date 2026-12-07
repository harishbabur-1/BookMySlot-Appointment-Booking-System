
package com.bookmyslot.service.service;

import com.bookmyslot.service.dto.ServiceRequest;
import com.bookmyslot.service.dto.ServiceResponse;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceServiceImplTest {

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ServiceServiceImpl serviceService;

    private User provider;
    private Service service;
    private ServiceRequest request;

    @BeforeEach
    void setUp() {
        provider = new User();
        provider.setId(1L);
        provider.setName("Harish");
        provider.setEmail("provider@example.com");
        provider.setRole(Role.PROVIDER);

        service = new Service();
        service.setId(1L);
        service.setName("Consultation");
        service.setDescription("General consultation");
        service.setPrice(new BigDecimal("500.00"));
        service.setProvider(provider);

        request = new ServiceRequest();
        request.setName("Consultation");
        request.setDescription("General consultation");
        request.setPrice(new BigDecimal("500.00"));
    }

    @Test
    void createService_shouldCreateServiceSuccessfully() {
        when(userRepository.findByEmail("provider@example.com"))
                .thenReturn(Optional.of(provider));
        when(serviceRepository.save(any(Service.class)))
                .thenAnswer(invocation -> {
                    Service saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        ServiceResponse response =
                serviceService.createService(request, "provider@example.com");

        assertEquals(1L, response.getId());
        assertEquals("Consultation", response.getName());
        assertEquals(1L, response.getProviderId());

        verify(serviceRepository).save(any(Service.class));
    }

    @Test
    void createService_shouldRejectCustomer() {
        provider.setRole(Role.CUSTOMER);

        when(userRepository.findByEmail("provider@example.com"))
                .thenReturn(Optional.of(provider));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> serviceService.createService(request, "provider@example.com")
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(serviceRepository, never()).save(any(Service.class));
    }

    @Test
    void createService_shouldThrowWhenProviderNotFound() {
        when(userRepository.findByEmail("provider@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> serviceService.createService(request, "provider@example.com")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getAllServices_shouldReturnAllServices() {
        when(serviceRepository.findAll()).thenReturn(List.of(service));

        List<ServiceResponse> responses = serviceService.getAllServices();

        assertEquals(1, responses.size());
        assertEquals("Consultation", responses.get(0).getName());
        assertEquals(1L, responses.get(0).getProviderId());
    }

    @Test
    void getServiceById_shouldReturnService() {
        when(serviceRepository.findById(1L))
                .thenReturn(Optional.of(service));

        ServiceResponse response = serviceService.getServiceById(1L);

        assertEquals(1L, response.getId());
        assertEquals("Consultation", response.getName());
    }

    @Test
    void getServiceById_shouldThrowWhenNotFound() {
        when(serviceRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> serviceService.getServiceById(1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void updateService_shouldUpdateOwnedService() {
        request.setName("Updated Consultation");

        when(serviceRepository.findById(1L))
                .thenReturn(Optional.of(service));
        when(serviceRepository.save(any(Service.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ServiceResponse response = serviceService.updateService(
                1L, request, "provider@example.com"
        );

        assertEquals("Updated Consultation", response.getName());
        verify(serviceRepository).save(service);
    }

    @Test
    void updateService_shouldRejectAnotherProvider() {
        when(serviceRepository.findById(1L))
                .thenReturn(Optional.of(service));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> serviceService.updateService(
                        1L, request, "another@example.com"
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(serviceRepository, never()).save(any(Service.class));
    }

    @Test
    void deleteService_shouldDeleteOwnedService() {
        when(serviceRepository.findById(1L))
                .thenReturn(Optional.of(service));

        serviceService.deleteService(1L, "provider@example.com");

        verify(serviceRepository).delete(service);
    }

    @Test
    void deleteService_shouldRejectAnotherProvider() {
        when(serviceRepository.findById(1L))
                .thenReturn(Optional.of(service));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> serviceService.deleteService(
                        1L, "another@example.com"
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(serviceRepository, never()).delete(any(Service.class));
    }
}
