import tailwindcss from '@tailwindcss/vite'
import { tanstackRouter } from '@tanstack/router-plugin/vite'
import react from '@vitejs/plugin-react'
import { msw } from 'msw/vite'
import { defineConfig } from 'vitest/config'

const proxy = {
  '/api': { target: `http://127.0.0.1:${process.env.MENULABS_BFF_PORT ?? 8081}`, changeOrigin: false },
}

const contentSecurityPolicy = [
  "default-src 'self'",
  "img-src 'self' data:",
  "object-src 'none'",
  "base-uri 'none'",
  "form-action 'self'",
  "frame-ancestors 'none'",
].join('; ')

export default defineConfig({
  plugins: [
    tanstackRouter({
      target: 'react',
      routesDirectory: 'src/app/routes',
      generatedRouteTree: 'src/app/routeTree.gen.ts',
      autoCodeSplitting: true,
    }),
    react(),
    tailwindcss(),
    msw(),
  ],
  resolve: { tsconfigPaths: true },
  server: { port: 5173, strictPort: true, proxy, fs: { allow: ['.', '../design', '../api-contract'] } },
  preview: { port: 4173, strictPort: true, proxy, headers: { 'Content-Security-Policy': contentSecurityPolicy } },
  test: {
    environment: 'jsdom',
    include: ['src/**/*.test.{ts,tsx}', 'boundaries.test.ts'],
    setupFiles: 'src/testSetup.ts',
  },
})
