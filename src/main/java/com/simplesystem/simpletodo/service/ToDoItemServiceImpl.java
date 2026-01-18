package com.simplesystem.simpletodo.service;

import com.simplesystem.simpletodo.dto.CreateToDoItemRequest;
import com.simplesystem.simpletodo.dto.ToDoItemResponse;
import com.simplesystem.simpletodo.entity.ToDoItem;
import com.simplesystem.simpletodo.entity.ToDoList;
import com.simplesystem.simpletodo.exception.EntryNotFoundException;
import com.simplesystem.simpletodo.mapper.ToDoItemMapper;
import com.simplesystem.simpletodo.repository.ToDoItemRepository;
import com.simplesystem.simpletodo.repository.ToDoListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public ToDoItemResponse createToDoItem(CreateToDoItemRequest request) throws EntryNotFoundException {
        ToDoList toDoList = toDoListRepository.findById(request.toDoListId())
                .orElseThrow(() -> new EntryNotFoundException("TODO list doesn't exist"));
        ToDoItem saved = toDoItemRepository.save(new ToDoItem(toDoList, request.description(), request.dueDateTime()));
        return toDoItemMapper.toDto(saved);
    }
}
