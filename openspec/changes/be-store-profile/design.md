# Design

## Context

- Ver `proposal.md` para a motivação. O contrato já descreve `createStore`, `updateStoreProfile` e `SLUG_UNAVAILABLE`, mas o perfil não tem versão.
- O isolamento exige saber a loja antes de abrir a transação (ADR 0008). Quem chega por um link ainda não sabe.
- Os módulos não se conhecem. `accounts` guarda o vínculo, `media` guarda as imagens, e o que atravessa passa por `:common`.
- As lojas do BFF são fixas, e o endereço de retirada, que as páginas usam, só chega em `be-store-settings`. Por isso o site continua com elas até `bff-storefront`.

## Goals / Non-Goals

**Goals:**
- Um link divulgado nunca leva à loja de outra pessoa.
- Duas disputas ao mesmo tempo têm um só vencedor, decidido pelo banco.
- Só a tabela de links fica fora do isolamento, sem dado além do link e da loja.

**Non-Goals:**
- Domínio próprio, venda ou transferência de loja e recuperação de um link abandonado.
- Definir quando um link de loja excluída volta a ficar livre (`be-privacy`).

## Decisions

### D1. O link pode mudar, e o antigo continua da loja

O link vai para WhatsApp, Instagram e QR code impresso. Proibir a troca prenderia a loja a um erro de digitação ou a um nome antigo. Liberar o antigo deixaria outra pessoa receber os clientes e os Pix de quem o divulgou.

Então cada link usado fica com a loja. A consulta por um antigo devolve a loja com o link atual, e o site compara os dois. Se forem diferentes, redireciona. O redirecionamento precisa ser temporário (302): a loja pode voltar ao link antigo, e um permanente ficaria guardado no navegador e viraria um laço.

São até 5 links por loja, contando os antigos, para ninguém reservar nomes trocando de link. Prazo para liberar o antigo foi descartado: um QR code impresso não vence.

### D2. Tabela de links fora do isolamento

`stores.links (slug, store_id)` é a tabela pequena que o ADR 0008 já previa para endereços públicos. Ela só liga dois valores que são públicos. O resto da loja fica em `stores.profiles`, isolada como as outras: a consulta lê o link, abre a transação da loja encontrada e só então lê o perfil.

Alternativas: política de leitura aberta em `profiles`, que exporia toda coluna futura; ou uma função com privilégio do dono, que as regras do projeto proíbem.

### D3. Quem decide a disputa é o banco

- **Link:** chave primária em `slug`. A inserção de um link em disputa espera a outra transação terminar. Consultar antes de gravar deixaria uma janela.
- **Edição:** a gravação só acontece se a versão for a que a tela mostrava. Zero linhas é `EDIT_CONFLICT`. Isso também põe em fila as edições da mesma loja, então a contagem de links não tem corrida.
- **Lojas por conta:** a contagem acontece depois de uma trava com o identificador da conta. Bloquear a linha da conta exigiria dar à aplicação permissão de alterá-la.

### D4. Versão própria do perfil

O contrato devolve a loja inteira, com horários e entrega. Uma versão da loja toda faria pausar no balcão derrubar a edição da marca. Por isso a versão é do perfil, `profileVersion`, e cada ajuste futuro pode ter a sua.

`version` é obrigatório ao salvar. Opcional, seria esquecido, e a proteção sumiria sem aviso. É uma quebra, permitida em `0.x` com versão nova (ADR 0006), e nenhum cliente salva o perfil ainda.

### D5. Links reservados em `shared/`

Dois grupos: o que o BFF usa hoje (`api`, `images`, `assets`, `actuator`, `error`) e o que a plataforma pode precisar (`admin`, `app`, `login`, `painel`, `ajuda` e parecidos). Também tudo que começa com `menulabs`, para ninguém se passar pela plataforma.

A lista fica em `shared/` para o BFF conferir as próprias rotas contra ela: uma rota nova sem reserva falha o build. A resposta é a mesma do link em uso, como o contrato já diz.

Palavras ofensivas e nomes de marcas ficam fora. Uma lista nunca estaria completa, e `be-admin` pode bloquear a loja.

### D6. Até 5 lojas por conta

`be-auth` deixou sem limite. Com loja criada em um clique e e-mail não confirmado, isso permitiria reservar nomes sem fim. Cinco cobrem quem tem mais de um negócio. Várias contas ainda contornam o limite; o BFF limita o cadastro em `bff-auth`.

### D7. Interfaces em `:common`

- `StoreOwners`: `stores` registra o dono, `accounts` implementa e aplica o limite.
- `StoreNames`: `accounts` pede os nomes, `stores` implementa. São no máximo 5 transações curtas por consulta da conta.
- `UnknownImageException` passa a dizer quais imagens faltam, para a resposta apontar logo ou capa.
- `StorefrontAddress`: o endereço público, antes só de `media`.

### D8. O que o backend devolve

Identificador, perfil e versão. Horários, entrega e pagamento entram com os chunks deles, e o BFF monta a loja completa do contrato. `assemblyAnimationEnabled` não é guardado, porque a animação foi adiada (ADR 0013).

Moeda e fuso são colunas da loja (NF-06). Toda loja nasce com `BRL` e `America/Sao_Paulo`, porque o contrato ainda não pergunta.

### D9. Lojas de exemplo criadas pelo código de verdade

No perfil `local`, a subida cria a conta `dono@example.com`, com a senha `example-password`, e as duas lojas, com os identificadores de sempre. São os mesmos dados da API simulada do painel, então `bff-auth` não precisa inventar outros.

Uma migração não serve: rodaria também em produção. Dar as lojas a cada conta nova, como hoje, deixa toda conta com lojas que não criou e esconde o caminho de quem começa sem nenhuma.

O BFF continua com as lojas fixas. O teste do ambiente local passa a comparar as duas listas.

## Risks / Trade-offs

- [A resposta da criação se perde, e repetir devolve `SLUG_UNAVAILABLE` para a própria loja] → A tela consulta a conta antes de mostrar o erro. Anotado em `web-onboarding`.
- [Uma edição repetida depois de resposta perdida devolve `EDIT_CONFLICT`] → A tela recarrega e mostra a mudança já salva.
- [Links abandonados ficam presos] → No máximo 5 por loja. `be-admin` pode tratar um caso real.
- [A consulta pública permite testar links] → Só revela o que o site já mostra. O limite de requisições é do BFF.
- [A senha de exemplo é pública] → Só existe no perfil `local`, que aceita conexões só da própria máquina.
- [Com a conferência desligada no ambiente local, qualquer um edita o perfil sem sessão] → É o estado atual das outras rotas, até `bff-auth`.
