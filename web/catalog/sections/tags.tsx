import { Icon } from '@/core/ui/Icon'
import { Logo, LogoSymbol } from '@/core/ui/Logo'
import { Tag } from '@/core/ui/Tag'
import { Example, type Section } from '../section'

function Tags() {
  return (
    <>
      <Example title="Etiquetas">
        <Tag tone="attention">Recebido</Tag>
        <Tag>Em preparo</Tag>
        <Tag tone="success">Confirmado</Tag>
      </Example>
      <Example title="Marca">
        <Logo />
        <LogoSymbol />
      </Example>
      <Example title="Ícones">
        <Icon name="circle-alert" />
        <Icon name="circle-check" />
      </Example>
    </>
  )
}

export const tags: Section = { id: 'tags', title: 'Etiquetas e marca', Content: Tags }
