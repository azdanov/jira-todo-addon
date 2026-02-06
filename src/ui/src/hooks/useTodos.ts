import {
  queryOptions,
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query";
import { api } from "../api/api";
import type { Todo } from "../api/types";

const todoListOptions = queryOptions({
  queryKey: ["todos"],
  queryFn: api.getAll,
  initialData: [],
});

export function useTodos() {
  const queryClient = useQueryClient();
  const { data: todos } = useQuery(todoListOptions);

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
      console.error("Error creating todo:", error);
      if (context?.previousTodos) {
        queryClient.setQueryData(
          todoListOptions.queryKey,
          context.previousTodos,
        );
      }
    },
    onSettled: () => queryClient.invalidateQueries(todoListOptions),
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
      console.error("Error updating todo:", error);
      if (context?.previousTodos) {
        queryClient.setQueryData(
          todoListOptions.queryKey,
          context.previousTodos,
        );
      }
    },
    onSettled: () => queryClient.invalidateQueries(todoListOptions),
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
      console.error("Error deleting todo:", error);
      if (context?.previousTodos) {
        queryClient.setQueryData(
          todoListOptions.queryKey,
          context.previousTodos,
        );
      }
    },
    onSettled: () => queryClient.invalidateQueries(todoListOptions),
  });

  return {
    todos,
    createTodo: createMutation.mutate,
    createStatus: createMutation.status,
    updateTodo: updateMutation.mutate,
    updateStatus: updateMutation.status,
    deleteTodo: deleteMutation.mutate,
    deleteStatus: deleteMutation.status,
  };
}
