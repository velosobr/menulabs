# Loja e marca

| | |
|---|---|
| ID | `be-store-profile` |
| Área | Backend |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `be-auth` (contas, identidade e reautenticação), `be-media` (envio e entrega de imagens) |
| Libera | `be-admin`, `be-catalog`, `be-store-settings` |
| Requisitos do PRD | LOJ-01, LOJ-02 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Criação da loja, nome, logo, cor e link próprio.

## Dentro do escopo
- Criação da loja
- Nome, logo, cor, foto de capa e link único
- Uso das imagens declarado com `StoreImages`, na mesma transação que grava logo e capa
- `images`, `api` e `assets` entre os links reservados

## Fora do escopo
- Horários e entrega (`be-store-settings`)
- Chave Pix (`be-payments`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `be-auth`: contas, identidade e reautenticação.
- `be-media`: envio e entrega de imagens.

## Entrega para os próximos
- Loja, marca e link.

## Pronto quando
- Uma conta cria a loja com link único e altera a marca.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger criando uma loja fictícia e recusando um link repetido.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas respondidas
- **O link pode mudar depois de divulgado?** Pode. O antigo continua da loja para sempre e leva ao atual, com redirecionamento temporário no site ([ADR 0018](../../decisions/0018-keep-every-link-of-a-store.md)).
- **Quais links são reservados?** As rotas do BFF, palavras que a plataforma pode precisar e tudo que começa com `menulabs`. A lista fica em `shared/`, e um teste do BFF confere as rotas.
- **Quantas lojas e quantos links?** Até 5 lojas por conta e até 5 links por loja, contando os antigos.
- **Duas edições ao mesmo tempo:** o perfil tem versão própria, e a edição sobre uma versão antiga é recusada.
