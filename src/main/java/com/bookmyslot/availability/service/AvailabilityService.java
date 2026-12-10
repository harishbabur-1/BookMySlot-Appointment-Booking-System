
package com.bookmyslot.availability.service;

import com.bookmyslot.availability.dto.AvailabilityRequest;
import com.bookmyslot.availability.dto.AvailabilityResponse;

import java.util.List;

public interface AvailabilityService {

    AvailabilityResponse createAvailability(
            Long serviceId,
            AvailabilityRequest request,
            String providerEmail
    );

    List<AvailabilityResponse> getAvailabilityByService(Long serviceId);

    void deleteAvailability(
            Long serviceId,
            Long availabilityId,
            String providerEmail
    );
}
