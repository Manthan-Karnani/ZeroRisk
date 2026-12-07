import { existsSync } from "node:fs";
import { fileURLToPath } from "node:url";
import { defineConfig } from "vite";
import tailwindcss from "@tailwindcss/vite";

// The real color palette (src/styles/theme.css) is private and git-ignored.
// Without it, fall back to the public placeholder palette so the app still runs.
const stylesDir = fileURLToPath(new URL("./src/styles/", import.meta.url));
const themeFile = existsSync(`${stylesDir}theme.css`) ? "theme.css" : "theme.example.css";

export default defineConfig({
  plugins: [tailwindcss()],
  resolve: {
    alias: {
      "@theme": `${stylesDir}${themeFile}`,
    },
  },
  // Pages: sign in (index.html), and the signed-in pages home.html and news.html.
  build: {
    rolldownOptions: {
      input: {
        main: fileURLToPath(new URL("./index.html", import.meta.url)),
        home: fileURLToPath(new URL("./home.html", import.meta.url)),
        news: fileURLToPath(new URL("./news.html", import.meta.url)),
      },
    },
  },
  server: {
    port: 5173,
    // Any request to /api/... is forwarded to the Spring Boot backend.
    // This way the browser talks to a single address and we avoid CORS setup.
    proxy: {
      "/api": "http://localhost:8080",
    },
  },
});
