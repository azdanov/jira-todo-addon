package dev.azdanov.todo.controller;

public record TodoResponse(Long id, String content, Boolean isCompleted) {}
