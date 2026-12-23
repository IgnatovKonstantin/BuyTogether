package ru.ignatov.buytogether.group;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.ignatov.buytogether.group.dto.CreateGroupRequest;
import ru.ignatov.buytogether.group.dto.GroupResponse;
import ru.ignatov.buytogether.group.dto.JoinGroupRequest;
import ru.ignatov.buytogether.group.dto.MemberResponse;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {
    private final GroupService groupService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse createGroup(Principal principal, @Valid @RequestBody CreateGroupRequest request) {
        return groupService.createGroup(principal.getName(), request);
    }

    @PostMapping("/join")
    public GroupResponse joinGroup(Principal principal, @Valid @RequestBody JoinGroupRequest request) {
        return groupService.joinGroup(principal.getName(), request);
    }

    @GetMapping
    public List<GroupResponse> getUserGroups(Principal principal) {
        return groupService.getUserGroups(principal.getName());
    }

    @GetMapping("/{groupId}/members")
    public List<MemberResponse> getMembers(Principal principal, @PathVariable Long groupId) {
        return groupService.getMembers(principal.getName(), groupId);
    }

    @DeleteMapping("/{groupId}/members/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveGroup(Principal principal, @PathVariable Long groupId) {
        groupService.leaveGroup(principal.getName(), groupId);
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(Principal principal, @PathVariable Long groupId, @PathVariable Long userId) {
        groupService.removeMember(principal.getName(), groupId, userId);
    }

    @DeleteMapping("/{groupId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGroup(Principal principal, @PathVariable Long groupId) {
        groupService.deleteGroup(principal.getName(), groupId);
    }

    @PutMapping("/{groupId}/owner/{newOwnerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeOwner(Principal principal, @PathVariable Long groupId, @PathVariable Long newOwnerId) {
        groupService.changeOwner(principal.getName(), groupId, newOwnerId);
    }
}
