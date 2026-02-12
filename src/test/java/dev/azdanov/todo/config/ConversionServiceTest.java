package dev.azdanov.todo.config;

import static org.assertj.core.api.Assertions.assertThat;

import dev.azdanov.todo.config.converter.TodoDtoToTodoConverter;
import dev.azdanov.todo.config.converter.TodoDtoToTodoResponseConverter;
import dev.azdanov.todo.config.converter.TodoToTodoDtoConverter;
import dev.azdanov.todo.controller.TodoResponse;
import dev.azdanov.todo.repository.Todo;
import dev.azdanov.todo.service.TodoDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.support.DefaultConversionService;

class ConversionServiceTest {
  private ConversionService conversionService;

  @BeforeEach
  void setUp() {
    var defaultConverter = new DefaultConversionService();
    defaultConverter.addConverter(new TodoDtoToTodoConverter());
    defaultConverter.addConverter(new TodoToTodoDtoConverter());
    defaultConverter.addConverter(new TodoDtoToTodoResponseConverter());
    conversionService = defaultConverter;
  }

  @Test
  void convert_todoDtoToTodo_allFieldsMapped() {
    var dto = new TodoDto(1L, "content", true, "clientKey", 10L, "ID20");

    var todo = conversionService.convert(dto, Todo.class);

    assertThat(todo).isNotNull();
    assertThat(todo.getId()).isEqualTo(1L);
    assertThat(todo.getContent()).isEqualTo("content");
    assertThat(todo.getIsCompleted()).isTrue();
    assertThat(todo.getClientKey()).isEqualTo("clientKey");
    assertThat(todo.getIssueId()).isEqualTo(10L);
    assertThat(todo.getAccountId()).isEqualTo("ID20");
    assertThat(todo).hasNoNullFieldsOrProperties();
  }

  @Test
  void convert_todoToTodoDto_allFieldsMapped() {
    var todo = new Todo();
    todo.setId(1L);
    todo.setContent("another content");
    todo.setIsCompleted(false);
    todo.setClientKey("anotherClientKey");
    todo.setIssueId(10L);
    todo.setAccountId("ID20");

    var dto = conversionService.convert(todo, TodoDto.class);

    assertThat(dto).isNotNull();
    assertThat(dto.id()).isEqualTo(1L);
    assertThat(dto.content()).isEqualTo("another content");
    assertThat(dto.isCompleted()).isFalse();
    assertThat(dto.clientKey()).isEqualTo("anotherClientKey");
    assertThat(dto.issueId()).isEqualTo(10L);
    assertThat(dto.accountId()).isEqualTo("ID20");
    assertThat(dto).hasNoNullFieldsOrProperties();
  }

  @Test
  void convert_todoDtoToTodoResponse_allFieldsMapped() {
    var dto = new TodoDto(1L, "response content", true, "responseClientKey", 10L, "ID20");

    var response = conversionService.convert(dto, TodoResponse.class);

    assertThat(response).isNotNull();
    assertThat(response.id()).isEqualTo(1L);
    assertThat(response.content()).isEqualTo("response content");
    assertThat(response.isCompleted()).isTrue();
    assertThat(response).hasNoNullFieldsOrProperties();
  }
}
