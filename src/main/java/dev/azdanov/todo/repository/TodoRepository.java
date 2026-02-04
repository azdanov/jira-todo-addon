package dev.azdanov.todo.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;

public interface TodoRepository extends CrudRepository<Todo, Long> {
  List<Todo> findByClientKeyAndIssueIdAndAccountId(
      String clientKey, Long issueId, String accountId, Sort sort);

  Optional<Todo> findByIdAndClientKeyAndIssueIdAndAccountId(
      Long id, String clientKey, Long issueId, String accountId);

  void deleteByIdAndClientKeyAndIssueIdAndAccountId(
      Long id, String clientKey, Long issueId, String accountId);
}
