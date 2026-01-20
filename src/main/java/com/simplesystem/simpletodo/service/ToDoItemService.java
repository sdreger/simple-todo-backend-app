package com.simplesystem.simpletodo.service;

import com.simplesystem.simpletodo.dto.ChangeToDoItemDescriptionRequest;
import com.simplesystem.simpletodo.dto.ChangeToDoItemStatusRequest;
import com.simplesystem.simpletodo.dto.CreateToDoItemRequest;
import com.simplesystem.simpletodo.dto.ToDoItemResponse;
import com.simplesystem.simpletodo.exception.EntryNotFoundException;
import com.simplesystem.simpletodo.exception.PastDueItemException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ToDoItemService {

    /**
     * Creates a new TODO list item for an existing TODO list.
     *
     * @param toDoListId - the id of existing TODO list
     * @param request    - the TODO item creation request.
     * @return - created TODO list item.
     * @throws EntryNotFoundException - if target TODO list not found.
     */
    ToDoItemResponse createToDoItem(Long toDoListId, CreateToDoItemRequest request) throws EntryNotFoundException;

    /**
     * Modifies an item's description, if the item exists.
     * Items in {@code ToDoStatus.PAST_DUE} status are not modifiable.
     *
     * @param id      - the item id.
     * @param request - the description change request.
     * @return - the updated TODO item.
     * @throws EntryNotFoundException - if the TODO item not found.
     * @throws PastDueItemException   - if the TODO item is past due.
     */
    ToDoItemResponse changeItemDescription(Long id, ChangeToDoItemDescriptionRequest request)
            throws EntryNotFoundException, PastDueItemException;

    /**
     * Modifies an item's status, if the item exists.
     * Items in {@code ToDoStatus.PAST_DUE} status are not modifiable.
     *
     * @param id      - the item id.
     * @param request - the status change request.
     * @return - the updated TODO item.
     * @throws EntryNotFoundException - if the TODO item not found.
     * @throws PastDueItemException   - if the TODO item is past due.
     */
    ToDoItemResponse changeItemStatus(Long id, ChangeToDoItemStatusRequest request)
            throws EntryNotFoundException, PastDueItemException;

    /**
     * Returns a TODO item if it exists.
     *
     * @param id - the TODO item id.
     * @return - the TODO item DTO.
     * @throws EntryNotFoundException - if the TODO item not found.
     */
    ToDoItemResponse getItem(Long id) throws EntryNotFoundException;

    /**
     * Returns a pageable list of existing TODO items.
     *
     * @param toDoListId - the id of existing TODO list
     * @param todoOnly   - get only items with {@code ToDoStatus.NOT_DONE} status.
     * @param pageable   - page request.
     * @return - pageable result of existing TODO items.
     */
    Page<ToDoItemResponse> getItems(Long toDoListId, boolean todoOnly, Pageable pageable);

    /**
     * Finds all items with {@code dueAt} field set,
     * and if the due date is in the past, mark them as {@code PAST_DUE}.
     */
    void markItemsPastDue();
}
