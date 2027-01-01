# Assistente de criação da loja

| | |
|---|---|
| ID | `web-onboarding` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 9 |
| Depende de | `web-product-editor` (editor de produto), `web-store-identity` (marca e divulgação da loja), `web-store-settings` (horários e entrega na web), `web-payment-settings` (configuração de pagamento na web) |
| Libera | `web-config-integration` |
| Requisitos do PRD | LOJ-01, LOJ-02 |

## Unidades do inventário
- Assistente de criação da loja

## Objetivo
Fluxo passo a passo da conta nova até o link pronto para compartilhar.

## Dentro do escopo
- Passo a passo reaproveitando os formulários
- Retomada de onde parou
- Chegada ao link pronto

## Fora do escopo
- Grupos de opções, feitos depois do assistente

## Parte de
- `web-product-editor`: editor de produto.
- `web-store-identity`: marca e divulgação da loja.
- `web-store-settings`: horários e entrega na web.
- `web-payment-settings`: configuração de pagamento na web.

## Entrega para os próximos
- Assistente de criação da loja.

## Pronto quando
- Uma conta nova chega ao link da loja, e o fluxo pode ser retomado.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo no celular da conta nova até o link.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.

## Perguntas em aberto para a sessão do chunk
- Quais passos são obrigatórios para abrir a loja?
- Oferecemos um cardápio modelo de açaí?

## Para esta sessão, de `be-store-profile`
- Depois de `SLUG_UNAVAILABLE` ou de uma falha de rede, consultar `GET /account`: a loja pode já ter sido criada.
- Uma conta tem até 5 lojas (`STORE_LIMIT_REACHED`).

## Para esta sessão, de `be-store-settings`
- Uma loja nasce sem horários, sem entrega e sem retirada. Até ter horário e uma das duas, ela recusa todo pedido.
