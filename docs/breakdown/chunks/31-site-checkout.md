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

## Perguntas respondidas
- **CEP:** não usa. O bairro vem da lista da loja ou, com taxa única, é digitado e obrigatório.
- **Dados salvos:** nome, celular e endereço, só quando o cliente pede, separados por loja, por 90 dias. Um toque apaga.

## Para os próximos chunks
- `site-tracking`: a confirmação é a de `sent-order.ts` e `#confirmation`, em `CheckoutPage.kt`. Trocar por abrir `trackingUrl`. O checkout não guarda o código. Hoje, um resumo fica na aba para a recarga não parecer um carrinho vazio.
- `bff-storefront`: preencher `StoreMenu.paymentMethods`. Vazio, o checkout diz que a loja ainda não recebe pedidos.
- `site-integration`: entrega e Pix só foram testados com a API simulada, porque as lojas de exemplo só têm retirada.
- Um campo novo no formulário precisa de `id` próprio em cada parte. Sem ele, a releitura da página apaga o que o cliente digitou, e `CheckoutPageTest` falha.
