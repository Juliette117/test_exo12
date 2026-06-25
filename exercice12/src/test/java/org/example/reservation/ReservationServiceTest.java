package org.example.reservation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.example.common.BusinessConflictException;
import org.example.common.NotFoundException;
import org.example.room.Room;
import org.example.room.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 7, 1, 10, 0);
    private static final LocalDateTime END = LocalDateTime.of(2026, 7, 1, 11, 0);

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void shouldCreateValidReservation() {
        Room room = new Room(1L, "Salle A", 8);
        Reservation savedReservation = new Reservation(1L, 1L, "Alice", START, END, ReservationStatus.CONFIRMED);
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(reservationRepository.findByRoomId(1L)).thenReturn(List.of());
        when(reservationRepository.save(new Reservation(null, 1L, "Alice", START, END, ReservationStatus.CONFIRMED)))
                .thenReturn(savedReservation);

        Reservation result = reservationService.createReservation(1L, "Alice", START, END);

        assertThat(result).isEqualTo(savedReservation);
    }

    @Test
    void shouldRejectReservationWhenRoomDoesNotExist() {
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.createReservation(99L, "Alice", START, END))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Room not found");
    }

    @Test
    void shouldRejectReservationWhenTimeSlotIsInvalid() {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(new Room(1L, "Salle A", 8)));

        assertThatThrownBy(() -> reservationService.createReservation(1L, "Alice", END, START))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessage("Reservation end date must be after start date");
    }

    @Test
    void shouldRejectReservationWhenTimeSlotOverlapsConfirmedReservation() {
        Reservation existingReservation = new Reservation(
                1L,
                1L,
                "Bob",
                LocalDateTime.of(2026, 7, 1, 9, 30),
                LocalDateTime.of(2026, 7, 1, 10, 30),
                ReservationStatus.CONFIRMED
        );
        when(roomRepository.findById(1L)).thenReturn(Optional.of(new Room(1L, "Salle A", 8)));
        when(reservationRepository.findByRoomId(1L)).thenReturn(List.of(existingReservation));

        assertThatThrownBy(() -> reservationService.createReservation(1L, "Alice", START, END))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessage("Room already has a confirmed reservation for this time slot");
    }

    @Test
    void shouldCreateReservationWhenTimeSlotTouchesExistingReservationWithoutOverlap() {
        Reservation existingReservation = new Reservation(
                1L,
                1L,
                "Bob",
                LocalDateTime.of(2026, 7, 1, 9, 0),
                START,
                ReservationStatus.CONFIRMED
        );
        Reservation savedReservation = new Reservation(2L, 1L, "Alice", START, END, ReservationStatus.CONFIRMED);
        when(roomRepository.findById(1L)).thenReturn(Optional.of(new Room(1L, "Salle A", 8)));
        when(reservationRepository.findByRoomId(1L)).thenReturn(List.of(existingReservation));
        when(reservationRepository.save(new Reservation(null, 1L, "Alice", START, END, ReservationStatus.CONFIRMED)))
                .thenReturn(savedReservation);

        Reservation result = reservationService.createReservation(1L, "Alice", START, END);

        assertThat(result).isEqualTo(savedReservation);
    }

    @Test
    void shouldCreateReservationWhenOverlappingReservationIsCancelled() {
        Reservation cancelledReservation = new Reservation(
                1L,
                1L,
                "Bob",
                LocalDateTime.of(2026, 7, 1, 9, 30),
                LocalDateTime.of(2026, 7, 1, 10, 30),
                ReservationStatus.CANCELLED
        );
        Reservation savedReservation = new Reservation(2L, 1L, "Alice", START, END, ReservationStatus.CONFIRMED);
        when(roomRepository.findById(1L)).thenReturn(Optional.of(new Room(1L, "Salle A", 8)));
        when(reservationRepository.findByRoomId(1L)).thenReturn(List.of(cancelledReservation));
        when(reservationRepository.save(new Reservation(null, 1L, "Alice", START, END, ReservationStatus.CONFIRMED)))
                .thenReturn(savedReservation);

        Reservation result = reservationService.createReservation(1L, "Alice", START, END);

        assertThat(result).isEqualTo(savedReservation);
    }

    @Test
    void shouldCancelConfirmedReservation() {
        Reservation confirmedReservation = new Reservation(1L, 1L, "Alice", START, END, ReservationStatus.CONFIRMED);
        Reservation cancelledReservation = new Reservation(1L, 1L, "Alice", START, END, ReservationStatus.CANCELLED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(confirmedReservation));
        when(reservationRepository.save(cancelledReservation)).thenReturn(cancelledReservation);

        Reservation result = reservationService.cancelReservation(1L);

        assertThat(result.status()).isEqualTo(ReservationStatus.CANCELLED);
        verify(reservationRepository).save(cancelledReservation);
    }

    @Test
    void shouldRejectCancellationWhenReservationIsAlreadyCancelled() {
        Reservation cancelledReservation = new Reservation(1L, 1L, "Alice", START, END, ReservationStatus.CANCELLED);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(cancelledReservation));

        assertThatThrownBy(() -> reservationService.cancelReservation(1L))
                .isInstanceOf(BusinessConflictException.class)
                .hasMessage("Reservation is already cancelled");
    }

    @Test
    void shouldRejectCancellationWhenReservationDoesNotExist() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.cancelReservation(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Reservation not found");
    }
}
