# Design system do app

| | |
|---|---|
| ID | `app-design-system` |
| Área | App do painel (Compose) |
| Tamanho | M |
| Onda | 3 |
| Depende de | `app-scaffolding` (estrutura, navegação e cliente HTTP do app), `design-direction` (tokens, identidade da MenuLabs e regra de marca da loja) |
| Libera | `app-auth`, `app-availability`, `app-history`, `app-manual-order`, `app-order-detail`, `app-order-queue` |
| Requisitos do PRD | NF-04, NF-05 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Componentes base e layouts adaptativos em Compose, com textos traduzíveis.

## Dentro do escopo
- Componentes base com previews
- Layouts adaptativos para celular e desktop
- Textos preparados para tradução

## Fora do escopo
- Telas reais

## Parte de
- `app-scaffolding`: estrutura, navegação e cliente HTTP do app.
- `design-direction`: tokens, identidade da MenuLabs e regra de marca da loja.

## Entrega para os próximos
- Tema e componentes Compose.

## Pronto quando
- O catálogo de componentes abre em Android e desktop nos tamanhos previstos.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints do catálogo de componentes em Android e desktop, com fonte normal e ampliada.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.

## Perguntas respondidas
- **Tema escuro no M1:** sim, seguindo o sistema.
- **Componentes:** os que aparecem nas telas aprovadas do app e são controles básicos ou se repetem. A lista está no catálogo. O que é de uma tela só fica no chunk dela.
- **Layout:** depende da largura, e não do aparelho. A fonte ampliada conta como menos espaço.
- **Catálogo:** `./gradlew :app:catalog:run` no desktop e o ícone "Catálogo" no Android. Não vai no app publicado.
- **Textos:** em `composeResources/values/strings.xml`, uma pasta por idioma.

## Para os próximos chunks
- `app-order-queue`: colocar a fila dentro do menu e usar lista e detalhe. O aviso de pedido novo é dele.
- `app-order-detail`: registro e resumo de valores.
- `app-manual-order`: a lista de bairros precisa de um campo de escolha, que ainda não existe.
- `app-history`: total do dia.
- `app-desktop`: tamanho da fonte. O desktop não informa o do sistema, e só o catálogo permite ampliar.
