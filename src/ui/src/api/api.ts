import { QueryClient } from "@tanstack/react-query";
import * as z from "zod/mini";
import {
  ErrorResponseSchema,
  TodoSchema,
  type CreateTodoPayload,
  type Todo,
  type UpdateTodoPayload,
} from "./types";

export const queryClient = new QueryClient();

async function getAuthToken() {
  return import.meta.env.PROD ? await globalThis.AP.context.getToken() : null;
}

async function fetchWithAuth(
  url: string,
  options: RequestInit = {},
): Promise<unknown> {
  const token = await getAuthToken();
  const headers = new Headers(options.headers);

  if (token) {
    headers.set("Authorization", `JWT ${token}`);
  }

  if (!headers.has("Content-Type") && options.method !== "GET") {
    headers.set("Content-Type", "application/json");
  }

  const response = await fetch(url, { ...options, headers });

  if (response.status === 204) {
    return null;
  }

  const json: unknown = await response.json().catch((error: unknown) => {
    throw new Error(
      `Failed to parse response: ${error instanceof Error ? error.message : String(error)}`,
    );
  });

  if (!response.ok) {
    const errorData = ErrorResponseSchema.parse(json);
    throw new Error(
      errorData.message ??
        `Request failed with code ${errorData.code ?? response.status.toString()}`,
    );
  }

  return json;
}

export const api = {
  getAll: async (): Promise<Todo[]> => {
    const data = await fetchWithAuth("/api/todos");
    const result = z.array(TodoSchema).safeParse(data);
    if (!result.success) {
      throw new Error("Invalid response format");
    }
    return result.data;
  },

  create: async (payload: CreateTodoPayload): Promise<Todo> => {
    const data = await fetchWithAuth("/api/todos", {
      method: "POST",
      body: JSON.stringify(payload),
    });
    const result = TodoSchema.safeParse(data);
    if (!result.success) {
      throw new Error("Invalid response format");
    }
    return result.data;
  },

  update: async ({
    id,
    payload,
  }: {
    id: number;
    payload: UpdateTodoPayload;
  }): Promise<Todo> => {
    const data = await fetchWithAuth(`/api/todos/${id.toString()}`, {
      method: "PUT",
      body: JSON.stringify(payload),
    });
    const result = TodoSchema.safeParse(data);
    if (!result.success) {
      throw new Error("Invalid response format");
    }
    return result.data;
  },

  delete: async (id: number): Promise<void> => {
    await fetchWithAuth(`/api/todos/${id.toString()}`, {
      method: "DELETE",
    });
  },
};
