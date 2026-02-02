// @ts-expect-error no types for vite/modulepreload-polyfill
import "vite/modulepreload-polyfill";
import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import App from "./App.tsx";
import "@atlaskit/css-reset";

const root = document.getElementById("root");
if (!root) {
  throw new Error("Failed to find the #root element");
}

createRoot(root).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
