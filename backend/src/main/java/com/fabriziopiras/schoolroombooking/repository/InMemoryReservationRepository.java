package com.fabriziopiras.schoolroombooking.repository;

import com.fabriziopiras.schoolroombooking.model.Reservation;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryReservationRepository implements ReservationRepository {

    private final Map<Long, Reservation> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Reservation> findAll() {
        return store.values().stream()
                .map(this::copy)
                .sorted(Comparator.comparing(Reservation::getReservationDate)
                        .thenComparing(Reservation::getStartTime)
                        .thenComparing(Reservation::getId))
                .toList();
    }

    @Override
    public Optional<Reservation> findById(Long id) {
        return Optional.ofNullable(store.get(id)).map(this::copy);
    }

    @Override
    public List<Reservation> findByRoomId(Long roomId) {
        return store.values().stream()
                .filter(reservation -> roomId.equals(reservation.getRoomId()))
                .map(this::copy)
                .sorted(Comparator.comparing(Reservation::getReservationDate)
                        .thenComparing(Reservation::getStartTime)
                        .thenComparing(Reservation::getId))
                .toList();
    }

    @Override
    public boolean existsByRoomId(Long roomId) {
        return store.values().stream().anyMatch(reservation -> roomId.equals(reservation.getRoomId()));
    }

    @Override
    public Reservation save(Reservation reservation) {
        Reservation toSave = copy(reservation);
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

    private Reservation copy(Reservation source) {
        return new Reservation(
                source.getId(),
                source.getRoomId(),
                source.getRoomName(),
                source.getRequesterName(),
                source.getClassGroup(),
                source.getReservationDate(),
                source.getStartTime(),
                source.getEndTime(),
                source.getPurpose(),
                source.getNotes(),
                source.getStatus()
        );
    }
}
