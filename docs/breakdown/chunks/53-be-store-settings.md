# Horários e entrega

| | |
|---|---|
| ID | `be-store-settings` |
| Área | Backend |
| Tamanho | M |
| Onda | 9 |
| Depende de | `be-store-profile` (loja, marca e link) |
| Libera | `be-orders` |
| Requisitos do PRD | LOJ-03, LOJ-04 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Horários, pausa manual, taxas por bairro ou fixa, retirada e pedido mínimo.

## Dentro do escopo
- Horários e pausa manual
- Taxa por bairro ou valor fixo
- Pedido mínimo, entrega e retirada

## Fora do escopo
- Taxa por distância (LOJ-07)

## Parte de
- `be-store-profile`: loja, marca e link.

## Entrega para os próximos
- Loja aberta ou fechada e taxa de entrega.

## Pronto quando
- O backend responde se a loja está aberta e quanto custa entregar em cada bairro.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger com a taxa de bairros diferentes e a loja aberta e fechada.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- O pedido mínimo vale também para retirada?
- Como tratar horário que passa da meia-noite?

## Para esta sessão, de `be-store-profile`
- Horários e entrega ficam no módulo `:backend:stores`, com versão própria: pausar a loja não pode derrubar a edição da marca.
- As lojas de exemplo do backend ficam em `SampleStores`.

## Para esta sessão, de `be-catalog`
- Implementar `StoreOrderRules`, em `:common`, com moeda, horários, entrega e pagamento da loja, e apagar `TemporaryOrderRulesConfig`. Hoje só o ambiente local aceita pedidos, para retirada.
