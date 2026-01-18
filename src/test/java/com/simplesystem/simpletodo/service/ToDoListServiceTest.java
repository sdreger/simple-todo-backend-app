package com.simplesystem.simpletodo.service;

import com.simplesystem.simpletodo.dto.CreateToDoListRequest;
import com.simplesystem.simpletodo.dto.ToDoListResponse;
import com.simplesystem.simpletodo.entity.ToDoList;
import com.simplesystem.simpletodo.repository.ToDoListRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
public class ToDoListServiceTest {

    private final static Long TODO_LIST_ID_01 = 1L;
    private final static Long TODO_LIST_ID_02 = 2L;
    private static final String TODO_LIST_NAME_01 = "test list name 01";
    private static final String TODO_LIST_NAME_02 = "test list name 02";
    private static final LocalDateTime TODO_LIST_CREATED_AT_01 =
            LocalDateTime.of(2026, 1, 18, 10, 30);
    private static final LocalDateTime TODO_LIST_CREATED_AT_02 =
            LocalDateTime.of(2026, 1, 18, 11, 15);

    @Autowired
    private ToDoListService toDoListService;

    @MockitoBean
    private ToDoListRepository toDoListRepository;

    @Test
    public void shouldCreateToDoList() {
        // given
        CreateToDoListRequest request = new CreateToDoListRequest(TODO_LIST_NAME_01);
        ToDoList savedList = new ToDoList(TODO_LIST_ID_01, TODO_LIST_NAME_01, TODO_LIST_CREATED_AT_01);
        when(toDoListRepository.save(any())).thenReturn(savedList);

        // when
        ToDoListResponse toDoListResponse = toDoListService.createToDoList(request);

        // then
        assertNotNull(toDoListResponse);
        assertEquals(savedList.getId(), toDoListResponse.id());
        assertEquals(savedList.getName(), toDoListResponse.name());
        assertEquals(savedList.getCreatedAt(), toDoListResponse.createdAt());
    }

    @Test
    public void shouldGetToDoLists() {
        // given
        ToDoList savedList01 =
                new ToDoList(TODO_LIST_ID_01, TODO_LIST_NAME_01, TODO_LIST_CREATED_AT_01);
        ToDoList savedList02 =
                new ToDoList(TODO_LIST_ID_02, TODO_LIST_NAME_02, TODO_LIST_CREATED_AT_02);
        PageRequest pageRequest = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "id"));
        when(toDoListRepository.findAll(pageRequest)).thenReturn(new PageImpl<>(List.of(savedList01, savedList02)));

        // when
        Page<ToDoListResponse> toDoLists = toDoListService.getToDoLists(pageRequest);

        // then
        assertNotNull(toDoLists);
        assertEquals(2, toDoLists.getContent().size());
        assertEquals(savedList01.getName(), toDoLists.getContent().get(0).name());
        assertEquals(savedList02.getName(), toDoLists.getContent().get(1).name());
    }
}
