import path from "path"
import {reactRouter} from "@react-router/dev/vite"
import {defineConfig} from 'vite'

// https://vite.dev/config/
export default defineConfig({
  devtools: {
    // Remove this `apply` property to enable devtools for build as well
    apply: 'serve',
  },
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      "/api": "http://localhost:8080",
      "/login": "http://localhost:8080",
      "/oauth2": "http://localhost:8080",
    },
  },
  plugins: [reactRouter()],
  resolve: {
    alias: {
      "@": path.resolve(import.meta.dirname, "./src"),
    },
  },
})
