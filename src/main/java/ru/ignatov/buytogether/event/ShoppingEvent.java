package ru.ignatov.buytogether.event;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "shopping_event")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShoppingEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long id;

    @Column(name = "group_id", nullable = false)
    private Long groupId;

    @Column(name = "created_by", nullable = false, updatable = false)
    private Long createdBy;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "event_at", nullable = false)
    private Instant eventAt;

    public ShoppingEvent(Long groupId, Long createdBy, String name, String description, Instant eventAt) {
        this.groupId = groupId;
        this.createdBy = createdBy;
        this.name = name;
        this.description = description;
        this.eventAt = eventAt;
    }
}
