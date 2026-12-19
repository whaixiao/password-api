/* global process */
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

// https://vite.dev/config/
export default defineConfig({
  // En GitHub Pages la app vive en /password-api/; en local, en la raíz
  base: process.env.BASE_PATH ?? '/',
  plugins: [
    react(),
    tailwindcss(),
  ],
})
