package dev.azdanov.todo.config.converter;

import dev.azdanov.todo.controller.TodoResponse;
import dev.azdanov.todo.service.TodoDto;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class TodoDtoToTodoResponseConverter implements Converter<TodoDto, TodoResponse> {

  @Override
  public TodoResponse convert(TodoDto from) {
    return new TodoResponse(from.id(), from.content(), from.isCompleted());
  }
}
