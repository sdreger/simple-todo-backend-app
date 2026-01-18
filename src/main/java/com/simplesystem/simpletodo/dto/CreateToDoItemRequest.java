package com.simplesystem.simpletodo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateToDoItemRequest(@NotNull Long toDoListId, @NotBlank String description,
                                    LocalDateTime dueDateTime) {}
