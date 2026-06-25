Feature: Room reservation

  Scenario: Reservation accepted when the room exists and the time slot is free
    Given a room exists
    When Alice reserves room 1 from "2026-07-01T10:00:00" to "2026-07-01T11:00:00"
    Then the reservation is accepted

  Scenario: Reservation refused when the room does not exist
    When Alice reserves room 99 from "2026-07-01T10:00:00" to "2026-07-01T11:00:00"
    Then the reservation is refused because the room does not exist

  Scenario: Reservation refused when the time slot overlaps an existing reservation
    Given a confirmed reservation exists for this room from "2026-07-01T09:30:00" to "2026-07-01T10:30:00"
    When Alice reserves room 1 from "2026-07-01T10:00:00" to "2026-07-01T11:00:00"
    Then the reservation is refused because the time slot overlaps
