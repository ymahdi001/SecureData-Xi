import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

const targetUrl = process.env.BACKEND_URL || 'http://localhost:8080';

export default defineConfig({
  plugins: [react()],
  test: {
    globals: true,
    environment: 'jsdom',
    setupFiles: './src/setupTests.ts',
  },
  server: {
    host: true,
    proxy: {
      '/api': {
        target: targetUrl,
        changeOrigin: true,
        secure: false,
      },
      '/hubr': {
        target: targetUrl,
        changeOrigin: true,
        secure: false,
      },
    },
  },
})