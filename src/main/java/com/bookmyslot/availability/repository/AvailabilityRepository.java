
package com.bookmyslot.availability.repository;

import com.bookmyslot.availability.entity.Availability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {

    List<Availability> findByServiceId(Long serviceId);

    boolean existsByServiceIdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long serviceId,
            LocalDateTime endTime,
            LocalDateTime startTime
    );
}
