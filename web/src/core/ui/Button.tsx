import type { ComponentProps, MouseEvent, ReactNode } from 'react'
import { texts } from '../texts'
import { Icon, type IconName } from './Icon'

const variants = {
  primary: '[--back:var(--ml-color-action-background)] [--front:var(--ml-color-action-text)] active:[--back:var(--ml-color-action-pressed)]',
  secondary: '[--back:var(--ml-color-selected-background)] [--front:var(--ml-color-selected-text)]',
  outline: '[--back:transparent] [--front:var(--ml-color-action-background)] inset-ring inset-ring-border-control',
  text: '[--back:transparent] [--front:var(--ml-color-action-background)]',
  danger: '[--back:var(--ml-color-danger-background)] [--front:var(--ml-color-danger-text)]',
  dangerText: '[--back:transparent] [--front:var(--ml-color-danger-background)]',
}

interface ButtonStyle {
  variant?: keyof typeof variants
  compact?: boolean
  icon?: IconName
  amount?: string
}

function buttonClass({ variant = 'primary', compact, amount }: ButtonStyle, className = '') {
  const padding = variant === 'text' || variant === 'dangerText' ? 'px-3' : compact ? 'px-4' : 'px-[20px]'
  return [
    'relative inline-flex min-w-touch cursor-pointer items-center gap-2 rounded-pill py-2 text-center text-label font-semibold no-underline',
    'bg-(--back) text-(--front) hover:bg-[color-mix(in_srgb,var(--front)_8%,var(--back))]',
    'disabled:cursor-not-allowed disabled:bg-text-primary/12 disabled:text-text-primary/38 disabled:inset-ring-0',
    'aria-busy:cursor-progress',
    compact ? 'min-h-[44px]' : 'min-h-control',
    amount ? 'justify-between' : 'justify-center',
    padding,
    variants[variant],
    className,
  ].join(' ')
}

function Content({ icon, amount, children }: ButtonStyle & { children: ReactNode }) {
  return (
    <>
      {icon && <Icon name={icon} />}
      <span className="min-w-0 wrap-anywhere">{children}</span>
      {amount && <span className="tabular-nums">{amount}</span>}
    </>
  )
}

export type ButtonProps = ComponentProps<'button'> & ButtonStyle & { busy?: boolean }

export function Button({
  variant,
  compact,
  icon,
  amount,
  busy = false,
  type = 'button',
  className,
  onClick,
  children,
  ...props
}: ButtonProps) {
  const handleClick = (event: MouseEvent<HTMLButtonElement>) => (busy ? event.preventDefault() : onClick?.(event))
  return (
    <button
      type={type}
      onClick={handleClick}
      className={buttonClass({ variant, compact, amount }, className)}
      {...(busy && { 'aria-busy': true, 'aria-disabled': true, 'aria-description': texts.components.sending })}
      {...props}
    >
      <span className={`contents ${busy ? '*:opacity-0' : ''}`}>
        <Content icon={icon} amount={amount}>
          {children}
        </Content>
      </span>
      {busy && <Spinner className="absolute inset-0 m-auto size-[18px] border-2" />}
    </button>
  )
}

export function ButtonLink({ variant, compact, icon, amount, className, children, ...props }: ComponentProps<'a'> & ButtonStyle) {
  return (
    <a className={buttonClass({ variant, compact, amount }, className)} {...props}>
      <Content icon={icon} amount={amount}>
        {children}
      </Content>
    </a>
  )
}

const iconButtonClass =
  'inline-grid size-touch flex-none cursor-pointer place-items-center rounded-pill text-text-secondary hover:bg-text-primary/8 disabled:cursor-not-allowed disabled:text-text-primary/38'

export function IconButton({ icon, label, className = '', ...props }: Omit<ComponentProps<'button'>, 'children'> & { icon: IconName; label: string }) {
  return (
    <button
      type="button"
      aria-label={label}
      className={`${iconButtonClass} ${className}`}
      {...props}
    >
      <Icon name={icon} />
    </button>
  )
}

export function IconLink({ icon, label, className = '', ...props }: Omit<ComponentProps<'a'>, 'children'> & { icon: IconName; label: string }) {
  return (
    <a aria-label={label} className={`${iconButtonClass} ${className}`} {...props}>
      <Icon name={icon} />
    </a>
  )
}

export function Spinner({ className = 'size-6 border-3' }: { className?: string }) {
  return (
    <span
      aria-hidden="true"
      className={`inline-block animate-[spin_0.8s_linear_infinite] rounded-pill border-current border-r-transparent motion-reduce:animate-none ${className}`}
    />
  )
}
