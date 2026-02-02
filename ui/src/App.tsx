import AppProvider from "@atlaskit/app-provider";
import Button from "@atlaskit/button/new";
import Heading from "@atlaskit/heading";
import { Stack, Text } from "@atlaskit/primitives/compiled";
import { useState } from "react";

function App() {
  const [count, setCount] = useState(0);

  return (
    <AppProvider defaultColorMode="auto">
      <Stack>
        <Heading size="medium">Vite + React</Heading>
        <div>
          <Button
            appearance="primary"
            onClick={() => {
              setCount((count) => count + 1);
            }}
          >
            count is {count}
          </Button>
        </div>
        <Text>
          Edit <Text weight="semibold">src/App.tsx</Text> and save to test HMR
        </Text>
      </Stack>
    </AppProvider>
  );
}

export default App;
