package com.fabriziopiras.schoolroombooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationRequest(
        @NotNull Long roomId,
        @NotBlank @Size(max = 120) String requesterName,
        @NotBlank @Size(max = 60) String classGroup,
        @NotNull LocalDate reservationDate,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @NotBlank @Size(max = 160) String purpose,
        @Size(max = 255) String notes
) {
}
