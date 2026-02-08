import { Box, Inline, Stack, Text } from "@atlaskit/primitives/compiled";
import ProgressBar from "@atlaskit/progress-bar";
import { token } from "@atlaskit/tokens";
import { useLayoutEffect } from "react";
import { useTodos } from "../hooks/useTodos";
import { CreateTodoForm } from "./CreateTodoForm";
import { ErrorFlags } from "./ErrorFlags";
import { TodoItem } from "./TodoItem";

export function TodoChecklist() {
  const {
    todos,
    errors,
    dismissError,
    createTodo,
    createStatus,
    updateTodo,
    deleteTodo,
    deleteStatus,
  } = useTodos();

  useLayoutEffect(() => {
    if (import.meta.env.PROD) {
      const shouldResizeToContent = todos.length <= 5;
      if (shouldResizeToContent) {
        globalThis.AP.resize();
      } else {
        // TODO: Find a better way to determine the height of fixed content.
        globalThis.AP.resize("100%", "285px");
      }
    }
  }, [todos, createStatus, deleteStatus]);

  const total = todos.length;
  const completed = todos.filter((t) => t.isCompleted).length;
  const progressValue = total === 0 ? 0 : completed / total;

  return (
    <Box style={{ padding: token("space.050") }}>
      <Stack space="space.100">
        <Box
          style={{
            paddingTop: token("space.100"),
            paddingBottom: token("space.0"),
          }}
        >
          <Inline alignBlock="center" grow="fill">
            <Box style={{ width: "100%" }}>
              <ProgressBar
                ariaLabel={`Done: ${completed.toString()} of ${total.toString()} items`}
                value={progressValue}
              />
            </Box>
            <Box
              style={{
                width: token("space.400"),
                textAlign: "right",
              }}
            >
              <Text>
                {completed}/{total}
              </Text>
            </Box>
          </Inline>
        </Box>

        <Box style={{ marginBottom: token("space.100") }}>
          <CreateTodoForm
            onCreate={(content) => {
              createTodo({ content });
            }}
            isLoading={createStatus === "pending"}
          />
        </Box>

        <Stack space="space.100">
          {todos.map((todo) => (
            <TodoItem
              key={todo.id}
              todo={todo}
              onUpdate={(id, content, isCompleted) => {
                updateTodo({
                  id,
                  payload: { content, isCompleted },
                });
              }}
              onDelete={(id) => {
                deleteTodo(id);
              }}
            />
          ))}
          {todos.length === 0 && (
            <Text align="center" color="color.text.subtlest">
              No tasks yet. Add one above!
            </Text>
          )}
        </Stack>
      </Stack>

      <ErrorFlags flags={errors} onDismiss={dismissError} />
    </Box>
  );
}
