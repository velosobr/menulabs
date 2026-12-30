# Design

## Context

- Um só banco e uma só aplicação (ADR 0001), com um schema por módulo e Flyway na subida (`be-scaffolding`).
- Hoje migração e aplicação usam o mesmo superusuário, que ignora qualquer política do Postgres.
- Ainda não há tabela de negócio nem JPA. As conexões vêm do Hikari e as requisições rodam em virtual threads.
- Há um protótipo de 26/12/2026. Os 103 testes dele passaram de novo, em cópia descartável, e a revisão encontrou as falhas listadas em D4.

## Goals / Non-Goals

**Goals:**
- O esquecimento falha: sem filtro não vaza, sem loja dá erro, sem política não passa no build.
- Módulo novo ganha a proteção com poucas linhas de SQL e nenhum teste novo.

**Non-Goals:**
- Proteger contra SQL escolhido pelo atacante. Quem executa SQL próprio pode declarar outra loja.
- Decidir se a pessoa pode usar a loja. O banco confia na loja que recebe.

## Decisions

### D1. Row Level Security, com a loja na transação

`StoreTransactions.inStore(storeId) { }`, em `:backend:common`, abre a transação e grava a loja com `set_config(..., true)`, que termina junto com ela. Chamada aninhada só vale para a mesma loja. Não há estado na thread.

Descartados:
- **Filtro do Hibernate:** não cobre SQL nativo nem JDBC, e não é uma segunda barreira.
- **Schema ou banco por loja:** multiplica migrações, conexões e backups.
- **Loja definida ao pegar a conexão do pool:** depende de estado na thread e pode sobreviver à transação.
- **Anotação ou aspecto:** esconde a loja e não funciona em chamadas dentro da mesma classe.

### D2. Regras das tabelas

- `store_id uuid NOT NULL`, chave primária iniciada por `store_id`.
- Unicidade e chaves estrangeiras com `store_id`, porque o Postgres as confere sem passar pela política.
- RLS com `ENABLE` e `FORCE`, e uma única política, `store_isolation`, igual em todas.
- A política usa `current_setting` sem valor alternativo. Assim, a falta da loja é erro.

### D3. Dois usuários

`menulabs_owner` migra e é dono das tabelas. `menulabs_app` só recebe permissões escritas em cada migração. O mesmo processo usa os dois, em conexões separadas. `backend/database/roles.sql` cria ambos, e é o mesmo arquivo no ambiente local e nos testes.

Migrar em um processo separado tiraria a senha do dono da aplicação, mas acrescenta uma etapa à subida. Fica para `deploy` avaliar.

### D4. Verificação na subida

O protótipo recusava superusuário, `BYPASSRLS` e quem cria no banco. Testado em Postgres 18.7, ele aceitava:
- usuário participante do dono, que pode virar dono com `SET ROLE`;
- usuário participante de outro com `BYPASSRLS`;
- usuário dono de uma tabela, mas não do banco;
- loja padrão gravada no usuário, que faria a consulta sem loja funcionar.

A verificação passa a olhar todos os usuários que o da aplicação pode assumir, a posse de tabelas e a loja padrão.

### D5. Regras verificadas no catálogo

Um teste lê o catálogo do Postgres depois das migrações. Ler o SQL das migrações seria frágil, porque o resultado depende da soma delas. As exceções ficam em uma lista no teste, com o motivo. Outro teste aplica migrações erradas, uma a uma, e confere que cada regra acusa a sua.

### D6. Ataques sobre todas as tabelas

O teste descobre as tabelas no catálogo e repete os ataques em cada uma. Cada módulo fornece linhas de exemplo em `store-isolation/<modulo>.sql`. Até haver módulos, as tabelas são de um schema `sample`, que só existe nos testes.

### D7. Atravessar lojas

Nenhum usuário da aplicação ignora a política. Tarefas e administração listam as lojas e abrem uma transação para cada. Um endereço público ou código de acompanhamento vira loja por uma tabela pequena, na lista de exceções.

### D8. Regras para o primeiro uso de JPA

O Hibernate usa a mesma transação do Spring, então a política vale para ele. O cache dele, não: um objeto já carregado é devolvido sem consultar o banco. Quem trouxer JPA desliga `spring.jpa.open-in-view`, inclui a loja no identificador das entidades e não usa cache de segundo nível para dados de loja.

## Risks / Trade-offs

- [A aplicação declara a loja errada] → fora do alcance do banco. `be-auth` confere o vínculo antes de `inStore`.
- [Migração que altera linhas falha por causa do `FORCE`] → `NO FORCE` e `FORCE` na mesma migração, documentado no `CONTRIBUTING.md`.
- [`pg_dump` como dono falha] → `backup` cria um usuário próprio, fora da aplicação.
- [Trabalho depois do commit não tem loja] → abrir outra transação. `be-order-slice` precisa disso para publicar eventos.
- [Uma ida a mais ao banco por transação] → aceito.
- [`roles.sql` exige superusuário] → em banco gerenciado, o administrador comum não consegue passar a posse ao dono. `deploy` ajusta quando houver hospedagem.

## Migration Plan

1. PR 1: usuários do banco. Não há banco publicado, só locais.
2. PR 2: isolamento, sobre o PR 1.

Um banco local antigo não tem os usuários novos, e a aplicação falha ao conectar. A saída é `docker compose --profile full down --volumes`, que apaga os dados locais. Para voltar atrás, reverter o PR e recriar o banco.
