# BFF do site

| | |
|---|---|
| ID | `bff-storefront` |
| Área | BFF |
| Tamanho | M |
| Onda | 12 |
| Depende de | `be-order-lifecycle` (mudanças de estado e registro de eventos), `be-payments` (pagamentos e código Pix), `be-metrics` (registro de eventos e consultas de métricas) |
| Libera | `site-integration` |
| Requisitos do PRD | PED-01, PED-04, PED-05, SEG-05 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Dados da página da loja, criação e acompanhamento do pedido e eventos de métrica.

## Dentro do escopo
- Dados da página da loja. `assemblyAnimationEnabled` vai sempre como `false` até o M3
- Criação e acompanhamento do pedido
- Recebimento dos eventos de métrica

## Fora do escopo
- Telas do site

## Parte de
- `be-order-lifecycle`: mudanças de estado e registro de eventos.
- `be-payments`: pagamentos e código Pix.
- `be-metrics`: registro de eventos e consultas de métricas.

## Entrega para os próximos
- API real do site.

## Pronto quando
- Os testes de contrato do site passam contra o backend real.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger do BFF com o fluxo de compra completo.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Uma aplicação Spring separada e única para site e painel, na frente do monólito.
- O BFF não tem regra de negócio nem banco próprio: agrega, adapta e protege.

## Perguntas em aberto para a sessão do chunk
- O que pode ficar em cache sem mostrar preço ou esgotado errado?

## Para esta sessão, de `be-store-profile`
- Buscar a loja em `/storefront/stores/{slug}` no backend e apagar `TemporaryStoresConfig`.
- Se o link da resposta for diferente do pedido, redirecionar com 302, nunca com um permanente ([ADR 0018](../../decisions/0018-keep-every-link-of-a-store.md)).

## Para esta sessão, de `be-catalog`
- Buscar o cardápio em `/storefront/stores/{storeId}/menu` no backend e apagar `TemporaryMenuConfig`. Depois disso, `SampleMenu` pode ganhar tamanhos, opções e fotos.
- O backend não devolve `assemblyTemplate`, `assemblyRole` nem `drawing`. O BFF responde `null`.

## Para esta sessão, de `be-store-settings`
- `/storefront/stores/{slug}`, no backend, também traz abertura, horários e entrega, no formato do contrato. O endereço só vem com a retirada ligada, e `Store`, no BFF, hoje o exige.
- Faltam os meios de pagamento, que são de `be-payments`.
- `nextOpening`, no erro `STORE_CLOSED`, vem em segundos. O texto da página usa o instante de `availability`.

## Para esta sessão, de `be-admin`
- Uma loja bloqueada responde 404 em `/storefront/stores/{slug}` e no cardápio, como uma que não existe. Até esta sessão trocar as lojas temporárias, a página dela ainda abre, e só o pedido é recusado. Um cache não pode manter a loja aberta depois do bloqueio.

## Para esta sessão, de `be-orders`
- Falta a rota do acompanhamento: o backend responde em `/storefront/orders/{trackingCode}`, com `storeId`, sem a observação. O limite de requisições dela já existe em `PublicRouteLimits`.

## Para esta sessão, de `be-order-lifecycle`
- `GET /storefront/orders/{trackingCode}`, no backend, já traz `cancellationReason`, sem o texto da loja. Uma loja bloqueada continua respondendo 404.
