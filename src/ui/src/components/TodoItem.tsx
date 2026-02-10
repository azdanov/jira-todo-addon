import { ButtonGroup } from "@atlaskit/button";
import { IconButton } from "@atlaskit/button/new";
import { Checkbox } from "@atlaskit/checkbox";
import Form, { Field } from "@atlaskit/form";
import DeleteIcon from "@atlaskit/icon/core/delete";
import EditIcon from "@atlaskit/icon/core/edit";
import { Box, Inline } from "@atlaskit/primitives/compiled";
import Textfield from "@atlaskit/textfield";
import { token } from "@atlaskit/tokens";
import { useState } from "react";
import type { Todo } from "../api/types";

interface TodoItemProps {
  todo: Todo;
  onUpdate: (id: number, content?: string, isCompleted?: boolean) => void;
  onDelete: (id: number) => void;
}

export function TodoItem({ todo, onUpdate, onDelete }: TodoItemProps) {
  const [isEditing, setIsEditing] = useState(false);

  const handleSubmitEdit = (formData: { content: string }) => {
    if (formData.content && formData.content.trim() !== "") {
      onUpdate(todo.id, formData.content, todo.isCompleted);
      setIsEditing(false);
    }
  };

  return (
    <Inline alignBlock="start" grow="fill" spread="space-between">
      <Box style={{ position: "relative", width: "100%" }}>
        <TodoItemCheckbox
          todo={todo}
          isEditing={isEditing}
          onToggle={() => {
            onUpdate(todo.id, todo.content, !todo.isCompleted);
          }}
        />
        {isEditing && (
          <TodoItemEditForm
            id={todo.id}
            defaultValue={todo.content}
            onSubmit={handleSubmitEdit}
          />
        )}
      </Box>
      <TodoItemActions
        isEditing={isEditing}
        onEditToggle={() => {
          setIsEditing((prev) => !prev);
        }}
        onDelete={() => {
          onDelete(todo.id);
        }}
      />
    </Inline>
  );
}

interface TodoItemCheckboxProps {
  todo: Todo;
  isEditing: boolean;
  onToggle: () => void;
}

function TodoItemCheckbox({
  todo,
  isEditing,
  onToggle,
}: TodoItemCheckboxProps) {
  return (
    <Checkbox
      isChecked={todo.isCompleted}
      label={
        isEditing ? undefined : (
          <span
            style={{
              textDecorationLine: todo.isCompleted ? "line-through" : "none",
            }}
          >
            {todo.content}
          </span>
        )
      }
      onChange={onToggle}
    />
  );
}

interface TodoItemEditFormProps {
  id: number;
  defaultValue: string;
  onSubmit: (data: { content: string }) => void;
}

export function TodoItemEditForm({
  id,
  defaultValue,
  onSubmit,
}: TodoItemEditFormProps) {
  return (
    <Box
      style={{
        position: "absolute",
        top: token("space.negative.150"),
        left: token("space.300"),
        width: "100%",
        paddingRight: token("space.400"),
        zIndex: 1,
      }}
    >
      <Form<{ content: string }>
        onSubmit={onSubmit}
        name={`updateTodo-${id.toString()}`}
      >
        <Field
          name="content"
          defaultValue={defaultValue}
          isRequired
          component={({ fieldProps }) => (
            // eslint-disable-next-line @atlaskit/design-system/no-placeholder
            <Textfield
              {...fieldProps}
              isCompact
              autoFocus
              placeholder="Edit task"
              onBlur={(e) => {
                e.target.form?.requestSubmit();
              }}
            />
          )}
        ></Field>
      </Form>
    </Box>
  );
}

interface TodoItemActionsProps {
  isEditing: boolean;
  onEditToggle: () => void;
  onDelete: () => void;
}

function TodoItemActions({
  isEditing,
  onEditToggle,
  onDelete,
}: TodoItemActionsProps) {
  return (
    <Box style={{ marginTop: token("space.negative.050") }}>
      <ButtonGroup label="Actions">
        <IconButton
          label={isEditing ? "Cancel edit" : "Edit todo"}
          appearance="subtle"
          icon={EditIcon}
          onClick={onEditToggle}
        />
        <IconButton
          label="Delete todo"
          appearance="subtle"
          icon={DeleteIcon}
          onClick={onDelete}
        />
      </ButtonGroup>
    </Box>
  );
}
