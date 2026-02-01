--liquibase formatted sql

--changeset azdanov:001
CREATE TABLE todo_items
(
  id           BIGSERIAL PRIMARY KEY,
  client_key   TEXT    NOT NULL, -- Tenant ID
  issue_id     BIGINT  NOT NULL, -- Issue ID
  account_id   TEXT    NOT NULL, -- User ID
  content      TEXT    NOT NULL,
  is_completed BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_todo_items_lookup
  ON todo_items (client_key, issue_id, account_id);
