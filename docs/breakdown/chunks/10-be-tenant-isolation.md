# Isolamento entre lojas

| | |
|---|---|
| ID | `be-tenant-isolation` |
| Área | Backend |
| Tamanho | M |
| Onda | 3 |
| Depende de | `be-scaffolding` (aplicação do backend, banco, migrações e testes de integração) |
| Libera | `be-auth`, `be-media`, `be-order-slice` |
| Requisitos do PRD | SEG-01, SEG-02 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Loja definida por transação, Row Level Security, usuário do banco sem posse das tabelas e base de testes de invasão entre lojas.

## Dentro do escopo
- Loja definida em cada transação
- Row Level Security nas tabelas de negócio
- Usuário do banco sem posse das tabelas
- Base de testes de invasão entre lojas
- ADR 3

## Fora do escopo
- Identidade de quem chama (`be-auth`)

## Parte de
- `be-scaffolding`: aplicação do backend, banco, migrações e testes de integração.

## Entrega para os próximos
- Isolamento por loja e base de testes de invasão.

## Pronto quando
- Testes que tentam ler e gravar dados de outra loja falham, mesmo sem filtro na consulta.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Log do teste em que a loja A tenta ler e gravar dados da loja B e é barrada pelo banco.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.

## Perguntas em aberto para a sessão do chunk
- Como ligar a loja da transação ao Hibernate com segurança?
- Como tarefas agendadas e endpoints administrativos atravessam lojas?
- Como barrar no CI uma tabela nova sem política?
