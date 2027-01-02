# MenuLabs: breakdown do projeto

> Plano inicial criado com Project Breakdown em 24/12/2026. É o contexto de partida das sessões de cada chunk, não uma especificação viva. Cada sessão produz seus próprios documentos detalhados.

## Visão
A MenuLabs permite que qualquer pequeno negócio de comida crie seu próprio delivery, com a sua marca, sem comissão e sem limite de pedidos. O cliente final compra por um site leve, aberto por um link no WhatsApp. O lojista atende por um painel web ou por um aplicativo. O projeto é open source, tem um plano único e barato (seção 9 do PRD) e também serve para estudar desenvolvimento guiado por IA. A primeira loja do piloto é o **Açaí do Brunão**.

## Produtos

| Produto | Para quem | Onde roda no M1 |
|---|---|---|
| Site da loja | Cliente final | Navegador do celular e do computador |
| Painel web | Lojista | Navegador do celular e do computador, com as 16 telas |
| App do painel | Lojista | Android e desktop, só com a operação do dia |

## Escopo da primeira versão
**Dentro:** M0 e todos os requisitos P0 do PRD, app do painel em desktop, endpoints administrativos, métricas próprias e assistente de criação da loja.

**Fora:**
- Seção 5.2 do PRD, exceto o desktop, que entrou no M1.
- Itens P1 e P2 do PRD.
- Painel em iOS e app do entregador: M2.
- Montagem animada do produto: M3, no grafo como `site-assembly-animated`.
- Impressão do pedido na cozinha (PAI-07): M2, já no grafo como `app-order-printing`.
- App para o cliente final: no máximo uma possibilidade para o M3.

## Stack

| Área | Escolha | Motivo principal | Alternativas consideradas |
|---|---|---|---|
| Backend | Spring Boot 4 + Kotlin, monólito modular, Postgres | Decidido no PRD e coberto pelas skills | Microsserviços |
| BFF | Aplicação Spring separada, única | Pedido do usuário; uma entrada para os três clientes | Módulo do monólito; um BFF por cliente |
| Site da loja | HTML em Kotlin no BFF + TypeScript no navegador | Carga leve, prévia do link e tecnologia comum para código gerado por IA | Kotlin/JS, Kobweb, Kilua, React com servidor próprio |
| Painel web | React + TypeScript | Web madura e acessível | Compose para web, ainda em beta |
| App do painel | KMP + Compose Multiplatform | Android, desktop e iOS com um código | Só Android |
| Login | E-mail e senha, JWT e refresh token | Coberto pela skill `spring` | Google, código por e-mail |
| Publicação | Em aberto, decidida em `deploy` | Local primeiro | VPS, PaaS, nuvem grande |

## Áreas

| Área | O que cobre | Chunks |
|---|---|---|
| Domínio | Regras, modelos e código comum | 2 |
| Design | Identidade da MenuLabs e tokens | 1 |
| Contrato da API | Contratos entre clientes, BFF e backend | 1 |
| Infraestrutura e qualidade | Monorepo, CI, portões, publicação e backup | 7 |
| Backend | Monólito modular, banco e integrações | 17 |
| BFF | Porta de entrada única para os clientes e HTML do site | 6 |
| Site da loja | Compra pelo cliente final | 10 |
| App do painel (Compose) | Operação do dia em Android e desktop | 13 |
| Painel web (React) | Painel completo do lojista no navegador | 17 |

## Inventário de superfícies

