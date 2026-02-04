package dev.azdanov.todo.controller;

import com.atlassian.connect.spring.ContextJwt;
import dev.azdanov.todo.service.JiraContext;
import dev.azdanov.todo.service.TodoDto;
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

@ContextJwt
@RestController
@RequestMapping("/api/todos")
public class TodoController {

  private final TodoService todoService;

  public TodoController(TodoService todoService) {
    this.todoService = todoService;
  }

  @GetMapping
  public List<TodoResponse> getAllTodos(JiraContext context) {
    return todoService.findAll(context).stream().map(this::mapToResponse).toList();
  }

  @GetMapping("/{id}")
  public TodoResponse getTodo(JiraContext context, @PathVariable Long id) {
    return mapToResponse(todoService.get(context, id));
  }

  @PostMapping
  public ResponseEntity<TodoResponse> createTodo(
      JiraContext context, @RequestBody @Valid CreateTodoRequest createTodoRequest) {
    var createdTodo = todoService.create(context, createTodoRequest.content());
    return ResponseEntity.created(
            ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdTodo.id())
                .toUri())
        .body(mapToResponse(createdTodo));
  }

  @PutMapping("/{id}")
  public ResponseEntity<TodoResponse> updateTodo(
      JiraContext context,
      @PathVariable Long id,
      @RequestBody @Valid UpdateTodoRequest updateTodoRequest) {
    var todo =
        todoService.update(
            context, id, updateTodoRequest.content(), updateTodoRequest.isCompleted());
    return ResponseEntity.ok(mapToResponse(todo));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteTodo(JiraContext context, @PathVariable Long id) {
    todoService.delete(context, id);
    return ResponseEntity.noContent().build();
  }

  private TodoResponse mapToResponse(TodoDto todo) {
    return new TodoResponse(todo.id(), todo.content(), todo.isCompleted());
  }
}
