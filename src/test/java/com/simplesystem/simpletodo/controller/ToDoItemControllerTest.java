package com.simplesystem.simpletodo.controller;

import com.simplesystem.simpletodo.dto.CreateToDoItemRequest;
import com.simplesystem.simpletodo.dto.ToDoItemResponse;
import com.simplesystem.simpletodo.entity.ToDoList;
import com.simplesystem.simpletodo.enums.ToDoStatus;
import com.simplesystem.simpletodo.repository.ToDoItemRepository;
import com.simplesystem.simpletodo.repository.ToDoListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ToDoItemControllerTest {

    private static final String BASE_PATH = "todo/lists";
    private static final String TODO_LIST_NAME = "test list name 01";
    private static final String TODO_ITEM_NAME_01 = "test item name 01";
    private static final String TODO_ITEM_NAME_02 = "test item name 02";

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
        CreateToDoItemRequest request = new CreateToDoItemRequest(TODO_ITEM_NAME_01, dueDate);

        // when
        ToDoItemResponse response = restTestClient.post()
                .uri(getServerURL(BASE_PATH + "/" + toDoListId))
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
        Long toDoListId = toDoList.getId();
        CreateToDoItemRequest request = new CreateToDoItemRequest(null, null);

        // when
        restTestClient.post()
                .uri(getServerURL(BASE_PATH + "/" + toDoListId))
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
        CreateToDoItemRequest request = new CreateToDoItemRequest(TODO_ITEM_NAME_01, null);

        // when
        restTestClient.post()
                .uri(getServerURL(BASE_PATH + "/" + Long.MAX_VALUE))
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.message").isEqualTo("TODO list doesn't exist");
    }

    private String getServerURL(String path) {
        return "http://localhost:%d/%s".formatted(port, path);
    }
}
