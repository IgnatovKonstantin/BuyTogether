package ru.ignatov.buytogether.shoppingitem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record AssignItemRequest(
        @NotNull
        @Positive
        Long assigneeId,

        @NotNull
        @PositiveOrZero
        Long version
) {
}
