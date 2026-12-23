package ru.ignatov.buytogether.group;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GroupMemberRepository extends JpaRepository<GroupMember, GroupMemberId> {
    List<GroupMember> findAllByIdUserId(Long userId);
    List<GroupMember> findAllByIdGroupId(Long groupId);
}
