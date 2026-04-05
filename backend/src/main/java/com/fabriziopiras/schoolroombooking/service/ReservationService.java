package com.fabriziopiras.schoolroombooking.service;

import com.fabriziopiras.schoolroombooking.dto.ReservationRequest;
import com.fabriziopiras.schoolroombooking.dto.ReservationResponse;
import com.fabriziopiras.schoolroombooking.exception.BusinessException;
import com.fabriziopiras.schoolroombooking.exception.NotFoundException;
import com.fabriziopiras.schoolroombooking.model.Reservation;
import com.fabriziopiras.schoolroombooking.model.ReservationStatus;
import com.fabriziopiras.schoolroombooking.model.Room;
import com.fabriziopiras.schoolroombooking.model.RoomType;
import com.fabriziopiras.schoolroombooking.repository.ReservationRepository;
import com.fabriziopiras.schoolroombooking.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

@Service
public class ReservationService {

    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public ReservationService(RoomRepository roomRepository, ReservationRepository reservationRepository) {
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<ReservationResponse> getReservations(LocalDate date, Long roomId, RoomType roomType, ReservationStatus status) {
        return reservationRepository.findAll().stream()
                .filter(reservation -> date == null || date.equals(reservation.getReservationDate()))
                .filter(reservation -> roomId == null || roomId.equals(reservation.getRoomId()))
                .filter(reservation -> status == null || status == reservation.getStatus())
                .filter(reservation -> roomType == null || roomMatchesType(reservation.getRoomId(), roomType))
                .map(this::toResponse)
                .toList();
    }

    public ReservationResponse getReservation(Long id) {
        return toResponse(findReservation(id));
    }

    public ReservationResponse createReservation(ReservationRequest request) {
        Room room = findRoom(request.roomId());
        validateReservationWindow(request.startTime(), request.endTime());
        ensureRoomIsAvailable(room);
        ensureNoOverlap(room.getId(), request.reservationDate(), request.startTime(), request.endTime(), null);

        Reservation reservation = new Reservation(
                null,
                room.getId(),
                room.getName(),
                request.requesterName(),
                request.classGroup(),
                request.reservationDate(),
                request.startTime(),
                request.endTime(),
                request.purpose(),
                request.notes(),
                ReservationStatus.ACTIVE
        );
        return toResponse(reservationRepository.save(reservation));
    }

    public ReservationResponse updateReservation(Long id, ReservationRequest request) {
        Reservation reservation = findReservation(id);
        Room room = findRoom(request.roomId());
        validateReservationWindow(request.startTime(), request.endTime());

        if (reservation.getStatus() == ReservationStatus.ACTIVE) {
            ensureRoomIsAvailable(room);
            ensureNoOverlap(room.getId(), request.reservationDate(), request.startTime(), request.endTime(), reservation.getId());
        }

        reservation.setRoomId(room.getId());
        reservation.setRoomName(room.getName());
        reservation.setRequesterName(request.requesterName());
        reservation.setClassGroup(request.classGroup());
        reservation.setReservationDate(request.reservationDate());
        reservation.setStartTime(request.startTime());
        reservation.setEndTime(request.endTime());
        reservation.setPurpose(request.purpose());
        reservation.setNotes(request.notes());

        return toResponse(reservationRepository.save(reservation));
    }

    public void deleteReservation(Long id) {
        findReservation(id);
        reservationRepository.deleteById(id);
    }

    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = findReservation(id);
        reservation.setStatus(ReservationStatus.CANCELLED);
        return toResponse(reservationRepository.save(reservation));
    }

    private void validateReservationWindow(LocalTime startTime, LocalTime endTime) {
        if (!endTime.isAfter(startTime)) {
            throw new BusinessException("End time must be after start time.");
        }
    }

    private void ensureRoomIsAvailable(Room room) {
        if (!Boolean.TRUE.equals(room.getAvailable())) {
            throw new BusinessException("The selected room is not available.");
        }
    }

    private void ensureNoOverlap(Long roomId, LocalDate date, LocalTime startTime, LocalTime endTime, Long ignoredReservationId) {
        boolean conflict = reservationRepository.findAll().stream()
                .filter(reservation -> reservation.getStatus() == ReservationStatus.ACTIVE)
                .filter(reservation -> Objects.equals(reservation.getRoomId(), roomId))
                .filter(reservation -> date.equals(reservation.getReservationDate()))
                .filter(reservation -> ignoredReservationId == null || !ignoredReservationId.equals(reservation.getId()))
                .anyMatch(reservation -> overlaps(startTime, endTime, reservation.getStartTime(), reservation.getEndTime()));

        if (conflict) {
            throw new BusinessException("The selected room already has an active reservation for the chosen time slot.");
        }
    }

    private boolean overlaps(LocalTime startA, LocalTime endA, LocalTime startB, LocalTime endB) {
        return startA.isBefore(endB) && endA.isAfter(startB);
    }

    private Reservation findReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation not found: " + id));
    }

    private Room findRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room not found: " + id));
    }

    private boolean roomMatchesType(Long roomId, RoomType expectedType) {
        return roomRepository.findById(roomId)
                .map(Room::getType)
                .map(expectedType::equals)
                .orElse(false);
    }

    private ReservationResponse toResponse(Reservation reservation) {
        Room room = roomRepository.findById(reservation.getRoomId()).orElse(null);
        return new ReservationResponse(
                reservation.getId(),
                reservation.getRoomId(),
                reservation.getRoomName(),
                room != null ? room.getType() : null,
                reservation.getRequesterName(),
                reservation.getClassGroup(),
                reservation.getReservationDate(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getPurpose(),
                reservation.getNotes(),
                reservation.getStatus()
        );
    }
}
