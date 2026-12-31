import type { ReactNode } from 'react'
import { Logo } from '@/core/ui/Logo'

export function ProvisionalShell({ action, children }: { action?: ReactNode; children: ReactNode }) {
  return (
    <div className="flex min-h-dvh flex-col">
      <header className="flex min-h-[69px] flex-wrap items-center justify-between gap-2 border-b border-border-divider bg-surface-raised px-4 py-3">
        <Logo />
        {action}
      </header>
      <main className="flex flex-1 flex-col px-4 py-5">{children}</main>
    </div>
  )
}
