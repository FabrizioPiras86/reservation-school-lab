package com.fabriziopiras.schoolroombooking.repository;

import com.fabriziopiras.schoolroombooking.model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {

    List<Room> findAll();

    Optional<Room> findById(Long id);

    Room save(Room room);

    void deleteById(Long id);

    boolean existsById(Long id);
}
