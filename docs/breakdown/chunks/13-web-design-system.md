# Design system da web

| | |
|---|---|
| ID | `web-design-system` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 3 |
| Depende de | `web-scaffolding` (estrutura, rotas, camada de dados e API simulada da web), `design-direction` (tokens, identidade da MenuLabs e regra de marca da loja) |
| Libera | `web-auth`, `web-account-data`, `web-history`, `web-manual-order`, `web-menu-list`, `web-option-groups`, `web-order-detail`, `web-order-queue`, `web-payment-settings`, `web-product-editor`, `web-store-identity`, `web-store-settings` |
| Requisitos do PRD | NF-04, NF-05 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Componentes base, formulários e layout responsivo que funcione no celular.

## Dentro do escopo
- Componentes base, formulários e tabelas
- Layout responsivo que funcione no celular
- Textos preparados para tradução

## Fora do escopo
- Telas reais

## Parte de
- `web-scaffolding`: estrutura, rotas, camada de dados e API simulada da web.
- `design-direction`: tokens, identidade da MenuLabs e regra de marca da loja.

## Entrega para os próximos
- Tema e componentes React responsivos.

## Pronto quando
- O catálogo de componentes passa na verificação de acessibilidade.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints do catálogo em celular e computador e relatório de acessibilidade.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.

## Perguntas respondidas
- **Navegação das 16 telas:** quatro abas, como no design. Embaixo no celular, à esquerda a partir de 700 px. Uma tela de dentro troca as abas por Voltar e pela ação dela.
- **Tema escuro no M1:** sim, seguindo o sistema.
- **Componentes:** os controles básicos e o que mais de um chunk usa. A lista está no catálogo. Não há tabela, porque nenhuma tela aprovada usa.
- **Biblioteca:** nenhuma. Os componentes usam os elementos do navegador ([ADR 0016](../../decisions/0016-write-the-dashboard-components-on-native-elements.md)).
- **Catálogo:** `npm run catalog`, em `web/`. Não vai no painel publicado.
- **Textos:** em `web/src/core/texts/pt-BR/`, uma pasta por idioma.

## Para os próximos chunks
- `web-auth`: `GatePage`, `Form` e `PasswordField`. O cabeçalho provisório de `__root.tsx` sai quando as rotas usarem `DashboardShell`.
- `web-order-queue`: o cartão de pedido do celular e o aviso de pedido novo.
- `web-order-detail`: o registro do pedido.
- `web-history`: o total do dia.
- `web-menu-list`: mudar a ordem.
- `web-store-identity`: escolha de cor, prévia da loja, link e QR code. `web-onboarding` também usa cor, prévia e link, então eles vão para os componentes comuns.
- O CI limita a 160 KB a soma de todos os scripts, e já são 133. O roteador já separa cada tela em um arquivo. Quando a soma chegar perto, medir só o que a primeira tela baixa.
