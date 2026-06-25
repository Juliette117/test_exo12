package org.example.reservation;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class CreateReservationRequestTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 7, 1, 10, 0);
    private static final LocalDateTime END = LocalDateTime.of(2026, 7, 1, 11, 0);

    @Test
    void shouldAcceptRequestWhenStartDateTimeIsMissingAndLetNotNullValidationHandleIt() {
        CreateReservationRequest request = new CreateReservationRequest(1L, "Alice", null, END);

        assertThat(request.isTimeSlotValid()).isTrue();
    }

    @Test
    void shouldAcceptRequestWhenEndDateTimeIsMissingAndLetNotNullValidationHandleIt() {
        CreateReservationRequest request = new CreateReservationRequest(1L, "Alice", START, null);

        assertThat(request.isTimeSlotValid()).isTrue();
    }

    @Test
    void shouldAcceptRequestWhenEndDateTimeIsAfterStartDateTime() {
        CreateReservationRequest request = new CreateReservationRequest(1L, "Alice", START, END);

        assertThat(request.isTimeSlotValid()).isTrue();
    }

    @Test
    void shouldRejectRequestWhenEndDateTimeIsBeforeStartDateTime() {
        CreateReservationRequest request = new CreateReservationRequest(1L, "Alice", END, START);

        assertThat(request.isTimeSlotValid()).isFalse();
    }
}
