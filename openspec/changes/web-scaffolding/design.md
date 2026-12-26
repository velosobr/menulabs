# Design

Decisões tomadas por um agente Opus em 2026-12-26, a pedido do mantenedor, e provadas em um protótipo fora do repositório.

## Context

O painel web fala só com o BFF, na mesma origem. O contrato só cresce, e o cliente deve tolerar campos e valores novos (ADR 6). Os tokens da direção "Comanda" já existem em CSS.

## Goals / Non-Goals

**Goals:** contrato que muda quebra o build, não a tela publicada; falha sempre com texto em português; nada de teste em produção.

**Non-Goals:** componentes reutilizáveis, sessão e hospedagem.

## Decisions

### D1. Um lockfile por área, com npm e Node 24

Um workspace na raiz misturaria áreas com licenças diferentes sem um pacote comum. O painel lê o contrato e os tokens direto das pastas deles.

### D2. TypeScript 6.0

O gerador de tipos 0.99 não roda com TypeScript 7. O Dependabot ignora a versão maior até ele aceitar.

### D3. Pastas por funcionalidade, com fronteiras no lint

`app` monta, `features` não se enxergam, e `core` não conhece ninguém. O oxlint recusa a importação proibida, e um teste prova cada regra. ESLint foi descartado: exigiria vários pacotes para o mesmo efeito.

### D4. Resposta conferida por tipo, com enum tolerante

Zod confere a forma da resposta. Um valor de enum desconhecido vira `UNKNOWN`, e o tipo obriga a tela a tratar esse caso. O formato, como o de e-mail, não é conferido: quem valida é o servidor.

Um valor novo no contrato pode quebrar o build de uma tela com texto por valor. É proposital: o texto é escrito no mesmo PR.

### D5. Uma repetição, só para falha temporária

A consulta repete uma vez quando falta rede ou o serviço está fora do ar, depois do tempo pedido pelo servidor. O BFF não repete, então a carga não se multiplica. Escritas nunca repetem sozinhas.

### D6. API simulada com os exemplos do contrato

MSW usa os mesmos arquivos em `npm run dev:stub` e nos testes. Um teste lê o build e falha se achar algo dele.

### D7. Build publicado conferido em navegador

Os testes em jsdom não veem política de segurança, contraste nem largura. Um arquivo abre o build no Chrome já instalado e confere isso em 1280 e 390 px, sem baixar navegador.

### D8. Política de segurança sem exceções

`default-src 'self'`, sem script ou estilo inline. `deploy` copia a política de `vite.config.ts`. O lint veta `localStorage`, `sessionStorage` e `console`.

## Risks / Trade-offs

- [O gerador de tipos ainda é 0.x] → Versão fixa, e o build acusa mudanças.
- [Dependências do gerador tinham falhas conhecidas] → `overrides` para as versões corrigidas. Remover quando ele atualizar.
- [Safari e Firefox não são testados] → Conferir em `web-design-system`, porque iPhone depende do Safari.

## Notas para outros chunks

- `web-store-settings`: um modo de entrega novo no contrato recusa a resposta inteira; tratar.
- `web-auth` ou a fila de pedidos substitui "Suas lojas" como início.
- `deploy`: um endereço próprio para o painel evita que uma falha no site alcance a sessão do lojista.
