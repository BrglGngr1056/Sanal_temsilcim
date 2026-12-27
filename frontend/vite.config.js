import { defineConfig } from 'vite'

const target = 'http://localhost:8080'
const proxy = {
  '/api': { target, changeOrigin: true },
  '/ws-notifications': { target, changeOrigin: true, ws: true, rewriteWsOrigin: true },
}
export default defineConfig({
  server: { proxy, port: 5173, strictPort: true },
  preview: { proxy },
})
