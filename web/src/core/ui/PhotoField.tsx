import { useId, useRef } from 'react'
import { texts } from '../texts'
import { Button, Spinner } from './Button'
import { Icon } from './Icon'

interface PhotoFieldProps {
  label: string
  photoUrl?: string
  sendingPercent?: number
  error?: string
  square?: boolean
  onChoose: (file: File) => void
  onRemove: () => void
  onCancel: () => void
}

export function PhotoField({ label, photoUrl, sendingPercent, error, square, onChoose, onRemove, onCancel }: PhotoFieldProps) {
  const errorId = useId()
  const input = useRef<HTMLInputElement>(null)
  const sending = sendingPercent !== undefined
  return (
    <fieldset aria-label={label} aria-describedby={error && errorId} className="grid min-w-0 gap-2">
      <div className="flex flex-wrap items-center gap-[14px]">
        <div
          className={`grid min-h-[104px] flex-none place-items-center overflow-hidden bg-surface-sunken text-center text-caption font-medium text-text-secondary ${square ? 'w-[6.5rem] rounded-card' : 'w-[7.5rem] rounded-control'} ${error ? 'inset-ring-2 inset-ring-error-text' : ''}`}
        >
          {sending ? (
            <output className="grid justify-items-center gap-2 p-2">
              <Spinner className="size-5 border-3" />
              {texts.components.photo.sending(sendingPercent)}
            </output>
          ) : photoUrl ? (
            <img src={photoUrl} alt={label} className="size-full max-h-[104px] object-cover" />
          ) : (
            <span className="grid justify-items-center gap-2 p-2">
              <Icon name="image-plus" className="size-[22px]" />
              {texts.components.photo.formats}
            </span>
          )}
        </div>
        <div className="flex min-w-0 flex-wrap gap-x-2 gap-y-1">
          {sending ? (
            <Button variant="text" onClick={onCancel}>{texts.components.photo.cancel}</Button>
          ) : (
            <Button variant="secondary" compact onClick={() => input.current?.click()}>
              {photoUrl ? texts.components.photo.change : texts.components.photo.choose}
            </Button>
          )}
          {photoUrl && !sending && (
            <Button variant="text" onClick={onRemove}>{texts.components.photo.remove}</Button>
          )}
        </div>
      </div>
      {error && (
        <p id={errorId} role="alert" className="flex items-center gap-[6px] text-label font-semibold text-error-text">
          <Icon name="circle-alert" />
          <span className="min-w-0 wrap-anywhere">{error}</span>
        </p>
      )}
      <input
        ref={input}
        type="file"
        accept="image/jpeg,image/png,image/webp"
        hidden
        aria-label={label}
        onChange={(event) => {
          const file = event.target.files?.[0]
          event.target.value = ''
          if (file) onChoose(file)
        }}
      />
    </fieldset>
  )
}
