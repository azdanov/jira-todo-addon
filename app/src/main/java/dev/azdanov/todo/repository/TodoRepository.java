package dev.azdanov.todo.repository;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;

public interface TodoRepository extends CrudRepository<Todo, Long> {
  List<Todo> findByClientKeyAndIssueIdAndAccountId(
      String clientKey, Long issueId, String accountId, Sort sort);
}
