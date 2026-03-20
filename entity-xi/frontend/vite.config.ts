import react from '@vitejs/plugin-react';
import { defineConfig } from 'vitest/config';

const targetUrl = process.env.BACKEND_URL || 'http://localhost:8080';

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  test: {
    globals: true,
    environment: 'jsdom',
    setupFiles: './src/setupTests.ts',
    exclude: ['tests/e2e/**', 'node_modules/**', 'dist/**'],
  },
  server: {
    proxy: {
      '/api': {
        target: targetUrl,
        changeOrigin: true,
        secure: false,
      }
    }
  }
})
