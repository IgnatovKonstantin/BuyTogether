package ru.ignatov.buytogether.shoppingitem;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "shopping_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShoppingItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long id;

    @Column(name = "list_id", nullable = false, updatable = false)
    private Long listId;

    @Column(name = "created_by", nullable = false, updatable = false)
    private Long createdBy;

    @Column(name = "assignee_id")
    private Long assigneeId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "quantity", nullable = false, precision = 12, scale = 2)
    private BigDecimal quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "unit", nullable = false)
    private ItemUnit unit;

    @Column(name = "comment")
    private String comment;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ItemStatus status;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private Instant updatedAt;

    public ShoppingItem(Long listId, Long createdBy, String name,
                        BigDecimal quantity, ItemUnit unit, String comment) {
        this.listId = listId;
        this.createdBy = createdBy;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.comment = comment;
        this.status = ItemStatus.FREE;
    }

    public void update(String name, BigDecimal quantity, ItemUnit unit, String comment) {
        if (status == ItemStatus.BOUGHT) {
            throw new IllegalArgumentException("Нельзя изменить уже купленный товар");
        }

        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.comment = comment;
    }

    public void take(Long userId) {
        if (status != ItemStatus.FREE) {
            throw new IllegalArgumentException("Товар уже занят или куплен");
        }

        this.assigneeId = userId;
        this.status = ItemStatus.IN_PROGRESS;
    }

    public void assign(Long userId) {
        if (status == ItemStatus.BOUGHT) {
            throw new IllegalArgumentException("Товар уже куплен");
        }

        if (userId.equals(assigneeId)) {
            throw new IllegalArgumentException("Данный пользователь уже назначен");
        }

        this.assigneeId = userId;
        this.status = ItemStatus.IN_PROGRESS;
    }

    public void release() {
        if (status != ItemStatus.IN_PROGRESS) {
            throw new IllegalStateException("Товар не находится в процессе покупки");
        }

        this.assigneeId = null;
        this.status = ItemStatus.FREE;
    }

    public void markAsBought() {
        if (status != ItemStatus.IN_PROGRESS) {
            throw new IllegalStateException("Товар не находится в процессе покупки");
        }

        this.status = ItemStatus.BOUGHT;
    }
}
