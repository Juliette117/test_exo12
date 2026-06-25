package org.example.reservation;

import java.time.LocalDateTime;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateReservationRequest(
        @NotNull Long roomId,
        @NotBlank String reservedBy,
        @NotNull LocalDateTime startDateTime,
        @NotNull LocalDateTime endDateTime
) {

    @AssertTrue(message = "endDateTime must be after startDateTime")
    public boolean isTimeSlotValid() {
        return startDateTime == null || endDateTime == null || endDateTime.isAfter(startDateTime);
    }
}
