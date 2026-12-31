import { type ReactNode, useId, useLayoutEffect, useRef } from 'react'
import { Button, type ButtonProps } from './Button'

interface ModalProps {
  title: string
  role?: 'dialog' | 'alertdialog'
  className: string
  closeOnBackdrop?: boolean
  describedBy?: string
  onClose: () => void
  children: ReactNode
}

function Modal({ title, role, className, closeOnBackdrop, describedBy, onClose, children }: ModalProps) {
  const dialog = useRef<HTMLDialogElement>(null)
  const titleId = useId()

  useLayoutEffect(() => {
    const element = dialog.current
    element?.showModal()
    return () => element?.close()
  }, [])

  return (
    <dialog
      ref={dialog}
      role={role}
      aria-labelledby={titleId}
      aria-describedby={describedBy}
      closedby={closeOnBackdrop ? 'any' : 'closerequest'}
      onCancel={(event) => {
        if (event.target !== event.currentTarget) return
        event.preventDefault()
        onClose()
      }}
      className={`bg-surface-floating text-text-primary shadow-floating backdrop:bg-scrim/40 ${className}`}
    >
      <h2 id={titleId} className={`wrap-anywhere ${role === 'alertdialog' ? 'text-headline font-bold' : 'text-title font-semibold'}`}>
        {title}
      </h2>
      {children}
    </dialog>
  )
}

interface ConfirmDialogProps {
  title: string
  text: string
  stayLabel: string
  confirmLabel: string
  busy?: boolean
  onStay: () => void
  onConfirm: () => void
}

export function ConfirmDialog({ title, text, stayLabel, confirmLabel, busy, onStay, onConfirm }: ConfirmDialogProps) {
  const textId = useId()
  return (
    <Modal
      title={title}
      role="alertdialog"
      describedBy={textId}
      onClose={onStay}
      className="m-auto w-[min(100%-48px,400px)] max-h-[calc(100dvh-48px)] open:grid gap-4 rounded-sheet p-5"
    >
      <p id={textId} className="text-text-secondary">
        {text}
      </p>
      <div className="flex flex-wrap justify-end gap-2">
        <Button variant="text" onClick={onStay}>
          {stayLabel}
        </Button>
        <Button onClick={onConfirm} busy={busy}>
          {confirmLabel}
        </Button>
      </div>
    </Modal>
  )
}

interface SheetProps {
  title: string
  text?: string
  confirmLabel: string
  confirm: Pick<ButtonProps, 'variant' | 'amount' | 'busy' | 'disabled' | 'type' | 'form' | 'onClick'>
  backLabel: string
  onClose: () => void
  children?: ReactNode
}

export function Sheet({ title, text, confirmLabel, confirm, backLabel, onClose, children }: SheetProps) {
  return (
    <Modal
      title={title}
      closeOnBackdrop
      onClose={onClose}
      className="mx-auto mt-auto mb-0 max-h-[90dvh] w-full max-w-full open:grid grid-cols-1 content-start gap-3 rounded-t-sheet px-4 pt-3 pb-5 before:mx-auto before:mb-1 before:h-1 before:w-6 before:rounded-pill before:bg-border-control wide:m-auto wide:w-[480px] wide:rounded-sheet wide:pt-4 wide:before:hidden"
    >
      {text && <p className="text-text-secondary">{text}</p>}
      {children}
      <div className="mt-1 grid gap-1">
        <Button {...confirm} className="w-full">
          {confirmLabel}
        </Button>
        <Button variant="text" onClick={onClose} className="w-full">
          {backLabel}
        </Button>
      </div>
    </Modal>
  )
}
