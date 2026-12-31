import { type ReactNode, useEffect, useEffectEvent, useState } from 'react'
import { texts } from '../texts'
import { Icon, type IconName } from './Icon'

const tones = {
  info: { icon: 'info', className: 'bg-info-background text-info-text' },
  success: { icon: 'circle-check', className: 'bg-success-background text-success-text' },
  warning: { icon: 'circle-alert', className: 'bg-warning-background text-warning-text' },
  error: { icon: 'circle-alert', className: 'bg-error-background text-error-notice' },
} satisfies Record<string, { icon: IconName; className: string }>

export function Notice({ tone, title, children, action }: { tone: keyof typeof tones; title: string; children: ReactNode; action?: Action }) {
  const { icon, className } = tones[tone]
  return (
    <div role={tone === 'error' ? 'alert' : 'status'} className={`flex items-start gap-3 rounded-control px-4 py-3 text-small ${className}`}>
      <Icon name={icon} />
      <div className="min-w-0 flex-1 wrap-anywhere">
        <strong className="block text-label font-semibold">{title}</strong>
        {children}
        {action && (
          <button type="button" onClick={action.onClick} className="flex min-h-[44px] min-w-[44px] cursor-pointer items-center text-left text-label font-semibold underline">
            {action.label}
          </button>
        )}
      </div>
    </div>
  )
}

interface Action {
  label: string
  onClick: () => void
}

export interface SnackbarMessage {
  text: string
  action?: Action
}

const visibleTime = 8000

export function Snackbar({ message, onClose }: { message: SnackbarMessage | null; onClose: () => void }) {
  return (
    <output className="pointer-events-none fixed inset-x-4 bottom-[88px] z-30 flex justify-center wide:right-auto wide:bottom-5 wide:left-[256px] wide:w-[440px]">
      {message && <QuickMessage message={message} onClose={onClose} />}
    </output>
  )
}

function QuickMessage({ message, onClose }: { message: SnackbarMessage; onClose: () => void }) {
  const [held, setHeld] = useState(false)
  const close = useEffectEvent(onClose)

  useEffect(() => {
    if (held) return
    const timer = setTimeout(() => close(), visibleTime)
    return () => clearTimeout(timer)
  }, [message, held])

  return (
    <div
      onPointerEnter={() => setHeld(true)}
      onPointerLeave={() => setHeld(false)}
      onFocus={() => setHeld(true)}
      onBlur={() => setHeld(false)}
      className="pointer-events-auto flex min-h-touch w-full max-w-[560px] items-center gap-3 rounded-tag bg-inverse-background py-2 pr-2 pl-4 text-small text-inverse-text shadow-floating"
    >
      <span className="min-w-0 flex-1 wrap-anywhere">{message.text}</span>
      {message.action && (
        <button
          type="button"
          onClick={() => {
            message.action?.onClick()
            onClose()
          }}
          className="min-h-[44px] min-w-[44px] flex-none cursor-pointer rounded-pill px-3 text-label font-semibold text-inverse-action focus-visible:-outline-offset-3 focus-visible:outline-inverse-action"
        >
          {message.action.label}
        </button>
      )}
    </div>
  )
}

export function ScreenMessage({
  icon,
  title,
  heading: Heading = 'h2',
  children,
  action,
}: { icon?: IconName; title: string; heading?: 'h1' | 'h2'; children?: ReactNode; action?: ReactNode }) {
  return (
    <div className="grid flex-1 place-content-center justify-items-center gap-3 px-5 py-6 text-center">
      {icon && (
        <span className="grid size-[72px] place-items-center rounded-pill bg-selected-background text-action-background">
          <Icon name={icon} className="size-[35px]" />
        </span>
      )}
      <Heading className="text-title font-semibold">{title}</Heading>
      {children && <p className="max-w-[36ch] text-text-secondary">{children}</p>}
      {action}
    </div>
  )
}

export function Loading({ children }: { children?: ReactNode }) {
  return (
    <div aria-busy="true" className="grid gap-3">
      <output className="sr-only">{texts.common.loading}</output>
      {children ?? [1, 2, 3].map((card) => <SkeletonCard key={card} />)}
    </div>
  )
}

export function SkeletonCard() {
  return (
    <div aria-hidden="true" className="grid gap-3 rounded-card bg-surface-raised p-4">
      <Skeleton className="h-3 w-2/5" />
      <Skeleton className="h-3 w-3/4" />
      <Skeleton className="h-3 w-3/5" />
      <Skeleton className="h-control" />
    </div>
  )
}

export function Skeleton({ className }: { className: string }) {
  return <div aria-hidden="true" className={`animate-[loading_1.4s_ease-in-out_infinite] rounded-tag bg-border-divider motion-reduce:animate-none ${className}`} />
}
