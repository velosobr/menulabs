import { useState } from 'react'
import { FilterChips, Option, OptionGroup, SegmentedControl, Stepper, SwitchRow } from '@/core/ui/choices'
import { Thumbnail } from '@/core/ui/content'
import { photo } from '../photo'
import { Example, Examples, type Section } from '../section'

function Choices() {
  const [filter, setFilter] = useState('all')
  const [way, setWay] = useState('delivery')
  const [quantity, setQuantity] = useState(1)
  return (
    <>
      <FilterChips
        label="Filtro"
        value={filter}
        onChange={setFilter}
        options={[
          { value: 'all', label: 'Todos 128' },
          { value: 'new', label: 'Novos 99' },
          { value: 'ongoing', label: 'Em andamento 24' },
          { value: 'ready', label: 'Prontos 5' },
        ]}
      />
      <Examples>
        <SegmentedControl
          label="Como o cliente recebe"
          value={way}
          onChange={setWay}
          options={[
            { value: 'delivery', label: 'Entrega', icon: 'bike' },
            { value: 'pickup', label: 'Retirada', icon: 'store' },
          ]}
        />
        <Example title="Quantidade">
          <Stepper label="Duplo bacon" value={quantity} minimum={1} maximum={5} onChange={setQuantity} />
        </Example>
        <OptionGroup label="Motivo">
          <Option name="reason" label="Item indisponível" defaultChecked />
          <Option name="reason" label="Loja sem condições de atender agora" />
          <Option name="reason" label="Pix não pago" disabled />
        </OptionGroup>
        <OptionGroup label="Adicionais">
          <Option type="checkbox" label="Queijo cheddar" trailing="R$ 4,00" defaultChecked />
          <Option type="checkbox" label="Ovo" help="De galinha caipira" trailing="R$ 3,00" />
        </OptionGroup>
        <div>
          <SwitchRow label="Aceitar Pix" help="Direto para a sua conta" defaultChecked />
          <SwitchRow label="Dinheiro" help="O cliente informa o troco" />
          <SwitchRow label="Cartão" help="Sem conexão para mudar" disabled />
        </div>
        <div className="grid gap-2">
          <SwitchRow card label="Duplo bacon" help="R$ 36,90" leading={<Thumbnail photoUrl={photo} />} defaultChecked />
          <SwitchRow card label="Limonada" help="Esgotado" leading={<Thumbnail muted />} />
        </div>
      </Examples>
    </>
  )
}

export const choices: Section = { id: 'choices', title: 'Escolhas', Content: Choices }
