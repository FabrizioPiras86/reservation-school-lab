package com.fabriziopiras.schoolroombooking.repository;

import com.fabriziopiras.schoolroombooking.model.Room;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryRoomRepository implements RoomRepository {

    private final Map<Long, Room> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Room> findAll() {
        return store.values().stream()
                .map(this::copy)
                .sorted(Comparator.comparing(Room::getId))
                .toList();
    }

    @Override
    public Optional<Room> findById(Long id) {
        return Optional.ofNullable(store.get(id)).map(this::copy);
    }

    @Override
    public Room save(Room room) {
        Room toSave = copy(room);
        if (toSave.getId() == null) {
            toSave.setId(sequence.incrementAndGet());
        }
        store.put(toSave.getId(), copy(toSave));
        return copy(toSave);
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }

    @Override
    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    private Room copy(Room source) {
        return new Room(
                source.getId(),
                source.getName(),
                source.getType(),
                source.getCapacity(),
                source.getEquipment(),
                source.getAvailable()
        );
    }
}
