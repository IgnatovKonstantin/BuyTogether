package ru.ignatov.buytogether.shoppingitem.dto;

import ru.ignatov.buytogether.shoppingitem.ItemStatus;
import ru.ignatov.buytogether.shoppingitem.ItemUnit;
import ru.ignatov.buytogether.shoppingitem.ShoppingItem;

import java.math.BigDecimal;

public record ItemResponse(
        Long id,
        Long listId,
        Long createdBy,
        Long assigneeId,
        String name,
        BigDecimal quantity,
        ItemUnit unit,
        String comment,
        ItemStatus status,
        Long version
) {
    public static ItemResponse from(ShoppingItem item) {
        return new ItemResponse(item.getId(), item.getListId(), item.getCreatedBy(),
                item.getAssigneeId(), item.getName(), item.getQuantity(), item.getUnit(),
                item.getComment(), item.getStatus(), item.getVersion());
    }
}
