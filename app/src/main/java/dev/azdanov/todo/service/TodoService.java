package dev.azdanov.todo.service;

import dev.azdanov.todo.exception.NotFoundException;
import dev.azdanov.todo.repository.Todo;
import dev.azdanov.todo.repository.TodoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class TodoService {

  private final TodoRepository todoRepository;

  public TodoService(TodoRepository todoRepository) {
    this.todoRepository = todoRepository;
  }

  public List<TodoDTO> findAll(String clientKey, Long issueId, String accountId) {
    List<Todo> todos =
        todoRepository.findByClientKeyAndIssueIdAndAccountId(
            clientKey, issueId, accountId, Sort.by("id"));
    return todos.stream().map(todo -> mapToDTO(todo, new TodoDTO())).toList();
  }

  public TodoDTO get(Long id) {
    return todoRepository
        .findById(id)
        .map(todo -> mapToDTO(todo, new TodoDTO()))
        .orElseThrow(NotFoundException::new);
  }

  public TodoDTO create(TodoDTO todoDTO) {
    Todo todo = mapToEntity(todoDTO, new Todo());
    return mapToDTO(todo, todoDTO);
  }

  public void update(Long id, TodoDTO todoDTO) {
    Todo todo = todoRepository.findById(id).orElseThrow(NotFoundException::new);
    todo.setContent(todoDTO.getContent());
    todo.setIsCompleted(todoDTO.getIsCompleted());
    todoRepository.save(todo);
  }

  public void delete(Long id) {
    Todo todo = todoRepository.findById(id).orElseThrow(NotFoundException::new);
    todoRepository.delete(todo);
  }

  private TodoDTO mapToDTO(Todo todo, TodoDTO todoDTO) {
    todoDTO.setId(todo.getId());
    todoDTO.setContent(todo.getContent());
    todoDTO.setIsCompleted(todo.getIsCompleted());
    todoDTO.setClientKey(todo.getClientKey());
    todoDTO.setIssueId(todo.getIssueId());
    todoDTO.setAccountId(todo.getAccountId());
    return todoDTO;
  }

  private Todo mapToEntity(TodoDTO todoDTO, Todo todo) {
    todo.setContent(todoDTO.getContent());
    todo.setIsCompleted(todoDTO.getIsCompleted());
    todo.setClientKey(todoDTO.getClientKey());
    todo.setIssueId(todoDTO.getIssueId());
    todo.setAccountId(todoDTO.getAccountId());
    return todo;
  }
}
