# Integração da configuração na web

| | |
|---|---|
| ID | `web-config-integration` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 14 |
| Depende de | `web-auth` (sessão do lojista na web), `web-menu-list` (lista do cardápio), `web-option-groups` (editor de grupos de opções), `web-onboarding` (assistente de criação da loja), `web-account-data` (conta e dados na web), `bff-panel-config` (API real da configuração para a web) |
| Libera | `release-e2e` |
| Requisitos do PRD | LOJ-01, LOJ-02, LOJ-03, LOJ-04, LOJ-05, CAR-01 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Troca dos stubs pelo BFF real nas telas de configuração.

## Dentro do escopo
- Troca dos stubs pelo BFF na configuração
- Envio real de imagens
- Tratamento de falhas

## Fora do escopo
- Operação (`web-operations-integration`)

## Parte de
- `web-auth`: sessão do lojista na web.
- `web-menu-list`: lista do cardápio.
- `web-option-groups`: editor de grupos de opções.
- `web-onboarding`: assistente de criação da loja.
- `web-account-data`: conta e dados na web.
- `bff-panel-config`: API real da configuração para a web.

## Entrega para os próximos
- Configuração da web de ponta a ponta.

## Pronto quando
- Uma conta nova monta a loja inteira pela web contra o backend real.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo montando o Açaí do Brunão do zero.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.

## Perguntas em aberto para a sessão do chunk
- O que acontece se a internet cair no meio do assistente?
