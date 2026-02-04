package dev.azdanov.todo.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "todo_items")
public class Todo {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "client_key", nullable = false)
  private String clientKey;

  @Column(name = "issue_id", nullable = false)
  private Long issueId;

  @Column(name = "account_id", nullable = false)
  private String accountId;

  @Column(nullable = false)
  private String content;

  @Column(name = "is_completed", nullable = false)
  private Boolean isCompleted = false;

  public Long getId() {
    return id;
  }

  public void setId(final Long id) {
    this.id = id;
  }

  public String getClientKey() {
    return clientKey;
  }

  public void setClientKey(String clientKey) {
    this.clientKey = clientKey;
  }

  public Long getIssueId() {
    return issueId;
  }

  public void setIssueId(Long issueId) {
    this.issueId = issueId;
  }

  public String getAccountId() {
    return accountId;
  }

  public void setAccountId(String accountId) {
    this.accountId = accountId;
  }

  public String getContent() {
    return content;
  }

  public void setContent(final String content) {
    this.content = content;
  }

  public Boolean getIsCompleted() {
    return isCompleted;
  }

  public void setIsCompleted(final Boolean isCompleted) {
    this.isCompleted = isCompleted;
  }
}
