package com.fabriziopiras.schoolroombooking.service;

import com.fabriziopiras.schoolroombooking.dto.RoomRequest;
import com.fabriziopiras.schoolroombooking.dto.RoomResponse;
import com.fabriziopiras.schoolroombooking.exception.BusinessException;
import com.fabriziopiras.schoolroombooking.exception.NotFoundException;
import com.fabriziopiras.schoolroombooking.model.Room;
import com.fabriziopiras.schoolroombooking.repository.ReservationRepository;
import com.fabriziopiras.schoolroombooking.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public RoomService(RoomRepository roomRepository, ReservationRepository reservationRepository) {
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll().stream().map(this::toResponse).toList();
    }

    public RoomResponse getRoom(Long id) {
        return toResponse(findRoom(id));
    }

    public RoomResponse createRoom(RoomRequest request) {
        Room room = new Room(null, request.name(), request.type(), request.capacity(), request.equipment(), request.available());
        return toResponse(roomRepository.save(room));
    }

    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room room = findRoom(id);
        room.setName(request.name());
        room.setType(request.type());
        room.setCapacity(request.capacity());
        room.setEquipment(request.equipment());
        room.setAvailable(request.available());

        Room saved = roomRepository.save(room);
        reservationRepository.findByRoomId(id).forEach(reservation -> {
            reservation.setRoomName(saved.getName());
            reservationRepository.save(reservation);
        });
        return toResponse(saved);
    }

    public void deleteRoom(Long id) {
        findRoom(id);
        if (reservationRepository.existsByRoomId(id)) {
            throw new BusinessException("The room cannot be deleted while linked reservations exist.");
        }
        roomRepository.deleteById(id);
    }

    private Room findRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room not found: " + id));
    }

    private RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getName(),
                room.getType(),
                room.getCapacity(),
                room.getEquipment(),
                room.getAvailable()
        );
    }
}
