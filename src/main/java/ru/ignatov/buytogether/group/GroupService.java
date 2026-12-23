package ru.ignatov.buytogether.group;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ignatov.buytogether.group.dto.CreateGroupRequest;
import ru.ignatov.buytogether.group.dto.GroupResponse;
import ru.ignatov.buytogether.group.dto.JoinGroupRequest;
import ru.ignatov.buytogether.group.dto.MemberResponse;
import ru.ignatov.buytogether.shoppingitem.ShoppingItem;
import ru.ignatov.buytogether.shoppingitem.ShoppingItemRepository;
import ru.ignatov.buytogether.user.AppUser;
import ru.ignatov.buytogether.user.UserRepository;
import org.springframework.security.access.AccessDeniedException;

import java.util.ArrayList;
import java.util.UUID;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupService {
    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final ShoppingItemRepository shoppingItemRepository;
    private final UserRepository userRepository;

    private AppUser getUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(
                () -> new IllegalArgumentException("Пользователь не найден"));
    }

    public ShoppingGroup getGroupForUpdate(Long groupId) {
        return groupRepository.findLockedById(groupId).orElseThrow(
                () -> new IllegalArgumentException("Группа не найдена"));
    }

    public void checkOwner(AppUser user, ShoppingGroup group) {
        if (!group.getOwnerId().equals(user.getId())) {
            throw new AccessDeniedException("Действие доступно только владельцу группы");
        }
    }

    public void checkMembership(Long userId, Long groupId) {
        GroupMemberId memberId = new GroupMemberId(userId, groupId);
        if (!groupMemberRepository.existsById(memberId)) {
            throw new AccessDeniedException("Пользователь не состоит в группе");
        }
    }

    public AppUser getGroupMember(String email, Long groupId) {
        AppUser user = getUser(email);
        checkMembership(user.getId(), groupId);

        return user;
    }

    private String generateInviteCode() {
        String code;
        do {
            code = UUID.randomUUID().toString();
        } while (groupRepository.existsByInviteCode(code));

        return code;
    }

    @Transactional
    public GroupResponse createGroup(String email, CreateGroupRequest request) {
        AppUser owner = getUser(email);
        ShoppingGroup group = new ShoppingGroup(owner.getId(), generateInviteCode(),
                request.name().strip(), request.description());
        ShoppingGroup saved = groupRepository.save(group);

        GroupMember member = new GroupMember(owner.getId(), saved.getId());
        groupMemberRepository.save(member);

        return GroupResponse.from(saved);
    }

    @Transactional
    public GroupResponse joinGroup(String email, JoinGroupRequest request) {
        AppUser user = getUser(email);
        ShoppingGroup group = groupRepository.findByInviteCode(request.inviteCode().strip()).orElseThrow(
                () -> new IllegalArgumentException("Несуществующий код приглашения"));

        GroupMemberId memberId = new GroupMemberId(user.getId(), group.getId());
        if (groupMemberRepository.existsById(memberId)) {
            throw new IllegalArgumentException("Вы уже состоите в данной группе");
        }

        GroupMember member = new GroupMember(user.getId(), group.getId());
        groupMemberRepository.save(member);

        return GroupResponse.from(group);
    }

    public List<GroupResponse> getUserGroups(String email) {
        AppUser user = getUser(email);
        List<GroupMember> memberships = groupMemberRepository.findAllByIdUserId(user.getId());

        List<Long> groupIds = new ArrayList<>();
        for (GroupMember member : memberships) {
            groupIds.add(member.getId().groupId());
        }

        List<ShoppingGroup> groups = groupRepository.findAllById(groupIds);
        List<GroupResponse> response = new ArrayList<>();
        for (ShoppingGroup group : groups) {
            response.add(GroupResponse.from(group));
        }

        return response;
    }

    public List<MemberResponse> getMembers(String email, Long groupId) {
        getGroupMember(email, groupId);

        List<GroupMember> members = groupMemberRepository.findAllByIdGroupId(groupId);
        List<Long> userIds = new ArrayList<>();
        for (GroupMember member : members) {
            userIds.add(member.getId().userId());
        }

        List<AppUser> users = userRepository.findAllById(userIds);
        List<MemberResponse> response = new ArrayList<>();
        for (AppUser member : users) {
            response.add(MemberResponse.from(member));
        }

        return response;
    }

    @Transactional
    public void changeOwner(String email, Long groupId, Long newOwnerId) {
        AppUser user = getUser(email);
        ShoppingGroup group = getGroupForUpdate(groupId);
        checkOwner(user, group);

        if (user.getId().equals(newOwnerId)) {
            throw new IllegalArgumentException("Вы уже являетесь владельцем группы");
        }
        checkMembership(newOwnerId, groupId);

        group.changeOwner(newOwnerId);
    }

    private void deleteMembership(Long userId, Long groupId) {
        List<ShoppingItem> items = shoppingItemRepository.findActiveItemsInGroup(userId, groupId);
        for (ShoppingItem item : items) {
            item.release();
        }

        GroupMemberId memberId = new GroupMemberId(userId, groupId);
        groupMemberRepository.deleteById(memberId);
    }

    @Transactional
    public void leaveGroup(String email, Long groupId) {
        ShoppingGroup group = getGroupForUpdate(groupId);
        AppUser user = getGroupMember(email, groupId);

        if (group.getOwnerId().equals(user.getId())) {
            throw new IllegalArgumentException("Перед выходом необходимо передать права владельца");
        }

        deleteMembership(user.getId(), groupId);
    }

    @Transactional
    public void removeMember(String email, Long groupId, Long userId) {
        AppUser user = getUser(email);
        ShoppingGroup group = getGroupForUpdate(groupId);
        checkOwner(user, group);

        if (user.getId().equals(userId)) {
            throw new IllegalArgumentException("Нельзя исключить себя");
        }

        checkMembership(userId, groupId);
        deleteMembership(userId, groupId);
    }

    @Transactional
    public void deleteGroup(String email, Long groupId) {
        AppUser user = getUser(email);
        ShoppingGroup group = getGroupForUpdate(groupId);
        checkOwner(user, group);

        groupRepository.delete(group);
    }
}
