package ru.ignatov.buytogether.shoppingitem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShoppingItemRepository extends JpaRepository<ShoppingItem, Long> {
    List<ShoppingItem> findAllByListIdOrderByIdAsc(Long listId);
    Optional<ShoppingItem> findByIdAndListId(Long id, Long listId);
    List<ShoppingItem> findAllByAssigneeIdAndStatus(Long assigneeId, ItemStatus status);
}
