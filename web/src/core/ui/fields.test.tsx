import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { expect, test, vi } from 'vitest'
import { Button } from './Button'
import { MoneyField, PasswordField, SelectField, TextAreaField, TextField } from './fields'
import { Form } from './Form'
import { PhotoField } from './PhotoField'

const describedBy = (element: HTMLElement) => document.getElementById(element.getAttribute('aria-describedby') ?? '')?.textContent

test('a field says its help, and the error takes its place', () => {
  const { rerender } = render(<TextField label="Chave Pix" help="Prefira uma chave aleatória." />)
  const field = screen.getByRole('textbox', { name: 'Chave Pix' })
  expect(describedBy(field)).toBe('Prefira uma chave aleatória.')
  expect(field.hasAttribute('aria-invalid')).toBe(false)

  rerender(<TextField label="Chave Pix" help="Prefira uma chave aleatória." error="Informe a chave Pix." />)
  expect(describedBy(field)).toBe('Informe a chave Pix.')
  expect(field.getAttribute('aria-invalid')).toBe('true')
})

test('the password can be shown and hidden', async () => {
  render(<PasswordField label="Senha" defaultValue="brasa-2027" />)
  const field = screen.getByLabelText('Senha')
  expect(field.getAttribute('type')).toBe('password')

  await userEvent.click(screen.getByRole('button', { name: 'Mostrar a senha' }))
  expect(field.getAttribute('type')).toBe('text')

  await userEvent.click(screen.getByRole('button', { name: 'Esconder a senha' }))
  expect(field.getAttribute('type')).toBe('password')
})

test('a long text shows how much was used', () => {
  render(<TextAreaField label="Conte o motivo" value="Acabou o gás" maxLength={200} readOnly />)
  expect(screen.getByText('12/200')).toBeTruthy()
})

test('a list of options has a name', async () => {
  render(
    <SelectField label="Bairro">
      <option>Centro</option>
      <option>Vila Nova</option>
    </SelectField>,
  )
  const field = screen.getByRole<HTMLSelectElement>('combobox', { name: 'Bairro' })
  await userEvent.selectOptions(field, 'Vila Nova')
  expect(field.value).toBe('Vila Nova')
})

function Price({ initial, onChange }: { initial: number | null; onChange: (cents: number | null) => void }) {
  const [value, setValue] = useState(initial)
  return (
    <MoneyField
      label="Preço"
      value={value}
      onChange={(cents) => {
        setValue(cents)
        onChange(cents)
      }}
    />
  )
}

test.each([
  ['3690', 3690, 'R$ 36,90'],
  ['5', 5, 'R$ 0,05'],
  ['a1b2', 12, 'R$ 0,12'],
  ['1234567890', 123456789, 'R$ 1.234.567,89'],
  ['5{Backspace}', 0, 'R$ 0,00'],
  ['5{Backspace}{Backspace}', null, ''],
])('typing %s in a price gives %s cents', async (typed, cents, shown) => {
  const onChange = vi.fn<(cents: number | null) => void>()
  render(<Price initial={null} onChange={onChange} />)
  const field = screen.getByRole<HTMLInputElement>('textbox', { name: 'Preço' })

  await userEvent.type(field, typed)

  expect(onChange).toHaveBeenLastCalledWith(cents)
  expect(field.value.replace(/\s/g, ' ')).toBe(shown)
})

test('sending a form with errors moves the focus to the first one, every time', async () => {
  function Example() {
    const [sent, setSent] = useState(false)
    return (
      <Form onSubmit={() => setSent(true)}>
        <TextField label="Nome" />
        <TextField label="Rua" error={sent ? 'Informe a rua.' : undefined} />
        <TextField label="Número" error={sent ? 'Informe o número.' : undefined} />
        <Button type="submit">Salvar</Button>
      </Form>
    )
  }
  render(<Example />)
  for (let attempt = 0; attempt < 2; attempt++) {
    await userEvent.click(screen.getByRole('button', { name: 'Salvar' }))
    expect(document.activeElement).toBe(screen.getByRole('textbox', { name: 'Rua' }))
  }
})

test('a photo is chosen, and the same file can be chosen again', async () => {
  const onChoose = vi.fn<(file: File) => void>()
  render(<PhotoField label="Logo" onChoose={onChoose} onRemove={() => {}} onCancel={() => {}} />)
  const photo = new File(['x'], 'logo.png', { type: 'image/png' })
  const input = document.querySelector<HTMLInputElement>('input[type="file"]')!

  await userEvent.upload(input, photo)
  await userEvent.upload(input, photo)

  expect(onChoose).toHaveBeenCalledTimes(2)
  expect(screen.getByRole('group', { name: 'Logo' })).toBeTruthy()
})
