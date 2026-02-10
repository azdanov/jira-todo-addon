import {
  queryOptions,
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query";
import { useCallback, useEffect, useState } from "react";
import { api } from "../api/api";
import type { Todo } from "../api/types";
import type { ErrorFlag } from "../components/ErrorFlags";

const todoListOptions = queryOptions({
  queryKey: ["todos"],
  queryFn: api.getAll,
  initialData: [],
});

let nextErrorId = 0;

export function useTodos() {
  const queryClient = useQueryClient();
  const { data: todos, isError, error } = useQuery(todoListOptions);
  const [errors, setErrors] = useState<ErrorFlag[]>([]);

  const addError = useCallback((title: string, error: unknown) => {
    const description =
      error instanceof Error ? error.message : "An unexpected error occurred";
    setErrors((current) => [
      { id: nextErrorId++, title, description },
      ...current,
    ]);
  }, []);

  const dismissError = useCallback((id: number) => {
    setErrors((current) => current.filter((flag) => flag.id !== id));
  }, []);

  useEffect(() => {
    if (isError) {
      addError("Failed to load tasks", error);
    }
  }, [isError, error, addError]);

  const invalidateTodos = useCallback(
    () => queryClient.invalidateQueries(todoListOptions),
    [queryClient],
  );

  const createMutation = useMutation({
    mutationFn: api.create,
    onMutate: async (createdTodo) => {
      await queryClient.cancelQueries(todoListOptions);

      const previousTodos = queryClient.getQueryData(todoListOptions.queryKey);

      if (previousTodos) {
        queryClient.setQueryData(todoListOptions.queryKey, [
          ...previousTodos,
          {
            id: Math.max(0, ...previousTodos.map((t) => t.id)) + 1,
            content: createdTodo.content,
            isCompleted: false,
          } satisfies Todo,
        ]);
      }

      return { previousTodos };
    },
    onError: (error, _variables, context) => {
      addError("Failed to create task", error);
      if (context?.previousTodos) {
        queryClient.setQueryData(
          todoListOptions.queryKey,
          context.previousTodos,
        );
      }
    },
    onSettled: invalidateTodos,
  });

  const updateMutation = useMutation({
    mutationFn: api.update,
    onMutate: async (updatedTodo) => {
      await queryClient.cancelQueries(todoListOptions);

      const previousTodos = queryClient.getQueryData(todoListOptions.queryKey);

      if (previousTodos) {
        queryClient.setQueryData(
          todoListOptions.queryKey,
          previousTodos.map((t) =>
            t.id === updatedTodo.id ? { ...t, ...updatedTodo.payload } : t,
          ),
        );
      }

      return { previousTodos };
    },
    onError: (error, _variables, context) => {
      addError("Failed to update task", error);
      if (context?.previousTodos) {
        queryClient.setQueryData(
          todoListOptions.queryKey,
          context.previousTodos,
        );
      }
    },
    onSettled: invalidateTodos,
  });

  const deleteMutation = useMutation({
    mutationFn: api.delete,
    onMutate: async (deletedTodoId) => {
      await queryClient.cancelQueries(todoListOptions);

      const previousTodos = queryClient.getQueryData(todoListOptions.queryKey);

      if (previousTodos) {
        queryClient.setQueryData(
          todoListOptions.queryKey,
          previousTodos.filter((t) => t.id !== deletedTodoId),
        );
      }

      return { previousTodos };
    },
    onError: (error, _variables, context) => {
      addError("Failed to delete task", error);
      if (context?.previousTodos) {
        queryClient.setQueryData(
          todoListOptions.queryKey,
          context.previousTodos,
        );
      }
    },
    onSettled: invalidateTodos,
  });

  return {
    todos,
    errors,
    dismissError,
    createTodo: createMutation.mutate,
    createStatus: createMutation.status,
    updateTodo: updateMutation.mutate,
    updateStatus: updateMutation.status,
    deleteTodo: deleteMutation.mutate,
    deleteStatus: deleteMutation.status,
  };
}
