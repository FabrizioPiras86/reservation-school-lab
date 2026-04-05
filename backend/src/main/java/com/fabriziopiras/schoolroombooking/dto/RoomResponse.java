package com.fabriziopiras.schoolroombooking.dto;

import com.fabriziopiras.schoolroombooking.model.RoomType;

public record RoomResponse(
        Long id,
        String name,
        RoomType type,
        Integer capacity,
        String equipment,
        Boolean available
) {
}
