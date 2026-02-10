package dev.azdanov.todo.service;

import dev.azdanov.todo.exception.NotFoundException;
import dev.azdanov.todo.repository.Todo;
import dev.azdanov.todo.repository.TodoRepository;
import java.util.List;
import org.springframework.core.convert.ConversionService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodoService {

  private final TodoRepository todoRepository;
  private final ConversionService conversionService;

  public TodoService(TodoRepository todoRepository, ConversionService conversionService) {
    this.todoRepository = todoRepository;
    this.conversionService = conversionService;
  }

  public List<TodoDto> findAll(JiraContext context) {
    var todos =
        todoRepository.findByClientKeyAndIssueIdAndAccountId(
            context.clientKey(), context.issueId(), context.accountId(), Sort.by("id"));
    return todos.stream().map(todo -> conversionService.convert(todo, TodoDto.class)).toList();
  }

  public TodoDto create(JiraContext context, String content) {
    var todo = new Todo();
    todo.setClientKey(context.clientKey());
    todo.setIssueId(context.issueId());
    todo.setAccountId(context.accountId());
    todo.setContent(content);

    todo = todoRepository.save(todo);

    return conversionService.convert(todo, TodoDto.class);
  }

  @Transactional
  public TodoDto update(JiraContext context, Long id, String content, Boolean isCompleted) {
    var todo =
        todoRepository
            .findByIdAndClientKeyAndIssueIdAndAccountId(
                id, context.clientKey(), context.issueId(), context.accountId())
            .orElseThrow(NotFoundException::new);
    todo.setContent(content);
    todo.setIsCompleted(isCompleted);
    todoRepository.save(todo);
    return conversionService.convert(todo, TodoDto.class);
  }

  @Transactional
  public void delete(JiraContext context, Long id) {
    todoRepository.deleteByIdAndClientKeyAndIssueIdAndAccountId(
        id, context.clientKey(), context.issueId(), context.accountId());
  }
}
