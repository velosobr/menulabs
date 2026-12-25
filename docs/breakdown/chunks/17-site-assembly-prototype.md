# Protótipo da montagem animada

| | |
|---|---|
| ID | `site-assembly-prototype` |
| Área | Site da loja |
| Tamanho | M |
| Onda | 4 |
| Depende de | `site-foundation` (HTML no servidor, base TypeScript e componentes do site) |
| Libera | `m0-gate` |
| Requisitos do PRD | CAR-04, CAR-08, NF-01, NF-04 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Um modelo de montagem animado, com redução de movimento, para decidir a tecnologia.

## Dentro do escopo
- Copo de açaí recebendo toppings
- Toque na próxima opção durante o movimento
- Respeito à preferência de reduzir movimento
- Código da animação separado, baixado só quando a loja a deixa ligada
- Medição em celular real, com e sem animação
- ADR 2

## Fora do escopo
- Montagem de produção (`site-assembly`)
- Modelos de hambúrguer e pizza (M2)

## Parte de
- `site-foundation`: HTML no servidor, base TypeScript e componentes do site.

## Entrega para os próximos
- Tecnologia da animação decidida e medida.

## Pronto quando
- Protótipo medido em celular Android real, com a decisão de tecnologia registrada em ADR.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Vídeo do copo sendo montado em um celular real e tabela com as medições.
- Se o chunk virar mais de um PR, cada PR mostra a sua parte.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- A montagem animada é opcional para cada loja (CAR-08). Opções, regras e preço são os mesmos com ou sem ela.

## Perguntas em aberto para a sessão do chunk
- SVG, Canvas ou CSS?
- A tecnologia serve também para empilhar hambúrguer e dividir pizza?
- Quem desenha os toppings e com qual licença?
