package com.fabriziopiras.schoolroombooking.dto;

import com.fabriziopiras.schoolroombooking.model.ReservationStatus;
import com.fabriziopiras.schoolroombooking.model.RoomType;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationResponse(
        Long id,
        Long roomId,
        String roomName,
        RoomType roomType,
        String requesterName,
        String classGroup,
        LocalDate reservationDate,
        LocalTime startTime,
        LocalTime endTime,
        String purpose,
        String notes,
        ReservationStatus status
) {
}
