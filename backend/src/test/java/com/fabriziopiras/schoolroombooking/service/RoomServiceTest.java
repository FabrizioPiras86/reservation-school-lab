package com.fabriziopiras.schoolroombooking.service;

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

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RoomServiceTest {

    private final InMemoryRoomRepository roomRepository = new InMemoryRoomRepository();
    private final InMemoryReservationRepository reservationRepository = new InMemoryReservationRepository();
    private final RoomService roomService = new RoomService(roomRepository, reservationRepository);

    @Test
    void shouldRejectRoomDeletionWhenReservationsExist() {
        Room room = roomRepository.save(new Room(null, "Aula Magna", RoomType.CLASSROOM, 80, "Proiettore", true));
        reservationRepository.save(new Reservation(null, room.getId(), room.getName(), "Segreteria", "Docenti",
                LocalDate.of(2026, 4, 9), LocalTime.of(10, 0), LocalTime.of(11, 0),
                "Riunione", null, ReservationStatus.ACTIVE));

        assertThatThrownBy(() -> roomService.deleteRoom(room.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessage("The room cannot be deleted while linked reservations exist.");
    }
}