| Área | Unidade | Chunk |
|---|---|---|
| App do painel (Compose) | Entrar | `app-auth` |
| Painel web (React) | Entrar e criar conta | `web-auth` |
| Painel web (React) | Recuperar acesso | `web-auth` |
| Site da loja | Montagem do produto | `site-assembly` |
| Site da loja | Carrinho | `site-cart` |
| Site da loja | Checkout | `site-checkout` |
| Site da loja | Página da loja | `site-menu` |
| Site da loja | Acompanhamento do pedido | `site-tracking` |
| App do painel (Compose) | Esgotado e pausa | `app-availability` |
| App do painel (Compose) | Histórico e total do dia | `app-history` |
| App do painel (Compose) | Lançar pedido manual | `app-manual-order` |
| App do painel (Compose) | Detalhe do pedido | `app-order-detail` |
| App do painel (Compose) | Fila de pedidos | `app-order-queue` |
| Painel web (React) | Conta e dados | `web-account-data` |
| Painel web (React) | Histórico e total do dia | `web-history` |
| Painel web (React) | Lançar pedido manual | `web-manual-order` |
| Painel web (React) | Lista do cardápio | `web-menu-list` |
| Painel web (React) | Editor de grupos de opções | `web-option-groups` |
| Painel web (React) | Detalhe do pedido | `web-order-detail` |
| Painel web (React) | Fila de pedidos | `web-order-queue` |
| Painel web (React) | Pagamento | `web-payment-settings` |
| Painel web (React) | Editor de produto | `web-product-editor` |
| Painel web (React) | Marca da loja | `web-store-identity` |
| Painel web (React) | Compartilhar | `web-store-identity` |
| Painel web (React) | Horários e pausa | `web-store-settings` |
| Painel web (React) | Entrega | `web-store-settings` |
| Painel web (React) | Assistente de criação da loja | `web-onboarding` |
| Sem tela | Endpoints administrativos | `be-admin` |
| Sem tela | Anonimização periódica de pedidos antigos | `be-privacy` |
| Sem tela | Envio de push para Android | `be-push` |
| Sem tela | Envio de e-mail para recuperar acesso | `be-account-recovery` |
| Sem tela | Backup diário com restauração | `backup` |

## Fundações existentes
Nenhuma. O projeto começa do zero; só existe o `PRD.md`.

## Regras do projeto
- **Todo PR traz um entregável demonstrável:** print, vídeo, log, Swagger ou equivalente. Sem ele, o chunk não está pronto. Cada arquivo de chunk diz o que mostrar.
- O M1 tem só a montagem simples, uma experiência completa para qualquer comida. A animada fica para o M3.
- As regras do domínio são fechadas na onda 1, antes de quem as usa.
- As telas são feitas sobre o contrato com API simulada. Um chunk de integração por cliente liga tudo ao BFF; na web são dois.
- Nenhuma funcionalidade começa antes de `m0-gate` provar a arquitetura.
- O planejamento de cada chunk usa OpenSpec: um chunk vira uma ou mais mudanças em `openspec/changes/`.
- Decisões de arquitetura viram ADR com `/architecture-decision-record`, em `docs/decisions/`.
- A publicação só começa depois de tudo verificado em ambiente local.

## ADRs

