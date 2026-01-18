package com.simplesystem.simpletodo.dto;

import com.simplesystem.simpletodo.enums.ToDoStatus;

import java.time.LocalDateTime;

public record ToDoItemResponse(Long listId, Long id, String description, ToDoStatus status,
                               LocalDateTime dueAt, LocalDateTime completedAt,
                               LocalDateTime createdAt) {
}
