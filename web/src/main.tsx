import './zodConfig'
import './index.css'
import { QueryClientProvider } from '@tanstack/react-query'
import { RouterProvider } from '@tanstack/react-router'
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { followSession } from './app/followSession'
import { createAppRouter } from './app/router'
import { createQueryClient } from './core/api/queryClient'
import { language } from './core/texts'

document.documentElement.lang = language

const queryClient = createQueryClient()
const router = createAppRouter(queryClient)
followSession(router, queryClient)

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
    </QueryClientProvider>
  </StrictMode>,
)
