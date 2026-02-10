package dev.azdanov.todo.config;

import dev.azdanov.todo.config.converter.TodoDtoToTodoConverter;
import dev.azdanov.todo.config.converter.TodoDtoToTodoResponseConverter;
import dev.azdanov.todo.config.converter.TodoToTodoDtoConverter;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

  @Override
  public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
    resolvers.add(new JiraContextArgumentResolver());
  }

  @Override
  public void addFormatters(FormatterRegistry registry) {
    registry.addConverter(new TodoDtoToTodoConverter());
    registry.addConverter(new TodoToTodoDtoConverter());
    registry.addConverter(new TodoDtoToTodoResponseConverter());
  }
}
