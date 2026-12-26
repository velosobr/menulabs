# Design

Decisões tomadas por um agente Opus em 2026-12-26, a pedido do mantenedor, e provadas em um protótipo fora do repositório.

## Context

Um BFF atende o site, o painel web e o app. O backend só fala com o BFF. As regras estão em `docs/domain/rules.md`, com casos em `domain-examples/`. O backend já devolve erros no formato da RFC 9457.

## Goals / Non-Goals

**Goals:** telas feitas em paralelo ao backend; quebra encontrada pelo CI; app antigo funcionando com API nova.

**Non-Goals:** implementar endpoints, gerar código e decidir autenticação ou tempo real.

## Decisions

### D1. OpenAPI 3.1 escrito antes, em um arquivo

Gerar do código faria as telas esperarem o BFF. A versão 3.2 foi descartada por ser nova. Dividir em vários arquivos só acrescentaria navegação.

### D2. O contrato entre BFF e backend nasce do código

Há um consumidor só, no mesmo repositório. Ele segue as mesmas convenções, e cada `be-*` publica o próprio Swagger. Detalhar agora seria escrever o que vai mudar.

### D3. Convenções

- **Dinheiro:** inteiro na menor unidade da moeda. Em Kotlin, `Long`.
- **Datas:** UTC. O horário de funcionamento é local.
- **IDs:** texto opaco. O servidor cria UUID, e os exemplos usam nomes legíveis.
- **Acompanhamento sem conta:** código aleatório de pelo menos 128 bits, separado do ID do pedido. A resposta não traz nome, telefone nem endereço.
- **Dado pessoal:** nunca vai em URL. A busca de cliente é `POST`.
- **`Idempotency-Key`:** obrigatória para criar pedido. Um pedido recusado não consome a chave.
- **Edição:** só o produto tem `version`. No resto vale a última gravação, o que basta para um dono.
- **Links:** a API devolve o link pronto. O cliente não monta URL.

### D4. Um só esquema de pedido no painel

Fila, detalhe, histórico e tempo real usam `Order`, com os próximos estados e o estorno devido já calculados. O painel web não reescreve a máquina de estados.

### D5. Disponibilidade separada da edição

Um toque esgota a mesma opção em vários produtos, e um editor aberto não desfaz isso.

### D6. Montagem descrita por dados

O produto diz o desenho. O grupo diz se muda a base ou acrescenta formas. A opção diz a forma e a cor. Sem forma, usa uma bolinha neutra.

### D7. Erros em dois níveis

`code` diz a categoria, e `errors` traz os códigos do domínio, todos de uma vez. Regra violada é 422. Mudança que o estado atual não permite é 409. Senha errada é 422, porque 401 sempre significa "renove a sessão".

### D8. O contrato só cresce

Não há versão na URL. Remover exige `deprecated`, com data de fim de pelo menos 90 dias. Em `0.x`, uma quebra exige subir a versão menor. O app informa a própria versão, e a que perdeu suporte recebe 410. Detalhes no ADR 6.

O oasdiff compara cada PR com a base, sem rede. A action oficial foi descartada, porque envia a comparação para um serviço externo.

### D9. Exemplos em arquivos separados

Cada exemplo é um JSON que o OpenAPI referencia e que os testes de cada cliente leem. O CI confere cardápio, totais e códigos com `domain-examples/`.

### D10. Nada gerado neste chunk

Os tipos TypeScript são gerados no build da web e do site, com `@hey-api/openapi-ts`. O Kotlin é escrito à mão: o gerador criou 91 arquivos e perdeu um campo.

## Risks / Trade-offs

- [O contrato e o BFF podem divergir] → `bff-order-slice` cria o teste que valida a resposta real contra o contrato.
- [O m0 pode mudar partes do contrato] → A versão fica em `0.x` até o primeiro app instalado em loja.
- [Valor novo de enum não é acusado pelo CI] → Cada cliente testa a alternativa para valor desconhecido.
- [Cadastro com e-mail em uso revela que a conta existe] → Provisório; `be-auth` decide.

## Migration Plan

Cinco entregas: ferramentas, erros e sessão; loja pública e pedido; operação; loja e privacidade; cardápio. As três primeiras liberam os chunks que dependem deste.

## Notas para outros chunks

- `web-scaffolding`: no protótipo, o gerador de tipos quebrou com TypeScript 7.1.2 e funcionou com 6.0.3. O Zod gerado recusa valor novo de enum; é preciso afrouxar.
- `be-order-lifecycle`: o domínio aponta o erro de transição em `to`; a API usa `status`.
- `be-payments`: conferir na fonte os limites do código Pix (25, 15 e 77 caracteres).
- `bff-order-slice`: validar respostas com `com.networknt:json-schema-validator`.
