package com.simplesystem.simpletodo.service;

import com.simplesystem.simpletodo.dto.CreateToDoListRequest;
import com.simplesystem.simpletodo.dto.ToDoListResponse;
import com.simplesystem.simpletodo.entity.ToDoList;
import com.simplesystem.simpletodo.mapper.ToDoListMapper;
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

    private final ToDoListMapper toDoListMapper;

    @Autowired
    public ToDoListServiceImpl(ToDoListRepository toDoListRepository, ToDoListMapper toDoListMapper) {
        this.toDoListRepository = toDoListRepository;
        this.toDoListMapper = toDoListMapper;
    }

    @Override
    public ToDoListResponse createToDoList(CreateToDoListRequest request) {
        // TODO: validate request
        ToDoList toDoList = toDoListRepository.save(new ToDoList(request.name()));
        return toDoListMapper.toDto(toDoList);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ToDoListResponse> getToDoLists(Pageable pageable) {
        return toDoListRepository.findAll(pageable)
                .map(toDoListMapper::toDto);
    }
}
