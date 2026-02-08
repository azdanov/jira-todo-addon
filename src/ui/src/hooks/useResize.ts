import { useLayoutEffect } from "react";
import type { Todo } from "../api/types";

export function useIframeResize(
  todos: Todo[],
  createStatus: string,
  deleteStatus: string,
) {
  useLayoutEffect(() => {
    if (import.meta.env.PROD) {
      const shouldResizeToContent = todos.length <= 5;
      if (shouldResizeToContent) {
        globalThis.AP.resize();
      } else {
        // TODO: Find a better way to determine the height of fixed content.
        globalThis.AP.resize("100%", "285px");
      }
    }
  }, [todos, createStatus, deleteStatus]);
}
