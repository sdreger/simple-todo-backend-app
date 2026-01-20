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
import com.simplesystem.simpletodo.repository.ToDoItemRepository;
import com.simplesystem.simpletodo.repository.ToDoListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.List;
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
        CreateToDoItemRequest request = new CreateToDoItemRequest(TODO_ITEM_DESCRIPTION_01, dueDate);
        ToDoItem savedItem = new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, null);
        when(toDoItemRepository.save(any())).thenReturn(savedItem);

        // when
        ToDoItemResponse toDoItemResponse = toDoItemService.createToDoItem(TODO_LIST_ID_01, request);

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
        // given
        when(toDoListRepository.findById(TODO_LIST_ID_01)).thenReturn(Optional.empty());
        CreateToDoItemRequest request = new CreateToDoItemRequest(TODO_ITEM_DESCRIPTION_01, null);
        // when
        // then
        assertThrows(EntryNotFoundException.class, () -> toDoItemService.createToDoItem(TODO_LIST_ID_01, request));
    }

    @Test
    public void shouldChangeItemDescription() {
        // given
        ArgumentCaptor<ToDoItem> toDoItemArgumentCaptor = ArgumentCaptor.forClass(ToDoItem.class);
        String newDescription = "new value";
        Optional<ToDoItem> item = Optional.of(new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, null));
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(item);
        when(toDoItemRepository.save(toDoItemArgumentCaptor.capture()))
                .thenReturn(new ToDoItem(TO_DO_LIST, newDescription, null));
        ChangeToDoItemDescriptionRequest request = new ChangeToDoItemDescriptionRequest(newDescription);

        // when
        ToDoItemResponse toDoItemResponse = toDoItemService.changeItemDescription(TODO_ITEM_ID_01, request);

        // then
        ToDoItem captorValue = toDoItemArgumentCaptor.getValue();
        assertEquals(newDescription, captorValue.getDescription());
        assertEquals(newDescription, toDoItemResponse.description());
    }

    @Test
    public void shouldNotChangeDescriptionForNonExistingToDoItem() {
        // given
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(Optional.empty());
        ChangeToDoItemDescriptionRequest request = new ChangeToDoItemDescriptionRequest("new value");
        // when
        // then
        assertThrows(EntryNotFoundException.class,
                () -> toDoItemService.changeItemDescription(TODO_ITEM_ID_01, request));
    }

    @Test
    public void shouldNotChangeDescriptionForPastDueDate() {
        // given
        Optional<ToDoItem> item = Optional.of(
                new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, LocalDateTime.now().minusDays(1))
        );
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(item);
        ChangeToDoItemDescriptionRequest request = new ChangeToDoItemDescriptionRequest("new value");
        // when
        // then
        assertThrows(PastDueItemException.class,
                () -> toDoItemService.changeItemDescription(TODO_ITEM_ID_01, request));
    }

    @Test
    public void shouldNotChangeDescriptionForPastDueStatus() {
        // given
        ToDoItem toDoItem = new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, LocalDateTime.now().plusDays(1));
        toDoItem.setStatus(ToDoStatus.PAST_DUE);
        Optional<ToDoItem> item = Optional.of(toDoItem);
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(item);
        ChangeToDoItemDescriptionRequest request = new ChangeToDoItemDescriptionRequest("new value");
        // when
        // then
        assertThrows(PastDueItemException.class,
                () -> toDoItemService.changeItemDescription(TODO_ITEM_ID_01, request));
    }

    @ParameterizedTest
    @EnumSource(value = ToDoStatus.class, names = {"DONE", "NOT_DONE"}, mode = EnumSource.Mode.INCLUDE)
    public void shouldChangeItemStatus(ToDoStatus newStatus) {
        // given
        ArgumentCaptor<ToDoItem> toDoItemArgumentCaptor = ArgumentCaptor.forClass(ToDoItem.class);
        ToDoItem toDoItem = new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, null);
        toDoItem.setStatus(newStatus.equals(ToDoStatus.DONE) ? ToDoStatus.NOT_DONE : ToDoStatus.DONE);
        Optional<ToDoItem> item = Optional.of(toDoItem);
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(item);
        ToDoItem updatedToDoItem = new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, null);
        updatedToDoItem.setStatus(newStatus);
        updatedToDoItem.setCompletedAt(newStatus.equals(ToDoStatus.DONE) ? LocalDateTime.now() : null);
        when(toDoItemRepository.save(toDoItemArgumentCaptor.capture())).thenReturn(updatedToDoItem);
        ChangeToDoItemStatusRequest request = new ChangeToDoItemStatusRequest(newStatus);

        // when
        ToDoItemResponse toDoItemResponse = toDoItemService.changeItemStatus(TODO_ITEM_ID_01, request);

        // then
        ToDoItem captorValue = toDoItemArgumentCaptor.getValue();
        assertEquals(newStatus, captorValue.getStatus());
        assertEquals(newStatus, toDoItemResponse.status());
        if (newStatus.equals(ToDoStatus.DONE)) {
            assertNotNull(captorValue.getCompletedAt());
            assertNotNull(toDoItemResponse.completedAt());
        } else {
            assertNull(captorValue.getCompletedAt());
            assertNull(toDoItemResponse.completedAt());
        }
    }

    @Test
    public void shouldNotChangeStatusForNonExistingToDoItem() {
        // given
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(Optional.empty());
        ChangeToDoItemStatusRequest request = new ChangeToDoItemStatusRequest(ToDoStatus.DONE);
        // when
        // then
        assertThrows(EntryNotFoundException.class,
                () -> toDoItemService.changeItemStatus(TODO_ITEM_ID_01, request));
    }

    @Test
    public void shouldNotChangeStatusForPastDueDate() {
        // given
        Optional<ToDoItem> item = Optional.of(
                new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, LocalDateTime.now().minusDays(1))
        );
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(item);
        ChangeToDoItemStatusRequest request = new ChangeToDoItemStatusRequest(ToDoStatus.DONE);
        // when
        // then
        assertThrows(PastDueItemException.class,
                () -> toDoItemService.changeItemStatus(TODO_ITEM_ID_01, request));
    }

    @Test
    public void shouldNotChangeStatusForPastDueStatus() {
        // given
        ToDoItem toDoItem = new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, LocalDateTime.now().plusDays(1));
        toDoItem.setStatus(ToDoStatus.PAST_DUE);
        Optional<ToDoItem> item = Optional.of(toDoItem);
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(item);
        ChangeToDoItemStatusRequest request = new ChangeToDoItemStatusRequest(ToDoStatus.DONE);
        // when
        // then
        assertThrows(PastDueItemException.class,
                () -> toDoItemService.changeItemStatus(TODO_ITEM_ID_01, request));
    }

    @Test
    public void shouldNotChangeStatusToPastDue() {
        // given
        ToDoItem toDoItem = new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, LocalDateTime.now().plusDays(1));
        Optional<ToDoItem> item = Optional.of(toDoItem);
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(item);
        ChangeToDoItemStatusRequest request = new ChangeToDoItemStatusRequest(ToDoStatus.PAST_DUE);
        // when
        // then
        assertThrows(IllegalArgumentException.class,
                () -> toDoItemService.changeItemStatus(TODO_ITEM_ID_01, request));
    }

    @Test
    public void shouldGetItem() {
        // given
        ToDoItem toDoItem01 = new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, null);
        toDoItem01.setStatus(ToDoStatus.DONE);
        toDoItem01.setId(TODO_ITEM_ID_01);
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(Optional.of(toDoItem01));

        // when
        ToDoItemResponse response = toDoItemService.getItem(TODO_ITEM_ID_01);
        assertNotNull(response);
        assertEquals(toDoItem01.getId(), response.id());
        assertEquals(toDoItem01.getDescription(), response.description());
        assertEquals(toDoItem01.getStatus(), response.status());
        assertEquals(toDoItem01.getCompletedAt(), response.completedAt());
        assertEquals(toDoItem01.getToDoList().getId(), response.listId());
        assertEquals(toDoItem01.getCreatedAt(), response.createdAt());
        assertEquals(toDoItem01.getDueAt(), response.dueAt());
    }

    @Test
    public void shouldGetNonExistingItem() {
        // given
        when(toDoItemRepository.findById(TODO_ITEM_ID_01)).thenReturn(Optional.empty());

        // when
        // then
        assertThrows(EntryNotFoundException.class, () -> toDoItemService.getItem(TODO_ITEM_ID_01));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void shouldGetItems(boolean todoOnly) {
        // given
        ToDoItem toDoItem01 = new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_01, null);
        toDoItem01.setStatus(ToDoStatus.DONE);
        toDoItem01.setId(TODO_ITEM_ID_01);
        ToDoItem toDoItem02 = new ToDoItem(TO_DO_LIST, TODO_ITEM_DESCRIPTION_02, null);
        toDoItem01.setStatus(ToDoStatus.NOT_DONE);
        toDoItem02.setId(TODO_ITEM_ID_02);
        PageRequest pageRequest = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "id"));
        if (todoOnly) {
            when(toDoItemRepository.findItemsByStatus(TODO_LIST_ID_01, ToDoStatus.NOT_DONE, pageRequest))
                    .thenReturn(new PageImpl<>(List.of(toDoItem02)));
        } else {
            when(toDoItemRepository.findAll(pageRequest))
                    .thenReturn(new PageImpl<>(List.of(toDoItem01, toDoItem02)));
        }

        // when
        Page<ToDoItemResponse> items = toDoItemService.getItems(TODO_LIST_ID_01, todoOnly, pageRequest);

        // then
        assertNotNull(items);
        assertNotNull(items.getContent());
        assertFalse(items.getContent().isEmpty());
        if (todoOnly) {
            assertEquals(1, items.getTotalElements());
            assertEquals(toDoItem02.getId(), items.getContent().get(0).id());
        } else {
            assertEquals(2, items.getTotalElements());
            assertEquals(toDoItem01.getId(), items.getContent().get(0).id());
            assertEquals(toDoItem02.getId(), items.getContent().get(1).id());
        }
    }
}
