# Prontidão para o piloto

| | |
|---|---|
| ID | `pilot-readiness` |
| Área | Infraestrutura e qualidade |
| Tamanho | S |
| Onda | 19 |
| Depende de | `backup` (backup com restauração testada) |
| Libera | `app-order-printing`, `site-assembly-animated` |
| Requisitos do PRD | NF-01, NF-02 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Nova medição de NF-01 e NF-02 no ambiente real, distribuição do app e guia das lojas.

## Dentro do escopo
- Nova medição de NF-01 e NF-02, com fotos e no 4G de uma operadora
- Contrato da API na versão `1.0.0`, antes do primeiro app instalado em uma loja (ADR 0006)
- Distribuição do app Android e do instalador
- Guia curto para o lojista
- Roteiro de acompanhamento do piloto

## Fora do escopo
- Abertura ao público (M2)

## Parte de
- `backup`: backup com restauração testada.

## Entrega para os próximos
- Piloto pronto para começar.

## Pronto quando
- Uma loja de teste recebe um pedido real no ambiente publicado e as metas estão medidas.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo de um pedido real no ambiente publicado e tabela final das metas.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- Desenvolvimento local primeiro. A publicação é uma etapa própria no fim.
- Monorepo com código, commits e README principal em inglês.

## Perguntas em aberto para a sessão do chunk
- Quem são as outras lojas? O M1 pede pelo menos 3 em uso e temos só o Açaí do Brunão.
- Como o lojista relata um problema?

## Para esta sessão, de `be-admin`
- Criar a conta de administrador e guardar o contato conhecido de cada dona, usado para conferir quem pede a troca de e-mail.
