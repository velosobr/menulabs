# Métricas de produto

| | |
|---|---|
| ID | `be-metrics` |
| Área | Backend |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia) |
| Libera | `bff-storefront` |
| Requisitos do PRD | nenhum direto |

## Unidades do inventário
- Nenhuma.

## Objetivo
Eventos anônimos do funil e consultas prontas de ativação, conversão e efeito da animação.

## Dentro do escopo
- Registro de eventos anônimos do funil
- Consultas de ativação, conversão e efeito da animação
- Base para custo por loja

## Fora do escopo
- Painel de gráficos

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.

## Entrega para os próximos
- Registro de eventos e consultas de métricas.

## Pronto quando
- As consultas respondem sobre dados de exemplo, sem dado pessoal nos eventos.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Resultado das consultas sobre dados de exemplo.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Quais eventos são indispensáveis no piloto?
- Como comparar com e sem animação de forma justa?
