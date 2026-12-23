package ru.ignatov.buytogether.event.dto;
import ru.ignatov.buytogether.event.ShoppingEvent;

import java.time.Instant;

public record EventResponse(
        Long id,
        Long groupId,
        Long createdBy,
        String name,
        String description,
        Instant eventAt
) {
    public static EventResponse from(ShoppingEvent event) {
        return new EventResponse(event.getId(), event.getGroupId(), event.getCreatedBy(),
                event.getName(), event.getDescription(), event.getEventAt());
    }
}
