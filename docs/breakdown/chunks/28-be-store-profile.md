# Loja e marca

| | |
|---|---|
| ID | `be-store-profile` |
| Área | Backend |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `be-auth` (contas, identidade e reautenticação), `be-media` (envio e entrega de imagens) |
| Libera | `be-admin`, `be-catalog`, `be-store-settings` |
| Requisitos do PRD | LOJ-01, LOJ-02, CAR-08 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Criação da loja, nome, logo, cor, link próprio e opção de ligar ou desligar a montagem animada.

## Dentro do escopo
- Criação da loja
- Nome, logo, cor, foto de capa e link único
- Opção de montagem animada para a loja inteira, ligada por padrão

## Fora do escopo
- Horários e entrega (`be-store-settings`)
- Chave Pix (`be-payments`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `be-auth`: contas, identidade e reautenticação.
- `be-media`: envio e entrega de imagens.

## Entrega para os próximos
- Loja, marca, link e opção de montagem animada.

## Pronto quando
- Uma conta cria a loja com link único, altera a marca e desliga a montagem animada.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger criando o Açaí do Brunão e recusando um link repetido.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- O link pode mudar depois de divulgado? O antigo redireciona?
- Quais nomes de link são reservados?
