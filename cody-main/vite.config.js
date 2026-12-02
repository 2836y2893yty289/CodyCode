import { fileURLToPath } from "node:url";
import { tanstackStart } from "@tanstack/react-start/plugin/vite";
import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";

export default defineConfig({
  resolve: { alias: { "@": fileURLToPath(new URL("./src", import.meta.url)) } },
  // TanStack Start's own packages must not be pre-bundled for the browser.
  optimizeDeps: {
    exclude: [
      "@tanstack/react-start",
      "@tanstack/start-client-core",
      "@tanstack/start-server-core",
      "@tanstack/start-storage-context",
    ],
  },
  plugins: [tanstackStart({ srcDirectory: "src" }), react()],
});