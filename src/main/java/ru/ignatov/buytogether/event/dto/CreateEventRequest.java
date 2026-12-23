package ru.ignatov.buytogether.event.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record CreateEventRequest(
    @NotBlank
    @Size(max = 100)
    String name,

    String description,

    @NotNull
    @FutureOrPresent
    Instant eventAt
) {
}
