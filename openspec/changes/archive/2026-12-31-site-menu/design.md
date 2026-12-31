# Design

## Context

- Motivação em `proposal.md`. A base das páginas é de `site-foundation` (ADRs 0004 e 0011): HTML pronto no BFF, script que só melhora.
- O contrato já tem tudo o que a página mostra, em `GET /storefront/stores/{slug}`: `availability`, `hours`, `fulfillment` e `menu`.
- O BFF ainda não tem de onde ler esses dados. `bff-storefront` liga o backend.
- O `be-media` ainda não serve imagens.

## Goals / Non-Goals

**Goals:**
- A página diz a verdade sobre a loja, inclusive a quem a deixou aberta.
- `bff-storefront` só precisa trocar a origem dos dados.

**Non-Goals:**
- Calcular no BFF se a loja está aberta. Quem decide é o backend, em `availability`.

## Decisions

### D1. Loja fechada: o cardápio funciona igual

O design aprovado deixa montar o carrinho e enviar quando abrir. Então os botões continuam, e muda só o topo:

| Situação | No topo | Aviso |
|---|---|---|
| Aberta | Aberto até 23h | — |
| Fechada | Fechado | "Abre hoje às 18h. Você já pode montar o pedido e enviar quando a loja abrir." |
| Fechada, sem próxima abertura | Fechado | "A loja está fechada." e o mesmo texto |
| Pausada | Pausado | "A loja pausou os pedidos. Você pode montar o pedido. O envio volta quando a loja retomar." |

Descartado: desligar os botões. O cliente que chega antes de abrir iria embora sem escolher.

A hora de fechar vem de `hours`, somando intervalos que se encostam. Se `availability` disser que está aberta e os horários não concordarem, vale `availability`, e o topo mostra só "Aberto".

### D2. Modelo da página igual ao contrato

`StoreMenus` passa a devolver situação, horários, entrega e categorias, com os produtos de `:shared`. Os exemplos do contrato são lidos por um teste e viram página, para que os nomes não se afastem. O preço "a partir de" e o esgotado saem de `priceProduct`, com a escolha mais barata que preenche cada grupo obrigatório. Assim, a página nunca oferece um produto que o servidor recusaria.

### D3. Fotos

- **Tamanho:** `srcset` com os tamanhos do contrato e `sizes` com a largura real na tela. Em telas de densidade 3, a foto larga é pedida como em densidade 2: a diferença não se vê, e o arquivo cai quase pela metade.
- **Ordem:** a capa vem primeiro, sozinha, com prioridade alta. As demais, inclusive a do destaque, usam `loading="lazy"`, que funciona sem script.
- **Espaço:** toda foto tem lugar reservado pelo estilo.

Medido com 52 produtos e fotos perto do peso máximo que o `be-media` aceita, em tela de densidade 3 (meta de 3000 ms):

| Capa | Destaque | Utilizável |
|---|---|---|
| Densidade 3 | Junto da capa | 3620 ms |
| Densidade 2 | Junto da capa | 3440 ms |
| **Densidade 2** | **Depois da capa** | **2144 ms** |
| Densidade 1,6 | Depois da capa | 1926 ms |

A última linha ganha 0,2 s e perde nitidez visível na foto que mais vende.

Descartados: carregar por script, que deixaria a página sem fotos quando ele falhasse; paginar o cardápio, que quebraria as categorias sem script; prévia borrada embutida, que pesaria no HTML de 50 produtos e exigiria outro campo no contrato.

O CI mede a página com capa e 50 produtos ou mais, com fotos servidas pelo próprio BFF, porque resposta simulada pelo navegador não passa pelo limite de rede.

As fotos de exemplo são as do design, já no repositório. Como têm 640 px, os tamanhos maiores são ampliados e gravados perto do peso máximo de cada largura do `be-media` (38, 77, 115 e 154 KB).

### D4. Prévia

| A loja tem | Imagem da prévia |
|---|---|
| Logo | Logo |
| Só capa | Capa |
| Nenhum | Sem imagem: nome e frase |

Só entra o que não muda no dia, porque os aplicativos guardam a prévia. Por isso, nada de "aberto agora".

Descartado: desenhar uma imagem com o monograma. O BFF precisaria de biblioteca gráfica e de outra versão da fonte, para um caso que a loja resolve enviando o logo.

A documentação do WhatsApp pede endereço completo, pelo menos 300 px de largura e menos de 600 KB. Ela não lista formatos; JPEG e PNG são os seguros. O `be-media` só grava WebP. **O aparelho decide, e só dá para testar com um link público:** fica para `site-integration`, e, se o WhatsApp recusar, o logo precisa também de uma versão em JPEG.

### D5. Quando a página percebe a mudança

O script pede a própria página de novo e troca só o que mudou:

- ao voltar a ficar visível, se a última leitura tem 30 s ou mais;
- a cada 60 s, enquanto visível.

A resposta tem `ETag`. Sem mudança, volta um 304 sem corpo. O HTML continua sendo a única fonte, então o script segue sem texto e sem regra.

| Alternativa | Por que não |
|---|---|
| Canal aberto, como no painel | Uma conexão por cliente parado, para um atraso de no máximo 60 s que o servidor já cobre ao recusar o pedido |
| Só ao recarregar | Quem volta do WhatsApp veria uma loja aberta que já fechou |
| Rota JSON própria | Obrigaria o script a ter textos e a repetir a marcação |
| Relógio do celular com a hora de fechar | Pode estar errado, e não percebe pausa nem esgotado |

O servidor continua decidindo ao receber o pedido (`store-availability`).

### D6. Alergênicos

O design aprovado mostra os alergênicos na montagem, e o chunk os pede aqui. Entram como uma linha no cartão, com o mesmo ícone e estilo da montagem. É uma mudança visual: o PR dela é o último e espera a aprovação.

### D7. Sem ADR

Nada aqui muda a arquitetura do ADR 0011. O 0019 não é usado.

## Risks / Trade-offs

- [O tempo do CI depende das fotos de exemplo] → `site-integration` e `pilot-readiness` medem com fotos reais. O peso de cada tamanho é do `be-media`.
- [Um pedido por minuto por página visível] → a resposta comum é um 304, e a página fora da tela não pede nada.
- [Trocar partes da página pode tirar o foco] → só troca o que mudou, e o foco vai para o mesmo produto.
- [As fotos vindas de outro endereço seriam barradas pela política de segurança] → `bff-storefront` precisa servi-las pelo endereço do site.

## Migration Plan

Só há acréscimos. Para voltar atrás, reverter os PRs.
