package org.example.reservation;

import java.time.LocalDateTime;

public record Reservation(
        Long id,
        Long roomId,
        String reservedBy,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        ReservationStatus status
) {
}
