import { Button, ButtonLink, IconButton, Spinner } from '@/core/ui/Button'
import { Example, type Section } from '../section'

function Buttons() {
  return (
    <>
      <Example title="Ação principal">
        <Button>Aceitar pedido</Button>
        <Button icon="plus">Novo produto</Button>
        <Button busy>Aceitar pedido</Button>
        <Button disabled>Aceitar pedido</Button>
      </Example>
      <Example title="Outras ações">
        <Button variant="secondary">Tentar de novo</Button>
        <Button variant="outline" icon="copy">Copiar link</Button>
        <Button variant="text">Mudar itens</Button>
        <Button variant="danger">Recusar pedido</Button>
        <Button variant="dangerText" icon="trash-2">Excluir produto</Button>
      </Example>
      <Example title="Compacto">
        <Button compact variant="secondary" icon="plus">Novo pedido</Button>
        <Button compact variant="outline">Trocar senha</Button>
      </Example>
      <Example title="Com valor, na largura toda">
        <Button amount="R$ 55,80" className="w-full max-w-[24rem]">Continuar com 2 itens</Button>
      </Example>
      <Example title="Só ícone">
        <IconButton icon="arrow-left" label="Voltar" />
        <IconButton icon="trash-2" label="Remover Centro" />
        <IconButton icon="trash-2" label="Remover Vila Nova" disabled />
      </Example>
      <Example title="Link com aparência de botão">
        <ButtonLink href="#pedidos" variant="secondary">Ver pedidos</ButtonLink>
      </Example>
      <Example title="Carregando">
        <Spinner />
      </Example>
    </>
  )
}

export const buttons: Section = { id: 'buttons', title: 'Botões', Content: Buttons }
