package com.simplesystem.simpletodo.controller;

import com.simplesystem.simpletodo.dto.*;
import com.simplesystem.simpletodo.entity.ToDoItem;
import com.simplesystem.simpletodo.entity.ToDoList;
import com.simplesystem.simpletodo.enums.ToDoStatus;
import com.simplesystem.simpletodo.repository.ToDoItemRepository;
import com.simplesystem.simpletodo.repository.ToDoListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ToDoItemControllerTest {

    private static final String BASE_PATH = "todo/lists";
    private static final String TODO_LIST_NAME = "test list name 01";
    private static final String TODO_ITEM_DESCRIPTION_01 = "test item description 01";
    private static final String TODO_ITEM_DESCRIPTION_02 = "test item description 02";

    private ToDoList toDoList;

    @LocalServerPort
    private int port;

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private ToDoListRepository toDoListRepository;

    @Autowired
    private ToDoItemRepository toDoItemRepository;

    @BeforeEach
    void setUp() {
        toDoItemRepository.deleteAll();
        toDoListRepository.deleteAll();
        toDoList = toDoListRepository.save(new ToDoList(TODO_LIST_NAME));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldCreateToDoItem(boolean withDueDate) {
        // given
        Long toDoListId = toDoList.getId();
        LocalDateTime dueDate = withDueDate ? LocalDateTime.now().plusDays(1) : null;
        CreateToDoItemRequest request = new CreateToDoItemRequest(TODO_ITEM_DESCRIPTION_01, dueDate);

        // when
        ToDoItemResponse response = restTestClient.post()
                .uri(getBasePath())
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ToDoItemResponse.class)
                .returnResult()
                .getResponseBody();

        // then
        assertNotNull(response);
        assertNotNull(response.id());
        assertNotNull(response.createdAt());
        assertEquals(request.description(), response.description());
        assertEquals(toDoListId, response.listId());
        assertEquals(ToDoStatus.NOT_DONE, response.status());
        assertEquals(dueDate, response.dueAt());
        assertNull(response.completedAt());
    }

    @Test
    void shouldNotCreateToDoItemWithNoDescription() {
        // given
        CreateToDoItemRequest request = new CreateToDoItemRequest(null, null);

        // when
        // then
        restTestClient.post()
                .uri(getBasePath())
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.description").isEqualTo("must not be blank");
    }

    @Test
    void shouldNotCreateToDoItemForNonExistingList() {
        // given
        CreateToDoItemRequest request = new CreateToDoItemRequest(TODO_ITEM_DESCRIPTION_01, null);

        // when
        // then
        restTestClient.post()
                .uri(getServerURL(BASE_PATH + "/" + Long.MAX_VALUE + "/items"))
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("TODO list doesn't exist");
    }

    @Test
    void shouldChangeToDoItemDescription() {
        // given
        String newDescription = "new description";
        ToDoItem savedItem = toDoItemRepository.save(new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, null));
        ChangeToDoItemDescriptionRequest request = new ChangeToDoItemDescriptionRequest(newDescription);

        // when
        ToDoItemResponse response = restTestClient.put()
                .uri(getChangeDescriptionPath(savedItem.getId()))
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ToDoItemResponse.class)
                .returnResult()
                .getResponseBody();

        // then
        assertNotNull(response);
        assertEquals(newDescription, response.description());
        assertEquals(savedItem.getStatus(), response.status());
    }

    @Test
    void shouldNotChangeToDoItemDescriptionForNonExistingItem() {
        // given
        String newDescription = "new description";
        toDoItemRepository.save(new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, null));
        ChangeToDoItemDescriptionRequest request = new ChangeToDoItemDescriptionRequest(newDescription);

        // when
        // then
        restTestClient.put()
                .uri(getChangeDescriptionPath(Long.MAX_VALUE))
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("TODO item doesn't exist");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void shouldNotChangeToDoItemDescriptionToBlankString(String newDescription) {
        // given
        ToDoItem savedItem = toDoItemRepository.save(new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, null));
        ChangeToDoItemDescriptionRequest request = new ChangeToDoItemDescriptionRequest(newDescription);

        // when
        // then
        restTestClient.put()
                .uri(getChangeDescriptionPath(savedItem.getId()))
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.description").isEqualTo("must not be blank");
    }

    @Test
    void shouldNotChangeToDoItemDescriptionForPastDueDate() {
        // given
        String newDescription = "new description";
        LocalDateTime dueDate = LocalDateTime.now().minusDays(1);
        ToDoItem savedItem = toDoItemRepository.save(new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, dueDate));
        ChangeToDoItemDescriptionRequest request = new ChangeToDoItemDescriptionRequest(newDescription);

        // when
        // then
        restTestClient.put()
                .uri(getChangeDescriptionPath(savedItem.getId()))
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message")
                .isEqualTo("The item can not be changed because it is past due");
    }

    @Test
    void shouldNotChangeToDoItemDescriptionForPastDueStatus() {
        // given
        String newDescription = "new description";
        LocalDateTime dueDate = LocalDateTime.now().plusDays(1);
        ToDoItem toDoItem = new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, dueDate);
        toDoItem.setStatus(ToDoStatus.PAST_DUE);
        ToDoItem savedItem = toDoItemRepository.save(toDoItem);
        ChangeToDoItemDescriptionRequest request = new ChangeToDoItemDescriptionRequest(newDescription);

        // when
        // then
        restTestClient.put()
                .uri(getChangeDescriptionPath(savedItem.getId()))
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message")
                .isEqualTo("The item can not be changed because it is past due");
    }

    @ParameterizedTest
    @EnumSource(value = ToDoStatus.class, names = {"NOT_DONE", "DONE"}, mode = EnumSource.Mode.INCLUDE)
    void shouldChangeToDoItemStatus(ToDoStatus newStatus) {
        // given
        ToDoItem toDoItem = new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, null);
        toDoItem.setStatus(newStatus.equals(ToDoStatus.NOT_DONE) ? ToDoStatus.DONE : ToDoStatus.NOT_DONE);
        ToDoItem savedItem = toDoItemRepository.save(toDoItem);
        ChangeToDoItemStatusRequest request = new ChangeToDoItemStatusRequest(newStatus);

        // when
        ToDoItemResponse response = restTestClient.put()
                .uri(getChangeStatusPath(savedItem.getId()))
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ToDoItemResponse.class)
                .returnResult()
                .getResponseBody();

        // then
        assertNotNull(response);
        assertEquals(newStatus, response.status());
        if (newStatus == ToDoStatus.DONE) {
            assertNotNull(response.completedAt());
        } else {
            assertNull(response.completedAt());
        }
    }

    @Test
    void shouldNotChangeToDoItemStatusForNonExistingItem() {
        // given
        ToDoStatus newStatus = ToDoStatus.DONE;
        toDoItemRepository.save(new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, null));
        ChangeToDoItemStatusRequest request = new ChangeToDoItemStatusRequest(newStatus);

        // when
        // then
        restTestClient.put()
                .uri(getChangeStatusPath(Long.MAX_VALUE))
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("TODO item doesn't exist");
    }

    @Test
    void shouldNotChangeToDoItemPastDueStatus() {
        // given
        ToDoStatus toDoStatus = ToDoStatus.PAST_DUE;
        ToDoItem savedItem = toDoItemRepository.save(new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, null));
        ChangeToDoItemStatusRequest request = new ChangeToDoItemStatusRequest(toDoStatus);

        // when
        // then
        restTestClient.put()
                .uri(getChangeStatusPath(savedItem.getId()))
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Changing item state to PAST_DUE is forbidden");
    }

    @Test
    void shouldNotChangeToDoItemNullStatus() {
        // given
        ToDoItem savedItem = toDoItemRepository.save(new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, null));
        ChangeToDoItemStatusRequest request = new ChangeToDoItemStatusRequest(null);

        // when
        // then
        restTestClient.put()
                .uri(getChangeStatusPath(savedItem.getId()))
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo("must not be null");
    }

    @Test
    void shouldNotChangeToDoItemStatusForPastDueDate() {
        // given
        ToDoStatus toDoStatus = ToDoStatus.DONE;
        LocalDateTime dueDate = LocalDateTime.now().minusDays(1);
        ToDoItem savedItem = toDoItemRepository.save(new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, dueDate));
        ChangeToDoItemStatusRequest request = new ChangeToDoItemStatusRequest(toDoStatus);

        // when
        // then
        restTestClient.put()
                .uri(getChangeStatusPath(savedItem.getId()))
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message")
                .isEqualTo("The item can not be changed because it is past due");
    }

    @Test
    void shouldNotChangeToDoItemStatusForPastDueStatus() {
        // given
        ToDoStatus toDoStatus = ToDoStatus.DONE;
        LocalDateTime dueDate = LocalDateTime.now().plusDays(1);
        ToDoItem toDoItem = new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, dueDate);
        toDoItem.setStatus(ToDoStatus.PAST_DUE);
        ToDoItem savedItem = toDoItemRepository.save(toDoItem);
        ChangeToDoItemStatusRequest request = new ChangeToDoItemStatusRequest(toDoStatus);

        // when
        // then
        restTestClient.put()
                .uri(getChangeStatusPath(savedItem.getId()))
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message")
                .isEqualTo("The item can not be changed because it is past due");
    }

    @Test
    void shouldGetToDoItem() {
        // given
        LocalDateTime dueDate = LocalDateTime.now().plusDays(1);
        ToDoItem toDoItem = new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, dueDate);
        toDoItem.setStatus(ToDoStatus.DONE);
        ToDoItem savedItem = toDoItemRepository.save(toDoItem);

        // when
        ToDoItemResponse response = restTestClient.get()
                .uri(getBasePath() + "/" + savedItem.getId())
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ToDoItemResponse.class)
                .returnResult()
                .getResponseBody();

        // then
        assertNotNull(response);
        assertEquals(toDoItem.getId(), response.id());
        assertEquals(toDoItem.getDescription(), response.description());
        assertEquals(toDoItem.getStatus(), response.status());
        assertEquals(toDoItem.getCompletedAt(), response.completedAt());
        assertEquals(toDoItem.getToDoList().getId(), response.listId());
        assertEquals(toDoItem.getCreatedAt(), response.createdAt());
        assertEquals(toDoItem.getDueAt(), response.dueAt());
    }

    @Test
    void shouldNotFindNonExistingItem() {
        // given
        // when
        // then
        restTestClient.get()
                .uri(getBasePath() + "/" + Long.MAX_VALUE)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("TODO item doesn't exist");
    }

    @Test
    void shouldGetToDoListItemsAll() {
        // given
        ToDoItem toDoItem01 = new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, null);
        toDoItem01.setStatus(ToDoStatus.DONE);
        ToDoItem toDoItem02 = new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_02, null);
        toDoItem02.setStatus(ToDoStatus.NOT_DONE);
        ToDoItem savedItem01 = toDoItemRepository.save(toDoItem01);
        ToDoItem savedItem02 = toDoItemRepository.save(toDoItem02);

        // when
        PageResponse<ToDoItemResponse> response = restTestClient.get()
                .uri(getBasePath() + "?page=0&size=10")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(new ParameterizedTypeReference<PageResponse<ToDoItemResponse>>() {
                })
                .returnResult()
                .getResponseBody();

        // then
        assertNotNull(response);
        assertEquals(2, response.totalElements());
        assertEquals(1, response.totalPages());
        assertEquals(savedItem01.getId(), response.content().get(0).id());
        assertEquals(savedItem02.getId(), response.content().get(1).id());
    }

    @Test
    void shouldGetToDoListItemsToDoOnly() {
        // given
        ToDoItem toDoItem01 = new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_01, null);
        toDoItem01.setStatus(ToDoStatus.DONE);
        ToDoItem toDoItem02 = new ToDoItem(toDoList, TODO_ITEM_DESCRIPTION_02, null);
        toDoItem02.setStatus(ToDoStatus.NOT_DONE);
        ToDoItem savedItem01 = toDoItemRepository.save(toDoItem01);
        ToDoItem savedItem02 = toDoItemRepository.save(toDoItem02);

        // when
        PageResponse<ToDoItemResponse> response = restTestClient.get()
                .uri(getBasePath() + "?page=0&size=10&todo_only=true")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(new ParameterizedTypeReference<PageResponse<ToDoItemResponse>>() {
                })
                .returnResult()
                .getResponseBody();

        // then
        assertNotNull(response);
        assertEquals(1, response.totalElements());
        assertEquals(1, response.totalPages());
        assertEquals(savedItem02.getId(), response.content().get(0).id());
    }

    private String getChangeStatusPath(Long itemId) {
        return this.getServerURL(BASE_PATH + "/" + toDoList.getId() + "/items/" + itemId + "/status");
    }

    private String getChangeDescriptionPath(Long itemId) {
        return this.getServerURL(BASE_PATH + "/" + toDoList.getId() + "/items/" + itemId + "/description");
    }

    private String getBasePath() {
        return this.getServerURL(BASE_PATH + "/" + toDoList.getId() + "/items");
    }

    private String getServerURL(String path) {
        return "http://localhost:%d/%s".formatted(port, path);
    }
}
