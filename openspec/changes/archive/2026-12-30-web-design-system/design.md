# Design

## Context

- Ver `proposal.md` para a motivação. O design aprovado está em `docs/design/`: telas do painel em `src/panel.py` e `src/config.py`.
- O script publicado já ocupa 131 dos 160 KB permitidos, com só duas telas de base.
- A política de segurança publicada só aceita estilo da própria origem.
- O `app-design-system` resolveu o mesmo problema no app. Onde faz sentido, o painel web segue as mesmas respostas.

## Goals / Non-Goals

**Goals:**
- Um chunk de tela monta a tela sem decidir cor, altura, largura ou comportamento de teclado.
- Um erro de acessibilidade falha no CI, sem depender de alguém olhar.

**Non-Goals:**
- Comparar imagens pixel a pixel no CI. A letra é desenhada de outro jeito em cada sistema, e o teste falharia sem defeito.
- Abstrair os elementos do navegador. Um componente aceita as propriedades do elemento que desenha.

## Decisions

### D1. Componentes próprios sobre os elementos do navegador

Registrado no [ADR 16](../../../../docs/decisions/0016-write-the-dashboard-components-on-native-elements.md). As telas usam campo, escolha, chave, lista de opções e diálogo, e o navegador já traz teclado, foco e leitor de tela para todos. As bibliotecas medidas custam de 48 a 76 KB, e restam 29.

### D2. Navegação das 16 telas

As 16 telas cabem em quatro abas, como no design aprovado. Entrar e o assistente de criação ficam fora delas.

| Aba | Tela da aba | Telas de dentro |
|---|---|---|
| Pedidos | Fila | Detalhe, pedido manual |
| Cardápio | Lista | Editor de produto, editor de grupos |
| Histórico | Histórico | Detalhe |
| Loja | Lista das configurações | Marca, compartilhar, horários, entrega, pagamento, conta e dados |
| Sem abas | Entrar e criar conta, recuperar acesso, assistente | |

| Largura | Abas | Painéis | Tela de dentro |
|---|---|---|---|
| Até 700 px | Embaixo | Um | Voltar no topo e a ação embaixo, sem abas |
| De 700 a 1024 px | À esquerda | Um | Voltar no topo, com as abas |
| A partir de 1024 px | À esquerda | Dois, lista até 440 px | Igual |

- Os limites são em `rem`. Quem aumenta a letra do navegador recebe o layout de menos espaço.
- É uma navegação só no HTML, que muda de lugar pelo estilo. Nada é montado de novo quando a janela muda, e um formulário preenchido continua preenchido.
- Descartado: menu escondido atrás de um botão. Esconde a fila, que é a tela mais usada, e pede um toque a mais.

### D3. Quais componentes entram

Entra o controle básico e o que mais de um chunk de tela usa. O resto fica no chunk da única tela que usa, e muda para os componentes quando uma segunda precisar.

| Grupo | Componentes |
|---|---|
| Ações | Botão (principal, secundário, contorno, texto, perigo, perigo em texto; compacto; com valor; enviando), link com aparência de botão, botão de ícone |
| Campos | Texto, senha, busca, texto longo, lista de opções, valor em reais, foto, formulário |
| Escolhas | Filtros, alternador de duas opções, opção única ou múltipla, chave, quantidade |
| Conteúdo | Etiqueta, seção, linha, miniatura, resumo de valores |
| Avisos | Aviso fixo, aviso rápido, diálogo, folha, situação de tela inteira, carregando |
| Estrutura | Abas, topo, situação da loja, barra de ação, lista e detalhe, duas colunas, página sem abas |

Ficam de fora por serem de um chunk só: total do dia, registro do pedido, aviso de pedido novo, mudar a ordem, cores e prévia da loja, QR code, passos do assistente.

O valor em reais trabalha em centavos, como o contrato. Os números entram da direita para a esquerda, então não existe valor malformado.

### D4. Catálogo em uma página separada

| | Página própria no mesmo projeto | Rota escondida no painel | Storybook |
|---|---|---|---|
| Vai no painel publicado | Não | Sim | Não |
| Dependência nova | Não | Não | Dezenas |
| Serve de teste | Sim | Sim | Com outra ferramenta |

`web/catalog/` tem a própria configuração do Vite e gera `dist-catalog/`. `src/` não pode importar nada de lá. O estilo do painel publicado só considera `src/`, para o catálogo não acrescentar classes a ele.

### D5. O que os testes medem

`catalog.test.mjs` abre cada seção no Chrome, com a política de segurança do painel, em 390 e 1280 px, claro e escuro:

| Medida | Como |
|---|---|
| Contraste, nome e papel | axe-core. Contraste que ele não consegue medir também falha |
| Foco | Tab percorre tudo: cada parada tem contorno visível, inteiro e descoberto, e a volta termina |
| Toque | Espaço de tudo o que aceita clique, inclusive o rótulo |
| Largura e corte | 320 px, e 390 px com a letra em 200% |

As medidas têm os próprios testes, com páginas erradas de propósito, para não deixarem de medir em silêncio.

O contraste do design continua conferido em `design/`. Lá se confere o par de cores; aqui, o par que o componente usa de verdade.

### D6. Textos

- `src/core/texts/pt-BR/`, um arquivo por área, para chunks em paralelo não disputarem o mesmo arquivo. Texto com valor é uma função: `orderNumber: (number: string) => ...`.
- Outro idioma é uma pasta com o mesmo tipo. Faltar um texto ou mudar um valor quebra a compilação.
- O idioma é escolhido uma vez, na abertura, pelo navegador. Os textos funcionam também fora do React, como nas mensagens de erro.
- Um teste lê o código e recusa texto fora dessa pasta. Os exemplos do catálogo ficam fora da regra.
- Descartado: i18next ou FormatJS. Trocar de idioma sem recarregar não foi pedido, e o TypeScript já confere o que falta.

### D7. Ícones

Os ícones Lucide usados pelo design entram em um componente, `Icon`, sem dependência nova. Cada chunk acrescenta os que faltam.

## Risks / Trade-offs

- [Os testes só veem o que está no catálogo] → o CI exige que todo componente comum esteja lá.
- [O calendário, o relógio e a lista de opções abertos têm a aparência do navegador] → é o que cada celular já mostra em outros sites, e funciona com leitor de tela.
- [Componentes próprios são responsabilidade do projeto] → são finos, e o ADR diz quando rever.
- [Os testes no Chrome demoram] → as seções rodam em paralelo, e cada uma usa uma página só, que muda de largura e de tema.
