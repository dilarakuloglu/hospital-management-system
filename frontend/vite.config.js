import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig(({ command }) => ({
  plugins: [react()],
  // Yayında React, Spring Boot'un içinden /randevu/ adresinde açılır; geliştirmede kök adreste
  base: command === 'build' ? '/randevu/' : '/',
  build: {
    // "npm run build" çıktısı doğrudan Spring'in static klasörüne gider, böylece tek .jar olur
    outDir: '../backend/src/main/resources/static/randevu',
    emptyOutDir: true,
  },
  server: {
    port: 5173,
    // Geliştirme sırasında "/api" ile başlayan istekleri Spring Boot'a (8080) iletir.
    // Böylece tarayıcı tek adresle (5173) konuştuğunu sanır ve CORS hatası oluşmaz.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
}))
