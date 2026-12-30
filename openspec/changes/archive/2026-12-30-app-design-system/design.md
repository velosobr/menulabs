# Design

## Context

- Ver `proposal.md` para a motivação. O design aprovado está em `docs/design/`, e as telas do app em `docs/design/src/panel.py`.
- O tema do app já segue o sistema. Botões, avisos e cartões estão dentro das telas `orders` e `stores`.
- O design foi desenhado para duas larguras, celular e computador, com a troca em 700.

## Goals / Non-Goals

**Goals:**
- Um chunk de tela monta a tela sem decidir cor, altura ou largura.
- Um erro de acessibilidade em um componente falha no CI, sem depender de alguém olhar.

**Non-Goals:**
- Comparar imagens pixel a pixel no CI. A letra é desenhada de outro jeito em cada sistema, e o teste falharia sem defeito.
- Criar componentes para as telas que só existem na web.

## Decisions

### D1. Quais componentes entram

Entra o que aparece nas telas do app e é um controle básico, ou se repete em mais de uma tela. O resto fica no chunk da única tela que usa.

| Grupo | Componentes | Onde a operação usa |
|---|---|---|
| Ações | Botão (principal, secundário, contorno, texto, perigo, perigo em texto), botão com valor, botão de ícone | Todas |
| Escolhas | Filtro, alternador de duas opções, opção de lista, chave liga e desliga, quantidade | Fila, histórico, recusa, pedido manual, esgotados |
| Texto | Campo, senha, busca | Entrar, pedido manual, esgotados |
| Conteúdo | Etiqueta, cartão, seção, linha de lista | Fila, detalhe, histórico |
| Avisos | Aviso fixo, aviso rápido, diálogo, folha, tela vazia ou de erro, carregando | Todas |
| Estrutura | Barra do topo, menu, situação da loja, barra de ação, um ou dois painéis | Todas |

Ficam de fora: aviso de pedido novo, registro, total do dia, resumo de valores e foto do produto.

### D2. Largura, e não aparelho

| Espaço | Menu | Painéis |
|---|---|---|
| Até 700 dp | Embaixo | Um |
| De 700 dp até caber | À esquerda | Um |
| Lista de 360 dp e detalhe de 360 dp lado a lado | À esquerda | Dois, com a lista crescendo até 440 dp |

O design mostra só os extremos. O meio usa as mesmas partes: com 700 dp de janela e o menu aberto, o detalhe teria 28 dp.

A largura é dividida pelo tamanho da fonte. Com a fonte em 200%, uma janela de 1200 dp se comporta como uma de 600, igual ao zoom de um navegador. Sem isso, os dois painéis teriam poucas letras por linha.

No menu de baixo, o nome da aba aumenta até onde cabe em uma linha. Em 200%, três nomes lado a lado não cabem em 360 dp.

Descartado: a biblioteca adaptativa do Material 3. Os limites dela (600 e 840) são outros, e ela não considera o tamanho da fonte.

### D3. Componentes sobre o Material 3

Os componentes usam o Material 3 por baixo quando ele já resolve foco, teclado e leitor de tela, com as cores e medidas do design. As telas usam só os do projeto.

O design tem controles de 44 dp de altura. Eles continuam com 44 na aparência, mas ocupam 48.

### D4. Catálogo em um módulo separado

| | Módulo `app/catalog` | Tela escondida no app | Biblioteca de catálogo |
|---|---|---|---|
| Vai no app publicado | Não | Sim | Depende |
| Dependência nova | Não | Não | Sim |
| Desktop | Sim | Sim | Só Android, na maioria |

- **Desktop:** `./gradlew :app:catalog:run`.
- **Android:** um segundo ícone, "Catálogo", instalado junto com o app de desenvolvimento.

Cada seção do catálogo é também a prévia do componente no editor e o caso de teste. Um exemplo serve para os três.

### D5. O que os testes medem

Os testes desenham cada seção do catálogo e medem o resultado:

- **Contraste:** a cor de cada texto contra a cor que mais aparece atrás dele, nos dois temas.
- **Toque:** o espaço ocupado por tudo o que aceita toque.
- **Corte:** celular de 360 dp com a fonte em 200%; nenhum texto passa do seu espaço nem do espaço de quem o contém.

Os testes do `design/` continuam conferindo os pares de cores. Eles não sabem qual par um componente usa, por isso os dois existem.

### D6. Textos

- Ficam em `composeResources/values/strings.xml`, em português. Outro idioma é uma pasta ao lado, como `values-en`, e o sistema escolhe.
- Um componente recebe os textos prontos. Ele só traz os que são sempre iguais, como "Mostrar a senha".
- Um teste lê o código das telas e recusa letras entre aspas. Os exemplos das prévias ficam em arquivos `*Previews.kt`, fora da regra.
- A hora ("19h52") passa a ser um texto traduzível. O valor em reais continua em um formato só, porque a moeda é o real.

### D7. Cores e letras

- O aviso de erro usa hoje a cor do erro de campo. Entram as cores próprias do design, sem mudar as que o site já usa.
- No escuro, o fundo do aviso de erro muda de `#4d0f0a` para `#7a1810`, o valor aprovado. O painel web recebe a mudança; o contraste foi conferido para o texto que ele usa hoje.
- O Compose não lê `woff2`. O app leva as mesmas letras convertidas para `ttf`. Um teste confere que os dois arquivos têm os mesmos caracteres e pesos.

## Risks / Trade-offs

- [O teste de contraste mede só o que está no catálogo] → o CI exige que todo componente comum esteja lá.
- [O ícone do catálogo confunde quem testa o app] → nome próprio, só no app de desenvolvimento.
- [O desktop não informa o tamanho de fonte do sistema] → o catálogo permite ampliar; levar isso ao app fica para `app-desktop`.
- [Letras convertidas podem ficar diferentes das originais] → o teste de D7.
