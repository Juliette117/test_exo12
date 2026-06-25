package org.example.reservation;

import java.time.LocalDateTime;

import org.example.common.BusinessConflictException;
import org.example.common.NotFoundException;
import org.example.room.RoomRepository;
import org.springframework.stereotype.Service;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;

    public ReservationService(ReservationRepository reservationRepository, RoomRepository roomRepository) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
    }

    public Reservation createReservation(
            Long roomId,
            String reservedBy,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime
    ) {
        if (roomRepository.findById(roomId).isEmpty()) {
            throw new NotFoundException("Room not found");
        }
        if (!endDateTime.isAfter(startDateTime)) {
            throw new BusinessConflictException("Reservation end date must be after start date");
        }
        if (hasOverlappingConfirmedReservation(roomId, startDateTime, endDateTime)) {
            throw new BusinessConflictException("Room already has a confirmed reservation for this time slot");
        }

        Reservation reservation = new Reservation(
                null,
                roomId,
                reservedBy,
                startDateTime,
                endDateTime,
                ReservationStatus.CONFIRMED
        );
        return reservationRepository.save(reservation);
    }

    public Reservation getReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation not found"));
    }

    public Reservation cancelReservation(Long id) {
        Reservation reservation = getReservation(id);
        if (reservation.status() == ReservationStatus.CANCELLED) {
            throw new BusinessConflictException("Reservation is already cancelled");
        }

        Reservation cancelledReservation = new Reservation(
                reservation.id(),
                reservation.roomId(),
                reservation.reservedBy(),
                reservation.startDateTime(),
                reservation.endDateTime(),
                ReservationStatus.CANCELLED
        );
        return reservationRepository.save(cancelledReservation);
    }

    private boolean hasOverlappingConfirmedReservation(
            Long roomId,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime
    ) {
        return reservationRepository.findByRoomId(roomId).stream()
                .filter(reservation -> reservation.status() == ReservationStatus.CONFIRMED)
                .anyMatch(reservation -> startDateTime.isBefore(reservation.endDateTime())
                        && endDateTime.isAfter(reservation.startDateTime()));
    }
}
