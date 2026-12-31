# Montagem animada (M3)

| | |
|---|---|
| ID | `site-assembly-animated` |
| Área | Site da loja |
| Tamanho | L |
| Onda | 20 |
| Depende de | `pilot-readiness` (piloto pronto para começar) |
| Libera | nenhum |
| Requisitos do PRD | CAR-04, CAR-07, CAR-08 |

## Unidades do inventário
- Montagem animada

## Objetivo
Montagem animada, opcional para cada loja, que sirva a qualquer ramo.

## Antes de começar
Sem resposta para as duas primeiras perguntas, este chunk não começa.
- O que aparece quando um ingrediente não tem desenho?
- Como atender pizza, hambúrguer e outras combinações infinitas sem modelar tudo à mão?
- As lojas do piloto pediram isto?

## Tamanho
Grande de propósito: só dá para dividir depois das respostas acima. A primeira sessão começa por essa divisão.

## Dentro do escopo
- Modelos visuais escolhidos pela loja, sem desenhar nada
- Opção de ligar e desligar para a loja inteira
- Medição em celular real, com e sem animação

## Fora do escopo
- Mudança nas regras ou no preço: são os da montagem simples

## Parte de
- `site-assembly`: montagem do produto.
- `pilot-readiness`: piloto pronto para começar.

## Entrega para os próximos
- Montagem animada.

## Pronto quando
- Uma loja de qualquer ramo liga a animação, e todo ingrediente tem uma representação.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo em um celular real, com lojas de ramos diferentes, e tabela com as medições.

## Decisões do breakdown
- Adiada do M1 para o M3 em 30/12/2026 ([ADR 0013](../../decisions/0013-postpone-the-animated-assembly-to-m3.md)).
- Na montagem animada e na simples, opções, regras e preço são os mesmos.
