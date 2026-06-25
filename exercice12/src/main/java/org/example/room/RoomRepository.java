package org.example.room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {

    Room save(Room room);

    List<Room> findAll();

    Optional<Room> findById(Long id);

    void deleteAll();
}
