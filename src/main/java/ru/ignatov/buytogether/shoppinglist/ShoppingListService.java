package ru.ignatov.buytogether.shoppinglist;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ignatov.buytogether.event.EventRepository;
import ru.ignatov.buytogether.event.ShoppingEvent;
import ru.ignatov.buytogether.group.GroupService;
import ru.ignatov.buytogether.group.ShoppingGroup;
import ru.ignatov.buytogether.shoppinglist.dto.ShoppingListRequest;
import ru.ignatov.buytogether.shoppinglist.dto.ShoppingListResponse;
import ru.ignatov.buytogether.user.AppUser;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShoppingListService {
    private final ShoppingListRepository shoppingListRepository;
    private final EventRepository eventRepository;
    private final GroupService groupService;

    private ShoppingEvent getEvent(Long eventId) {
        return eventRepository.findById(eventId).orElseThrow(
                () -> new IllegalArgumentException("Мероприятие не найдено"));
    }

    private ShoppingList getListForEdit(String email, Long eventId, Long listId) {
        ShoppingEvent event = getEvent(eventId);
        ShoppingGroup group = groupService.getGroupForUpdate(event.getGroupId());
        AppUser user = groupService.getGroupMember(email, group.getId());

        ShoppingList list = shoppingListRepository.findByIdAndEventId(listId, eventId).orElseThrow(
                () -> new IllegalArgumentException("Список не найден"));

        if (!group.getOwnerId().equals(user.getId()) &&
                !list.getCreatedBy().equals(user.getId())) {
            throw new AccessDeniedException("Изменить или удалить список может только его создатель или владелец группы");
        }

        return list;
    }

    @Transactional
    public ShoppingListResponse createList(String email, Long eventId, ShoppingListRequest request) {
        ShoppingEvent event = getEvent(eventId);
        groupService.getGroupForUpdate(event.getGroupId());

        AppUser user = groupService.getGroupMember(email, event.getGroupId());
        String name = request.name().strip();
        if (shoppingListRepository.existsByEventIdAndName(eventId, name)) {
            throw new IllegalArgumentException("Список с таким названием уже существует");
        }

        ShoppingList list = new ShoppingList(eventId, user.getId(), name);
        return ShoppingListResponse.from(shoppingListRepository.save(list));
    }

    public List<ShoppingListResponse> getLists(String email, Long eventId) {
        ShoppingEvent event = getEvent(eventId);
        groupService.getGroupMember(email, event.getGroupId());

        List<ShoppingList> lists = shoppingListRepository.findAllByEventIdOrderByIdAsc(eventId);
        List<ShoppingListResponse> response = new ArrayList<>();
        for (ShoppingList list : lists) {
            response.add(ShoppingListResponse.from(list));
        }

        return response;
    }

    @Transactional
    public ShoppingListResponse renameList(String email, Long eventId, Long listId, ShoppingListRequest request) {
        ShoppingList list = getListForEdit(email, eventId, listId);
        String name = request.name().strip();
        if (list.getName().equals(name)) {
            return ShoppingListResponse.from(list);
        }

        if (shoppingListRepository.existsByEventIdAndName(eventId, name)) {
            throw new IllegalArgumentException("Список с таким названием уже существует");
        }

        list.changeName(name);
        return ShoppingListResponse.from(list);
    }

    @Transactional
    public void deleteList(String email, Long eventId, Long listId) {
        ShoppingList list = getListForEdit(email, eventId, listId);
        shoppingListRepository.delete(list);
    }

}
