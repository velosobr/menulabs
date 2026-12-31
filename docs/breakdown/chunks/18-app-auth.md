# Entrada no app

| | |
|---|---|
| ID | `app-auth` |
| Área | App do painel (Compose) |
| Tamanho | S |
| Onda | 4 |
| Depende de | `app-design-system` (tema e componentes Compose), `api-contract` (contratos, modelo de erros e dados de exemplo) |
| Libera | `app-integration` |
| Requisitos do PRD | LOJ-01 |

## Unidades do inventário
- Entrar

## Objetivo
Tela de login, sessão guardada com segurança e renovação.

## Dentro do escopo
- Login e saída
- Sessão guardada com segurança
- Renovação automática
- Entrada no teste do pedido do site ao app (`OrderJourneyTest`), que hoje abre a fila pela loja da configuração
- Retirada de `bff/local/signed-in.mjs`, que entra no lugar do app no ambiente local e no CI

## Fora do escopo
- Criar conta e recuperar acesso (`web-auth`)

## Parte de
- `app-design-system`: tema e componentes Compose.
- `api-contract`: contratos, modelo de erros e dados de exemplo.

## Entrega para os próximos
- Sessão do lojista no app.

## Pronto quando
- Login, renovação e saída funcionam com API simulada em Android e desktop.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo do login em Android e desktop.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Compose Multiplatform para Android e desktop no M1. O iOS só compila; a finalização é do M2.
- O app tem só a operação do dia. A configuração fica na web.

## Perguntas em aberto para a sessão do chunk
- Como o app leva à web para criar conta?
