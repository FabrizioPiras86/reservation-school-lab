package com.fabriziopiras.schoolroombooking.service;

import com.fabriziopiras.schoolroombooking.dto.ReservationRequest;
import com.fabriziopiras.schoolroombooking.dto.ReservationResponse;
import com.fabriziopiras.schoolroombooking.exception.BusinessException;
import com.fabriziopiras.schoolroombooking.model.Reservation;
import com.fabriziopiras.schoolroombooking.model.ReservationStatus;
import com.fabriziopiras.schoolroombooking.model.Room;
import com.fabriziopiras.schoolroombooking.model.RoomType;
import com.fabriziopiras.schoolroombooking.repository.InMemoryReservationRepository;
import com.fabriziopiras.schoolroombooking.repository.InMemoryRoomRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservationServiceTest {

    private final InMemoryRoomRepository roomRepository = new InMemoryRoomRepository();
    private final InMemoryReservationRepository reservationRepository = new InMemoryReservationRepository();
    private final ReservationService reservationService = new ReservationService(roomRepository, reservationRepository);

    @Test
    void shouldRejectOverlappingActiveReservation() {
        Room room = roomRepository.save(new Room(null, "Aula 1A", RoomType.CLASSROOM, 24, "Lavagna", true));
        reservationRepository.save(new Reservation(null, room.getId(), room.getName(), "Mario", "2A",
                LocalDate.of(2026, 4, 8), LocalTime.of(9, 0), LocalTime.of(10, 0),
                "Lezione", null, ReservationStatus.ACTIVE));

        ReservationRequest request = new ReservationRequest(
                room.getId(),
                "Luisa",
                "3B",
                LocalDate.of(2026, 4, 8),
                LocalTime.of(9, 30),
                LocalTime.of(10, 30),
                "Verifica",
                null
        );

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already has an active reservation");
    }

    @Test
    void shouldAllowNewReservationWhenPreviousOneIsCancelled() {
        Room room = roomRepository.save(new Room(null, "Laboratorio 1", RoomType.LABORATORY, 18, "PC", true));
        reservationRepository.save(new Reservation(null, room.getId(), room.getName(), "Mario", "2A",
                LocalDate.of(2026, 4, 8), LocalTime.of(9, 0), LocalTime.of(10, 0),
                "Lezione", null, ReservationStatus.CANCELLED));

        ReservationRequest request = new ReservationRequest(
                room.getId(),
                "Luisa",
                "3B",
                LocalDate.of(2026, 4, 8),
                LocalTime.of(9, 30),
                LocalTime.of(10, 30),
                "Verifica",
                null
        );

        ReservationResponse response = reservationService.createReservation(request);

        assertThat(response.id()).isNotNull();
        assertThat(response.status()).isEqualTo(ReservationStatus.ACTIVE);
    }

    @Test
    void shouldRejectInvalidTimeRange() {
        Room room = roomRepository.save(new Room(null, "Aula Magna", RoomType.CLASSROOM, 80, "Proiettore", true));

        ReservationRequest request = new ReservationRequest(
                room.getId(),
                "Luisa",
                "3B",
                LocalDate.of(2026, 4, 8),
                LocalTime.of(11, 0),
                LocalTime.of(10, 0),
                "Verifica",
                null
        );

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("End time must be after start time.");
    }

    @Test
    void shouldRejectUnavailableRoom() {
        Room room = roomRepository.save(new Room(null, "Laboratorio Linguistico", RoomType.LABORATORY, 18, "Cuffie", false));

        ReservationRequest request = new ReservationRequest(
                room.getId(),
                "Luisa",
                "3B",
                LocalDate.of(2026, 4, 8),
                LocalTime.of(9, 30),
                LocalTime.of(10, 30),
                "Verifica",
                null
        );

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("The selected room is not available.");
    }
}
