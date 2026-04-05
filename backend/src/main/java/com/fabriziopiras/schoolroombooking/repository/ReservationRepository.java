package com.fabriziopiras.schoolroombooking.repository;

import com.fabriziopiras.schoolroombooking.model.Reservation;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository {

    List<Reservation> findAll();

    Optional<Reservation> findById(Long id);

    List<Reservation> findByRoomId(Long roomId);

    boolean existsByRoomId(Long roomId);

    Reservation save(Reservation reservation);

    void deleteById(Long id);
}
