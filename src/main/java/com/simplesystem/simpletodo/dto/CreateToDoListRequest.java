package com.simplesystem.simpletodo.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateToDoListRequest(@NotBlank String name) {
}
