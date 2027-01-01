# Checkout

| | |
|---|---|
| ID | `site-checkout` |
| Área | Site da loja |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia) |
| Libera | `site-integration` |
| Requisitos do PRD | PED-01, PED-04, PAG-03 |

## Unidades do inventário
- Checkout

## Objetivo
Dados do cliente, entrega ou retirada, pagamento e envio protegido contra repetição.

## Dentro do escopo
- Nome, telefone e endereço
- Entrega ou retirada
- Forma de pagamento e troco
- Envio protegido contra repetição

## Fora do escopo
- Pix (`site-tracking`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.

## Entrega para os próximos
- Envio do pedido.

## Pronto quando
- O pedido é enviado uma vez só ao stub, mesmo com toques repetidos.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo do checkout, incluindo toques repetidos gerando um pedido só.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- O M1 tem só a montagem simples. A animada fica para o M3 (ADR 0013).
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- O endereço usa busca por CEP?
- Os dados ficam salvos no aparelho para a próxima compra?

## Para esta sessão, de `be-orders`
- O BFF já aceita tamanho, opções, observação, bairro e endereço, e o backend aceita entrega.
- Repetir o envio com a mesma chave devolve o mesmo pedido, então `MAY_BE_DUPLICATED`, em `StorefrontTexts.kt`, pode dar lugar ao texto aprovado.
- A mesma chave com outro conteúdo recebe 422 com `IDEMPOTENCY_KEY_REUSED`: se o carrinho ou os dados mudarem, criar outra chave. Um pedido recusado não gasta a chave.
- 409 com `REQUEST_IN_PROGRESS`: o primeiro envio ainda está rodando. Repetir com a mesma chave.
- Entrega sem endereço, ou com rua ou número em branco, recebe 400 com o campo.
