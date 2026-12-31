import { act, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import { Notice, Snackbar } from './feedback'

beforeEach(() => vi.useFakeTimers())
afterEach(() => vi.useRealTimers())

const wait = (time: number) => act(() => vi.advanceTimersByTime(time))

test.each([
  ['error', 'alert'],
  ['warning', 'status'],
  ['info', 'status'],
  ['success', 'status'],
] as const)('a notice of %s is read as %s', (tone, role) => {
  render(<Notice tone={tone} title="Sem conexão">Pedidos novos não vão aparecer.</Notice>)
  expect(screen.getByRole(role).textContent).toContain('Sem conexão')
})

test('a quick message appears in a region that was already on the page, and leaves by itself', () => {
  const onClose = vi.fn<() => void>()
  const { rerender } = render(<Snackbar message={null} onClose={onClose} />)
  const region = screen.getByRole('status')

  rerender(<Snackbar message={{ text: 'Link copiado' }} onClose={onClose} />)
  expect(region.textContent).toBe('Link copiado')

  wait(7900)
  expect(onClose).not.toHaveBeenCalled()
  wait(200)
  expect(onClose).toHaveBeenCalledTimes(1)
})

test('a quick message waits while the person is on it', () => {
  const onClose = vi.fn<() => void>()
  const undo = vi.fn<() => void>()
  render(<Snackbar message={{ text: 'Fritas da casa esgotada', action: { label: 'Desfazer', onClick: undo } }} onClose={onClose} />)
  const action = screen.getByRole('button', { name: 'Desfazer' })

  fireEvent.focus(action)
  wait(60_000)
  expect(onClose).not.toHaveBeenCalled()

  fireEvent.click(action)
  expect(undo).toHaveBeenCalledTimes(1)
  expect(onClose).toHaveBeenCalledTimes(1)
})

test('a screen that changes all the time does not keep the quick message', () => {
  const onClose = vi.fn<() => void>()
  const message = { text: 'Link copiado' }
  const { rerender } = render(<Snackbar message={message} onClose={() => onClose()} />)

  for (let second = 0; second < 9; second++) {
    wait(1000)
    rerender(<Snackbar message={message} onClose={() => onClose()} />)
  }

  expect(onClose).toHaveBeenCalledTimes(1)
})

test('the message after the one that was used also leaves by itself', () => {
  const onClose = vi.fn<() => void>()
  const first = { text: 'Fritas da casa esgotada', action: { label: 'Desfazer', onClick: () => {} } }
  const { rerender } = render(<Snackbar message={first} onClose={onClose} />)
  fireEvent.focus(screen.getByRole('button'))
  fireEvent.click(screen.getByRole('button'))
  rerender(<Snackbar message={null} onClose={onClose} />)
  onClose.mockClear()

  rerender(<Snackbar message={{ text: 'Link copiado' }} onClose={onClose} />)
  wait(8100)

  expect(onClose).toHaveBeenCalledTimes(1)
})
