import { Stack } from "@atlaskit/primitives/compiled";
import { token } from "@atlaskit/tokens";
import { useIframeResize } from "../hooks/useResize";
import { useTodos } from "../hooks/useTodos";
import { CreateTodoForm } from "./CreateTodoForm";
import { ErrorFlags } from "./ErrorFlags";
import { TodoList } from "./TodoList";
import { TodoProgress } from "./TodoProgress";

// Includes the progress bar, create form, and list of items.
const MAX_HEIGHT = 285;

export function TodoPanel() {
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

  useIframeResize(todos, deleteStatus);

  return (
    <div
      className="ac-content"
      style={{ maxHeight: MAX_HEIGHT, padding: token("space.050") }}
    >
      <Stack space="space.100">
        <TodoProgress todos={todos} />

        <CreateTodoForm
          onCreate={(content) => {
            createTodo({ content });
          }}
          isLoading={createStatus === "pending"}
        />

        <TodoList
          todos={todos}
          onUpdate={(id, content, isCompleted) => {
            updateTodo({
              id,
              payload: { content, isCompleted },
            });
          }}
          onDelete={deleteTodo}
        />
      </Stack>

      <ErrorFlags flags={errors} onDismiss={dismissError} />
    </div>
  );
}
