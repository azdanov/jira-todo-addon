import { useLayoutEffect } from "react";
import type { Todo } from "../api/types";

export function useIframeResize(todos: Todo[], status: string) {
  useLayoutEffect(() => {
    if (import.meta.env.PROD) {
      const shouldResizeToContent = todos.length <= 5;
      if (shouldResizeToContent) {
        globalThis.AP.resize();
      }
    }
  }, [todos, status]);
}
