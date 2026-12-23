package ru.ignatov.buytogether.event;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ignatov.buytogether.event.dto.CreateEventRequest;
import ru.ignatov.buytogether.event.dto.EventResponse;
import ru.ignatov.buytogether.group.GroupService;
import ru.ignatov.buytogether.group.ShoppingGroup;
import ru.ignatov.buytogether.user.AppUser;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository eventRepository;
    private final GroupService groupService;

    @Transactional
    public EventResponse createEvent(String email, Long groupId, CreateEventRequest request) {
        groupService.getGroupForUpdate(groupId);

        AppUser user = groupService.getGroupMember(email, groupId);
        ShoppingEvent event = new ShoppingEvent(groupId, user.getId(), request.name().strip(),
                request.description(), request.eventAt());

        return EventResponse.from(eventRepository.save(event));
    }

    public List<EventResponse> getEvents(String email, Long groupId) {
        groupService.getGroupMember(email, groupId);

        List<ShoppingEvent> events = eventRepository.findAllByGroupIdOrderByEventAtAsc(groupId);
        List<EventResponse> response = new ArrayList<>();
        for (ShoppingEvent event : events) {
            response.add(EventResponse.from(event));
        }

        return response;
    }

    @Transactional
    public void deleteEvent(String email, Long eventId) {
        ShoppingEvent event = eventRepository.findById(eventId).orElseThrow(
                () -> new IllegalArgumentException("Мероприятие не найдено"));
        ShoppingGroup group = groupService.getGroupForUpdate(event.getGroupId());

        AppUser user = groupService.getGroupMember(email, event.getGroupId());

        if (!group.getOwnerId().equals(user.getId()) &&
                !event.getCreatedBy().equals(user.getId())) {
            throw new AccessDeniedException("Удалить мероприятие может только его создатель или владелец группы");
        }
        eventRepository.delete(event);
    }
}
