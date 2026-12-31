import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { expect, test, vi } from 'vitest'
import { FilterChips, Option, OptionGroup, SegmentedControl, Stepper, SwitchRow } from './choices'
import { Panel, RowLink } from './content'

const ways = [
  { value: 'delivery', label: 'Entrega' },
  { value: 'pickup', label: 'Retirada' },
]

test.each([
  ['FilterChips', FilterChips],
  ['SegmentedControl', SegmentedControl],
])('%s says which one is chosen and reports the change', async (_, Component) => {
  const onChange = vi.fn<(value: string) => void>()
  render(<Component label="Como o cliente recebe" options={ways} value="delivery" onChange={onChange} />)

  expect(screen.getByRole('group', { name: 'Como o cliente recebe' })).toBeTruthy()
  expect(screen.getByRole('button', { name: 'Entrega', pressed: true })).toBeTruthy()
  await userEvent.click(screen.getByRole('button', { name: 'Retirada', pressed: false }))

  expect(onChange).toHaveBeenCalledWith('pickup')
})

test('one option of a group is chosen with the arrow keys', async () => {
  render(
    <OptionGroup label="Pagamento">
      <Option name="payment" label="Pix" defaultChecked />
      <Option name="payment" label="Dinheiro" />
    </OptionGroup>,
  )
  await userEvent.tab()
  await userEvent.keyboard('{ArrowDown}')

  expect(screen.getByRole<HTMLInputElement>('radio', { name: 'Dinheiro' }).checked).toBe(true)
  expect(screen.getByRole<HTMLInputElement>('radio', { name: 'Pix' }).checked).toBe(false)
})

test('a switch says its name and its state, and changes with the space bar', async () => {
  render(<SwitchRow label="Aceitar Pix" />)
  const control = screen.getByRole<HTMLInputElement>('switch', { name: 'Aceitar Pix' })

  await userEvent.tab()
  await userEvent.keyboard(' ')

  expect(control.checked).toBe(true)
})

test('a quantity stops at its limits without losing the focus', async () => {
  function Example() {
    const [value, setValue] = useState(1)
    return <Stepper label="Duplo bacon" value={value} minimum={1} maximum={2} onChange={setValue} />
  }
  render(<Example />)
  const more = screen.getByRole('button', { name: 'Aumentar Duplo bacon' })

  await userEvent.click(more)
  await userEvent.click(more)

  expect(screen.getByRole('status').textContent).toBe('2')
  expect(more.getAttribute('aria-disabled')).toBe('true')
  expect(document.activeElement).toBe(more)
})

test('a panel is found by its title, and a row says that it is the current one', () => {
  render(
    <Panel title="Itens">
      <RowLink href="#148" title="Marina Souza" detail="Entrega" aria-current="true" />
    </Panel>,
  )
  expect(screen.getByRole('region', { name: 'Itens' })).toBeTruthy()
  expect(screen.getByRole('link', { current: true }).textContent).toContain('Marina Souza')
})
