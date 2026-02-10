package dev.azdanov.todo.config.converter;

import dev.azdanov.todo.repository.Todo;
import dev.azdanov.todo.service.TodoDto;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class TodoToTodoDtoConverter implements Converter<Todo, TodoDto> {

  @Override
  public TodoDto convert(Todo from) {
    return new TodoDto(
        from.getId(),
        from.getContent(),
        from.getIsCompleted(),
        from.getClientKey(),
        from.getIssueId(),
        from.getAccountId());
  }
}
