import Form, { Field } from "@atlaskit/form";
import Textfield from "@atlaskit/textfield";
import type { CreateTodoPayload } from "../api/types";

interface CreateTodoFormProps {
  onCreate: (content: string) => void;
  isLoading: boolean;
}

export function CreateTodoForm({ onCreate, isLoading }: CreateTodoFormProps) {
  return (
    <Form<CreateTodoPayload>
      onSubmit={({ content }, formApi) => {
        onCreate(content);
        formApi.reset();
      }}
      name="createTodo"
    >
      <Field
        name="content"
        defaultValue=""
        isRequired
        validate={(value) => {
          if (!value) return "This field is required";
          if (value.length > 255)
            return "Content must be less than 255 characters";
          return undefined;
        }}
        component={({ fieldProps }) => (
          // eslint-disable-next-line @atlaskit/design-system/no-placeholder
          <Textfield
            {...fieldProps}
            isDisabled={isLoading}
            placeholder="Add a new task"
          />
        )}
      />
    </Form>
  );
}
