# Design

## Context

- Ver `proposal.md` para a motivação. O ADR 0011 pede HTML completo no servidor, script sem texto e animação fora do limite de 30 KB.
- O design aprovado traz o copo em SVG, com quatro acompanhamentos, e diz: "Cada escolha cai no copo em menos de meio segundo. Com movimento reduzido, aparece direto."
- O contrato já tem `assemblyAnimationEnabled` na loja, `assemblyTemplate` no produto e `drawing` (forma e cor) na opção.
- Não há carrinho, e o backend local não vende açaí.

## Goals / Non-Goals

**Goals:**
- Decidir a tecnologia com medidas de um celular real.
- Deixar peças que `site-assembly` aproveite: regra de preço, desenho e movimento.

**Non-Goals:**
- Montagem completa. Só entram um grupo de tamanho e grupos sem repetição.

## Decisions

### D1. SVG com a Web Animations API, sem biblioteca (hipótese do ADR 0013)

| | SVG | Canvas | HTML e CSS |
|---|---|---|---|
| Desenho aprovado | O mesmo arquivo | Redesenhar em código | Formas difíceis, como o creme |
| Antes do script | Aparece com a página | Nada | Aparece com a página |
| Nitidez em qualquer tela | Automática | Por conta do código | Automática |
| Toque durante o movimento | Cada peça tem a sua animação | Uma fila escrita à mão | Cada peça tem a sua animação |
| Muitas peças | Cada uma custa ao navegador | Quase não muda | Cada uma custa ao navegador |

O ponto fraco do SVG é a quantidade de peças. Por isso, a medição no celular compara SVG e Canvas, também com o copo cheio, em uma página de teste que não entra no repositório. Se o SVG perder quadros, a decisão muda antes do ADR.

Dentro do SVG, o movimento pode vir de CSS ou da Web Animations API. A segunda fica toda no arquivo da animação; com CSS, a loja que a desligou baixaria os estilos, ou a outra teria mais um arquivo antes da primeira pintura. Em troca, a redução de movimento precisa ser consultada no código, e um teste cobre isso.

Bibliotecas, como GSAP, Motion e Lottie, ficam de fora: queda e atraso são uma chamada do navegador.

### D2. O servidor desenha tudo, o script só mostra

O HTML traz o copo e cada acompanhamento já no lugar, escondido. O script mostra o que está marcado e faz cair o que acabou de aparecer. As formas ficam em um lugar só, em Kotlin, e o script não conhece copo, morango nem produto.

O desenho é sempre calculado a partir das opções marcadas, nunca de uma lista de eventos. Assim, toques rápidos e página restaurada chegam ao resultado certo sem código próprio.

Descartado: criar as formas no navegador, que repetiria o desenho nas duas linguagens.

### D3. Dois scripts que não se conhecem

`storefront.js` cuida da escolha e do preço. `assembly.js` só observa o formulário e mexe no desenho. Se o segundo falhar, a compra não para. A tag dele só existe no HTML da loja com a animação ligada, com prioridade baixa de rede, e roda depois do primeiro.

### D4. Regra de preço em `rules-ts/`

O preço muda no navegador, então este é o chunk que cria o pacote previsto no ADR 0011. É a regra inteira, com os erros, porque a tabela de `domain-examples/` só faz sentido completa. O produto chega ao script em um atributo do formulário, com escape automático.

O preço inicial é calculado pelo servidor, com `:shared`. Um teste confere que o script escreve o mesmo texto.

### D5. Quem desenha os acompanhamentos

A MenuLabs desenha poucas formas genéricas, e a loja só escolhe forma e cor, como o contrato já prevê. Os desenhos são deste repositório, feitos para ele, sob a mesma licença de `bff/` (AGPL-3.0-only). Nenhuma arte de terceiros e nenhum envio de desenho pela loja: não há licença para conferir, nem arquivo de terceiros na página.

O morango aprovado é um pedaço de fruta, e o contrato não tem essa forma. O protótipo usa uma forma interna, e a mudança no contrato fica anotada para `site-assembly`.

### D6. Limite de 10 KB para código e desenho

No 4G simulado, 10 KB levam cerca de 0,05 s. Cabem outros modelos e nenhuma biblioteca de animação. Conta a soma, porque o desenho vai no HTML e só pesar o script esconderia o crescimento.

### D7. O protótipo fica até `site-assembly`

Fica no endereço que a montagem terá, sem link que leve a ele. O `m0-gate` ainda precisa dele para medir. Fora do ambiente local não há loja nem produto, e a página responde 404. No ambiente local, a Brasa 27 tem a animação ligada, e a Massa da Praça, desligada.

### D8. Medição

- **No CI:** Chrome com rede e processador limitados, com e sem animação.
- **No celular:** Chrome do aparelho, ligado por cabo. O processador e a tela são reais; o 4G continua simulado, com os mesmos valores, porque a página só existe neste computador. Publicar só para medir envolveria terceiros. A medição em rede real fica para `pilot-readiness`.
- **O que se mede:** tempo até ficar utilizável, tamanho baixado, resposta ao toque e quadros perdidos durante a queda.

### D9. Diferenças do design aprovado

- Sem botão, quantidade, foto e observação: só o total, com o componente do checkout.
- Aviso para quem está sem JavaScript, com o componente e o padrão do checkout.
- O leite em pó está na lista aprovada, mas sem desenho. O desenho dele precisa da aprovação do mantenedor antes do merge.

## Risks / Trade-offs

- [No celular, o copo sai da tela quando o cliente rola até os acompanhamentos] → conferir no aparelho e levar a escolha ao mantenedor, porque manter o copo visível muda o design aprovado.
- [O celular conectado pode não ser intermediário] → registrar o modelo e repetir com o processador limitado.
- [Um tamanho que muda os limites deixaria o texto do grupo errado] → o produto do protótipo não tem isso; fica anotado para `site-assembly`.

## Migration Plan

Só há acréscimos. Para voltar atrás, reverter os PRs.
