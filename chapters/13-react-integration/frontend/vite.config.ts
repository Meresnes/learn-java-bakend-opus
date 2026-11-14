/// <reference types="vitest/config" />
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import { fileURLToPath } from 'node:url';

// Твой код — в ../exercises/frontend/src. С режимом solutions (npm run test:solutions) — эталон.
export default defineConfig(({ mode }) => {
  const root = mode === 'solutions' ? '../solutions/frontend/src' : '../exercises/frontend/src';
  return {
    plugins: [react()],
    resolve: {
      alias: { '@app': fileURLToPath(new URL(root, import.meta.url)) },
    },
    server: {
      port: 5173,
      // Запросы на /api dev-сервер Vite пересылает бэкенду: для браузера это один источник, CORS не нужен.
      proxy: { '/api': 'http://localhost:8080' },
    },
    test: {
      environment: 'jsdom',
      include: ['tests/**/*.test.{ts,tsx}'],
      // Шаги по порядку, как в остальных главах.
      sequence: { shuffle: false },
      env: { COURSE_APP_ROOT: fileURLToPath(new URL(root, import.meta.url)) },
    },
  };
});
