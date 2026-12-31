import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test, vi } from 'vitest'
import { Button } from './Button'

test('a busy button keeps its name and focus, and ignores another click', async () => {
  const onClick = vi.fn<() => void>()
  const { rerender } = render(<Button onClick={onClick}>Aceitar pedido</Button>)
  await userEvent.click(screen.getByRole('button'))

  rerender(<Button onClick={onClick} busy>Aceitar pedido</Button>)
  const button = screen.getByRole('button', { name: 'Aceitar pedido' })
  await userEvent.click(button)
  await userEvent.keyboard('{Enter}')

  expect(onClick).toHaveBeenCalledTimes(1)
  expect(document.activeElement).toBe(button)
  expect(button.getAttribute('aria-busy')).toBe('true')
  expect(button.getAttribute('aria-disabled')).toBe('true')
})

test('a busy button does not send the form again', async () => {
  const onSubmit = vi.fn<(event: Event) => void>((event) => event.preventDefault())
  render(
    <form onSubmit={(event) => onSubmit(event.nativeEvent)}>
      <input aria-label="Nome" />
      <Button type="submit" busy>Salvar</Button>
    </form>,
  )

  await userEvent.click(screen.getByRole('button'))
  await userEvent.type(screen.getByRole('textbox'), 'Brasa{Enter}')

  expect(onSubmit).not.toHaveBeenCalled()
})
