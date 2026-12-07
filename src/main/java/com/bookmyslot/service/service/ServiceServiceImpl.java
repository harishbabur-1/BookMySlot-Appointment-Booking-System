package com.bookmyslot.service.service;

import com.bookmyslot.service.dto.ServiceRequest;
import com.bookmyslot.service.dto.ServiceResponse;
import com.bookmyslot.service.entity.Service;
import com.bookmyslot.service.repository.ServiceRepository;
import com.bookmyslot.user.entity.Role;
import com.bookmyslot.user.entity.User;
import com.bookmyslot.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
@Transactional
public class ServiceServiceImpl implements ServiceService {

    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;

    @Override
    public ServiceResponse createService(ServiceRequest request, String providerEmail) {

        User provider = userRepository.findByEmail(providerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Provider not found"
                ));

        if (provider.getRole() != Role.PROVIDER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only providers can create services"
            );
        }

        Service service = new Service();
        service.setName(request.getName());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setProvider(provider);

        return mapToResponse(serviceRepository.save(service));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceResponse> getAllServices() {
        return serviceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceResponse getServiceById(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service not found"
                ));

        return mapToResponse(service);
    }

    @Override
    public ServiceResponse updateService(
            Long id, ServiceRequest request, String providerEmail) {

        Service service = getOwnedService(id, providerEmail);

        service.setName(request.getName());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());

        return mapToResponse(serviceRepository.save(service));
    }

    @Override
    public void deleteService(Long id, String providerEmail) {
        Service service = getOwnedService(id, providerEmail);
        serviceRepository.delete(service);
    }

    private Service getOwnedService(Long id, String providerEmail) {

        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service not found"
                ));

        if (!service.getProvider().getEmail().equals(providerEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot modify another provider's service"
            );
        }

        return service;
    }

    private ServiceResponse mapToResponse(Service service) {
        return new ServiceResponse(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getPrice(),
                service.getProvider().getId()
        );
    }
}