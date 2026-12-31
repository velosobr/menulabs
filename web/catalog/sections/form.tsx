import { useState } from 'react'
import { Button } from '@/core/ui/Button'
import { TextField } from '@/core/ui/fields'
import { Form } from '@/core/ui/Form'
import { PhotoField } from '@/core/ui/PhotoField'
import { photo } from '../photo'
import { Example, Examples, type Section } from '../section'

const actions = { onChoose: () => {}, onRemove: () => {}, onCancel: () => {} }

function FormSection() {
  const [street, setStreet] = useState('')
  const [sent, setSent] = useState(false)
  return (
    <>
      <Example title="Formulário: o foco vai para o primeiro erro">
        <Form onSubmit={() => setSent(true)} className="grid w-full max-w-[26rem] gap-4">
          <TextField label="Nome" defaultValue="Paulo Lima" />
          <TextField label="Rua" value={street} onChange={(event) => setStreet(event.target.value)} error={sent && !street ? 'Informe a rua.' : undefined} />
          <Button type="submit">Salvar</Button>
        </Form>
      </Example>
      <Examples>
        <PhotoField label="Logo" square {...actions} />
        <PhotoField label="Foto de capa" photoUrl={photo} {...actions} />
        <PhotoField label="Foto do produto" sendingPercent={60} {...actions} />
        <PhotoField label="Foto da promoção" error="Esta foto passa do tamanho aceito. Escolha uma menor." {...actions} />
      </Examples>
    </>
  )
}

export const form: Section = { id: 'form', title: 'Formulário e fotos', Content: FormSection }
