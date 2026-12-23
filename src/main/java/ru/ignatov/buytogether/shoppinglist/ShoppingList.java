package ru.ignatov.buytogether.shoppinglist;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "shopping_list")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShoppingList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "list_id")
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "created_by", nullable = false, updatable = false)
    private Long createdBy;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    public ShoppingList(Long eventId, Long createdBy, String name) {
        this.eventId = eventId;
        this.createdBy = createdBy;
        this.name = name;
    }

    public void changeName(String name) {
        this.name = name;
    }
}
