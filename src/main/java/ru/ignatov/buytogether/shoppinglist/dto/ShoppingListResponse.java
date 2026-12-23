package ru.ignatov.buytogether.shoppinglist.dto;

import ru.ignatov.buytogether.shoppinglist.ShoppingList;

public record ShoppingListResponse(
        Long id,
        Long eventId,
        Long createdBy,
        String name
) {
    public static ShoppingListResponse from(ShoppingList list) {
        return new ShoppingListResponse(list.getId(), list.getEventId(), list.getCreatedBy(), list.getName());
    }
}
