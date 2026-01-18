package com.simplesystem.simpletodo.controller;

import com.simplesystem.simpletodo.dto.CreateToDoListRequest;
import com.simplesystem.simpletodo.dto.ToDoItemResponse;
import com.simplesystem.simpletodo.dto.ToDoListResponse;
import com.simplesystem.simpletodo.entity.ToDoList;
import com.simplesystem.simpletodo.enums.ToDoStatus;
import com.simplesystem.simpletodo.exception.EntryNotFoundException;
import com.simplesystem.simpletodo.service.ToDoListService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/todo/lists")
public class ToDoListController {

    private final ToDoListService toDoListService;

    @Autowired
    public ToDoListController(ToDoListService toDoListService) {
        this.toDoListService = toDoListService;
    }

    @GetMapping
    public Page<ToDoListResponse> getLists(
            @PageableDefault(size = 10, page = 0, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return toDoListService.getToDoLists(pageable);
    }

    @PostMapping
    public ToDoListResponse createToDoList(@RequestBody @Valid CreateToDoListRequest request) {
        return toDoListService.createToDoList(request);
    }
}
