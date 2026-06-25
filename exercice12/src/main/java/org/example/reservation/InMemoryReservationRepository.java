package org.example.reservation;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryReservationRepository implements ReservationRepository {

    private final Map<Long, Reservation> reservations = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Reservation save(Reservation reservation) {
        Long id = reservation.id() == null ? sequence.incrementAndGet() : reservation.id();
        Reservation savedReservation = new Reservation(
                id,
                reservation.roomId(),
                reservation.reservedBy(),
                reservation.startDateTime(),
                reservation.endDateTime(),
                reservation.status()
        );
        reservations.put(id, savedReservation);
        return savedReservation;
    }

    @Override
    public Optional<Reservation> findById(Long id) {
        return Optional.ofNullable(reservations.get(id));
    }

    @Override
    public List<Reservation> findByRoomId(Long roomId) {
        return reservations.values().stream()
                .filter(reservation -> reservation.roomId().equals(roomId))
                .toList();
    }

    @Override
    public void deleteAll() {
        reservations.clear();
        sequence.set(0);
    }
}
