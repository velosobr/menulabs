import type { ComponentProps, ReactNode } from 'react'
import { useId } from 'react'
import { texts } from '../texts'
import { Icon, type IconName } from './Icon'

interface Choice<Value extends string> {
  value: Value
  label: string
  icon?: IconName
}

interface ChoiceProps<Value extends string> {
  label: string
  options: Choice<Value>[]
  value: Value
  onChange: (value: Value) => void
}

export function FilterChips<Value extends string>({ label, options, value, onChange }: ChoiceProps<Value>) {
  return (
    <fieldset aria-label={label} className="min-w-0">
      <div className="-m-[6px] flex gap-2 overflow-x-auto p-[6px] [scrollbar-width:none]">
        {options.map((option) => (
          <button
            key={option.value}
            type="button"
            aria-pressed={option.value === value}
            onClick={() => onChange(option.value)}
            onFocus={(event) => event.currentTarget.scrollIntoView({ inline: 'center', block: 'nearest' })}
            className="min-h-[44px] flex-none cursor-pointer rounded-pill bg-surface-sunken px-[18px] text-label font-semibold text-text-secondary aria-pressed:bg-action-background aria-pressed:text-action-text"
          >
            {option.label}
          </button>
        ))}
      </div>
    </fieldset>
  )
}

export function SegmentedControl<Value extends string>({ label, options, value, onChange }: ChoiceProps<Value>) {
  return (
    <fieldset aria-label={label} className="flex min-w-0 flex-wrap gap-1 rounded-[28px] bg-surface-sunken p-1">
      {options.map((option) => (
        <button
          key={option.value}
          type="button"
          aria-pressed={option.value === value}
          onClick={() => onChange(option.value)}
          className="inline-flex min-h-touch flex-1 cursor-pointer items-center justify-center gap-2 rounded-pill px-4 text-label font-semibold aria-pressed:bg-selected-background aria-pressed:text-selected-text"
        >
          {option.icon && <Icon name={option.icon} />}
          {option.label}
        </button>
      ))}
    </fieldset>
  )
}

export function OptionGroup({ label, children }: { label: string; children: ReactNode }) {
  return (
    <fieldset aria-label={label} className="grid min-w-0 grid-cols-1 gap-2">
      {children}
    </fieldset>
  )
}

export function Option({
  label,
  help,
  trailing,
  type = 'radio',
  ...props
}: Omit<ComponentProps<'input'>, 'type'> & { label: string; help?: string; trailing?: ReactNode; type?: 'radio' | 'checkbox' }) {
  return (
    <label className="flex min-h-[56px] cursor-pointer items-center gap-3 rounded-control bg-surface-raised px-[14px] py-2 inset-ring inset-ring-border-divider has-checked:bg-selected-background has-checked:text-selected-text has-checked:inset-ring-2 has-checked:inset-ring-action-background has-disabled:cursor-not-allowed has-disabled:bg-surface-sunken has-disabled:text-text-secondary">
      <span className="min-w-0 flex-1 wrap-anywhere">
        {label}
        {help && <small className="block text-small text-text-secondary">{help}</small>}
      </span>
      {trailing}
      <input type={type} className="size-[22px] flex-none cursor-[inherit] accent-action-background" {...props} />
    </label>
  )
}

export function SwitchRow({
  label,
  help,
  leading,
  card,
  ...props
}: Omit<ComponentProps<'input'>, 'type' | 'role'> & { label: string; help?: string; leading?: ReactNode; card?: boolean }) {
  return (
    <label
      className={`flex cursor-pointer items-center gap-[14px] has-disabled:cursor-not-allowed ${card ? 'min-h-[72px] rounded-[20px] bg-surface-raised px-[14px] py-[10px]' : 'min-h-[56px] py-[10px]'}`}
    >
      {leading}
      <span className="min-w-0 flex-1 wrap-anywhere">
        <span className="block font-semibold">{label}</span>
        {help && <small className="block text-small text-text-secondary">{help}</small>}
      </span>
      <input
        type="checkbox"
        // oxlint-disable-next-line jsx-a11y/role-has-required-aria-props -- the browser gives the state of the checkbox
        role="switch"
        className="relative h-6 w-[52px] flex-none cursor-[inherit] appearance-none rounded-pill bg-surface-floating inset-ring-2 inset-ring-border-control after:absolute after:top-2 after:left-2 after:size-4 after:rounded-pill after:bg-border-control after:transition-transform checked:bg-action-background checked:inset-ring-0 checked:after:top-1 checked:after:left-1 checked:after:size-5 checked:after:translate-x-[20px] checked:after:bg-action-text motion-reduce:after:transition-none disabled:opacity-40"
        {...props}
      />
    </label>
  )
}

interface StepperProps {
  label: string
  value: number
  minimum?: number
  maximum?: number
  onChange: (value: number) => void
}

export function Stepper({ label, value, minimum = 0, maximum = Infinity, onChange }: StepperProps) {
  const id = useId()
  const step = (icon: IconName, name: string, next: number) => (
    <button
      type="button"
      aria-label={name}
      aria-describedby={id}
      aria-disabled={next < minimum || next > maximum}
      onClick={() => next >= minimum && next <= maximum && onChange(next)}
      className="grid size-[44px] flex-none cursor-pointer place-items-center rounded-pill hover:bg-text-primary/8 aria-disabled:cursor-not-allowed aria-disabled:text-text-primary/38"
    >
      <Icon name={icon} />
    </button>
  )
  return (
    <span className="inline-flex flex-none items-center rounded-pill bg-surface-sunken">
      {step('minus', texts.components.decrease(label), value - 1)}
      <output id={id} className="min-w-[22px] text-center font-bold tabular-nums">{value}</output>
      {step('plus', texts.components.increase(label), value + 1)}
    </span>
  )
}
