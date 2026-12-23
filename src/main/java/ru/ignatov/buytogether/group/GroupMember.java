package ru.ignatov.buytogether.group;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "group_member")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GroupMember {
    @EmbeddedId
    private GroupMemberId id;

    @Column(name = "joined_at", nullable = false, insertable = false, updatable = false)
    private Instant joinedAt;

    public GroupMember(Long userId, Long groupId) {
        this.id = new GroupMemberId(userId, groupId);
    }
}
