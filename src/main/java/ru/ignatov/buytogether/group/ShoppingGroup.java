package ru.ignatov.buytogether.group;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Entity
@Table(name = "shopping_group")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShoppingGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "group_id")
    private Long id;

    @Column(name = "owner_id", nullable = false)
    private Long ownerId;

    @Column(name = "invite_code", nullable = false, unique = true, length = 100)
    private String inviteCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    public ShoppingGroup(Long ownerId, String inviteCode, String name, String description) {
        this.ownerId = ownerId;
        this.inviteCode = inviteCode;
        this.name = name;
        this.description = description;
    }

    public void changeOwner(Long newOwnerId) {
        this.ownerId = newOwnerId;
    }
}
