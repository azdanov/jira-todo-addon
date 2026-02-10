import { Box, Inline, Text } from "@atlaskit/primitives/compiled";
import ProgressBar from "@atlaskit/progress-bar";
import { token } from "@atlaskit/tokens";
import type { Todo } from "../api/types";

interface TodoProgressProps {
  todos: Todo[];
}

export function TodoProgress({ todos }: TodoProgressProps) {
  const total = todos.length;
  const completed = todos.filter((t) => t.isCompleted).length;
  const progressValue = total === 0 ? 0 : completed / total;

  return (
    <Box
      style={{
        paddingTop: token("space.100"),
        paddingBottom: token("space.0"),
      }}
    >
      <Inline alignBlock="center" grow="fill">
        <Box style={{ width: "100%" }}>
          <ProgressBar
            ariaLabel={`Done: ${completed.toString()} of ${total.toString()} items`}
            value={progressValue}
          />
        </Box>
        <Box
          style={{
            width: token("space.400"),
            textAlign: "right",
          }}
        >
          <Text>
            {completed}/{total}
          </Text>
        </Box>
      </Inline>
    </Box>
  );
}
