# Protótipo da montagem do produto

| | |
|---|---|
| ID | `site-assembly-prototype` |
| Área | Site da loja |
| Tamanho | M |
| Onda | 4 |
| Depende de | `site-foundation` (HTML no servidor, base TypeScript e componentes do site) |
| Libera | `m0-gate` |
| Requisitos do PRD | CAR-05, NF-01, NF-04 |

## Unidades do inventário
- Nenhuma.

## Objetivo
Página do produto com o preço a cada escolha, e uma decisão sobre a montagem animada.

## O que mudou durante o chunk
O plano era um copo de açaí animado, medido em celular real. O copo chegou a ser feito em três estilos, mas em 30/12/2026 o mantenedor adiou a animação para o M3: não há resposta para ingredientes sem desenho nem para comidas de combinações infinitas, como pizza e hambúrguer. O que foi aprendido está no [ADR 0013](../../decisions/0013-postpone-the-animated-assembly-to-m3.md).

## Dentro do escopo
- Página do produto com tamanho, acompanhamentos, limite e preço
- Regra de preço em TypeScript, com a mesma tabela de exemplos do Kotlin
- Estudo da montagem animada e ADR

## Fora do escopo
- Montagem de produção (`site-assembly`)
- Montagem animada (`site-assembly-animated`, M3)
- Medição em celular real (`m0-gate`)

## Parte de
- `site-foundation`: HTML no servidor, base TypeScript e componentes do site.

## Entrega para os próximos
- Página do produto com preço a cada escolha.

## Pronto quando
- A página mostra o preço certo a cada escolha, e o adiamento da animação está registrado em ADR.
- O entregável abaixo está anexado ao PR.

## Entregável do PR
- Prints da página comparados com o design e resultado da tabela de preços nas duas linguagens.

## Decisões do breakdown
- HTML gerado em Kotlin no BFF e TypeScript no navegador, para abrir rápido no 4G e ter prévia no WhatsApp (ADR 0004).
- As regras de prévia existem em Kotlin e em TypeScript. As duas versões rodam a mesma tabela de exemplos de `domain-rules`.
- O M1 tem só a montagem simples. A animada fica para o M3 (ADR 0013).

## Perguntas respondidas
- **SVG, Canvas ou CSS?** Fica para o M3. A tendência é usar imagens prontas, animadas pelo navegador.
- **Serve para hambúrguer e pizza?** O movimento, sim. Os desenhos, não: cada ingrediente precisa do seu.
- **Quem desenha?** Sem resposta que atenda qualquer loja. Foi o que levou ao adiamento.
- **A página fica?** Até `site-assembly` completá-la, no mesmo endereço, sem link que leve a ela. Fora do ambiente local ela responde 404.

## Para os próximos chunks
- `m0-gate`: medir `/brasa-27`, `/brasa-27/products/acai-no-copo` e `/brasa-27/checkout` em um celular Android real.
- `site-assembly`: faltam foto, alergênicos, observação, quantidade, botão "Adicionar", opção repetida, obrigatória e esgotada, e limites que mudam com o tamanho. O tamanho inicial é o primeiro disponível.
- `site-menu`: ligar o botão "+" a esta página.
- Painel web: a regra de preço está em `rules-ts/`, pronta para o pedido manual.
