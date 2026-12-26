# Design

## Context

A máscara age na saída do log. O rastreamento sai por outro caminho, e o OpenTelemetry copia a mensagem da exceção para os eventos e para o estado.

## Goals / Non-Goals

**Goals:** nenhum texto de exceção no rastreamento.

**Non-Goals:** mudar o que vai para o log.

## Decisions

Um filtro remove os eventos e o texto do estado antes da exportação. Mascarar o texto foi descartado, porque a máscara não reconhece nomes nem endereços. O identificador do rastreamento leva ao log, que tem o detalhe.

## Risks / Trade-offs

- [O filtro usa classes da ponte entre Micrometer e OpenTelemetry, que podem mudar] → O teste de vazamento acusa.
