package ru.ignatov.buytogether.shoppingitem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShoppingItemRepository extends JpaRepository<ShoppingItem, Long> {
    List<ShoppingItem> findAllByListIdOrderByIdAsc(Long listId);
    Optional<ShoppingItem> findByIdAndListId(Long id, Long listId);
    List<ShoppingItem> findAllByAssigneeIdAndStatus(Long assigneeId, ItemStatus status);
    @Query(value = """
        SELECT si.*
        FROM shopping_item si
        JOIN shopping_list sl ON si.list_id = sl.list_id
        JOIN shopping_event se ON sl.event_id = se.event_id
        WHERE si.assignee_id = :userId
          AND se.group_id = :groupId
          AND si.status = 'IN_PROGRESS'
        """, nativeQuery = true)
    List<ShoppingItem> findActiveItemsInGroup(@Param("userId") Long userId, @Param("groupId") Long groupId);
}
