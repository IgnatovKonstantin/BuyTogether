package ru.ignatov.buytogether.group;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record GroupMemberId(
    @Column(name = "user_id")
    Long userId,

    @Column(name = "group_id")
    Long groupId
) {
}
