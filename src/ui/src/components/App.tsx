import AppProvider from "@atlaskit/app-provider";
import { QueryClientProvider } from "@tanstack/react-query";
import { queryClient } from "../api/api";
import { TodoPanel } from "./TodoPanel";

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AppProvider defaultColorMode="auto">
        <TodoPanel />
      </AppProvider>
    </QueryClientProvider>
  );
}
