package com.simplesystem.simpletodo.service;

import com.simplesystem.simpletodo.dto.ChangeToDoItemDescriptionRequest;
import com.simplesystem.simpletodo.dto.ChangeToDoItemStatusRequest;
import com.simplesystem.simpletodo.dto.CreateToDoItemRequest;
import com.simplesystem.simpletodo.dto.ToDoItemResponse;
import com.simplesystem.simpletodo.entity.ToDoItem;
import com.simplesystem.simpletodo.entity.ToDoList;
import com.simplesystem.simpletodo.enums.ToDoStatus;
import com.simplesystem.simpletodo.exception.EntryNotFoundException;
import com.simplesystem.simpletodo.exception.PastDueItemException;
import com.simplesystem.simpletodo.mapper.ToDoItemMapper;
import com.simplesystem.simpletodo.repository.ToDoItemRepository;
import com.simplesystem.simpletodo.repository.ToDoListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class ToDoItemServiceImpl implements ToDoItemService {

    private final ToDoListRepository toDoListRepository;

    private final ToDoItemRepository toDoItemRepository;

    private final ToDoItemMapper toDoItemMapper;

    @Autowired
    public ToDoItemServiceImpl(ToDoListRepository toDoListRepository, ToDoItemRepository toDoItemRepository, ToDoItemMapper toDoItemMapper) {
        this.toDoListRepository = toDoListRepository;
        this.toDoItemRepository = toDoItemRepository;
        this.toDoItemMapper = toDoItemMapper;
    }

    @Override
    public ToDoItemResponse createToDoItem(Long toDoListId, CreateToDoItemRequest request)
            throws EntryNotFoundException, PastDueItemException {
        ToDoList toDoList = toDoListRepository.findById(toDoListId)
                .orElseThrow(() -> new EntryNotFoundException("TODO list doesn't exist"));
        ToDoItem saved = toDoItemRepository.save(new ToDoItem(toDoList, request.description(), request.dueDateTime()));
        return toDoItemMapper.toDto(saved);
    }

    @Override
    public ToDoItemResponse changeItemDescription(Long id, ChangeToDoItemDescriptionRequest request)
            throws EntryNotFoundException {
        ToDoItem toDoItem = this.getMutableToDoItem(id);
        toDoItem.setDescription(request.description());
        return toDoItemMapper.toDto(toDoItemRepository.save(toDoItem));
    }

    @Override
    public ToDoItemResponse changeItemStatus(Long id, ChangeToDoItemStatusRequest request)
            throws EntryNotFoundException, PastDueItemException {
        ToDoItem toDoItem = this.getMutableToDoItem(id);
        ToDoStatus newStatus = request.status();
        if (newStatus.equals(ToDoStatus.PAST_DUE)) {
            throw new IllegalArgumentException("Changing item state to PAST_DUE is forbidden");
        }
        if (newStatus.equals(ToDoStatus.DONE)) {
            toDoItem.setCompletedAt(LocalDateTime.now());
        } else {
            toDoItem.setCompletedAt(null);
        }
        toDoItem.setStatus(newStatus);
        return toDoItemMapper.toDto(toDoItemRepository.save(toDoItem));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<ToDoItemResponse> getItems(Long toDoListId, boolean todoOnly, Pageable pageable) {
        if (todoOnly) {
            return toDoItemRepository.findItemsByStatus(toDoListId, ToDoStatus.NOT_DONE, pageable)
                    .map(toDoItemMapper::toDto);
        } else {
            return toDoItemRepository.findAll(pageable)
                    .map(toDoItemMapper::toDto);
        }
    }

    @Override
    public ToDoItemResponse getItem(Long id) throws EntryNotFoundException {
        ToDoItem toDoItem = toDoItemRepository.findById(id)
                .orElseThrow(() -> new EntryNotFoundException("TODO item doesn't exist"));
        return toDoItemMapper.toDto(toDoItem);
    }

    @Scheduled(fixedRateString = "${scheduling.mark-past-due.fixed-delay.ms}")
    @Override
    public void markItemsPastDue() {
        toDoItemRepository.markItemsAsPastDue();
    }

    private ToDoItem getMutableToDoItem(Long id) throws EntryNotFoundException {
        ToDoItem toDoItem = toDoItemRepository.findById(id)
                .orElseThrow(() -> new EntryNotFoundException("TODO item doesn't exist"));
        if (ToDoStatus.PAST_DUE.equals(toDoItem.getStatus())) {
            throw new PastDueItemException();
        }
        if (toDoItem.getDueAt() != null && toDoItem.getDueAt().isBefore(LocalDateTime.now())) {
            throw new PastDueItemException();
        }
        return toDoItem;
    }
}
