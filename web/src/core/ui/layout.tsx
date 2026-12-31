import { type ComponentProps, createContext, type ReactNode, use } from 'react'
import { texts } from '../texts'
import { Button, type ButtonProps } from './Button'
import { Icon, type IconName } from './Icon'
import { Logo, LogoSymbol } from './Logo'

const StoreStatusContext = createContext<ReactNode>(null)

interface DashboardShellProps {
  storeName: string
  status: ReactNode
  tabs: ReactNode
  children: ReactNode
}

export function DashboardShell({ storeName, status, tabs, children }: DashboardShellProps) {
  return (
    <StoreStatusContext value={status}>
      <div className="group/shell flex min-h-dvh flex-col wide:flex-row">
        <header className="sticky bottom-0 z-20 order-last bg-surface-raised max-wide:border-t max-wide:border-border-divider max-wide:group-has-[[data-inner-page]]/shell:hidden wide:top-0 wide:order-first wide:flex wide:h-dvh wide:w-[14.5rem] wide:flex-none wide:flex-col wide:gap-5 wide:overflow-y-auto wide:px-3 wide:py-[20px]">
          <span className="hidden px-2 wide:block">
            <Logo />
          </span>
          <nav aria-label={texts.components.navigation} className="flex wide:grid wide:gap-1">
            {tabs}
          </nav>
          <div className="mt-auto hidden justify-items-start gap-2 px-2 wide:grid">
            <b className="wrap-anywhere">{storeName}</b>
            {status}
          </div>
        </header>
        <main className="flex min-w-0 flex-1 flex-col">{children}</main>
      </div>
    </StoreStatusContext>
  )
}

export function TabLink({ icon, label, ...props }: Omit<ComponentProps<'a'>, 'children'> & { icon: IconName; label: string }) {
  return (
    <a
      {...props}
      className="group/tab grid min-h-[64px] min-w-0 flex-1 justify-items-center gap-[2px] pt-2 pb-3 text-[min(var(--ml-text-caption-size),5vw)] leading-[1.4] font-medium text-text-secondary no-underline focus-visible:-outline-offset-3 aria-[current=page]:text-text-primary wide:flex wide:min-h-touch wide:items-center wide:gap-[10px] wide:rounded-control wide:px-3 wide:py-2 wide:text-label wide:font-semibold wide:aria-[current=page]:bg-selected-background wide:aria-[current=page]:text-selected-text"
    >
      <span className="grid h-6 w-[56px] place-items-center rounded-pill max-wide:group-aria-[current=page]/tab:bg-selected-background max-wide:group-aria-[current=page]/tab:text-selected-text wide:size-auto">
        <Icon name={icon} />
      </span>
      {label}
    </a>
  )
}

const statuses = {
  open: { icon: 'circle-check', className: 'bg-success-background text-success-text' },
  paused: { icon: 'circle-pause', className: 'bg-warning-background text-warning-text' },
  closed: { icon: 'clock', className: 'bg-warning-background text-warning-text' },
} satisfies Record<string, { icon: IconName; className: string }>

export function StoreStatus({ status, ...props }: Omit<ComponentProps<'button'>, 'children' | 'className'> & { status: keyof typeof statuses }) {
  const { icon, className } = statuses[status]
  return (
    <button
      type="button"
      {...props}
      className={`inline-flex min-h-[44px] cursor-pointer items-center gap-[6px] rounded-pill px-[14px] py-1 text-left text-label font-semibold ${className}`}
    >
      <Icon name={icon} />
      {texts.components.storeStatus[status]}
    </button>
  )
}

interface PageProps {
  title: string
  back?: ReactNode
  actions?: ReactNode
  bar?: ReactNode
  children: ReactNode
}

