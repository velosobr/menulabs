import { useState } from 'react'
import { Button } from '@/core/ui/Button'
import { Option, OptionGroup } from '@/core/ui/choices'
import { ConfirmDialog, Sheet } from '@/core/ui/Dialog'
import { Example, type Section } from '../section'

function Confirm() {
  const [open, setOpen] = useState(true)
  const close = () => setOpen(false)
  return (
    <Example title="Confirmação de uma ação">
      <Button onClick={() => setOpen(true)}>Confirmar Pix recebido</Button>
      {open && (
        <ConfirmDialog
          title="O Pix de R$ 64,80 caiu na sua conta?"
          text="Confira no extrato do banco. Comprovante enviado pelo cliente pode ser falso."
          stayLabel="Ainda não"
          confirmLabel="Sim, recebi"
          onStay={close}
          onConfirm={close}
        />
      )}
    </Example>
  )
}

function Reasons() {
  const [open, setOpen] = useState(true)
  const close = () => setOpen(false)
  return (
    <Example title="Folha com escolhas">
      <Button variant="dangerText" onClick={() => setOpen(true)}>Recusar</Button>
      {open && (
        <Sheet
          title="Recusar o pedido 148?"
          text="O cliente vê o motivo na página de acompanhamento."
          confirmLabel="Recusar pedido"
          confirm={{ variant: 'danger', onClick: close }}
          backLabel="Voltar"
          onClose={close}
        >
          <OptionGroup label="Motivo">
            {['Item indisponível', 'Loja sem condições de atender agora', 'Fora da área de entrega', 'Pix não pago', 'Pedido do cliente', 'Outro motivo'].map((reason, index) => (
              <Option key={reason} name="reason" label={reason} defaultChecked={index === 0} />
            ))}
          </OptionGroup>
        </Sheet>
      )}
    </Example>
  )
}

export const confirm: Section = { id: 'confirm', title: 'Diálogo', Content: Confirm }
export const sheet: Section = { id: 'sheet', title: 'Folha', Content: Reasons }
