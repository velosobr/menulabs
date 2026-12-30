## Decisions

### `featured` no produto

O editor já envia o produto inteiro, então o destaque viaja com ele. O backend garante um por categoria: marcar um produto desmarca o anterior na mesma transação.

**Descartado:** `featuredProductId` na categoria. Garante um só pelo formato, mas exigiria outra chamada ao salvar o produto.

### Campos opcionais nos pedidos

`featured` e `coverId` são opcionais para não quebrar quem já usa o contrato. Ausente vale `false` e `null`. Como o envio substitui o produto inteiro, um cliente que esquece o campo remove o destaque. Os dois painéis são nossos e devem sempre enviar.

### Ordem do cardápio

O contrato devolve a ordem escolhida pela loja. O site põe o destaque na frente, porque a regra muda quando o produto esgota.

### Endereço da loja no acompanhamento

`pickupAddress` só vem em retirada. O endereço do cliente continua fora, porque o link pode ser repassado.
