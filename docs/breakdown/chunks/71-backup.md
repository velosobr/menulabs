# Backup e restauração

| | |
|---|---|
| ID | `backup` |
| Área | Infraestrutura e qualidade |
| Tamanho | S |
| Onda | 18 |
| Depende de | `deploy` (ambiente publicado e entrega contínua) |
| Libera | `pilot-readiness` |
| Requisitos do PRD | NF-07 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Backup diário automático do banco e das imagens.

## Dentro do escopo
- Backup diário do banco e das imagens
- Restauração em ambiente limpo
- Alerta quando o backup falhar
- Banco copiado antes das imagens, para não restaurar uma foto que não tem arquivo

## Fora do escopo
- Alta disponibilidade

## Parte de
- `deploy`: ambiente publicado e entrega contínua.

## Entrega para os próximos
- Backup com restauração testada.

## Pronto quando
- Uma restauração em ambiente limpo foi feita e documentada.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Log da restauração e print dos dados recuperados.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Desenvolvimento local primeiro. A publicação é uma etapa própria no fim.
- Monorepo com código, commits e README principal em inglês.

## Perguntas em aberto para a sessão do chunk
- Quanto tempo guardar os backups, respeitando as exclusões da LGPD?
