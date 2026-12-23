package ru.ignatov.buytogether.shoppingitem.dto;

import jakarta.validation.constraints.*;
import ru.ignatov.buytogether.shoppingitem.ItemUnit;

import java.math.BigDecimal;

public record UpdateItemRequest(
    @NotBlank
    @Size(max = 100)
    String name,

    @NotNull
    @Positive
    @Digits(integer = 10, fraction = 2)
    BigDecimal quantity,

    @NotNull
    ItemUnit unit,

    String comment,

    @NotNull
    @PositiveOrZero
    Long version
) {
}
