import { existsSync } from "node:fs";
import { fileURLToPath } from "node:url";
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";

// The real color palette (src/styles/theme.css) is private and git-ignored.
// Without it, fall back to the public placeholder palette so the app still runs.
const stylesDir = fileURLToPath(new URL("./src/styles/", import.meta.url));
const themeFile = existsSync(`${stylesDir}theme.css`) ? "theme.css" : "theme.example.css";

export default defineConfig({
  plugins: [react(), tailwindcss()],
  resolve: {
    alias: {
      "@theme": `${stylesDir}${themeFile}`,
    },
  },
  // Single-page app: index.html is the only page and React Router picks the screen from the URL
  // (/, /home, /news). The dev server and `vite preview` answer every page address with
  // index.html, so refreshing on /home or /news works too.
  server: {
    port: 5173,
    // Any request to /api/... is forwarded to the Spring Boot backend.
    // This way the browser talks to a single address and we avoid CORS setup.
    proxy: {
      "/api": "http://localhost:8080",
    },
  },
});
