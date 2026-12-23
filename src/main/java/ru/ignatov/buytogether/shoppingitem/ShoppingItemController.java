package ru.ignatov.buytogether.shoppingitem;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.ignatov.buytogether.shoppingitem.dto.CreateItemRequest;
import ru.ignatov.buytogether.shoppingitem.dto.ItemResponse;
import ru.ignatov.buytogether.shoppingitem.dto.UpdateItemRequest;
import ru.ignatov.buytogether.shoppingitem.dto.AssignItemRequest;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/lists/{listId}/items")
@RequiredArgsConstructor
public class ShoppingItemController {
    private final ShoppingItemService shoppingItemService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse createItem(Principal principal, @PathVariable Long listId,
                                   @Valid @RequestBody CreateItemRequest request) {
        return shoppingItemService.createItem(principal.getName(), listId, request);
    }

    @GetMapping
    public List<ItemResponse> getItems(Principal principal, @PathVariable Long listId) {
        return shoppingItemService.getItems(principal.getName(), listId);
    }

    @PutMapping("/{itemId}")
    public ItemResponse updateItem(Principal principal, @PathVariable Long listId,
                                   @PathVariable Long itemId, @Valid @RequestBody UpdateItemRequest request) {
        return shoppingItemService.updateItem(principal.getName(), listId, itemId, request);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(Principal principal, @PathVariable Long listId,
                           @PathVariable Long itemId, @RequestParam Long version) {
        shoppingItemService.deleteItem(principal.getName(), listId, itemId, version);
    }

    @PutMapping("/{itemId}/take")
    public ItemResponse takeItem(Principal principal, @PathVariable Long listId,
                                 @PathVariable Long itemId, @RequestParam Long version) {
        return shoppingItemService.takeItem(principal.getName(), listId, itemId, version);
    }

    @PutMapping("/{itemId}/assign")
    public ItemResponse assignItem(Principal principal, @PathVariable Long listId, @PathVariable Long itemId,
                                        @Valid @RequestBody AssignItemRequest request) {
        return shoppingItemService.assignItem(principal.getName(), listId, itemId, request);
    }

    @PutMapping("/{itemId}/decline")
    public ItemResponse declineItem(Principal principal, @PathVariable Long listId,
                                        @PathVariable Long itemId, @RequestParam Long version) {
        return shoppingItemService.declineItem(principal.getName(), listId, itemId, version);
    }

    @PutMapping("/{itemId}/unassign")
    public ItemResponse unassignItem(Principal principal, @PathVariable Long listId,
                                        @PathVariable Long itemId, @RequestParam Long version) {
        return shoppingItemService.unassignItem(principal.getName(), listId, itemId, version);
    }

    @PutMapping("/{itemId}/bought")
    public ItemResponse markAsBought(Principal principal, @PathVariable Long listId,
                                     @PathVariable Long itemId, @RequestParam Long version) {
        return shoppingItemService.markAsBought(principal.getName(), listId, itemId, version);
    }
}
