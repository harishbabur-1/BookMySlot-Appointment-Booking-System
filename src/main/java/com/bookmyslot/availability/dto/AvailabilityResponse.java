
package com.bookmyslot.availability.dto;

import com.bookmyslot.availability.entity.SlotStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class AvailabilityResponse {

    private Long id;
    private Long serviceId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private SlotStatus status;
}