| Decisão | Situação |
|---|---|
| Monólito modular no backend | [0001](../decisions/0001-use-a-modular-monolith-for-the-backend.md) |
| BFF separado na frente do monólito | [0002](../decisions/0002-put-a-single-bff-in-front-of-the-backend.md) |
| Painel em React e app em Compose | [0003](../decisions/0003-build-the-dashboard-with-react-and-compose.md) |
| Framework do site da loja (ADR 1 do PRD) | [0004](../decisions/0004-render-the-storefront-in-the-bff-with-typescript-in-the-browser.md) |
| Componentes do painel web sobre os elementos do navegador | [0016](../decisions/0016-write-the-dashboard-components-on-native-elements.md) |
| HTML com kotlinx.html e TypeScript puro no site | [0011](../decisions/0011-write-the-storefront-with-kotlinx-html-and-plain-typescript.md) |
| Conexão do app aberta só com a tela visível | [0014](../decisions/0014-follow-orders-in-the-app-only-while-it-is-visible.md) |
| Alerta do app até cada pedido ser aberto naquele aparelho | [0024](../decisions/0024-ring-in-the-app-until-each-order-is-opened.md) |
| Mudança de estado confirmada pelo servidor antes de aparecer no app | [0029](../decisions/0029-ask-the-server-before-saying-that-a-change-failed.md) |
| Build Gradle único no monorepo | [0005](../decisions/0005-use-a-single-gradle-build-for-the-monorepo.md) |
| Montagem animada adiada para o M3 (ADR 2 do PRD) | [0013](../decisions/0013-postpone-the-animated-assembly-to-m3.md) |
| Isolamento entre lojas (ADR 3 do PRD) | [0008](../decisions/0008-isolate-stores-with-row-level-security.md) |
| Autenticação (ADR 4 do PRD) | [0012](../decisions/0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md) |
| Sessão do painel web na memória e em cookie `HttpOnly` | [0017](../decisions/0017-keep-the-web-session-in-memory-and-an-http-only-cookie.md) |
| Formato da sessão decidido pelo cabeçalho `Origin` | [0019](../decisions/0019-let-the-origin-header-choose-how-a-session-travels.md) |
| Limite de requisições contado na memória do BFF | [0020](../decisions/0020-count-requests-in-the-memory-of-the-bff.md) |
| Sessão do app na área protegida de cada sistema | [0022](../decisions/0022-keep-the-app-session-in-the-protected-storage-of-each-system.md) |
| Opções dentro de cada produto do cardápio | [0023](../decisions/0023-keep-the-options-inside-each-product.md) |
| Operações administrativas registradas, por contas listadas na configuração | [0025](../decisions/0025-operate-the-platform-with-recorded-operations.md) |
| Versão própria para cada ajuste da loja, e nenhuma para a pausa | [0026](../decisions/0026-give-each-setting-of-a-store-its-own-version.md) |
| Chave de repetição e código de acompanhamento guardados com o pedido | [0027](../decisions/0027-keep-the-idempotency-key-and-a-random-code-in-each-order.md) |
| Mudanças do pedido registradas com a conta de quem as fez, sem desfazer | [0030](../decisions/0030-record-each-change-of-an-order-with-its-account.md) |
| Código Pix gerado com a chave atual da loja, e troca da chave com a senha de novo | [0032](../decisions/0032-build-the-pix-code-from-the-current-key-of-the-store.md) |
| Tempo real e notificações (ADR 5 do PRD) | [0009](../decisions/0009-send-order-changes-with-server-sent-events.md) |
| Uma conexão do BFF com o backend por painel | [0010](../decisions/0010-keep-one-backend-stream-for-each-dashboard.md) |
| Contrato e versionamento (ADR 6 do PRD) | [0006](../decisions/0006-write-the-client-api-contract-first-and-only-add-to-it.md) |
| App no build só com o SDK do Android | [0007](../decisions/0007-build-the-app-only-when-the-android-sdk-is-present.md) |
| Imagens redesenhadas e servidas pelo próprio identificador | [0015](../decisions/0015-redraw-every-image-and-serve-it-by-its-own-id.md) |
| Link da loja pode mudar, e os antigos continuam dela | [0018](../decisions/0018-keep-every-link-of-a-store.md) |
| Hospedagem (ADR 7 do PRD) | Sai de `deploy` |
| Fronteira entre núcleo aberto e Pro (ADR 8) | Em aberto; não bloqueia o M1 |

## Ondas

