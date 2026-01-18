package com.simplesystem.simpletodo.service;

import com.simplesystem.simpletodo.dto.CreateToDoListRequest;
import com.simplesystem.simpletodo.dto.ToDoListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ToDoListService {

    /**
     * Creates a new empty TODO list.
     *
     * @param request - TODO list creation request.
     * @return - newly created TODO list DTO.
     */
    ToDoListResponse createToDoList(CreateToDoListRequest request);

    /**
     * Returns a pageable list of all existing TODO lists.
     *
     * @param pageable - page request.
     * @return - pageable result all existing TODO lists.
     */
    Page<ToDoListResponse> getToDoLists(Pageable pageable);
}
