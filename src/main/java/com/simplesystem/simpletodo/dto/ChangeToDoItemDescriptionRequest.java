package com.simplesystem.simpletodo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ChangeToDoItemDescriptionRequest(@NotBlank String description) {
}
