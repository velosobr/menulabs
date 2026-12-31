import type { ComponentType, ReactNode } from 'react'

export interface Section {
  id: string
  title: string
  Content: ComponentType
  fullPage?: boolean
}

export function Example({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section data-example="menulabs-catalog" className="grid gap-3">
      <h2 className="text-small text-text-secondary">{title}</h2>
      <div className="flex flex-wrap items-center gap-3">{children}</div>
    </section>
  )
}

export function Examples({ children }: { children: ReactNode }) {
  return <div className="grid grid-cols-1 items-start gap-4 wide:grid-cols-2">{children}</div>
}
