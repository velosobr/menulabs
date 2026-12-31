import type { ComponentProps, ReactNode } from 'react'
import { useId } from 'react'
import { Icon } from './Icon'

export function Panel({ title, hint, aside, children }: { title: string; hint?: string; aside?: ReactNode; children: ReactNode }) {
  const id = useId()
  return (
    <section
      aria-labelledby={id}
      className="grid min-w-0 grid-cols-1 content-start gap-[14px] rounded-card bg-surface-raised px-4 py-[18px] inset-ring inset-ring-border-divider"
    >
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h2 id={id} className="min-w-0 text-title font-semibold wrap-anywhere">
          {title}
        </h2>
        {aside}
      </div>
      {hint && <p className="text-small text-text-secondary">{hint}</p>}
      {children}
    </section>
  )
}

interface RowContent {
  title: ReactNode
  detail?: ReactNode
  leading?: ReactNode
  trailing?: ReactNode
  plain?: boolean
}

const rowClass = (plain?: boolean) =>
  `flex min-w-0 flex-wrap items-center gap-x-[14px] gap-y-2 ${plain ? 'min-h-[56px] py-3' : 'min-h-[68px] rounded-[20px] bg-surface-raised px-4 py-3'}`

function RowText({ title, detail, leading, trailing }: RowContent) {
  return (
    <>
      {leading}
      <span className="min-w-[7rem] flex-1 wrap-anywhere">
        <span className="block font-semibold">{title}</span>
        {detail && <span className="block text-small text-text-secondary">{detail}</span>}
      </span>
      {trailing && <span className="flex max-w-full flex-none items-center gap-2">{trailing}</span>}
    </>
  )
}

export function Row(content: RowContent) {
  return (
    <div className={rowClass(content.plain)}>
      <RowText {...content} />
    </div>
  )
}

export function RowLink({ title, detail, leading, trailing, plain, ...props }: Omit<ComponentProps<'a'>, 'title'> & RowContent) {
  return (
    <a
      {...props}
      className={`${rowClass(plain)} no-underline hover:bg-[color-mix(in_srgb,var(--ml-color-text-primary)_6%,var(--ml-color-surface-raised))] aria-[current]:inset-ring-2 aria-[current]:inset-ring-action-background`}
    >
      <RowText title={title} detail={detail} leading={leading} trailing={trailing ?? <Icon name="chevron-right" />} />
    </a>
  )
}

export function Thumbnail({ photoUrl, muted }: { photoUrl?: string | null; muted?: boolean }) {
  return (
    <span className="grid size-[52px] flex-none place-items-center overflow-hidden rounded-[14px] bg-selected-background text-selected-text">
      {photoUrl ? (
        <img src={photoUrl} alt="" className={`size-full object-cover ${muted ? 'opacity-60 grayscale' : ''}`} />
      ) : (
        <Icon name="utensils" />
      )}
    </span>
  )
}

export function ItemList({ items }: { items: { id: string; name: string; detail?: string; amount?: string; error?: string }[] }) {
  return (
    <ul className="grid gap-[10px]">
      {items.map(({ id, name, detail, amount, error }) => (
        <li key={id} className={`flex justify-between gap-3 ${error ? 'text-error-text' : ''}`}>
          <span className="min-w-0 wrap-anywhere">
            <span className="font-semibold">{name}</span>
            {detail && <small className="block text-small text-text-secondary">{detail}</small>}
            {error && <small className="block text-small">{error}</small>}
          </span>
          {amount && <span className="flex-none font-semibold tabular-nums">{amount}</span>}
        </li>
      ))}
    </ul>
  )
}

interface Amount {
  label: string
  amount: string
}

export function Summary({ rows, total }: { rows: Amount[]; total: Amount }) {
  return (
    <dl className="grid gap-[6px]">
      {rows.map(({ label, amount }) => (
        <div key={label} className="flex flex-wrap justify-between gap-x-3 text-text-secondary">
          <dt>{label}</dt>
          <dd className="tabular-nums">{amount}</dd>
        </div>
      ))}
      <div className="flex flex-wrap justify-between gap-x-3 border-t border-border-divider pt-2 font-heading text-title font-semibold">
        <dt>{total.label}</dt>
        <dd className="tabular-nums">{total.amount}</dd>
      </div>
    </dl>
  )
}
