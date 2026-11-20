import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // Geliştirme sırasında "/api" ile başlayan istekleri Spring Boot'a (8080) iletir.
    // Böylece tarayıcı tek adresle (5173) konuştuğunu sanır ve CORS hatası oluşmaz.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
