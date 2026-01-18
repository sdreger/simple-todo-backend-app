package com.simplesystem.simpletodo.service;

import com.simplesystem.simpletodo.dto.ChangeToDoItemDescriptionRequest;
import com.simplesystem.simpletodo.dto.CreateToDoItemRequest;
import com.simplesystem.simpletodo.dto.ToDoItemResponse;
import com.simplesystem.simpletodo.entity.ToDoItem;
import com.simplesystem.simpletodo.entity.ToDoList;
import com.simplesystem.simpletodo.enums.ToDoStatus;
import com.simplesystem.simpletodo.exception.EntryNotFoundException;
import com.simplesystem.simpletodo.exception.PastDueItemException;
import com.simplesystem.simpletodo.repository.ToDoItemRepository;
import com.simplesystem.simpletodo.repository.ToDoListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
public class ToDoItemServiceTest {

    private final static Long TODO_LIST_ID_01 = 1L;
    private static final String TODO_LIST_NAME = "test list name 01";
    private static final LocalDateTime TODO_LIST_CREATED_AT =
            LocalDateTime.of(2026, 1, 18, 10, 30);
    private static final ToDoList TO_DO_LIST = new ToDoList(TODO_LIST_ID_01, TODO_LIST_NAME, TODO_LIST_CREATED_AT);

    private final static Long TODO_ITEM_ID_01 = 1L;
    private final static Long TODO_ITEM_ID_02 = 2L;
    private static final String TODO_ITEM_DESCRIPTION_01 = "test item description 01";
    private static final String TODO_ITEM_DESCRIPTION_02 = "test item description 02";
    private static final LocalDateTime TODO_ITEM_CREATED_AT_01 =
            LocalDateTime.of(2026, 1, 18, 10, 30);
    private static final LocalDateTime TODO_ITEM_CREATED_AT_02 =
            LocalDateTime.of(2026, 1, 18, 11, 15);

    @Autowired
    private ToDoItemService toDoItemService;

    @MockitoBean
    private ToDoListRepository toDoListRepository;

    @MockitoBean
    private ToDoItemRepository toDoItemRepository;

    @BeforeEach
    void setUp() {
        when(toDoListRepository.findById(TODO_LIST_ID_01)).thenReturn(Optional.of(TO_DO_LIST));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void shouldCreateToDoItem(boolean withDueDate) {
        // given
        LocalDateTime dueDate = withDueDate ? LocalDateTime.of(2026, 1, 20, 10, 30) : null;
        CreateToDoItemRequest request = new CreateToDoItemRequest(TODO_LIST_ID_01, TODO_ITEM_DESCRIPTION_01, dueDate);
        ToDoItem savedItem = new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, null);
        when(toDoItemRepository.save(any())).thenReturn(savedItem);

        // when
        ToDoItemResponse toDoItemResponse = toDoItemService.createToDoItem(request);

        // then
        assertNotNull(toDoItemResponse);
        assertEquals(savedItem.getId(), toDoItemResponse.id());
        assertEquals(savedItem.getDescription(), toDoItemResponse.description());
        assertEquals(savedItem.getStatus(), toDoItemResponse.status());
        assertEquals(savedItem.getCreatedAt(), toDoItemResponse.createdAt());
        assertEquals(savedItem.getDueAt(), toDoItemResponse.dueAt());
        assertEquals(savedItem.getCompletedAt(), toDoItemResponse.completedAt());
        assertEquals(savedItem.getToDoList().getId(), toDoItemResponse.listId());
    }

    @Test
    public void shouldNotCreateToDoItemForNonExistingList() {
        when(toDoListRepository.findById(TODO_LIST_ID_01)).thenReturn(Optional.empty());
        CreateToDoItemRequest request = new CreateToDoItemRequest(TODO_LIST_ID_01, TODO_ITEM_DESCRIPTION_01, null);
        assertThrows(EntryNotFoundException.class, () -> toDoItemService.createToDoItem(request));
    }

    @Test
    public void shouldNotChangeDescriptionForNonExistingToDoItem() {
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(Optional.empty());
        ChangeToDoItemDescriptionRequest request =
                new ChangeToDoItemDescriptionRequest("new value");
        assertThrows(EntryNotFoundException.class,
                () -> toDoItemService.changeItemDescription(TODO_ITEM_ID_01, request));
    }


    @Test
    public void shouldNotChangeDescriptionForPastDueDate() {
        Optional<ToDoItem> item = Optional.of(
                new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, LocalDateTime.now().minusDays(1))
        );
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(item);
        ChangeToDoItemDescriptionRequest request =
                new ChangeToDoItemDescriptionRequest("new value");
        assertThrows(PastDueItemException.class,
                () -> toDoItemService.changeItemDescription(TODO_ITEM_ID_01, request));
    }

    @Test
    public void shouldNotChangeDescriptionForPastDueStatus() {
        ToDoItem toDoItem = new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, LocalDateTime.now().plusDays(1));
        toDoItem.setStatus(ToDoStatus.PAST_DUE);
        Optional<ToDoItem> item = Optional.of(toDoItem);
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(item);
        ChangeToDoItemDescriptionRequest request =
                new ChangeToDoItemDescriptionRequest("new value");
        assertThrows(PastDueItemException.class,
                () -> toDoItemService.changeItemDescription(TODO_ITEM_ID_01, request));
    }
}
