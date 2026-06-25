package org.example.room;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryRoomRepository implements RoomRepository {

    private final Map<Long, Room> rooms = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Room save(Room room) {
        Long id = room.id() == null ? sequence.incrementAndGet() : room.id();
        Room savedRoom = new Room(id, room.name(), room.capacity());
        rooms.put(id, savedRoom);
        return savedRoom;
    }

    @Override
    public List<Room> findAll() {
        return new ArrayList<>(rooms.values());
    }

    @Override
    public Optional<Room> findById(Long id) {
        return Optional.ofNullable(rooms.get(id));
    }

    @Override
    public void deleteAll() {
        rooms.clear();
        sequence.set(0);
    }
}
