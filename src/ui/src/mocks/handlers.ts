import { http, HttpResponse } from "msw";

let todos = [
  {
    id: 1,
    content: "Finish the project",
    isCompleted: false,
  },
  {
    id: 2,
    content: "Review pull requests",
    isCompleted: true,
  },
  {
    id: 3,
    content: "Update documentation",
    isCompleted: false,
  },
  { id: 4, content: "Plan the next sprint", isCompleted: true },
];

export const handlers = [
  http.get("/api/todos", () => {
    return HttpResponse.json(todos);
  }),

  http.get("/api/todos/:id", ({ params }) => {
    const id = Number(params.id);
    const todo = todos.find((t) => t.id === id);
    if (!todo) {
      return new HttpResponse(null, { status: 404 });
    }
    return HttpResponse.json(todo);
  }),

  http.post("/api/todos", async ({ request }) => {
    const body = (await request.json()) as { content: string };
    const newTodo = {
      id: todos.length > 0 ? Math.max(...todos.map((t) => t.id)) + 1 : 1,
      content: body.content,
      isCompleted: false,
    };
    todos.push(newTodo);
    return HttpResponse.json(newTodo, { status: 201 });
  }),

  http.put("/api/todos/:id", async ({ params, request }) => {
    const id = Number(params.id);
    const body = (await request.json()) as {
      content: string;
      isCompleted: boolean;
    };
    const index = todos.findIndex((t) => t.id === id);

    if (index === -1) {
      return new HttpResponse(null, { status: 404 });
    }

    todos[index] = { ...todos[index], ...body };
    return HttpResponse.json(todos[index]);
  }),

  http.delete("/api/todos/:id", ({ params }) => {
    const id = Number(params.id);
    todos = todos.filter((t) => t.id !== id);
    return new HttpResponse(null, { status: 204 });
  }),
];
