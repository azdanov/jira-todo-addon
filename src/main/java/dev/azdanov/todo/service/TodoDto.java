package dev.azdanov.todo.service;

public record TodoDto(
    Long id,
    String content,
    Boolean isCompleted,
    String clientKey,
    Long issueId,
    String accountId) {}
