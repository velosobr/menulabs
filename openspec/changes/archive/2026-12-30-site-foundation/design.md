# Design

## Context

- Ver `proposal.md` para a motivação. O ADR 0004 já decidiu: HTML em Kotlin no BFF, TypeScript no navegador, animação separada e opcional.
- O design aprovado está em `docs/design/`, e os valores em `design/menulabs.tokens.json`.
- O BFF não tem banco nem regra de negócio (ADR 0002). As lojas são provisórias e só existem no ambiente local.
- `web/` já verifica acessibilidade e política de segurança no Chrome.

## Goals / Non-Goals

**Goals:**
- Uma página nova custa só o seu HTML: marca, textos, segurança e desempenho vêm da base.
- Nada do que aparece ao cliente depende de JavaScript.

**Non-Goals:**
- Componentes que a página de exemplo não usa. Cada chunk acrescenta os seus.
- Prometer NF-01 em aparelho real. Isso é medido em `site-assembly-prototype`.

## Decisions

### D1. kotlinx.html (ADR 0011)

| | kotlinx.html | Thymeleaf | JTE |
|---|---|---|---|
| Escapa por padrão | Sim | Sim | Sim |
| Erro de tipo | Ao compilar | Ao abrir a página | Ao compilar, com plugin de build |
| Componente | Função Kotlin | Fragmento | Template |
| Linguagem a mais | Não | Sim | Sim |

A única saída sem escape é `unsafe`, e um teste de arquitetura a proíbe. Endereços não são filtrados: todo link com valor da loja precisa ser montado pelo servidor.

### D2. TypeScript sem biblioteca de interface (ADR 0011)

O HTML já vem pronto, então o script só melhora o que existe. Uma biblioteca exigiria descrever a mesma marcação duas vezes. O script não tem texto: o que ele mostra já vem no HTML, escondido. Se a montagem ou o checkout ficarem difíceis de manter assim, a decisão é revista; Preact caberia no limite.

### D3. Limites

30 KB de script e 15 KB de estilo, comprimidos. No 4G simulado, 1,6 Mbit/s, 100 KB levam cerca de 0,5 s. As fontes já usam 53 KB, então os 30 KB mantêm a página sem fotos perto disso, com folga para as fotos. A animação fica fora da conta porque é baixada depois e só em loja que a usa; `site-assembly-prototype` define o limite dela.

O CI também mede o tempo, com os valores de rede e processador que o Lighthouse usa para simular um celular intermediário. O limite de tamanho pega o crescimento aos poucos; o de tempo pega bloqueio e excesso de requisições.

### D4. Antes de o JavaScript carregar

O conteúdo está no HTML, as categorias são links para partes da página, e o script entra no fim como melhoria:

| Parte | Sem script | Com script |
|---|---|---|
| Categorias | Link até a seção; a primeira fica marcada | A marca acompanha a rolagem |
| Foto que falhou | Fundo suave, no mesmo tamanho | Também mostra o ícone |

Capa ausente ou com falha usa a cor da loja só com CSS. O Chrome desenha um ícone de imagem quebrada mesmo sem texto alternativo, e o estilo o cobre.

### D5. Regras em TypeScript

Sim, um pacote só, usado pelo site e pelo painel web. As duas interfaces precisam das mesmas prévias: preço na montagem e no pedido manual, e cor da loja na tela da marca. O pacote ficará em `rules-ts/`, com licença Apache-2.0 como `shared/`, importado como código-fonte, sem publicação, e rodará `domain-examples/`.

Ele **não** nasce agora: nenhuma regra roda no navegador neste chunk. O primeiro chunk que precisar o cria.

### D6. Onde fica o código e como chega à imagem

- `storefront/` tem CSS, ícones e TypeScript. O HTML fica no BFF, em `storefront/page`.
- `esbuild` gera `storefront/dist/`, com nomes que mudam junto com o conteúdo e uma lista de nomes para o BFF. A pasta não é versionada.
- O Gradle do BFF chama essa geração e põe o resultado no jar. Por isso, compilar o BFF exige Node.
- Na imagem Docker, uma etapa com Node gera os arquivos, e a etapa com Java os recebe prontos.

Descartados: versionar os arquivos gerados, que cria conflito e deixa a revisão ilegível; plugin de Node no Gradle, mais uma dependência de terceiros; servir por outra aplicação, que contraria o ADR 0004.

### D7. Cor da loja e política de segurança

A cor vai em um único bloco `<style>`, liberado na política pelo hash do conteúdo. Um atributo `style` exigiria liberar estilo embutido em geral. Um arquivo de estilo por loja custaria mais uma requisição antes da primeira pintura.

Os fundos da página vêm de `menulabs.tokens.json`, incluído no jar, para não repetir valores. O fundo suave da loja entra no cálculo do texto: sem ele, alguns vermelhos ficariam em 4,48:1.

A regra fica em `:shared`, porque o backend vai validar a mesma cor em `be-store-profile`.

### D8. Textos

Uma interface Kotlin com uma implementação por idioma. Texto que falta não compila. Um teste monta a página com um idioma falso e acusa qualquer texto fora do catálogo. Descartado: arquivo `.properties`, em que a falta só aparece ao abrir a página.

### D9. Falhas em HTML

As páginas usam o mesmo tratamento de erro da API para decidir o código e registrar a falha, e só trocam o corpo por HTML. Assim, o cuidado com dados pessoais no log não é escrito duas vezes.

### D10. Testes no navegador

O BFF sobe com lojas de teste: cor clara, sem cor, com fotos, com nome longo e com HTML malicioso. O Chrome abre as páginas reais, com os cabeçalhos reais. Testar cópias do HTML não pegaria erro de cabeçalho, de cache ou de arquivo que falta.

### D11. O que o design não previa

- Link "Pular para o cardápio", visível só com foco de teclado. É exigência do WCAG.
- Loja sem logo não tem ícone na aba do navegador, porque a MenuLabs só pode aparecer no rodapé.

## Risks / Trade-offs

- [Compilar o BFF exige Node] → quem só quer rodar usa o Docker; o README explica.
- [`#` seguido de categoria muda o endereço] → é o que permite funcionar sem script.
- [Tempo medido em máquina do CI varia] → o limite é de 3 s, e a página deve ficar bem abaixo.
- [Compressão pode revelar segredo em página que mistura segredo e texto de quem ataca] → só HTML, CSS e script são comprimidos, nunca a API, e a página da loja não tem segredo. `site-tracking` precisa rever isso.

## Migration Plan

Só há acréscimos. Para voltar atrás, reverter os PRs.
