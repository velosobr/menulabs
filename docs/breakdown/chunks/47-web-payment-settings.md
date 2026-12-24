# Pagamento na web

| | |
|---|---|
| ID | `web-payment-settings` |
| Área | Painel web (React) |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `web-design-system` (tema e componentes React responsivos) |
| Libera | `web-onboarding` |
| Requisitos do PRD | PAG-01, PAG-03, SEG-08 |

## Unidades do inventário
- Pagamento

## Objetivo
Chave Pix com nova autenticação, orientações de segurança e formas aceitas.

## Dentro do escopo
- Chave Pix com nova autenticação
- Recomendação de chave aleatória
- Formas aceitas

## Fora do escopo
- Confirmação automática (PAG-04)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `web-design-system`: tema e componentes React responsivos.

## Entrega para os próximos
- Configuração de pagamento na web.

## Pronto quando
- A troca da chave exige senha e mostra a recomendação de chave aleatória.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo da troca da chave pedindo a senha.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Como o lojista confere que a chave está certa?
