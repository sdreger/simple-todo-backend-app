package com.simplesystem.simpletodo.controller;

import com.simplesystem.simpletodo.dto.ChangeToDoItemDescriptionRequest;
import com.simplesystem.simpletodo.dto.ChangeToDoItemStatusRequest;
import com.simplesystem.simpletodo.dto.CreateToDoItemRequest;
import com.simplesystem.simpletodo.dto.ToDoItemResponse;
import com.simplesystem.simpletodo.service.ToDoItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/todo/lists/{listId}")
public class ToDoItemController {

    private final ToDoItemService toDoItemService;

    @Autowired
    public ToDoItemController(ToDoItemService toDoItemService) {
        this.toDoItemService = toDoItemService;
    }

    @PostMapping
    public ToDoItemResponse createToDoItem(@PathVariable("listId") Long toDoListId,
                                           @RequestBody @Valid CreateToDoItemRequest request) {
        return toDoItemService.createToDoItem(toDoListId, request);
    }

    @PutMapping("/items/{itemId}/description")
    public ToDoItemResponse changeToDoItemDescription(@PathVariable String listId, @PathVariable Long itemId,
                                                      @RequestBody @Valid ChangeToDoItemDescriptionRequest request) {
        return toDoItemService.changeItemDescription(itemId, request);
    }

    @PutMapping("/items/{itemId}/status")
    public ToDoItemResponse changeToDoItemStatus(@PathVariable String listId, @PathVariable Long itemId,
                                                 @RequestBody @Valid ChangeToDoItemStatusRequest request) {
        return toDoItemService.changeItemStatus(itemId, request);
    }

    @GetMapping("/items")
    public Page<ToDoItemResponse> getToDoListItems(@PathVariable Long listId,
                                                   @RequestParam(name = "todo_only", defaultValue = "false")
                                                   boolean todoOnly,
                                                   @PageableDefault(size = 10, page = 0, sort = "id",
                                                           direction = Sort.Direction.ASC) Pageable pageable) {
        return toDoItemService.getItems(listId, todoOnly, pageable);
    }
}
