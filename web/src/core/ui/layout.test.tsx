import { render, screen } from '@testing-library/react'
import { expect, test } from 'vitest'
import { DashboardShell, HeaderAction, Page, StoreStatus, TabLink } from './layout'

test('the shell says the current tab, the page and the situation of the store', () => {
  render(
    <DashboardShell
      storeName="Forno da Vila"
      status={<StoreStatus status="paused" />}
      tabs={
        <>
          <TabLink href="#pedidos" icon="receipt-text" label="Pedidos" aria-current="page" />
          <TabLink href="#loja" icon="store" label="Loja" />
        </>
      }
    >
      <Page title="Pedidos" actions={<HeaderAction icon="plus" label="Novo pedido" />}>
        Tudo em dia
      </Page>
    </DashboardShell>,
  )

  expect(screen.getByRole('navigation', { name: 'Principal' })).toBeTruthy()
  expect(screen.getByRole('link', { current: 'page' }).textContent).toBe('Pedidos')
  expect(screen.getByRole('heading', { level: 1, name: 'Pedidos' })).toBeTruthy()
  expect(screen.getByRole('button', { name: 'Novo pedido' })).toBeTruthy()
  expect(screen.getAllByRole('button', { name: 'Loja pausada' }).length).toBeGreaterThan(0)
  expect(document.title).toBe('Pedidos · MenuLabs')
})
