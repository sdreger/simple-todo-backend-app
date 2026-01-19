package com.simplesystem.simpletodo.dto;

import com.simplesystem.simpletodo.enums.ToDoStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeToDoItemStatusRequest(@NotNull ToDoStatus status) {
}
