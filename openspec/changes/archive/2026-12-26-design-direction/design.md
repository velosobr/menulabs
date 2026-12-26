# Design

Decisões tomadas por um agente Opus em 2026-12-26, a pedido do mantenedor. Os valores com * foram conferidos com um script.

## Context

O cliente abre o site por um link do WhatsApp, muitas vezes em um celular simples e em rede ruim. O dono opera a fila em um painel denso ou no app. O site é HTML com TypeScript, o painel usa Tailwind v4 e o app usa Compose.

## Goals / Non-Goals

**Goals:** uma aparência comum aos três códigos; qualquer cor de loja legível; referência suficiente para começar as telas.

**Non-Goals:** componentes, animação em código, tema escuro, fotos e registro de marca.

## Decisions

### D1. Direção visual: Comanda

| | A. Comanda | B. Cartaz de feira | C. Vitrine |
|---|---|---|---|
| Ideia | Papel, caneta azul e via amarela | Placa de preço pintada | A foto ocupa a tela |
| Risco | Parecer sóbria demais | Brigar com a cor da loja e cansar no painel | Depender de fotos boas e pesar na rede |

A Comanda funciona sem foto e em rede ruim, deixa a cor da loja mandar no site, aguenta a densidade do painel e é viável nos três códigos. A segunda opção era a Vitrine, que perde nos dois primeiros critérios.

O cardápio é uma lista com divisórias, sem cards. O botão principal é uma barra inferior, com a ação à esquerda e o preço à direita. O picote de papel só aparece no resumo do pedido e na comanda da fila.

### D2. Identidade da MenuLabs

- **Símbolo:** um M cujas pernas terminam em picote. O pedido anotado à mão vira um pedido organizado.
- **Nome:** texto comum ao lado do símbolo, sem arquivo de fonte.
- **Tom:** direto e calmo. "Pedido recebido. Confira o Pix no extrato." Sem gíria nem exclamação.
- **No site da loja:** só no rodapé. Não aparecer foi descartado, porque o link também mostra onde está o código, o que a AGPL pede.

### D3. Fonte do sistema

Nenhum download e nenhuma chamada a terceiros. Figtree hospedada pelo projeto foi descartada pelo peso. Só a página de comparação usa Anton e Figtree, guardadas no repositório com a licença OFL.

### D4. Tokens

- Fonte única em `design/menulabs.tokens.json`, no formato Design Tokens 2025.10. CSS como fonte foi descartado, porque o Compose teria de interpretá-lo.
- `design/build.mjs`, em Node e sem dependências, gera `design/tokens.css`. Style Dictionary foi descartado: é uma dependência grande para duas saídas. A saída em Kotlin entra em `app-design-system`.
- Licença Apache-2.0, porque o app não pode depender de uma área AGPL.
- Tamanhos de texto em `rem`, para respeitar o tamanho escolhido pelo usuário.

### D5. Cor da loja

- `contraste`: o do WCAG 2.2, sem arredondar.
- `mistura(c, alvo, n)`: por canal, `floor((c × (100 − n) + alvo × n + 50) / 100)`.
- `ajusta(c, fundos, mínimo, alvo)`: a mistura com o menor `n`, de 0 a 100, que atinge o mínimo em todos os fundos.

| Saída | Regra |
|---|---|
| Fundo do botão | A cor da loja |
| Texto do botão | Branco se o contraste for ≥ 4,5; senão, preto |
| Botão pressionado | 12% de preto se o texto é branco; 12% de branco se é preto |
| Contorno do botão | Nenhum se a cor tem ≥ 3 em todos os fundos; senão, `ajusta(cor, fundos, 3, preto)` |
| Texto e link | `ajusta(cor, fundos, 4,5, preto)` |
| Fundo selecionado | 8% da cor sobre branco |

No escuro, o alvo de `ajusta` é branco. O escuro fica na regra e nos exemplos, mas o M1 não o usa.

A regra atende aos mínimos nas 16.777.216 cores possíveis.* Escurecer o botão até caber texto branco foi descartado, porque a loja não reconheceria a própria cor. Por isso, vermelho puro recebe texto preto.

A regra será escrita em Kotlin no BFF e em TypeScript no painel, para a prévia. As duas usam os mesmos exemplos: `store-brand.json` e `store-monogram.json`.

### D6. Logo

Placa branca com borda, 56 px de altura, 56 a 160 px de largura e respiro de 6 px. Um logo branco transparente some na placa, então o painel mostra a prévia antes de salvar.

### D7. Montagem

**Simples:** grupos em sequência, com o limite no título ("Escolha até 6, com 3 inclusos"), linhas de 56 px, preço à direita e barra fixa com o total.

**Animada:** mesma escolha e mesmo preço, com um desenho em vetor.

- Cinco formas (pó, grão, fatia, bolinha e calda), cada opção com uma forma e uma cor. Um desenho por ingrediente foi descartado, porque cada loja tem os seus.
- Ordem de desenho fixa: a mesma escolha gera sempre a mesma imagem.
- Tamanho muda a altura do copo, sempre com o nome escrito. Sabor muda a cor da base.
- Até 3 porções da mesma opção e 8 itens desenhados. O resto vira contador, e a lista em texto é a referência.
- Acrescentar e trocar tamanho: 220 ms. Remover e trocar sabor: 120 ms. Nada em repetição.
- Com movimento reduzido, a troca é imediata.
- Sem JavaScript, copo parado, opções nativas e "a partir de".
- Hambúrguer e pizza usam as mesmas formas e tempos: um empilha de lado, a outra é vista de cima.

**Metas para o protótipo medir:** desenho até 12 KB e script até 8 KB, com gzip.

## Risks / Trade-offs

- [Cor, monograma e copo do Brunão são suposições] → Marcados como provisórios na página.
- [A montagem precisa da forma e da cor de cada opção] → Registrado para `api-contract` e `be-catalog`. Sem o dado, a opção usa uma bolinha neutra.
- [A fonte do sistema varia entre aparelhos] → Aceito, em troca de peso zero.
- [A regra da marca existirá em duas linguagens] → Os exemplos comuns mostram qualquer diferença.

## Migration Plan

Duas entregas: tokens, regra da marca e CI; depois, a página de referência.

## Open Questions

Para o mantenedor ou o Brunão, sem bloquear:
1. Existe logo? Em que arquivo, e quem tem os direitos?
2. Qual cor aparece na fachada, no copo ou no Instagram?
3. O logo pode ficar em um repositório público?
4. O copo é transparente? Quais tamanhos e acompanhamentos existem?
