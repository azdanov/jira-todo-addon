import fs from "node:fs";
import { createRequire } from "node:module";
import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";

// TODO: Replace after issue fixed https://github.com/atlassian-labs/compiled/issues/1859
const require = createRequire(import.meta.url);
const { compiled } =
  require("@compiled/vite-plugin") as typeof import("@compiled/vite-plugin");

const ASSETS_DIR = "assets";
const SRC_DIR = "src";

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    compiled(),
    react(),
    {
      name: "postbuild",
      // Necessary for https://github.com/wimdeblauwe/vite-spring-boot/blob/1.x plugin to work.
      closeBundle: function fixManifestPrefix() {
        const path = "./dist/.vite/manifest.json";
        const manifest = JSON.parse(fs.readFileSync(path).toString()) as Record<
          string,
          unknown
        >;
        const newManifest: Record<string, unknown> = {};

        for (const key in manifest) {
          const entry = manifest[key];
          const prefix = `${SRC_DIR}/`;

          const newKey = key.startsWith(prefix)
            ? `${ASSETS_DIR}/${key.replace(prefix, "")}`
            : `${ASSETS_DIR}/${key}`;
          newManifest[newKey] = entry;
        }

        fs.writeFileSync(path, JSON.stringify(newManifest, null, 2));
      },
    },
  ],
  build: {
    assetsDir: ASSETS_DIR,
    manifest: true,
    rollupOptions: {
      input: [`./${SRC_DIR}/main.tsx`],
    },
    cssCodeSplit: false,
  },
});
