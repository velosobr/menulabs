# Portão do M0

| | |
|---|---|
| ID | `m0-gate` |
| Área | Infraestrutura e qualidade |
| Tamanho | S |
| Onda | 7 |
| Depende de | `site-order-slice` (página que cria um pedido real), `app-order-slice` (cliente de tempo real do app), `site-assembly-prototype` (página do produto com preço a cada escolha) |
| Libera | `be-metrics`, `be-push`, `be-store-profile`, `site-assembly`, `site-cart`, `site-checkout`, `site-menu`, `site-tracking`, `app-availability`, `app-history`, `app-manual-order`, `app-order-detail`, `app-order-queue`, `app-push`, `web-account-data`, `web-history`, `web-manual-order`, `web-menu-list`, `web-option-groups`, `web-order-detail`, `web-order-queue`, `web-payment-settings`, `web-product-editor`, `web-store-identity`, `web-store-settings` |
| Requisitos do PRD | NF-01, NF-02, NF-03 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Teste automático da fatia completa, medição de NF-01 e NF-02 em ambiente local e revisão das decisões de arquitetura.

## Dentro do escopo
- Teste automático da fatia completa
- Medição de NF-01 e NF-02 em ambiente local, com limitação de 4G
- Medição de NF-01 em um celular Android real, nas páginas da loja, do produto e do pedido
- Revisão dos ADRs do M0
- Ajuste do grafo se algo falhar

## Fora do escopo
- Medição no ambiente real (`pilot-readiness`)

## Parte de
- `site-order-slice`: página que cria um pedido real.
- `app-order-slice`: cliente de tempo real do app.
- `site-assembly-prototype`: página do produto com preço a cada escolha.

## Entrega para os próximos
- Arquitetura provada e teste da fatia.

## Pronto quando
- O teste da fatia passa, as medidas estão registradas e a arquitetura está aprovada.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo do pedido saindo do site e chegando ao painel, com as medidas lado a lado das metas.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Desenvolvimento local primeiro. A publicação é uma etapa própria no fim.
- Monorepo com código, commits e README principal em inglês.

## Perguntas em aberto para a sessão do chunk
- Quais metas mudam depois das medições? **Respondida:** nenhum valor muda. O PRD passou a dizer como cada meta é medida, e o teste ganhou um limite de 1 s para o pedido típico. Veja a [revisão do M0](../../decisions/m0-review.md).
