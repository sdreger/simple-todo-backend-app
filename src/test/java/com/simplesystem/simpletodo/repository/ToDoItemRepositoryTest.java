package com.simplesystem.simpletodo.repository;

import com.simplesystem.simpletodo.entity.ToDoItem;
import com.simplesystem.simpletodo.entity.ToDoList;
import com.simplesystem.simpletodo.enums.ToDoStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class ToDoItemRepositoryTest {

    private static final String TODO_ITEM_DESCRIPTION_01 = "test item description 01";
    private static final String TODO_ITEM_DESCRIPTION_02 = "test item description 02";

    private ToDoList toDoList;

    @Autowired
    private ToDoListRepository toDoListRepository;

    @Autowired
    private ToDoItemRepository toDoItemRepository;

    @BeforeEach
    void setUp() {
        toDoListRepository.deleteAll();
        toDoItemRepository.deleteAll();
        toDoList = toDoListRepository.save(new ToDoList("test"));
    }

    @Test
    void shouldSaveItemWithNoDueDate() {
        // given
        ToDoItem toDoItem = new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, null);

        // when
        ToDoItem savedItem = toDoItemRepository.save(toDoItem);

        //then
        assertNotNull(savedItem);
        assertEquals(TODO_ITEM_DESCRIPTION_01, savedItem.getDescription());
        assertEquals(ToDoStatus.NOT_DONE, savedItem.getStatus());
        assertNull(savedItem.getDueAt());
        assertNull(savedItem.getCompletedAt());
        assertNotNull(savedItem.getId());
        assertNotNull(savedItem.getCreatedAt());
    }

    @Test
    void shouldNotSaveItemWithoutDescription() {
        // given
        ToDoItem toDoItem = new ToDoItem(toDoList, null, null);

        // when
        // then
        assertThrows(DataIntegrityViolationException.class, () -> {
            toDoItemRepository.save(toDoItem);
        });
    }

    @Test
    void shouldGetItems() {
        // given
        ToDoItem toDoItem01 = new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, null);
        ToDoItem toDoItem02 = new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_02,
                LocalDateTime.of(2018, 12, 12, 12, 0));
        ToDoItem savedItem01 = toDoItemRepository.save(toDoItem01);
        ToDoItem savedItem02 = toDoItemRepository.save(toDoItem02);

        // when
        PageRequest pageRequest = PageRequest.of(0, 10, Sort.by("id").ascending());
        Page<ToDoItem> allItems = toDoItemRepository.findAll(pageRequest);

        //then
        assertNotNull(allItems);
        assertEquals(2, allItems.getTotalElements());
        assertEquals(1, allItems.getTotalPages());
        List<ToDoItem> allItemsContent = allItems.getContent();
        assertEquals(2, allItemsContent.size());

        ToDoItem foundToDoItem01 = allItemsContent.get(0);
        assertNotNull(foundToDoItem01.getId());
        assertEquals(savedItem01.getDescription(), foundToDoItem01.getDescription());
        assertEquals(savedItem01.getToDoList().getId(), foundToDoItem01.getToDoList().getId());
        assertEquals(ToDoStatus.NOT_DONE, foundToDoItem01.getStatus());
        assertEquals(savedItem01.getDueAt(), foundToDoItem01.getDueAt());
        assertEquals(savedItem01.getCompletedAt(), foundToDoItem01.getCompletedAt());
        assertEquals(savedItem01.getCreatedAt(), foundToDoItem01.getCreatedAt());

        ToDoItem foundToDoItem02 = allItemsContent.get(1);
        assertNotNull(foundToDoItem02.getId());
        assertEquals(savedItem02.getDescription(), foundToDoItem02.getDescription());
        assertEquals(savedItem02.getToDoList().getId(), foundToDoItem02.getToDoList().getId());
        assertEquals(ToDoStatus.NOT_DONE, foundToDoItem02.getStatus());
        assertEquals(savedItem02.getDueAt(), foundToDoItem02.getDueAt());
        assertEquals(savedItem02.getCompletedAt(), foundToDoItem02.getCompletedAt());
        assertEquals(savedItem02.getCreatedAt(), foundToDoItem02.getCreatedAt());
    }
}
