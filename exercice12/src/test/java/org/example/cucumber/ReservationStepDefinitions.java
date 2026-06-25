package org.example.cucumber;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.example.reservation.ReservationRepository;
import org.example.room.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class ReservationStepDefinitions {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @LocalServerPort
    private int port;

    private ResponseEntity<String> lastResponse;

    @Before
    public void cleanRepositories() {
        reservationRepository.deleteAll();
        roomRepository.deleteAll();
    }

    @Given("a room exists")
    public void aRoomExists() {
        createRoom();
    }

    @Given("a confirmed reservation exists for this room from {string} to {string}")
    public void aConfirmedReservationExistsForThisRoomFromTo(String startDateTime, String endDateTime) {
        createRoom();
        createReservation(1L, "Bob", startDateTime, endDateTime);
    }

    @When("Alice reserves room {int} from {string} to {string}")
    public void aliceReservesRoomFromTo(Integer roomId, String startDateTime, String endDateTime) {
        lastResponse = createReservation(roomId.longValue(), "Alice", startDateTime, endDateTime);
    }

    @Then("the reservation is accepted")
    public void theReservationIsAccepted() {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(lastResponse.getBody()).contains("CONFIRMED");
    }

    @Then("the reservation is refused because the room does not exist")
    public void theReservationIsRefusedBecauseTheRoomDoesNotExist() {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Then("the reservation is refused because the time slot overlaps")
    public void theReservationIsRefusedBecauseTheTimeSlotOverlaps() {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    private void createRoom() {
        restTemplate.postForEntity(
                "http://localhost:%d/api/rooms".formatted(port),
                Map.of("name", "Salle A", "capacity", 8),
                String.class
        );
    }

    private ResponseEntity<String> createReservation(
            Long roomId,
            String reservedBy,
            String startDateTime,
            String endDateTime
    ) {
        return restTemplate.postForEntity(
                "http://localhost:%d/api/reservations".formatted(port),
                Map.of(
                        "roomId", roomId,
                        "reservedBy", reservedBy,
                        "startDateTime", startDateTime,
                        "endDateTime", endDateTime
                ),
                String.class
        );
    }
}
