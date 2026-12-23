package ru.ignatov.buytogether.shoppinglist;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.ignatov.buytogether.shoppinglist.dto.ShoppingListRequest;
import ru.ignatov.buytogether.shoppinglist.dto.ShoppingListResponse;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/events/{eventId}/lists")
@RequiredArgsConstructor
public class ShoppingListController {
    private final ShoppingListService shoppingListService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingListResponse createList(Principal principal, @PathVariable Long eventId,
                                           @Valid @RequestBody ShoppingListRequest request) {
        return shoppingListService.createList(principal.getName(), eventId, request);
    }

    @GetMapping
    public List<ShoppingListResponse> getLists(Principal principal, @PathVariable Long eventId) {
        return shoppingListService.getLists(principal.getName(), eventId);
    }

    @PutMapping("/{listId}")
    public ShoppingListResponse renameList(Principal principal, @PathVariable Long eventId, @PathVariable Long listId,
                                           @Valid @RequestBody ShoppingListRequest request) {
        return shoppingListService.renameList(principal.getName(), eventId, listId, request);
    }

    @DeleteMapping("/{listId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteList(Principal principal, @PathVariable Long eventId, @PathVariable Long listId) {
        shoppingListService.deleteList(principal.getName(), eventId, listId);
    }
}
