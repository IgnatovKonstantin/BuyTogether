package ru.ignatov.buytogether.shoppinglist;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {
    List<ShoppingList> findAllByEventIdOrderByIdAsc(Long eventId);
    boolean existsByEventIdAndName(Long eventId, String name);
    Optional<ShoppingList> findByIdAndEventId(Long id, Long eventId);
}