| Onda | Chunks que podem andar em paralelo |
|---|---|
| 1 | `domain-rules` (Domínio, M), `design-direction` (Design, M), `repo-foundation` (Infraestrutura e qualidade, M) |
| 2 | `shared-kernel` (Domínio, M), `api-contract` (Contrato da API, M), `be-scaffolding` (Backend, M), `bff-scaffolding` (BFF, M), `app-scaffolding` (App do painel (Compose), M), `web-scaffolding` (Painel web (React), M) |
| 3 | `be-tenant-isolation` (Backend, M), `site-foundation` (Site da loja, M), `app-design-system` (App do painel (Compose), M), `web-design-system` (Painel web (React), M) |
| 4 | `be-auth` (Backend, M), `be-media` (Backend, S), `be-order-slice` (Backend, M), `site-assembly-prototype` (Site da loja, M), `app-auth` (App do painel (Compose), S), `web-auth` (Painel web (React), M) |
| 5 | `be-account-recovery` (Backend, S), `bff-auth` (BFF, M), `bff-order-slice` (BFF, M) |
| 6 | `site-order-slice` (Site da loja, S), `app-order-slice` (App do painel (Compose), S) |
| 7 | `m0-gate` (Infraestrutura e qualidade, S) |
| 8 | `be-metrics` (Backend, S), `be-push` (Backend, S), `be-store-profile` (Backend, S), `site-assembly` (Site da loja, M), `site-cart` (Site da loja, S), `site-checkout` (Site da loja, M), `site-menu` (Site da loja, M), `site-tracking` (Site da loja, M), `app-availability` (App do painel (Compose), S), `app-history` (App do painel (Compose), S), `app-manual-order` (App do painel (Compose), M), `app-order-detail` (App do painel (Compose), M), `app-order-queue` (App do painel (Compose), M), `app-push` (App do painel (Compose), S), `web-account-data` (Painel web (React), S), `web-history` (Painel web (React), S), `web-manual-order` (Painel web (React), M), `web-menu-list` (Painel web (React), M), `web-option-groups` (Painel web (React), M), `web-order-detail` (Painel web (React), M), `web-order-queue` (Painel web (React), M), `web-payment-settings` (Painel web (React), S), `web-product-editor` (Painel web (React), M), `web-store-identity` (Painel web (React), S), `web-store-settings` (Painel web (React), M) |
| 9 | `be-admin` (Backend, S), `be-catalog` (Backend, M), `be-store-settings` (Backend, M), `app-desktop` (App do painel (Compose), S), `web-onboarding` (Painel web (React), M) |
| 10 | `be-orders` (Backend, M) |
| 11 | `be-order-lifecycle` (Backend, M), `be-payments` (Backend, M) |
| 12 | `be-order-history` (Backend, S), `be-privacy` (Backend, M), `bff-storefront` (BFF, M) |
| 13 | `bff-panel-config` (BFF, M), `bff-panel-operations` (BFF, M), `site-integration` (Site da loja, M) |
| 14 | `app-integration` (App do painel (Compose), M), `web-config-integration` (Painel web (React), M), `web-operations-integration` (Painel web (React), M) |
| 15 | `release-e2e` (Infraestrutura e qualidade, M) |
| 16 | `purchase-security-review` (Infraestrutura e qualidade, M) |
| 17 | `deploy` (Infraestrutura e qualidade, M) |
| 18 | `backup` (Infraestrutura e qualidade, S) |
| 19 | `pilot-readiness` (Infraestrutura e qualidade, S) |
| 20 | `app-order-printing` (App do painel (Compose), M, M2), `site-assembly-animated` (Site da loja, L, M3) |

**Caminho crítico:** `repo-foundation` → `be-scaffolding` → `be-tenant-isolation` → `be-order-slice` → `bff-order-slice` → `site-order-slice` → `m0-gate` → `be-store-profile` → `be-catalog` → `be-orders` → `be-order-lifecycle` → `be-privacy` → `bff-panel-config` → `web-config-integration` → `release-e2e` → `purchase-security-review` → `deploy` → `backup` → `pilot-readiness`

Depois do `m0-gate`, o caminho crítico continua por `be-media`, da onda 4, que `be-store-profile` também espera.

## Índice de chunks

