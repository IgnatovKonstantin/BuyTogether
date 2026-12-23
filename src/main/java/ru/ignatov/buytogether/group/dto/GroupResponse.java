package ru.ignatov.buytogether.group.dto;

import ru.ignatov.buytogether.group.ShoppingGroup;

public record GroupResponse(
        Long id,
        Long ownerId,
        String name,
        String description,
        String inviteCode
) {
    public static GroupResponse from(ShoppingGroup group) {
        return new GroupResponse(group.getId(), group.getOwnerId(),
                group.getName(), group.getDescription(), group.getInviteCode());
    }
}
