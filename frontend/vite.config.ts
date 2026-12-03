import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// The browser only ever talks to http://localhost:5173 (one origin: no CORS, cookies and CSRF just work).
// Everything that is not a static file is proxied to the gateway. The Host header is kept
// (changeOrigin is false), so the OAuth redirect URI is http://localhost:5173/login/oauth2/code/idp.
const gateway = "http://localhost:8080";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      "/api": gateway,
      "/oauth2": gateway,
      "/login": gateway,
      "/logout": gateway,
    },
  },
});
