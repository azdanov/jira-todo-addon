package dev.azdanov.todo.controller;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTodoRequest(
    @NotEmpty @Size(max = 255) String content, @NotNull Boolean isCompleted) {}
