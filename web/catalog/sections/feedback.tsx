import { useCallback, useState } from 'react'
import { Button } from '@/core/ui/Button'
import { Loading, Notice, ScreenMessage, Snackbar, type SnackbarMessage } from '@/core/ui/feedback'
import { Example, Examples, type Section } from '../section'

function Notices() {
  return (
    <Examples>
      <Notice tone="warning" title="A loja está pausada" action={{ label: 'Retomar pedidos', onClick: () => {} }}>
        Você não recebe pedidos novos até retomar.
      </Notice>
      <Notice tone="error" title="Sem conexão desde 19h52">Pedidos novos não vão aparecer. Estamos tentando reconectar.</Notice>
      <Notice tone="info" title="João já começou o preparo">Atualizamos o pedido com a mudança feita em outro aparelho.</Notice>
      <Notice tone="success" title="Chave Pix trocada">Vale para os próximos pedidos.</Notice>
    </Examples>
  )
}

function Quick() {
  const undo = { text: 'Fritas da casa esgotada', action: { label: 'Desfazer', onClick: () => {} } }
  const [message, setMessage] = useState<SnackbarMessage | null>(undo)
  const close = useCallback(() => setMessage(null), [])
  return (
    <>
      <Example title="Aviso rápido">
        <Button variant="secondary" onClick={() => setMessage(undo)}>Marcar como esgotado</Button>
        <Button variant="secondary" onClick={() => setMessage({ text: 'Link copiado' })}>Copiar link</Button>
      </Example>
      <Snackbar message={message} onClose={close} />
    </>
  )
}

function Situations() {
  return (
    <Examples>
      <ScreenMessage icon="receipt-text" title="Tudo em dia" action={<Button variant="secondary">Compartilhar o link da loja</Button>}>
        Os pedidos novos aparecem aqui, com aviso sonoro.
      </ScreenMessage>
      <ScreenMessage icon="cloud-off" title="Não conseguimos abrir a fila" action={<Button>Tentar de novo</Button>}>
        Os pedidos estão guardados. Tente de novo em instantes.
      </ScreenMessage>
      <ScreenMessage title="Nada com “milk-shake”" action={<Button variant="secondary">Limpar busca</Button>}>
        Só dá para lançar o que está no cardápio.
      </ScreenMessage>
      <Loading />
    </Examples>
  )
}

export const notices: Section = { id: 'notices', title: 'Avisos', Content: Notices }
export const quick: Section = { id: 'quick', title: 'Aviso rápido', Content: Quick }
export const situations: Section = { id: 'situations', title: 'Situações da tela', Content: Situations }
