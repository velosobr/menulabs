# Design

## Context

- Ver `proposal.md` para a motivação e para a mudança de rumo. O ADR 0011 pede HTML completo no servidor e script sem texto.
- Não há carrinho, e o backend local não vende açaí.

## Goals / Non-Goals

**Goals:**
- Uma página que `site-assembly` complete, sem refazer.

**Non-Goals:**
- Montagem completa. Só entram um grupo de tamanho e grupos sem repetição.

## Decisions

### D1. Montagem animada adiada (ADR 0013)

O copo animado foi feito e testado, e depois redesenhado em três estilos. O adiamento não veio do peso nem do desempenho, e sim da falta de resposta para ingredientes sem desenho e para comidas como pizza e hambúrguer. O PR do copo foi fechado sem merge.

### D2. Regra de preço em `rules-ts/`

O preço muda no navegador, então este é o chunk que cria o pacote previsto no ADR 0011. É a regra inteira, com os erros, porque a tabela de `domain-examples/` só faz sentido completa. O produto chega ao script em um atributo do formulário, com escape automático.

O preço inicial é calculado pelo servidor, com `:shared`. Um teste confere que o script escreve o mesmo texto.

### D3. O preço sai sempre das opções marcadas

O script relê o formulário a cada mudança, em vez de somar e subtrair. Assim, uma página que o navegador restaurou mostra o preço certo sem código próprio.

### D4. A página fica até `site-assembly` completá-la

Fica no endereço que a montagem terá, sem link que leve a ela. Fora do ambiente local não há loja nem produto, e a página responde 404.

### D5. Diferenças do design aprovado

- Sem foto, alergênicos, observação, quantidade e botão: só o total, com o componente do checkout.
- Aviso para quem está sem JavaScript, com o componente e o padrão do checkout.

## Risks / Trade-offs

- [Um tamanho que muda os limites deixaria o texto do grupo errado] → o produto do protótipo não tem isso; fica anotado para `site-assembly`.
- [NF-01 ainda sem medida em celular real] → passa para o `m0-gate`.

## Migration Plan

Só há acréscimos. Para voltar atrás, reverter os PRs.
