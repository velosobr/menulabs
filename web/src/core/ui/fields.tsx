import { type ComponentProps, useState } from 'react'
import { formatMoney } from '../format/money'
import { texts } from '../texts'
import { controlClass, type FieldProps, FieldFrame, inputClass } from './Field'
import { IconButton } from './Button'
import { Icon } from './Icon'

const maxMoneyDigits = 9

export function TextField({ label, help, error, ...props }: ComponentProps<'input'> & FieldProps) {
  return (
    <FieldFrame label={label} help={help} error={error}>
      {(control) => (
        <div className={controlClass(error)}>
          <input type="text" {...control} {...props} className={inputClass} />
        </div>
      )}
    </FieldFrame>
  )
}

export function PasswordField({ label, help, error, ...props }: Omit<ComponentProps<'input'>, 'type'> & FieldProps) {
  const [visible, setVisible] = useState(false)
  return (
    <FieldFrame label={label} help={help} error={error}>
      {(control) => (
        <div className={controlClass(error)}>
          <input {...control} {...props} type={visible ? 'text' : 'password'} className={inputClass} />
          <IconButton
            icon={visible ? 'eye-off' : 'eye'}
            label={visible ? texts.components.hidePassword : texts.components.showPassword}
            onClick={() => setVisible(!visible)}
            className="-mr-[10px]"
          />
        </div>
      )}
    </FieldFrame>
  )
}

export function SearchField({ label, ...props }: Omit<ComponentProps<'input'>, 'type' | 'placeholder'> & { label: string }) {
  return (
    <div className={controlClass()}>
      <Icon name="search" />
      <input type="search" aria-label={label} placeholder={label} {...props} className={inputClass} />
    </div>
  )
}

export function TextAreaField({ label, help, error, value, maxLength, ...props }: ComponentProps<'textarea'> & FieldProps & { value: string }) {
  return (
    <FieldFrame label={label} help={help} error={error} counter={maxLength === undefined ? undefined : `${value.length}/${maxLength}`}>
      {(control) => (
        <div className={controlClass(error)}>
          <textarea rows={3} {...control} {...props} value={value} maxLength={maxLength} className={`${inputClass} resize-none`} />
        </div>
      )}
    </FieldFrame>
  )
}

export function SelectField({ label, help, error, children, ...props }: ComponentProps<'select'> & FieldProps) {
  return (
    <FieldFrame label={label} help={help} error={error}>
      {(control) => (
        <div className={`relative ${controlClass(error)}`}>
          <select {...control} {...props} className={`${inputClass} cursor-pointer appearance-none pr-6 *:bg-surface-raised *:text-text-primary`}>
            {children}
          </select>
          <span className="pointer-events-none absolute right-3">
            <Icon name="chevron-down" />
          </span>
        </div>
      )}
    </FieldFrame>
  )
}

export function MoneyField({
  value,
  onChange,
  ...props
}: Omit<ComponentProps<'input'>, 'type' | 'value' | 'onChange'> & FieldProps & { value: number | null; onChange: (cents: number | null) => void }) {
  function change(text: string) {
    const digits = text.replace(/\D/g, '').slice(0, maxMoneyDigits)
    const erasedZero = value === 0 && text.length < formatMoney(0).length
    onChange(digits === '' || erasedZero ? null : Number(digits))
  }
  return (
    <TextField
      {...props}
      inputMode="numeric"
      autoComplete="off"
      value={value === null ? '' : formatMoney(value)}
      onChange={(event) => change(event.target.value)}
    />
  )
}
