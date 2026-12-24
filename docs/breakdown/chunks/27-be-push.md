# Push de novo pedido

| | |
|---|---|
| ID | `be-push` |
| Área | Backend |
| Tamanho | S |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia), `be-auth` (contas, identidade e reautenticação) |
| Libera | `bff-panel-operations` |
| Requisitos do PRD | PAI-03 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Registro de aparelhos e envio de push para Android quando chega um pedido.

## Dentro do escopo
- Registro e remoção de aparelhos
- Envio quando chega pedido
- Provedor atrás de uma interface

## Fora do escopo
- Recebimento no aparelho (`app-push`)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.
- `be-auth`: contas, identidade e reautenticação.

## Entrega para os próximos
- Envio de push por loja.

## Pronto quando
- Um pedido novo dispara push para os aparelhos da loja certa.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Log do envio só para os aparelhos da loja certa.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Monólito modular em Spring Boot com Kotlin e Postgres, sem microsserviços.
- Módulos não dependem uns dos outros. A consulta de preços usa uma interface em `:common`.
- Todo dado de negócio é isolado por loja, com Row Level Security.
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Que texto enviar sem expor dados do cliente?
