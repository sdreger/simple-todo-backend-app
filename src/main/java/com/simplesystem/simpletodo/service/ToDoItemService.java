package com.simplesystem.simpletodo.service;

import com.simplesystem.simpletodo.dto.CreateToDoItemRequest;
import com.simplesystem.simpletodo.dto.ToDoItemResponse;
import com.simplesystem.simpletodo.exception.EntryNotFoundException;

public interface ToDoItemService {

    /**
     * Creates a new TODO list item for an existing TODO list.
     *
     * @param request - the TODO item creation request.
     * @return - created TODO list item.
     * @throws EntryNotFoundException - if target TODO list not found.
     */
    ToDoItemResponse createToDoItem(CreateToDoItemRequest request) throws EntryNotFoundException;
}
