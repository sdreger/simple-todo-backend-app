package com.simplesystem.simpletodo.controller;

import com.simplesystem.simpletodo.dto.CreateToDoItemRequest;
import com.simplesystem.simpletodo.dto.ToDoItemResponse;
import com.simplesystem.simpletodo.service.ToDoItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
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
}
