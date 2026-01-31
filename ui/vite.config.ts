import { createRequire } from "node:module";
import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";

// TODO: Replace after issue fixed https://github.com/atlassian-labs/compiled/issues/1859
const require = createRequire(import.meta.url);
const { compiled } =
  require("@compiled/vite-plugin") as typeof import("@compiled/vite-plugin");

// https://vite.dev/config/
export default defineConfig({
  plugins: [compiled(), react()],
});
