# Montagem do produto

| | |
|---|---|
| ID | `site-assembly` |
| Área | Site da loja |
| Tamanho | M |
| Onda | 8 |
| Depende de | `m0-gate` (arquitetura provada e teste da fatia) |
| Libera | `site-integration` |
| Requisitos do PRD | CAR-02, CAR-05 |

## Unidades do inventário
- Montagem do produto

## Objetivo
Montagem simples, completa para qualquer produto.

## Dentro do escopo
- Montagem simples completa para qualquer produto, no formato convencional e com visual moderno
- Foto, alergênicos, observação e quantidade
- NF-01 medida no CI com a foto. No M0, a página foi medida sem ela
- Opção obrigatória, repetida e esgotada, e limites que mudam com o tamanho
- Regras de mínimo, máximo e adicionais em TypeScript, testadas com os exemplos de `domain-rules`

## Fora do escopo
- Montagem animada (`site-assembly-animated`, M3)

## Parte de
- `m0-gate`: arquitetura provada e teste da fatia.

## Entrega para os próximos
- Montagem do produto.

## Pronto quando
- Qualquer produto pode ser montado, com limites, erros e preço certos.
- Feito com API simulada a partir de `api-contract`. A ligação real fica no chunk de integração.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo montando produtos de ramos diferentes no celular, com o preço a cada escolha.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- O M1 tem só a montagem simples. A animada fica para o M3 (ADR 0013).
- Só começa depois de `m0-gate`, para não refazer trabalho se a arquitetura mudar.

## Perguntas em aberto para a sessão do chunk
- Qual tamanho começa escolhido?
- Como o texto do grupo muda quando o tamanho muda os limites?
