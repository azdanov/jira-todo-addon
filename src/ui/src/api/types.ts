import * as z from "zod/mini";

export const TodoSchema = z.object({
  id: z.number(),
  content: z.string(),
  isCompleted: z.boolean(),
});

export const CreateTodoSchema = z.object({
  content: z.string(),
});

export const UpdateTodoSchema = z.object({
  content: z.optional(z.string()),
  isCompleted: z.optional(z.boolean()),
});

export const ErrorResponseSchema = z.looseObject({
  code: z.nullish(z.string()),
  message: z.nullish(z.string()),
});

export type Todo = z.infer<typeof TodoSchema>;
export type CreateTodoPayload = z.infer<typeof CreateTodoSchema>;
export type UpdateTodoPayload = z.infer<typeof UpdateTodoSchema>;