| # | Chunk | Área | Tamanho | Onda | Depende de | Libera |
|---|---|---|---|---|---|---|
| 01 | [Regras e modelos do domínio](chunks/01-domain-rules.md) | Domínio | M | 1 | nenhum | `shared-kernel`, `api-contract` |
| 02 | [Direção visual e tokens](chunks/02-design-direction.md) | Design | M | 1 | nenhum | `site-foundation`, `app-design-system`, `web-design-system` |
| 03 | [Fundação do monorepo](chunks/03-repo-foundation.md) | Infraestrutura e qualidade | M | 1 | nenhum | `shared-kernel`, `be-scaffolding`, `bff-scaffolding`, `app-scaffolding`, `web-scaffolding` |
| 04 | [Módulo compartilhado de domínio (KMP)](chunks/04-shared-kernel.md) | Domínio | M | 2 | `domain-rules`, `repo-foundation` | `be-order-slice` |
| 05 | [Contrato da API](chunks/05-api-contract.md) | Contrato da API | M | 2 | `domain-rules` | `be-auth`, `be-order-slice`, `app-auth`, `web-auth` |
| 06 | [Base do backend](chunks/06-be-scaffolding.md) | Backend | M | 2 | `repo-foundation` | `be-tenant-isolation` |
| 07 | [Base do BFF](chunks/07-bff-scaffolding.md) | BFF | M | 2 | `repo-foundation` | `site-foundation`, `bff-auth`, `bff-order-slice` |
| 08 | [Base do app do painel](chunks/08-app-scaffolding.md) | App do painel (Compose) | M | 2 | `repo-foundation` | `app-design-system`, `app-order-slice` |
| 09 | [Base do painel web](chunks/09-web-scaffolding.md) | Painel web (React) | M | 2 | `repo-foundation` | `web-design-system` |
| 10 | [Isolamento entre lojas](chunks/10-be-tenant-isolation.md) | Backend | M | 3 | `be-scaffolding` | `be-auth`, `be-media`, `be-order-slice` |
| 11 | [Base do site da loja](chunks/11-site-foundation.md) | Site da loja | M | 3 | `bff-scaffolding`, `design-direction` | `site-assembly-prototype`, `site-order-slice` |
| 12 | [Design system do app](chunks/12-app-design-system.md) | App do painel (Compose) | M | 3 | `app-scaffolding`, `design-direction` | `app-auth`, `app-availability`, `app-history`, `app-manual-order`, `app-order-detail`, `app-order-queue` |
| 13 | [Design system da web](chunks/13-web-design-system.md) | Painel web (React) | M | 3 | `web-scaffolding`, `design-direction` | `web-auth`, `web-account-data`, `web-history`, `web-manual-order`, `web-menu-list`, `web-option-groups`, `web-order-detail`, `web-order-queue`, `web-payment-settings`, `web-product-editor`, `web-store-identity`, `web-store-settings` |
| 14 | [Contas e autenticação](chunks/14-be-auth.md) | Backend | M | 4 | `be-tenant-isolation`, `api-contract` | `be-account-recovery`, `bff-auth`, `be-push`, `be-store-profile` |
| 15 | [Imagens](chunks/15-be-media.md) | Backend | S | 4 | `be-tenant-isolation` | `be-store-profile` |
| 16 | [Fatia do pedido no backend](chunks/16-be-order-slice.md) | Backend | M | 4 | `be-tenant-isolation`, `shared-kernel`, `api-contract` | `bff-order-slice` |
| 17 | [Protótipo da montagem do produto](chunks/17-site-assembly-prototype.md) | Site da loja | M | 4 | `site-foundation` | `m0-gate` |
| 18 | [Entrada no app](chunks/18-app-auth.md) | App do painel (Compose) | S | 4 | `app-design-system`, `api-contract` | `app-integration` |
| 19 | [Conta e acesso na web](chunks/19-web-auth.md) | Painel web (React) | M | 4 | `web-design-system`, `api-contract` | `web-config-integration`, `web-operations-integration` |
| 20 | [Recuperação de acesso por e-mail](chunks/20-be-account-recovery.md) | Backend | S | 5 | `be-auth` | `be-admin`, `bff-panel-config` |
| 21 | [Sessão e proteção no BFF](chunks/21-bff-auth.md) | BFF | M | 5 | `bff-scaffolding`, `be-auth` | `bff-panel-config`, `bff-panel-operations` |
| 22 | [Fatia do pedido no BFF](chunks/22-bff-order-slice.md) | BFF | M | 5 | `bff-scaffolding`, `be-order-slice` | `site-order-slice`, `app-order-slice` |
| 23 | [Fatia do pedido no site](chunks/23-site-order-slice.md) | Site da loja | S | 6 | `site-foundation`, `bff-order-slice` | `m0-gate` |
| 24 | [Fatia do pedido no app](chunks/24-app-order-slice.md) | App do painel (Compose) | S | 6 | `app-scaffolding`, `bff-order-slice` | `m0-gate` |
| 25 | [Portão do M0](chunks/25-m0-gate.md) | Infraestrutura e qualidade | S | 7 | `site-order-slice`, `app-order-slice`, `site-assembly-prototype` | `be-metrics`, `be-push`, `be-store-profile`, `site-assembly`, `site-cart`, `site-checkout`, `site-menu`, `site-tracking`, `app-availability`, `app-history`, `app-manual-order`, `app-order-detail`, `app-order-queue`, `app-push`, `web-account-data`, `web-history`, `web-manual-order`, `web-menu-list`, `web-option-groups`, `web-order-detail`, `web-order-queue`, `web-payment-settings`, `web-product-editor`, `web-store-identity`, `web-store-settings` |
| 26 | [Métricas de produto](chunks/26-be-metrics.md) | Backend | S | 8 | `m0-gate` | `bff-storefront` |
| 27 | [Push de novo pedido](chunks/27-be-push.md) | Backend | S | 8 | `m0-gate`, `be-auth` | `bff-panel-operations` |
| 28 | [Loja e marca](chunks/28-be-store-profile.md) | Backend | S | 8 | `m0-gate`, `be-auth`, `be-media` | `be-admin`, `be-catalog`, `be-store-settings` |
| 29 | [Montagem do produto](chunks/29-site-assembly.md) | Site da loja | M | 8 | `m0-gate` | `site-integration` |
| 30 | [Carrinho](chunks/30-site-cart.md) | Site da loja | S | 8 | `m0-gate` | `site-integration` |
| 31 | [Checkout](chunks/31-site-checkout.md) | Site da loja | M | 8 | `m0-gate` | `site-integration` |
| 32 | [Página da loja](chunks/32-site-menu.md) | Site da loja | M | 8 | `m0-gate` | `site-integration` |
| 33 | [Acompanhamento do pedido](chunks/33-site-tracking.md) | Site da loja | M | 8 | `m0-gate` | `site-integration` |
| 34 | [Esgotado e pausa no app](chunks/34-app-availability.md) | App do painel (Compose) | S | 8 | `m0-gate`, `app-design-system` | `app-integration` |
| 35 | [Histórico no app](chunks/35-app-history.md) | App do painel (Compose) | S | 8 | `m0-gate`, `app-design-system` | `app-integration` |
| 36 | [Pedido manual no app](chunks/36-app-manual-order.md) | App do painel (Compose) | M | 8 | `m0-gate`, `app-design-system` | `app-integration` |
| 37 | [Detalhe do pedido no app](chunks/37-app-order-detail.md) | App do painel (Compose) | M | 8 | `m0-gate`, `app-design-system` | `app-integration` |
| 38 | [Fila de pedidos no app](chunks/38-app-order-queue.md) | App do painel (Compose) | M | 8 | `m0-gate`, `app-design-system` | `app-desktop` |
| 39 | [Push no Android](chunks/39-app-push.md) | App do painel (Compose) | S | 8 | `m0-gate` | `app-integration` |
| 40 | [Conta e dados na web](chunks/40-web-account-data.md) | Painel web (React) | S | 8 | `m0-gate`, `web-design-system` | `web-config-integration` |
| 41 | [Histórico na web](chunks/41-web-history.md) | Painel web (React) | S | 8 | `m0-gate`, `web-design-system` | `web-operations-integration` |
| 42 | [Pedido manual na web](chunks/42-web-manual-order.md) | Painel web (React) | M | 8 | `m0-gate`, `web-design-system` | `web-operations-integration` |
| 43 | [Lista do cardápio](chunks/43-web-menu-list.md) | Painel web (React) | M | 8 | `m0-gate`, `web-design-system` | `web-config-integration`, `web-operations-integration` |
| 44 | [Editor de grupos de opções](chunks/44-web-option-groups.md) | Painel web (React) | M | 8 | `m0-gate`, `web-design-system` | `web-config-integration` |
| 45 | [Detalhe do pedido na web](chunks/45-web-order-detail.md) | Painel web (React) | M | 8 | `m0-gate`, `web-design-system` | `web-operations-integration` |
| 46 | [Fila de pedidos na web](chunks/46-web-order-queue.md) | Painel web (React) | M | 8 | `m0-gate`, `web-design-system` | `web-operations-integration` |
| 47 | [Pagamento na web](chunks/47-web-payment-settings.md) | Painel web (React) | S | 8 | `m0-gate`, `web-design-system` | `web-onboarding` |
| 48 | [Editor de produto](chunks/48-web-product-editor.md) | Painel web (React) | M | 8 | `m0-gate`, `web-design-system` | `web-onboarding` |
| 49 | [Marca e divulgação](chunks/49-web-store-identity.md) | Painel web (React) | S | 8 | `m0-gate`, `web-design-system` | `web-onboarding` |
| 50 | [Horários e entrega na web](chunks/50-web-store-settings.md) | Painel web (React) | M | 8 | `m0-gate`, `web-design-system` | `web-onboarding` |
| 51 | [Operações administrativas](chunks/51-be-admin.md) | Backend | S | 9 | `be-store-profile`, `be-account-recovery` | `release-e2e` |
| 52 | [Cardápio](chunks/52-be-catalog.md) | Backend | M | 9 | `be-store-profile` | `be-orders` |
| 53 | [Horários e entrega](chunks/53-be-store-settings.md) | Backend | M | 9 | `be-store-profile` | `be-orders` |
| 54 | [Finalização do desktop](chunks/54-app-desktop.md) | App do painel (Compose) | S | 9 | `app-order-queue` | `app-integration` |
| 55 | [Assistente de criação da loja](chunks/55-web-onboarding.md) | Painel web (React) | M | 9 | `web-product-editor`, `web-store-identity`, `web-store-settings`, `web-payment-settings` | `web-config-integration` |
| 56 | [Criação do pedido](chunks/56-be-orders.md) | Backend | M | 10 | `be-catalog`, `be-store-settings` | `be-order-lifecycle`, `be-payments` |
| 57 | [Ciclo de vida do pedido](chunks/57-be-order-lifecycle.md) | Backend | M | 11 | `be-orders` | `be-order-history`, `be-privacy`, `bff-storefront` |
| 58 | [Pagamentos](chunks/58-be-payments.md) | Backend | M | 11 | `be-orders` | `be-privacy`, `bff-storefront`, `bff-panel-operations` |
| 59 | [Histórico e total do dia](chunks/59-be-order-history.md) | Backend | S | 12 | `be-order-lifecycle` | `bff-panel-operations` |
| 60 | [Privacidade e exportação](chunks/60-be-privacy.md) | Backend | M | 12 | `be-order-lifecycle`, `be-payments` | `bff-panel-config` |
| 61 | [BFF do site](chunks/61-bff-storefront.md) | BFF | M | 12 | `be-order-lifecycle`, `be-payments`, `be-metrics` | `site-integration` |
| 62 | [BFF da configuração](chunks/62-bff-panel-config.md) | BFF | M | 13 | `bff-auth`, `be-privacy`, `be-account-recovery` | `web-config-integration` |
| 63 | [BFF da operação](chunks/63-bff-panel-operations.md) | BFF | M | 13 | `bff-auth`, `be-order-history`, `be-payments`, `be-push` | `app-integration`, `web-operations-integration` |
| 64 | [Integração do site](chunks/64-site-integration.md) | Site da loja | M | 13 | `site-menu`, `site-assembly`, `site-cart`, `site-checkout`, `site-tracking`, `bff-storefront` | `release-e2e` |
| 65 | [Integração do app](chunks/65-app-integration.md) | App do painel (Compose) | M | 14 | `app-auth`, `app-order-detail`, `app-manual-order`, `app-history`, `app-availability`, `app-push`, `app-desktop`, `bff-panel-operations` | `release-e2e` |
| 66 | [Integração da configuração na web](chunks/66-web-config-integration.md) | Painel web (React) | M | 14 | `web-auth`, `web-menu-list`, `web-option-groups`, `web-onboarding`, `web-account-data`, `bff-panel-config` | `release-e2e` |
| 67 | [Integração da operação na web](chunks/67-web-operations-integration.md) | Painel web (React) | M | 14 | `web-auth`, `web-order-queue`, `web-order-detail`, `web-manual-order`, `web-history`, `web-menu-list`, `bff-panel-operations` | `release-e2e` |
| 68 | [Verificação completa local](chunks/68-release-e2e.md) | Infraestrutura e qualidade | M | 15 | `site-integration`, `app-integration`, `web-operations-integration`, `web-config-integration`, `be-admin` | `purchase-security-review` |
| 69 | [Revisão de segurança da compra](chunks/69-purchase-security-review.md) | Infraestrutura e qualidade | M | 16 | `release-e2e` | `deploy` |
| 70 | [Publicação](chunks/70-deploy.md) | Infraestrutura e qualidade | M | 17 | `purchase-security-review` | `backup` |
| 71 | [Backup e restauração](chunks/71-backup.md) | Infraestrutura e qualidade | S | 18 | `deploy` | `pilot-readiness` |
| 72 | [Prontidão para o piloto](chunks/72-pilot-readiness.md) | Infraestrutura e qualidade | S | 19 | `backup` | `app-order-printing`, `site-assembly-animated` |
| 73 | [Montagem animada (M3)](chunks/73-site-assembly-animated.md) | Site da loja | L | 20 | `pilot-readiness` | nenhum |
| 74 | [Impressão do pedido (M2)](chunks/74-app-order-printing.md) | App do painel (Compose) | M | 20 | `pilot-readiness` | nenhum |

