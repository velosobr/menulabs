# Proposal

Chunk: `app-order-slice` (`docs/breakdown/chunks/24-app-order-slice.md`).
Requisitos do PRD: PAI-01 (sem o aviso sonoro) e PAI-04 (Android e desktop). Ajuda a provar NF-02 e NF-03 até o lojista.

## Why

O pedido já chega ao BFF em tempo real, mas nenhum app o recebe. Falta provar que ele aparece em Android e no desktop, e que uma queda de rede atrasa o pedido, mas nunca o esconde.

## What Changes

- Cliente de tempo real no app: carrega a fila, segue as mudanças e volta sozinho com o último cursor.
- Lista mínima de pedidos, com as partes do design aprovado que cabem nesta fatia, em claro e escuro.
- Aviso de falta de conexão, com o horário do último contato com o servidor.
- Ao sair da tela, o app fecha a conexão. Ao voltar, mostra a última lista e busca o que faltou.
- O app de desenvolvimento abre direto a fila de uma loja local.
- ADR 0014: quando o app mantém a conexão aberta.

São seis PRs empilhados: leitura da fila e do canal; recuperação; tema escuro; partes da lista; lista de pedidos; arquivamento.

### Provisório nesta fatia

| O que | Até |
|---|---|
| A loja vem da configuração do build de desenvolvimento. O app publicado não tem loja e abre "Suas lojas" | `app-auth` |
| Sem sessão: quem alcança o BFF lê os pedidos. Só existem lojas no ambiente local | `bff-auth`, `app-auth` |

### Fora do escopo

| O que | Chunk |
|---|---|
| Alerta sonoro, filtros, pagamento no cartão, ações e abas | `app-order-queue` |
| Fontes e componentes do design system | `app-design-system` |
| Aviso com o app fechado ou em segundo plano | `be-push`, `app-push` |
| Detalhe do pedido | `app-order-detail` |
| Desktop minimizado que avisa | `app-desktop` |

## Capabilities

### New Capabilities

- `dashboard-app-orders`: lista de pedidos do app, atualizada em tempo real, com recuperação depois de queda e de segundo plano.

### Modified Capabilities

- `dashboard-app-runtime`: tema escuro e escolha da loja antes do login.
- `log-privacy`: dados do pedido fora do log do app.

## Impact

- `app/` e `gradle/libs.versions.toml`. `bff/`, `backend/` e `storefront/` não mudam.
- `docs/decisions/`, `CONTRIBUTING.md` e `docs/breakdown/`.
- Dependência nova: `kotlinx-datetime`, gratuita e de código aberto, para mostrar horários no fuso do aparelho.
