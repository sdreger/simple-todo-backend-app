package com.simplesystem.simpletodo.dto;

import java.time.LocalDateTime;

public record ToDoListResponse(Long id, String name, LocalDateTime createdAt) {}
