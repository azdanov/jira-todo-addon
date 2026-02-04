import AppProvider from "@atlaskit/app-provider";
import { QueryClientProvider } from "@tanstack/react-query";
import { queryClient } from "../api/api";
import { TodoChecklist } from "./TodoChecklist";

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <AppProvider defaultColorMode="auto">
        <TodoChecklist />
      </AppProvider>
    </QueryClientProvider>
  );
}
