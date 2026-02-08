import { delay, http, HttpResponse } from "msw";

const ENABLE_RANDOM_ERRORS = false;

const maybeErrorResponse = (probability = 0.2) => {
  // eslint-disable-next-line @typescript-eslint/no-unnecessary-condition
  if (!ENABLE_RANDOM_ERRORS || Math.random() >= probability) return null;

  const statuses = [404, 500, 401];
  const status = statuses[Math.floor(Math.random() * statuses.length)];

  const errorBodies: Record<number, object> = {
    401: {
      status: 401,
      error: "Unauthorized",
      message: null,
      timeStamp: new Date().toString(),
      trace: null,
    },
    500: {
      status: 500,
      code: "ILLEGAL_STATE",
    },
    404: {
      status: 404,
      code: "NOT_FOUND",
      message: "The requested resource was not found",
    },
  };

  const body = errorBodies[status];

  return HttpResponse.json(body, { status });
};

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
  http.get("/api/todos", async () => {
    await delay();

    const errorResponse = maybeErrorResponse();
    if (errorResponse) return errorResponse;

    return HttpResponse.json(todos);
  }),

  http.get("/api/todos/:id", async ({ params }) => {
    await delay();

    const errorResponse = maybeErrorResponse();
    if (errorResponse) return errorResponse;

    const id = Number(params.id);
    const todo = todos.find((t) => t.id === id);

    if (!todo) {
      return new HttpResponse(null, { status: 404 });
    }
    return HttpResponse.json(todo);
  }),

  http.post("/api/todos", async ({ request }) => {
    await delay();

    const errorResponse = maybeErrorResponse();
    if (errorResponse) return errorResponse;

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
    await delay();

    const errorResponse = maybeErrorResponse();
    if (errorResponse) return errorResponse;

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

  http.delete("/api/todos/:id", async ({ params }) => {
    await delay();

    const errorResponse = maybeErrorResponse();
    if (errorResponse) return errorResponse;

    const id = Number(params.id);
    todos = todos.filter((t) => t.id !== id);

    return new HttpResponse(null, { status: 204 });
  }),
];
