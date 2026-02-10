package dev.azdanov.todo.config.converter;

import dev.azdanov.todo.repository.Todo;
import dev.azdanov.todo.service.TodoDto;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class TodoDtoToTodoConverter implements Converter<TodoDto, Todo> {

  @Override
  public Todo convert(TodoDto from) {
    Todo todo = new Todo();
    todo.setId(from.id());
    todo.setContent(from.content());
    todo.setIsCompleted(from.isCompleted());
    todo.setClientKey(from.clientKey());
    todo.setIssueId(from.issueId());
    todo.setAccountId(from.accountId());
    return todo;
  }
}
