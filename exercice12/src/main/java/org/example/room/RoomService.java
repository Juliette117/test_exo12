package org.example.room;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public Room createRoom(String name, int capacity) {
        return roomRepository.save(new Room(null, name, capacity));
    }

    public List<Room> listRooms() {
        return roomRepository.findAll();
    }
}
