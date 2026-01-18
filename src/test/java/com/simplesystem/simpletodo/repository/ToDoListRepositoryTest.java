package com.simplesystem.simpletodo.repository;

import com.simplesystem.simpletodo.entity.ToDoList;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class ToDoListRepositoryTest {

    private static final String TODO_LIST_NAME_01 = "test list name 01";
    private static final String TODO_LIST_NAME_02 = "test list name 02";

    @Autowired
    private ToDoListRepository toDoListRepository;

    @Test
    void shouldSaveList() {
        // given
        ToDoList toDoList = new ToDoList(TODO_LIST_NAME_01);

        // when
        ToDoList savedList = toDoListRepository.save(toDoList);

        //then
        assertNotNull(savedList);
        assertEquals(TODO_LIST_NAME_01, savedList.getName());
        assertNotNull(toDoList.getId());
        assertNotNull(toDoList.getCreatedAt());
    }

    @Test
    void shouldNotSaveUnnamedList() {
        // given
        ToDoList toDoList = new ToDoList(null);

        // when
        // then
        assertThrows(DataIntegrityViolationException.class, () -> {
            toDoListRepository.save(toDoList);
        });
    }

    @Test
    void shouldGetLists() {
        // given
        ToDoList toDoList01 = new ToDoList(TODO_LIST_NAME_01);
        ToDoList toDoList02 = new ToDoList(TODO_LIST_NAME_02);
        ToDoList savedList01 = toDoListRepository.save(toDoList01);
        ToDoList savedList02 = toDoListRepository.save(toDoList02);

        // when
        PageRequest pageRequest = PageRequest.of(0, 10, Sort.by("id").ascending());
        Page<ToDoList> allLists = toDoListRepository.findAll(pageRequest);

        //then
        assertNotNull(allLists);
        assertEquals(2, allLists.getTotalElements());
        assertEquals(1, allLists.getTotalPages());
        List<ToDoList> allListsContent = allLists.getContent();
        assertEquals(2, allListsContent.size());
        assertEquals(savedList01.getName(), allListsContent.get(0).getName());
        assertEquals(savedList02.getName(), allListsContent.get(1).getName());
    }
}
