# Módulo compartilhado de domínio (KMP)

| | |
|---|---|
| ID | `shared-kernel` |
| Área | Domínio |
| Tamanho | M |
| Onda | 2 |
| Depende de | `domain-rules` (regras, modelos e exemplos de cálculo), `repo-foundation` (monorepo, ambiente local e CI) |
| Libera | `be-order-slice` |
| Requisitos do PRD | PED-02, NF-06 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Código Kotlin comum a backend e app: dinheiro, validações, grupos de opções, prévia do carrinho e transições de estado.

## Dentro do escopo
- Módulo KMP com alvos JVM e iOS. O Android usa o artefato JVM
- Dinheiro em inteiros, validações e grupos de opções
- Prévia do total do carrinho
- Transições de estado do pedido

## Fora do escopo
- Persistência e transporte
- Horário da loja (`be-store-settings`)
- Cor da loja e monograma (`site-foundation`, `web-store-identity`)
- Regras em TypeScript do site (`site-assembly`, `site-cart`)
- Total oficial, que é sempre do servidor (`be-orders`)

## Parte de
- `domain-rules`: regras, modelos e exemplos de cálculo.
- `repo-foundation`: monorepo, ambiente local e CI.

## Entrega para os próximos
- Código Kotlin das regras, comum a backend e app.

## Pronto quando
- Os exemplos de preço, total e estados passam como testes na JVM, e o alvo iOS compila. O uso no Android é verificado em `app-scaffolding`.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Relatório dos testes passando com a tabela de exemplos de `domain-rules`.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- O servidor sempre recalcula o total. A prévia no cliente é só conveniência.
- Dinheiro em inteiros na menor unidade da moeda, para evitar erro de arredondamento.

## Decisões da sessão do chunk
- O BFF não usa o módulo: ele repassa o que o backend calcula.