export function Page({ title, back, actions, bar, children }: PageProps) {
  const status = use(StoreStatusContext)
  return (
    <div data-inner-page={back ? '' : undefined} className="flex flex-1 flex-col">
      <title>{texts.common.pageTitle(title)}</title>
      <div className="sticky top-0 z-10 flex flex-wrap items-center gap-x-[10px] gap-y-2 bg-surface-base px-4 py-3 wide:px-5 wide:py-4">
        {back ? (
          <span className="-ml-[11px]">{back}</span>
        ) : (
          <span className="wide:hidden">
            <LogoSymbol />
          </span>
        )}
        <h1 className="min-w-0 flex-1 text-headline font-bold wrap-anywhere">{title}</h1>
        {!back && <span className="wide:hidden">{status}</span>}
        {actions}
      </div>
      <div className="flex w-full flex-1 flex-col gap-[14px] px-4 pt-1 pb-5 wide:px-5 wide:pb-6">{children}</div>
      {bar && <ActionBar>{bar}</ActionBar>}
    </div>
  )
}

export function HeaderAction({ icon, label, ...props }: Omit<ButtonProps, 'children' | 'compact' | 'icon'> & { icon: IconName; label: string }) {
  return (
    <Button compact icon={icon} aria-label={label} className="max-wide:w-[44px] max-wide:min-w-[44px] max-wide:gap-0! max-wide:px-0!" {...props}>
      <span className="hidden wide:inline">{label}</span>
    </Button>
  )
}

export function ActionBar({ fill, children }: { fill?: boolean; children: ReactNode }) {
  return (
    <div
      className={`sticky bottom-0 z-10 mt-auto flex flex-wrap gap-2 border-t border-border-divider bg-surface-raised px-4 pt-3 pb-4 *:first:flex-1 wide:justify-end wide:px-5 ${fill ? '' : 'wide:*:first:max-w-[360px]'}`}
    >
      {children}
    </div>
  )
}

export function Columns({ children }: { children: ReactNode }) {
  return <div className="grid w-full max-w-[61.25rem] grid-cols-1 items-start gap-[14px] wide:grid-cols-2">{children}</div>
}

interface ListDetailProps {
  list: ReactNode
  detail: ReactNode
  detailLabel: string
  detailBar?: ReactNode
  showing: 'list' | 'detail'
}

export function ListDetail({ list, detail, detailLabel, detailBar, showing }: ListDetailProps) {
  return (
    <div className="grid flex-1 grid-cols-1 items-start gap-[20px] split:grid-cols-[minmax(0,440px)_minmax(0,1fr)]">
      <div className={`min-w-0 ${showing === 'detail' ? 'hidden split:block' : ''}`}>{list}</div>
      <section
        aria-label={detailLabel}
        className={`min-w-0 split:sticky split:top-[78px] split:flex split:h-[calc(100dvh-102px)] split:flex-col split:overflow-hidden split:rounded-card split:bg-surface-raised split:shadow-card ${showing === 'list' ? 'hidden' : 'flex flex-1 flex-col'}`}
      >
        <div className="grid min-h-0 flex-1 grid-cols-1 content-start gap-[14px] split:overflow-y-auto split:p-[20px]">{detail}</div>
        {detailBar && <ActionBar fill>{detailBar}</ActionBar>}
      </section>
    </div>
  )
}

export function GatePage({ title, text, notice, footer, children }: { title: string; text: string; notice?: ReactNode; footer?: ReactNode; children?: ReactNode }) {
  return (
    <main className="grid min-h-dvh grid-cols-1 place-items-center px-4 py-5">
      <title>{texts.common.pageTitle(title)}</title>
      <div className="grid w-full max-w-[26.25rem] grid-cols-1 gap-3">
        <span className="mb-[20px]">
          <Logo />
        </span>
        <h1 className="text-display font-bold tracking-[-0.2px] wrap-anywhere">{title}</h1>
        <p className="text-text-secondary wrap-anywhere">{text}</p>
        {notice}
        {children && <div className="mt-2 grid grid-cols-1 gap-4">{children}</div>}
        {footer && <div className="mt-2 text-center">{footer}</div>}
      </div>
    </main>
  )
}
