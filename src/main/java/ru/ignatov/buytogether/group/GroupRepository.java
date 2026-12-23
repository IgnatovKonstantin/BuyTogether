package ru.ignatov.buytogether.group;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface GroupRepository extends JpaRepository<ShoppingGroup, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ShoppingGroup> findByInviteCode(String inviteCode);
    boolean existsByInviteCode(String inviteCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ShoppingGroup> findLockedById(Long id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<ShoppingGroup> findSharedById(Long id);
}
