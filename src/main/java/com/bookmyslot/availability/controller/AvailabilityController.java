
package com.bookmyslot.availability.controller;

import com.bookmyslot.availability.dto.AvailabilityRequest;
import com.bookmyslot.availability.dto.AvailabilityResponse;
import com.bookmyslot.availability.service.AvailabilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/services/{serviceId}/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AvailabilityResponse createAvailability(
            @PathVariable Long serviceId,
            @Valid @RequestBody AvailabilityRequest request,
            Authentication authentication) {

        return availabilityService.createAvailability(
                serviceId, request, authentication.getName()
        );
    }

    @GetMapping
    public List<AvailabilityResponse> getAvailability(
            @PathVariable Long serviceId) {

        return availabilityService.getAvailabilityByService(serviceId);
    }

    @DeleteMapping("/{availabilityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAvailability(
            @PathVariable Long serviceId,
            @PathVariable Long availabilityId,
            Authentication authentication) {

        availabilityService.deleteAvailability(
                serviceId, availabilityId, authentication.getName()
        );
    }
}
