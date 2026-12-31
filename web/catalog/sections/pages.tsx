import { type ReactNode, useState } from 'react'
import { Button, IconLink } from '@/core/ui/Button'
import { FilterChips, SwitchRow } from '@/core/ui/choices'
import { ItemList, Panel, RowLink, Summary } from '@/core/ui/content'
import { Notice } from '@/core/ui/feedback'
import { PasswordField, TextField } from '@/core/ui/fields'
import type { IconName } from '@/core/ui/Icon'
import { Columns, DashboardShell, GatePage, HeaderAction, ListDetail, Page, StoreStatus, TabLink } from '@/core/ui/layout'
import { Tag } from '@/core/ui/Tag'
import type { Section } from '../section'

const tabs: { icon: IconName; label: string }[] = [
  { icon: 'receipt-text', label: 'Pedidos' },
  { icon: 'book-open', label: 'Cardápio' },
  { icon: 'history', label: 'Histórico' },
  { icon: 'store', label: 'Loja' },
]

function Shell({ current, children }: { current: string; children: ReactNode }) {
  return (
    <DashboardShell
      storeName="Brasa 27"
      status={<StoreStatus status="open" />}
      tabs={tabs.map((tab) => (
        <TabLink key={tab.label} {...tab} href="/" aria-current={tab.label === current ? 'page' : undefined} />
      ))}
    >
      {children}
    </DashboardShell>
  )
}

const orders = [
  { number: '148', name: 'Marina Souza', way: 'Entrega, Jardim América', status: 'Recebido' },
  { number: '147', name: 'Rafael Torres', way: 'Retirada', status: 'Recebido' },
  { number: '146', name: 'Dona Cida', way: 'Entrega, Vila Nova', status: 'Aceito' },
  { number: '145', name: 'Bruno Alves', way: 'Entrega, Centro', status: 'Em preparo' },
  { number: '144', name: 'Letícia Moraes', way: 'Entrega, Centro', status: 'Pronto' },
]

function Queue() {
  const [filter, setFilter] = useState('all')
  return (
    <Shell current="Pedidos">
      <Page title="Pedidos" actions={<HeaderAction icon="plus" label="Novo pedido" variant="secondary" />}>
        <ListDetail
          showing="list"
          list={
            <div className="grid grid-cols-1 gap-[14px]">
              <FilterChips
                label="Filtro"
                value={filter}
                onChange={setFilter}
                options={[
                  { value: 'all', label: 'Todos 5' },
                  { value: 'new', label: 'Novos 2' },
                  { value: 'ongoing', label: 'Em andamento 2' },
                  { value: 'ready', label: 'Prontos 1' },
                ]}
              />
              <div className="grid gap-2">
                {orders.map(({ number, name, way, status }, index) => (
                  <RowLink
                    key={number}
                    href="/"
                    aria-current={index === 0 ? 'true' : undefined}
                    leading={<strong className="min-w-[42px] font-heading text-title font-semibold">{number}</strong>}
                    title={name}
                    detail={way}
                    trailing={<Tag tone={status === 'Recebido' ? 'attention' : 'neutral'}>{status}</Tag>}
                  />
                ))}
              </div>
            </div>
          }
          detailLabel="Pedido 148"
          detail={
            <>
              <Panel title="Marina Souza">Rua das Acácias, 120, Apto 32</Panel>
              <Panel title="Itens">
                <ItemList items={[{ id: '1', name: '1 Duplo bacon', detail: 'Ao ponto, queijo cheddar', amount: 'R$ 40,90' }]} />
                <Summary rows={[{ label: 'Entrega', amount: 'R$ 5,00' }]} total={{ label: 'Total', amount: 'R$ 45,90' }} />
              </Panel>
            </>
          }
          detailBar={
            <>
              <Button>Aceitar pedido</Button>
              <Button variant="dangerText">Recusar</Button>
            </>
          }
        />
      </Page>
    </Shell>
  )
}

function Settings() {
  return (
    <Shell current="Loja">
      <Page title="Pagamento" back={<IconLink icon="arrow-left" label="Voltar" href="/" />} bar={<Button>Salvar</Button>}>
        <Columns>
          <Panel title="Pix">
            <SwitchRow label="Aceitar Pix" help="Direto para a sua conta" defaultChecked />
            <TextField label="Chave Pix" help="Chave aleatória. É a mais segura para divulgar." />
            <TextField label="Quem recebe" help="Como está no banco" defaultValue="Beatriz Dias" />
          </Panel>
          <Panel title="Na entrega ou retirada">
            <SwitchRow label="Dinheiro" help="O cliente informa o troco" defaultChecked />
            <SwitchRow label="Cartão" help="Débito ou crédito, na sua maquininha" defaultChecked />
          </Panel>
        </Columns>
      </Page>
    </Shell>
  )
}

function Entrance() {
  return (
    <GatePage
      title="Entrar"
      text="Acesse a sua loja."
      notice={<Notice tone="error" title="E-mail ou senha não conferem">Confira os dois e tente de novo.</Notice>}
      footer={<>Ainda não tem conta? <a href="/" className="font-semibold text-action-background underline">Criar conta</a></>}
    >
      <TextField label="E-mail" type="email" defaultValue="beatriz@brasa27.example" />
      <PasswordField label="Senha" defaultValue="12345678" />
      <Button>Entrar</Button>
      <Button variant="text">Esqueci minha senha</Button>
    </GatePage>
  )
}

export const queue: Section = { id: 'page-tab', title: 'Tela de aba, com lista e detalhe', Content: Queue, fullPage: true }
export const settings: Section = { id: 'page-inner', title: 'Tela de dentro', Content: Settings, fullPage: true }
export const entrance: Section = { id: 'page-gate', title: 'Tela sem abas', Content: Entrance, fullPage: true }
