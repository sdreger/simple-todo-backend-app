package com.simplesystem.simpletodo.service;

import com.simplesystem.simpletodo.dto.CreateToDoListRequest;
import com.simplesystem.simpletodo.dto.ToDoListResponse;
import com.simplesystem.simpletodo.entity.ToDoList;
import com.simplesystem.simpletodo.repository.ToDoListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ToDoListServiceImpl implements ToDoListService {

    private final ToDoListRepository toDoListRepository;

    @Autowired
    public ToDoListServiceImpl(ToDoListRepository toDoListRepository) {
        this.toDoListRepository = toDoListRepository;
    }

    @Override
    public ToDoListResponse createToDoList(CreateToDoListRequest request) {
        // TODO: validate request
        ToDoList toDoList = toDoListRepository.save(new ToDoList(request.name()));
        return new ToDoListResponse(toDoList.getId(), toDoList.getName(), toDoList.getCreatedAt());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ToDoListResponse> getToDoLists(Pageable pageable) {
        return toDoListRepository.findAll(pageable)
                .map(toDoList -> {
                    return new ToDoListResponse(toDoList.getId(), toDoList.getName(), toDoList.getCreatedAt());
                });
    }
}
