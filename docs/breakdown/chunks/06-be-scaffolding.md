# Base do backend

| | |
|---|---|
| ID | `be-scaffolding` |
| Área | Backend |
| Tamanho | M |
| Onda | 2 |
| Depende de | `repo-foundation` (monorepo, ambiente local e CI) |
| Libera | `be-tenant-isolation` |
| Requisitos do PRD | NF-09 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Monólito modular Spring Boot, Postgres e Flyway, contrato de erros, testes com banco real e logs sem dados pessoais.

## Dentro do escopo
- Projeto Spring Boot 4 em módulos, com `:app` e `:common`
- Postgres, Flyway e testes com banco em contêiner
- Contrato de erros e Swagger
- Logs, métricas e rastreamento sem dados pessoais

## Fora do escopo
- Isolamento entre lojas (`be-tenant-isolation`)
- Regras de negócio

## Parte de
- `repo-foundation`: monorepo, ambiente local e CI.

## Entrega para os próximos
- Aplicação do backend, banco, migrações e testes de integração.

## Pronto quando
- A aplicação sobe localmente e no CI com health check e migração inicial.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger aberto no navegador, health check respondendo e log da migração inicial.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- Quais módulos nascem agora e quais só quando forem usados?
- Como impedir dado pessoal em log de forma automática?
