# Verificação completa local

| | |
|---|---|
| ID | `release-e2e` |
| Área | Infraestrutura e qualidade |
| Tamanho | M |
| Onda | 15 |
| Depende de | `site-integration` (site funcionando de ponta a ponta), `app-integration` (app funcionando de ponta a ponta), `web-operations-integration` (operação da web de ponta a ponta), `web-config-integration` (configuração da web de ponta a ponta), `be-admin` (operações administrativas) |
| Libera | `purchase-security-review` |
| Requisitos do PRD | SEG-01, SEG-02, NF-01, NF-02, NF-03, NF-04 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Fluxo completo automatizado, invasão entre lojas, acessibilidade e desempenho, ainda em ambiente local.

## Dentro do escopo
- Jornadas J1 a J4 automatizadas
- Tentativas de invasão entre lojas
- Acessibilidade de site, web e app
- Desempenho em ambiente local, com fotos: NF-01 no celular (`npm run measure:phone`) e NF-02 com o app no Android

## Fora do escopo
- Ambiente publicado (`deploy`)

## Parte de
- `site-integration`: site funcionando de ponta a ponta.
- `app-integration`: app funcionando de ponta a ponta.
- `web-operations-integration`: operação da web de ponta a ponta.
- `web-config-integration`: configuração da web de ponta a ponta.
- `be-admin`: operações administrativas.

## Entrega para os próximos
- Versão verificada em ambiente local.

## Pronto quando
- As jornadas J1 a J4 passam de ponta a ponta em ambiente local.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Relatório dos testes e vídeo das quatro jornadas.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Desenvolvimento local primeiro. A publicação é uma etapa própria no fim.
- Monorepo com código, commits e README principal em inglês.

## Perguntas em aberto para a sessão do chunk
- Quais testes rodam em todo PR e quais só antes de publicar?
