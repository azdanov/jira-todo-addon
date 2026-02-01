package dev.azdanov.todo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories
public class TodoApplication {

  public static void main(String[] args) {
    new SpringApplication(TodoApplication.class).run(args);
  }
}
