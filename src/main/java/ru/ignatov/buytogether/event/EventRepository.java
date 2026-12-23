package ru.ignatov.buytogether.event;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventRepository extends JpaRepository<ShoppingEvent, Long> {
    List<ShoppingEvent> findAllByGroupIdOrderByEventAtAsc(Long groupId);
}
