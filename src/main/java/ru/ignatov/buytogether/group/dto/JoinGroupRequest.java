package ru.ignatov.buytogether.group.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JoinGroupRequest(
    @NotBlank
    @Size(max = 100)
    String inviteCode
) {
}
