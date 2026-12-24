# Contrato da API

| | |
|---|---|
| ID | `api-contract` |
| Área | Contrato da API |
| Tamanho | M |
| Onda | 2 |
| Depende de | `domain-rules` (regras, modelos e exemplos de cálculo) |
| Libera | `be-auth`, `be-order-slice`, `app-auth`, `web-auth` |
| Requisitos do PRD | nenhum direto |

## Unidades do inventário
- Nenhuma.

## Objetivo
Contratos entre clientes e BFF e entre BFF e backend, modelo de erros, versionamento e dados de exemplo para stubs.

## Dentro do escopo
- Contrato entre clientes e BFF
- Contrato entre BFF e backend
- Modelo de erros com códigos estáveis
- Política de versionamento
- Dados de exemplo do Açaí do Brunão para stubs
- ADR 6

## Fora do escopo
- Implementação dos endpoints (chunks de backend e BFF)

## Parte de
- `domain-rules`: regras, modelos e exemplos de cálculo.

## Entrega para os próximos
- Contratos, modelo de erros e dados de exemplo.

## Pronto quando
- Contrato validado no formato escolhido, com exemplos para todas as unidades do inventário.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Swagger navegável com todos os endpoints e respostas de exemplo.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Um BFF único atende site, app e web. O backend só fala com o BFF.
- As telas são feitas sobre o contrato com stubs, para avançar em paralelo ao backend.

## Perguntas em aberto para a sessão do chunk
- Contrato escrito antes (OpenAPI) ou gerado do código?
- Como gerar os tipos para React e Kotlin?
- Como o app antigo convive com uma API nova?
