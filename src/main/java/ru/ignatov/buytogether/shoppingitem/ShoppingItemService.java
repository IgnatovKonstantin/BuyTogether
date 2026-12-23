package ru.ignatov.buytogether.shoppingitem;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import ru.ignatov.buytogether.event.EventRepository;
import ru.ignatov.buytogether.event.ShoppingEvent;
import ru.ignatov.buytogether.group.GroupRepository;
import ru.ignatov.buytogether.group.GroupService;
import ru.ignatov.buytogether.group.ShoppingGroup;
import ru.ignatov.buytogether.shoppingitem.dto.CreateItemRequest;
import ru.ignatov.buytogether.shoppingitem.dto.ItemResponse;
import ru.ignatov.buytogether.shoppingitem.dto.UpdateItemRequest;
import ru.ignatov.buytogether.shoppinglist.ShoppingList;
import ru.ignatov.buytogether.shoppinglist.ShoppingListRepository;
import ru.ignatov.buytogether.user.AppUser;

import java.util.List;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class ShoppingItemService {
    private final ShoppingItemRepository shoppingItemRepository;
    private final ShoppingListRepository shoppingListRepository;
    private final EventRepository eventRepository;
    private final GroupRepository groupRepository;
    private final GroupService groupService;

    private Long getGroupId(Long listId) {
        ShoppingList list = shoppingListRepository.findById(listId).orElseThrow(
                () -> new IllegalArgumentException("Список не найден"));

        ShoppingEvent event = eventRepository.findById(list.getEventId()).orElseThrow(
                () -> new IllegalArgumentException("Мероприятие не найдено"));

        return event.getGroupId();
    }

    private ShoppingGroup getGroupForItemChange(Long listId) {
        Long groupId = getGroupId(listId);
        ShoppingGroup group = groupRepository.findSharedById(groupId).orElseThrow(
                () -> new IllegalArgumentException("Группа не найдена"));
        if (!shoppingListRepository.existsById(listId)) {
            throw new IllegalArgumentException("Список не найден");
        }

        return group;
    }

    private ShoppingItem getItem(Long listId, Long itemId) {
        return shoppingItemRepository.findByIdAndListId(itemId, listId).orElseThrow(
                () -> new IllegalArgumentException("Товар не найден"));
    }

    private void checkEditPermission(AppUser user, ShoppingGroup group, ShoppingItem item) {
        if (!group.getOwnerId().equals(user.getId()) && !item.getCreatedBy().equals(user.getId())) {
            throw new AccessDeniedException("Изменить или удалить товар может только его создатель или владелец группы");
        }
    }

    private void checkVersion(ShoppingItem item, Long version) {
        if (!item.getVersion().equals(version)) {
            throw new IllegalStateException("Товар уже изменён другим пользователем");
        }
    }

    @Transactional
    public ItemResponse createItem(String email, Long listId, CreateItemRequest request) {
        ShoppingGroup group = getGroupForItemChange(listId);
        AppUser user = groupService.getGroupMember(email, group.getId());

        ShoppingItem item = new ShoppingItem(listId, user.getId(), request.name().strip(),
                request.quantity(), request.unit(), request.comment());

        return ItemResponse.from(shoppingItemRepository.save(item));
    }

    public List<ItemResponse> getItems(String email, Long listId) {
        Long groupId = getGroupId(listId);
        groupService.getGroupMember(email, groupId);

        List<ShoppingItem> items = shoppingItemRepository.findAllByListIdOrderByIdAsc(listId);
        List<ItemResponse> response = new ArrayList<>();

        for (ShoppingItem item : items) {
            response.add(ItemResponse.from(item));
        }

        return response;
    }

    @Transactional
    public ItemResponse updateItem(String email, Long listId, Long itemId, UpdateItemRequest request) {
        ShoppingGroup group = getGroupForItemChange(listId);
        AppUser user = groupService.getGroupMember(email, group.getId());

        ShoppingItem item = getItem(listId, itemId);

        checkEditPermission(user, group, item);
        checkVersion(item, request.version());

        item.update(request.name().strip(), request.quantity(), request.unit(), request.comment());
        shoppingItemRepository.flush();

        return ItemResponse.from(item);
    }

    @Transactional
    public void deleteItem(String email, Long listId, Long itemId, Long version) {
        ShoppingGroup group = getGroupForItemChange(listId);
        AppUser user = groupService.getGroupMember(email, group.getId());

        ShoppingItem item = getItem(listId, itemId);
        checkEditPermission(user, group, item);
        checkVersion(item, version);

        if (item.getStatus() == ItemStatus.BOUGHT) {
            throw new IllegalStateException("Нельзя удалить уже купленный товар");
        }

        shoppingItemRepository.delete(item);
    }
}
