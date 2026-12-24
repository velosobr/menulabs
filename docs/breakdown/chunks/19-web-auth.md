# Conta e acesso na web

| | |
|---|---|
| ID | `web-auth` |
| Área | Painel web (React) |
| Tamanho | M |
| Onda | 4 |
| Depende de | `web-design-system` (tema e componentes React responsivos), `api-contract` (contratos, modelo de erros e dados de exemplo) |
| Libera | `web-config-integration`, `web-operations-integration` |
| Requisitos do PRD | LOJ-01 |

## Unidades do inventário
- Entrar e criar conta
- Recuperar acesso

## Objetivo
Entrar, criar conta e recuperar acesso, com sessão no navegador.

## Dentro do escopo
- Entrar e sair
- Criar conta
- Recuperar acesso

## Fora do escopo
- Criação da loja (`web-onboarding`)

## Parte de
- `web-design-system`: tema e componentes React responsivos.
- `api-contract`: contratos, modelo de erros e dados de exemplo.

## Entrega para os próximos
- Sessão do lojista na web.

## Pronto quando
- Os três fluxos passam com API simulada.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo dos três fluxos no celular.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- React com as 16 telas do painel, responsivo, porque também atende quem usa iPhone.
- Login por e-mail e senha.

## Perguntas em aberto para a sessão do chunk
- Como deixar a senha simples para quem não é técnico, sem perder segurança?
