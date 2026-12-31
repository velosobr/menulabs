import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'
import { contentSecurityPolicy } from './vite.config.ts'

export default defineConfig({
  root: 'catalog',
  plugins: [react(), tailwindcss()],
  resolve: { tsconfigPaths: true },
  build: { outDir: '../dist-catalog', emptyOutDir: true },
  server: { port: 5174, strictPort: true, fs: { allow: ['..', '../../design'] } },
  preview: { headers: { 'Content-Security-Policy': contentSecurityPolicy } },
})
