package com.simplesystem.simpletodo.controller;

import com.simplesystem.simpletodo.dto.CreateToDoListRequest;
import com.simplesystem.simpletodo.dto.PageResponse;
import com.simplesystem.simpletodo.dto.ToDoListResponse;
import com.simplesystem.simpletodo.repository.ToDoListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ToDoListControllerTest {

    private static final String BASE_PATH = "todo/lists";
    private static final String TODO_LIST_NAME_01 = "test list name 01";
    private static final String TODO_LIST_NAME_02 = "test list name 02";

    @LocalServerPort
    private int port;

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private ToDoListRepository toDoListRepository;

    @BeforeEach
    void setUp() {
        toDoListRepository.deleteAll();
    }

    @Test
    void shouldCreateToDoList() {
        // given
        CreateToDoListRequest request = new CreateToDoListRequest(TODO_LIST_NAME_01);

        // when
        ToDoListResponse response = restTestClient.post()
                .uri(getServerURL("todo/lists"))
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ToDoListResponse.class)
                .returnResult()
                .getResponseBody();

        // then
        assertNotNull(response);
        assertNotNull(response.id());
        assertNotNull(response.createdAt());
        assertEquals(request.name(), response.name());
    }

    @Test
    void shouldGetToDoLists() {
        // given
        CreateToDoListRequest request01 = new CreateToDoListRequest(TODO_LIST_NAME_01);
        CreateToDoListRequest request02 = new CreateToDoListRequest(TODO_LIST_NAME_02);

        restTestClient.post()
                .uri(getServerURL(BASE_PATH))
                .body(request01)
                .exchange()
                .expectStatus().isOk();
        restTestClient.post()
                .uri(getServerURL(BASE_PATH))
                .body(request02)
                .exchange()
                .expectStatus().isOk();

        // when
        PageResponse<ToDoListResponse> response = restTestClient.get()
                .uri(getServerURL(BASE_PATH + "?page=0&size=10"))
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(new ParameterizedTypeReference<PageResponse<ToDoListResponse>>() {
                })
                .returnResult()
                .getResponseBody();

        // then
        assertNotNull(response);
        assertEquals(1, response.totalPages());
        assertEquals(2, response.totalElements());
        List<ToDoListResponse> content = response.content();
        assertEquals(2, content.size());
        ToDoListResponse response01 = content.get(0);
        assertEquals(TODO_LIST_NAME_01, response01.name());
        assertNotNull(response01.id());
        assertNotNull(response01.createdAt());
        ToDoListResponse response02 = content.get(1);
        assertEquals(TODO_LIST_NAME_02, response02.name());
        assertNotNull(response02.id());
        assertNotNull(response02.createdAt());
    }

    private String getServerURL(String path) {
        return "http://localhost:%d/%s".formatted(port, path);
    }
}
