## Context

`design/menulabs.tokens.json` gera `tokens.css` e `DesignTokens.kt`. Os nomes existentes já são usados pela web e pelo app.

## Decisions

### Manter os nomes e acrescentar o que falta

Os nomes descrevem o uso, não a cor, então só os valores mudam. Entram superfície rebaixada, texto sobre seleção e atenção, informação, novas medidas de letra e formas.

### Tema escuro só para quem pede

As cores escuras ficam em `:root[data-theme='system']`, dentro de `prefers-color-scheme: dark`. O site não usa o atributo e continua claro, como aprovado. No Kotlin, saem com o prefixo `dark`.

**Descartado:** aplicar o escuro a toda página. O site herdaria o tema sem que as cores das lojas tenham sido desenhadas para ele.

### Fontes no repositório

A regra anterior usava a fonte do sistema para não chamar terceiros e não pesar. O design aprovado depende das letras. Os arquivos ficam em `design/fonts/`, servidos pelo próprio produto, com limite de 60 KB para os dois. O texto aparece logo com a fonte do sistema e troca quando a fonte chega.

**Descartado:** Google Fonts, que recebe o IP de cada cliente.

## Risks / Trade-offs

- **São 53 KB a mais no primeiro acesso do site.** `m0-gate` mede a abertura no 4G. Se passar da meta, o site pode carregar só a fonte dos títulos.
- **A troca de fonte pode mover o texto.** Quem cria os componentes confere e ajusta a fonte provisória.
- **Os valores existem também em `docs/design/tokens.json`,** que alimenta a página de design. O código usa só `design/menulabs.tokens.json`.
