package ru.ignatov.buytogether.event;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.ignatov.buytogether.event.dto.CreateEventRequest;
import ru.ignatov.buytogether.event.dto.EventResponse;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;

    @PostMapping("/groups/{groupId}/events")
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse createEvent(Principal principal, @PathVariable Long groupId,
                                     @Valid @RequestBody CreateEventRequest request) {
        return eventService.createEvent(principal.getName(), groupId, request);
    }

    @GetMapping("/groups/{groupId}/events")
    public List<EventResponse> getEvents(Principal principal, @PathVariable Long groupId) {
        return eventService.getEvents(principal.getName(), groupId);
    }

    @DeleteMapping("/events/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEvent(Principal principal, @PathVariable Long eventId) {
        eventService.deleteEvent(principal.getName(), eventId);
    }
}
