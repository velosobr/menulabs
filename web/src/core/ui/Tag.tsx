import type { ReactNode } from 'react'

const tones = {
  neutral: 'bg-surface-sunken text-text-primary',
  attention: 'bg-attention-background text-attention-text',
  success: 'bg-success-background text-success-text',
}

export function Tag({ tone = 'neutral', children }: { tone?: keyof typeof tones; children: ReactNode }) {
  return <span className={`inline-flex items-center rounded-pill px-[10px] py-1 text-caption font-medium ${tones[tone]}`}>{children}</span>
}
