import Form, { Field } from "@atlaskit/form";
import { Box } from "@atlaskit/primitives";
import Textfield from "@atlaskit/textfield";
import { token } from "@atlaskit/tokens";
import type { CreateTodoPayload } from "../api/types";

interface CreateTodoFormProps {
  onCreate: (content: string) => void;
  isLoading: boolean;
}

export function CreateTodoForm({ onCreate, isLoading }: CreateTodoFormProps) {
  return (
    <Box style={{ marginBottom: token("space.100") }}>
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
            if (value && value.length > 255) {
              return "Content must be less than 255 characters";
            }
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
    </Box>
  );
}
