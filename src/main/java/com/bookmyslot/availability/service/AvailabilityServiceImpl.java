
package com.bookmyslot.availability.service;

import com.bookmyslot.availability.dto.AvailabilityRequest;
import com.bookmyslot.availability.dto.AvailabilityResponse;
import com.bookmyslot.availability.entity.Availability;
import com.bookmyslot.availability.entity.SlotStatus;
import com.bookmyslot.availability.repository.AvailabilityRepository;
import com.bookmyslot.service.entity.Service;
import com.bookmyslot.service.repository.ServiceRepository;
import com.bookmyslot.user.entity.User;
import com.bookmyslot.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
@Transactional
public class AvailabilityServiceImpl implements AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;

    @Override
    public AvailabilityResponse createAvailability(
            Long serviceId,
            AvailabilityRequest request,
            String providerEmail) {

        User provider = userRepository.findByEmail(providerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Provider not found"
                ));

        Service service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service not found"
                ));

        if (!service.getProvider().getId().equals(provider.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot manage another provider's service"
            );
        }

        if (!request.getStartTime().isBefore(request.getEndTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start time must be before end time"
            );
        }

        boolean overlapping = availabilityRepository
                .existsByServiceIdAndStartTimeLessThanAndEndTimeGreaterThan(
                        serviceId,
                        request.getEndTime(),
                        request.getStartTime()
                );

        if (overlapping) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An availability slot already exists during this time"
            );
        }

        Availability availability = new Availability();
        availability.setStartTime(request.getStartTime());
        availability.setEndTime(request.getEndTime());
        availability.setService(service);

        return mapToResponse(availabilityRepository.save(availability));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvailabilityResponse> getAvailabilityByService(Long serviceId) {

        if (!serviceRepository.existsById(serviceId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Service not found"
            );
        }

        return availabilityRepository.findByServiceId(serviceId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public void deleteAvailability(
            Long serviceId,
            Long availabilityId,
            String providerEmail) {

        Availability availability = availabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Availability slot not found"
                ));

        if (!availability.getService().getId().equals(serviceId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Availability slot not found"
            );
        }

        if (!availability.getService().getProvider().getEmail()
                .equals(providerEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot delete another provider's availability"
            );
        }

        if (availability.getStatus() == SlotStatus.BOOKED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A booked slot cannot be deleted"
            );
        }

        availabilityRepository.delete(availability);
    }

    private AvailabilityResponse mapToResponse(Availability availability) {
        return new AvailabilityResponse(
                availability.getId(),
                availability.getService().getId(),
                availability.getStartTime(),
                availability.getEndTime(),
                availability.getStatus()
        );
    }
}
