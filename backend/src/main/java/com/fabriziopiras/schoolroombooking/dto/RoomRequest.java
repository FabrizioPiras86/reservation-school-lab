package com.fabriziopiras.schoolroombooking.dto;

import com.fabriziopiras.schoolroombooking.model.RoomType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RoomRequest(
        @NotBlank @Size(max = 120) String name,
        @NotNull RoomType type,
        @NotNull @Min(1) Integer capacity,
        @Size(max = 255) String equipment,
        @NotNull Boolean available
) {
}
