# Design da MenuLabs

Abra [`design.html`](design.html) no navegador, depois de clonar o repositório. A página mostra o design system, as 21 telas e as situações de cada uma, no celular e no computador.

| Arquivo | O que é |
|---|---|
| `design.html` | Página gerada. Não edite à mão |
| `brief.md` | Decisões, telas e situações |
| `tokens.json` | Cores, letras e medidas do design. O código usa `design/menulabs.tokens.json` |
| `logo/` | Símbolo para cada fundo |
| `options/` | Cores das direções comparadas e estudo de cor do logo |
| `src/` | Fontes da página |

## Gerar de novo

`src/generate.py`, `src/panel.py` e `src/config.py` escrevem as páginas em `src/pages/`. `src/build.sh` roda os três e monta `design.html`. A montagem usa a ferramenta da skill `design`, que fica fora deste repositório.

## Conteúdo de terceiros

- **Fotos:** do [Unsplash](https://unsplash.com/license), incorporadas em `src/photos.css`. São só ilustração e não fazem parte do produto.
- **Letras e ícones:** a página baixa Gabarito e Figtree do Google Fonts e os ícones Lucide do jsDelivr. Isso vale só para esta página: o produto não chama terceiros.

Lojas, pessoas, preços, chaves e QR codes são fictícios.
