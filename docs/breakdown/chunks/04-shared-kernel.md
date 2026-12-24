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
Código Kotlin comum a backend, site e app: dinheiro, validações, grupos de opções, prévia do carrinho e transições de estado.

## Dentro do escopo
- Módulo KMP com alvos JVM, Android, iOS e JS
- Dinheiro em inteiros, validações e grupos de opções
- Prévia do total do carrinho
- Transições de estado do pedido

## Fora do escopo
- Persistência e transporte
- Total oficial, que é sempre do servidor (`be-orders`)

## Parte de
- `domain-rules`: regras, modelos e exemplos de cálculo.
- `repo-foundation`: monorepo, ambiente local e CI.

## Entrega para os próximos
- Código Kotlin das regras, comum a backend, site e app.

## Pronto quando
- Os exemplos de domain-rules passam como testes em JVM e JS.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Relatório dos testes passando em JVM e JS com a tabela de exemplos de `domain-rules`.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- O servidor sempre recalcula o total. A prévia no cliente é só conveniência.
- Dinheiro em inteiros na menor unidade da moeda, para evitar erro de arredondamento.

## Perguntas em aberto para a sessão do chunk
- Como a web React obtém as mesmas regras: pacote gerado do Kotlin/JS ou cotação pelo servidor?
- Quanto o módulo pesa no script do site?
