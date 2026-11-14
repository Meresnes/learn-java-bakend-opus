import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // В разработке запросы /api идут на бэкенд через dev-сервер: CORS не нужен.
    proxy: { '/api': 'http://localhost:8080' },
  },
});
