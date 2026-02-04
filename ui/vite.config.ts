import fs from "node:fs";
import { createRequire } from "node:module";
import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";

// TODO: Replace after issue fixed https://github.com/atlassian-labs/compiled/issues/1859
const require = createRequire(import.meta.url);
const { compiled } =
  require("@compiled/vite-plugin") as typeof import("@compiled/vite-plugin");

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    compiled(),
    react(),
    {
      name: "exclude-msw",
      resolveId(source) {
        return source === "virtual-module" ? source : null;
      },
      renderStart() {
        const path = "./dist/mockServiceWorker.js";
        fs.rm(path, () => {
          console.log(`Deleted ${path}`);
        });
      },
    },
    {
      // Necessary for https://github.com/wimdeblauwe/vite-spring-boot/blob/1.x plugin to work.
      name: "fixManifestPrefix",
      closeBundle: () => {
        const path = "./dist/.vite/manifest.json";
        const manifest = JSON.parse(fs.readFileSync(path).toString()) as Record<
          string,
          unknown
        >;
        const newManifest: Record<string, unknown> = {};

        for (const key in manifest) {
          const entry = manifest[key];
          const prefix = `src/`;

          const newKey = key.startsWith(prefix)
            ? `assets/${key.replace(prefix, "")}`
            : `assets/${key}`;
          newManifest[newKey] = entry;
        }

        fs.writeFileSync(path, JSON.stringify(newManifest, null, 2));
      },
    },
  ],
  build: {
    manifest: true,
    rollupOptions: {
      input: [`./src/main.tsx`],
    },
    cssCodeSplit: false,
  },
});
