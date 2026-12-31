import { useState } from 'react'
import { MoneyField, PasswordField, SearchField, SelectField, TextAreaField, TextField } from '@/core/ui/fields'
import type { Section } from '../section'
import { Examples } from '../section'

function Fields() {
  const [price, setPrice] = useState<number | null>(3690)
  const [reason, setReason] = useState('Acabou o gás da cozinha')
  return (
    <Examples>
      <TextField label="E-mail" type="email" defaultValue="beatriz@brasa27.example" />
      <TextField label="Celular (opcional)" type="tel" help="Sem ele, você não consegue avisar pelo WhatsApp." />
      <TextField label="Chave Pix" error="Informe a chave Pix." />
      <TextField label="Quem recebe" defaultValue="Beatriz Dias" disabled />
      <PasswordField label="Nova senha" help="Pelo menos 8 caracteres." defaultValue="12345678" />
      <SearchField label="Buscar produto" />
      <SelectField label="Bairro" help="Entrega neste bairro: R$ 5,00">
        <option>Centro</option>
        <option>Residencial Jardim das Palmeiras Imperiais, segunda etapa</option>
      </SelectField>
      <MoneyField label="Preço" value={price} onChange={setPrice} />
      <TextField label="Abre" type="time" defaultValue="18:00" />
      <TextField label="Desde" type="date" defaultValue="2026-12-01" />
      <TextAreaField label="Conte o motivo" help="Só a sua loja vê este texto." maxLength={200} value={reason} onChange={(event) => setReason(event.target.value)} />
    </Examples>
  )
}

export const fields: Section = { id: 'fields', title: 'Campos', Content: Fields }
