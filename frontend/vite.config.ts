import { defineConfig } from "vite";
import tailwindcss from "@tailwindcss/vite";

export default defineConfig({
  plugins: [tailwindcss()],
  server: {
    port: 5173,
    // Any request to /api/... is forwarded to the Spring Boot backend.
    // This way the browser talks to a single address and we avoid CORS setup.
    proxy: {
      "/api": "http://localhost:8080",
    },
  },
});
