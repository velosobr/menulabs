import { Button, IconButton } from '@/core/ui/Button'
import { ItemList, Panel, Row, RowLink, Summary, Thumbnail } from '@/core/ui/content'
import { Tag } from '@/core/ui/Tag'
import { photo } from '../photo'
import { Examples, type Section } from '../section'

const number = (value: string) => <strong className="min-w-[42px] font-heading text-title font-semibold tabular-nums">{value}</strong>

function Content() {
  return (
    <Examples>
      <div className="grid gap-2">
        <RowLink href="#148" aria-current="true" leading={number('148')} title="Marina Souza" detail="Entrega, Jardim América" trailing={<Tag tone="attention">Recebido</Tag>} />
        <RowLink href="#147" leading={number('147')} title="Rafael Torres" detail="Retirada" trailing={<Tag>Em preparo</Tag>} />
        <RowLink
          href="#1148"
          leading={number('1.148')}
          title="Maria Aparecida dos Santos Albuquerque de Oliveira"
          detail="Entrega, Residencial Jardim das Palmeiras Imperiais"
          trailing={<Tag tone="attention">Recebido</Tag>}
        />
        <RowLink href="#horarios" title="Horários" detail="Aberto hoje até 23h" />
        <Row leading={<Thumbnail photoUrl={photo} muted />} title="Duplo bacon" detail="R$ 36,90" trailing={<Tag>Esgotado</Tag>} />
      </div>
      <div className="grid gap-4">
        <Panel title="Itens" aside={<Tag tone="success">Confirmado</Tag>}>
          <ItemList
            items={[
              { id: '1', name: '1 Duplo bacon', detail: 'Ao ponto, queijo cheddar, molho da casa', amount: 'R$ 40,90' },
              { id: '2', name: '1 Fritas da casa', error: 'Acabou agora. Remova para continuar.', amount: 'R$ 18,90' },
            ]}
          />
          <Summary
            rows={[
              { label: 'Subtotal', amount: 'R$ 59,80' },
              { label: 'Entrega', amount: 'R$ 5,00' },
            ]}
            total={{ label: 'Total', amount: 'R$ 64,80' }}
          />
        </Panel>
        <Panel title="Bairros" hint="Quem mora fora da lista não consegue pedir entrega.">
          <div className="divide-y divide-border-divider">
            {['Centro', 'Vila Nova'].map((name) => (
              <Row
                key={name}
                plain
                title={name}
                trailing={
                  <>
                    <b>R$ 5,00</b>
                    <IconButton icon="pencil" label={`Editar ${name}`} />
                  </>
                }
              />
            ))}
          </div>
          <Button variant="text" icon="plus" className="justify-self-start">Adicionar bairro</Button>
        </Panel>
      </div>
    </Examples>
  )
}

export const content: Section = { id: 'content', title: 'Conteúdo', Content }
