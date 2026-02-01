package dev.azdanov.todo.controller;

import dev.azdanov.todo.service.TodoDTO;
import dev.azdanov.todo.service.TodoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/todos/{clientKey}/{issueId}/{accountId}")
public class TodoController {

  private final TodoService todoService;

  public TodoController(TodoService todoService) {
    this.todoService = todoService;
  }

  @GetMapping
  public List<TodoDTO> getAllTodos(
      @PathVariable String clientKey, @PathVariable Long issueId, @PathVariable String accountId) {
    return todoService.findAll(clientKey, issueId, accountId);
  }

  @GetMapping("/{id}")
  public TodoDTO getTodo(@PathVariable Long id) {
    return todoService.get(id);
  }

  @PostMapping
  public ResponseEntity<TodoDTO> createTodo(@RequestBody @Valid TodoDTO todoDTO) {
    TodoDTO createdTodo = todoService.create(todoDTO);
    return ResponseEntity.created(
            ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdTodo.getId())
                .toUri())
        .body(createdTodo);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Void> updateTodo(
      @PathVariable Long id, @RequestBody @Valid TodoDTO todoDTO) {
    todoService.update(id, todoDTO);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
    todoService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
