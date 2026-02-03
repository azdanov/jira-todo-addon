package dev.azdanov.todo.service;

import dev.azdanov.todo.exception.NotFoundException;
import dev.azdanov.todo.repository.Todo;
import dev.azdanov.todo.repository.TodoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodoService {

  private final TodoRepository todoRepository;

  public TodoService(TodoRepository todoRepository) {
    this.todoRepository = todoRepository;
  }

  public List<TodoDto> findAll(JiraContext context) {
    var todos =
        todoRepository.findByClientKeyAndIssueIdAndAccountId(
            context.clientKey(), context.issueId(), context.accountId(), Sort.by("id"));
    return todos.stream().map(this::mapToDto).toList();
  }

  public TodoDto get(JiraContext context, Long id) {
    return todoRepository
        .findByIdAndClientKeyAndIssueIdAndAccountId(
            id, context.clientKey(), context.issueId(), context.accountId())
        .map(this::mapToDto)
        .orElseThrow(NotFoundException::new);
  }

  public TodoDto create(JiraContext context, String content) {
    var todoDto = createNewTodoDto(context, content);

    var todo = mapToEntity(todoDto, new Todo());
    todo = todoRepository.save(todo);

    return mapToDto(todo);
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
    return mapToDto(todo);
  }

  @Transactional
  public void delete(JiraContext context, Long id) {
    todoRepository.deleteByIdAndClientKeyAndIssueIdAndAccountId(
        id, context.clientKey(), context.issueId(), context.accountId());
  }

  private TodoDto mapToDto(Todo todo) {
    return new TodoDto(
        todo.getId(),
        todo.getContent(),
        todo.getIsCompleted(),
        todo.getClientKey(),
        todo.getIssueId(),
        todo.getAccountId());
  }

  private Todo mapToEntity(TodoDto todoDto, Todo todo) {
    todo.setContent(todoDto.content());
    todo.setIsCompleted(todoDto.isCompleted());
    todo.setClientKey(todoDto.clientKey());
    todo.setIssueId(todoDto.issueId());
    todo.setAccountId(todoDto.accountId());
    return todo;
  }

  private TodoDto createNewTodoDto(JiraContext context, String content) {
    return new TodoDto(
        null, content, false, context.clientKey(), context.issueId(), context.accountId());
  }
}