## Perguntas globais em aberto
- O modelo de licenças da seção 9.2 do PRD está aprovado?
- Quais são as outras lojas do piloto? O M1 exige pelo menos 3 em uso.
- Qual é o prazo de retenção dos dados de pedidos antigos?

## Ver o grafo
Abra `graph.html` no navegador. Depois de editar `graph.json`, gere de novo, a partir da raiz do repositório:

    python3 docs/breakdown/render.py

O andamento fica no campo `status` de cada chunk: `done` (pronto), `next` (o próximo), `waiting-design` (espera a aprovação da direção visual) ou ausente (não começou). Atualize-o no PR que termina o chunk.

## Começar a sessão de um chunk
Use este prompt em uma sessão nova:

    Vamos começar o chunk `<id>`, de docs/breakdown/chunks/<NN-id>.md.
    Leia docs/breakdown/OVERVIEW.md para o contexto do projeto e o arquivo do chunk
    para escopo, dependências e perguntas em aberto. Confira se todos os chunks de
    que ele depende estão prontos e leia o que eles entregam. Depois me entreviste
    sobre as perguntas em aberto e os casos de borda antes de planejar a implementação.
    Fique dentro do escopo do chunk; o que estiver fora pertence a outro chunk.
    O PR precisa trazer o entregável descrito no arquivo.
