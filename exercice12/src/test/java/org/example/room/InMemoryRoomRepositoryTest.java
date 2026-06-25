package org.example.room;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class InMemoryRoomRepositoryTest {

    private final InMemoryRoomRepository roomRepository = new InMemoryRoomRepository();

    @Test
    void shouldCreateRoomWithGeneratedId() {
        Room room = roomRepository.save(new Room(null, "Salle A", 8));

        assertThat(room.id()).isEqualTo(1L);
        assertThat(roomRepository.findById(1L)).contains(room);
    }

    @Test
    void shouldSaveRoomWithExistingId() {
        Room room = roomRepository.save(new Room(12L, "Salle B", 6));

        assertThat(room.id()).isEqualTo(12L);
        assertThat(roomRepository.findById(12L)).contains(room);
    }

    @Test
    void shouldListAndDeleteRooms() {
        roomRepository.save(new Room(null, "Salle A", 8));
        roomRepository.save(new Room(null, "Salle B", 6));

        assertThat(roomRepository.findAll()).hasSize(2);

        roomRepository.deleteAll();

        assertThat(roomRepository.findAll()).isEmpty();
        assertThat(roomRepository.save(new Room(null, "Salle C", 4)).id()).isEqualTo(1L);
    }
}
