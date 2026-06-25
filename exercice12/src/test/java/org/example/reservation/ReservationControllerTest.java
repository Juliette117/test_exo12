package org.example.reservation;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.example.common.BusinessConflictException;
import org.example.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 7, 1, 10, 0);
    private static final LocalDateTime END = LocalDateTime.of(2026, 7, 1, 11, 0);

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;

    @Test
    void shouldCreateReservation() throws Exception {
        Reservation reservation = new Reservation(1L, 1L, "Alice", START, END, ReservationStatus.CONFIRMED);
        when(reservationService.createReservation(1L, "Alice", START, END)).thenReturn(reservation);

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roomId": 1,
                                  "reservedBy": "Alice",
                                  "startDateTime": "2026-07-01T10:00:00",
                                  "endDateTime": "2026-07-01T11:00:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.roomId").value(1))
                .andExpect(jsonPath("$.reservedBy").value("Alice"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void shouldReturnNotFoundWhenReservationDoesNotExist() throws Exception {
        when(reservationService.getReservation(99L)).thenThrow(new NotFoundException("Reservation not found"));

        mockMvc.perform(get("/api/reservations/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Reservation not found"));
    }

    @Test
    void shouldReturnConflictWhenBusinessRulePreventsReservationCreation() throws Exception {
        when(reservationService.createReservation(1L, "Alice", START, END))
                .thenThrow(new BusinessConflictException("Room already has a confirmed reservation for this time slot"));

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roomId": 1,
                                  "reservedBy": "Alice",
                                  "startDateTime": "2026-07-01T10:00:00",
                                  "endDateTime": "2026-07-01T11:00:00"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Room already has a confirmed reservation for this time slot"));
    }
}
