package dev.azdanov.todo.controller;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record CreateTodoRequest(@NotEmpty @Size(max = 255) String content) {}
