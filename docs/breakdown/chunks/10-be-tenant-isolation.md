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
- Regras de Row Level Security para as tabelas de negócio, verificadas no CI, provadas em tabelas de teste
- Usuário das migrações e usuário da aplicação, sem posse das tabelas
- Base de testes de invasão entre lojas
- ADR 3

## Fora do escopo
- Identidade de quem chama e direito de usar a loja (`be-auth`)
- Tabelas reais, que nascem no módulo dono; a da loja é de `be-store-profile`
- JPA, que entra com a primeira entidade, com os cuidados do ADR 0008
- Usuário de backup (`backup`)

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

## Perguntas respondidas
- **Hibernate:** `StoreTransactions.inStore` define a loja na transação do Spring, a mesma que o Hibernate usa.
- **Tarefas e administração:** uma transação por loja. Nenhum usuário da aplicação ignora o isolamento.
- **CI:** `StoreTableRulesTest` lê o catálogo do banco depois das migrações e recusa tabela fora das regras.
