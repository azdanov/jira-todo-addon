import { Stack, Text } from "@atlaskit/primitives/compiled";
import type { Todo } from "../api/types";
import { TodoItem } from "./TodoItem";

interface TodoListProps {
  todos: Todo[];
  onUpdate: (id: number, content?: string, isCompleted?: boolean) => void;
  onDelete: (id: number) => void;
}

export function TodoList({ todos, onUpdate, onDelete }: TodoListProps) {
  return (
    <Stack space="space.100">
      {todos.map((todo) => (
        <TodoItem
          key={todo.id}
          todo={todo}
          onUpdate={onUpdate}
          onDelete={onDelete}
        />
      ))}
      {todos.length === 0 && (
        <Text align="center" color="color.text.subtlest">
          No tasks yet. Add one above!
        </Text>
      )}
    </Stack>
  );
}
