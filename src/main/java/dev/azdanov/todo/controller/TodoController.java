package dev.azdanov.todo.controller;

import com.atlassian.connect.spring.ContextJwt;
import dev.azdanov.todo.service.JiraContext;
import dev.azdanov.todo.service.TodoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.core.convert.ConversionService;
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
  private final ConversionService conversionService;

  public TodoController(TodoService todoService, ConversionService conversionService) {
    this.todoService = todoService;
    this.conversionService = conversionService;
  }

  @GetMapping
  public List<TodoResponse> getAllTodos(JiraContext context) {
    return todoService.findAll(context).stream()
        .map(todo -> conversionService.convert(todo, TodoResponse.class))
        .toList();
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
        .body(conversionService.convert(createdTodo, TodoResponse.class));
  }

  @PutMapping("/{id}")
  public TodoResponse updateTodo(
      JiraContext context,
      @PathVariable Long id,
      @RequestBody @Valid UpdateTodoRequest updateTodoRequest) {
    var updatedTodo =
        todoService.update(
            context, id, updateTodoRequest.content(), updateTodoRequest.isCompleted());
    return conversionService.convert(updatedTodo, TodoResponse.class);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteTodo(JiraContext context, @PathVariable Long id) {
    todoService.delete(context, id);
    return ResponseEntity.noContent().build();
  }
}
