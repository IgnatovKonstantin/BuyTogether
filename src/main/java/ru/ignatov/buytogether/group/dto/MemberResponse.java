package ru.ignatov.buytogether.group.dto;
import ru.ignatov.buytogether.user.AppUser;

public record MemberResponse(
    Long id,
    String displayName
) {
    public static MemberResponse from(AppUser user) {
        return new MemberResponse(user.getId(), user.getDisplayName());
    }
}
