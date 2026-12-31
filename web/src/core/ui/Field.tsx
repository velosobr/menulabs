import type { ReactNode } from 'react'
import { useId } from 'react'
import { Icon } from './Icon'

export interface FieldProps {
  label: string
  help?: string
  error?: string
}

interface FrameProps extends FieldProps {
  counter?: string
  children: (control: { id: string; 'aria-describedby': string | undefined; 'aria-invalid': true | undefined }) => ReactNode
}

export const inputClass = 'min-w-0 flex-1 bg-transparent py-3 outline-none placeholder:text-text-secondary disabled:cursor-not-allowed'

export function controlClass(error?: string) {
  return [
    'flex min-h-control items-center gap-2 rounded-control bg-surface-raised px-3 inset-ring',
    'has-disabled:text-text-primary/38 has-disabled:inset-ring-text-primary/12',
    error
      ? 'inset-ring-2 inset-ring-error-text has-[:is(input,select,textarea):focus-visible]:outline-3 has-[:is(input,select,textarea):focus-visible]:outline-offset-2 has-[:is(input,select,textarea):focus-visible]:outline-focus'
      : 'inset-ring-border-control has-[:is(input,select,textarea):focus-visible]:outline-2 has-[:is(input,select,textarea):focus-visible]:-outline-offset-2 has-[:is(input,select,textarea):focus-visible]:outline-action-background',
  ].join(' ')
}

export function FieldFrame({ label, help, error, counter, children }: FrameProps) {
  const id = useId()
  const messageId = `${id}-message`
  const message = error ?? help
  return (
    <div className="grid min-w-0 grid-cols-1 content-start gap-1">
      <label htmlFor={id} className="mb-[2px] text-label font-semibold wrap-anywhere">
        {label}
      </label>
      {children({ id, 'aria-describedby': message ? messageId : undefined, 'aria-invalid': error ? true : undefined })}
      {(message || counter) && (
        <div className="flex items-start gap-2 text-caption font-medium text-text-secondary">
          {message && (
            <span id={messageId} className={`flex min-w-0 gap-1 wrap-anywhere ${error ? 'text-error-text' : ''}`}>
              {error && <Icon name="circle-alert" className="mt-px size-[1.25em]" />}
              <span className="min-w-0">{message}</span>
            </span>
          )}
          {counter && <span className="ml-auto tabular-nums">{counter}</span>}
        </div>
      )}
    </div>
  )
}
