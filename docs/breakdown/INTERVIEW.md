# Registro da entrevista

Fonte da visão: `PRD.md` v0.1 (24/12/2026).

## Fase 0: fundações existentes

- Nenhuma. Greenfield: o repositório só tem o `PRD.md`, sem commits.

## Fase 1: visão e áreas

### Já definido pelo PRD

- O breakdown detalha M0 e M1. M2 e M3 ficam em nível de épico, fora do grafo (PRD, "Como usar", item 3).
- Clientes no M1: site da loja (cliente final) e painel da loja em Android e web. App do entregador, painel iOS e desktop ficam para o M2.
- Backend próprio em Spring Boot + Kotlin [DECIDIDO]; PostgreSQL e monólito modular [PROPOSTA].
- Fora do M1: tudo da seção 5.2 do PRD.

### Lacunas e contradições encontradas no PRD

- O M0 pede os ADRs 1 a 6, mas o critério de saída exige ambiente publicado, e hospedagem é o ADR 7. O ADR 7 precisa entrar no M0.
- SEG-02 (Row Level Security) está como [PROPOSTA], mas a seção 13 trata SEG-01 e SEG-02 como condição para o piloto.
- LOJ-01 pede recuperação de acesso, o que exige um canal de envio (e-mail ou outro) que o PRD não cita.
- A saída do M1 proíbe intervenção manual no banco, mas o PRD não prevê ferramenta administrativa da plataforma.
- A seção 8.2 pede exclusão de dados do cliente, que não tem conta, e nenhum requisito diz por onde ele pede.
- A seção 12 lista métricas de produto, sem requisito que as produza.

### Decisões do usuário

- Administração da plataforma: poucos endpoints protegidos no backend, chamados por script. Sem tela no M1.
- Métricas de produto: eventos próprios e anônimos gravados no backend, com consultas prontas. Sem ferramenta externa.
- Primeira configuração da loja: assistente passo a passo no painel, com fluxo próprio.
- Exclusão de dados do cliente final (LGPD): o cliente pede à loja e o lojista aciona no painel. Sem botão no site.

### Portão 1 (áreas, escopo e inventário)

- **Aprovado pelo usuário**, com os ajustes: hospedagem (ADR 7) no M0, Row Level Security obrigatório antes do piloto, e-mail para recuperar acesso.

Inventário aprovado:

- Site: página da loja (cardápio, aberta/fechada, prévia do link); montagem do produto (animada ou simples); carrinho; checkout; acompanhamento do pedido (status, Pix, WhatsApp).
- Painel: entrar e criar conta; recuperar acesso; assistente de criação da loja; fila de pedidos; detalhe do pedido; lançar pedido manual; histórico e total do dia; lista do cardápio; editor de produto; editor de grupos de opções; marca da loja; horários e pausa; entrega; pagamento; compartilhar; conta e dados (exportar, excluir conta, excluir dados de um cliente).
- Backend sem tela: endpoints administrativos; anonimização periódica; push Android; envio de e-mail; backup diário com restauração testada.

## Fase 2: stack

- Ponto a resolver: o guia `spring-module-structure` proíbe módulo de negócio de depender de outro ou ler suas tabelas, mas o pedido precisa dos preços do cardápio (PED-02).
- ADRs: escritos com a skill `/architecture-decision-record`, em `docs/decisions/`, um por decisão.

### Decisões de stack

- **Site da loja:** HTML gerado em Kotlin pelo próprio Spring + script Kotlin/JS para montagem e carrinho. Motivo: carga leve, prévia do link no HTML e uma publicação só. Descartados: Kobweb (sem HTML dinâmico no servidor), Kilua (0.0.x), React com HTML inicial.
- **Painel:** KMP + Compose Multiplatform para Android, iOS e desktop; React para web. Substitui a [PROPOSTA] do PRD (Compose também na web). Consequência aceita: telas do painel existem em dois códigos.
- **Hospedagem:** desenvolvimento local primeiro; uma etapa final cuida só da publicação. Provedor em aberto. Substitui o ajuste do portão 1 (ADR 7 no M0).
  - Consequência: a saída do M0 ("fatia em ambiente publicado") passa a valer em ambiente local; NF-01 é medido em celular real pela rede local com limitação de 4G e medido de novo após a publicação.
  - Consequência: backup diário (NF-07) e publicação vêm antes do piloto, que exige lojas reais.
- **Módulos do backend:** o cardápio implementa uma interface de consulta declarada em `:common`; o pedido só conhece a interface.
- **Row Level Security:** loja definida por transação e usuário do banco sem ser dono das tabelas. Fundação própria no backend.

## Fase 3: aprofundamento por área

- **iOS e desktop do painel:** desktop entra no M1 (muda a seção 5.2 do PRD); iOS fica no M2, com o projeto já preparado para compilar.
- **Telas do painel:** web React com as 16 unidades; app Compose (Android e desktop) só com a operação: entrar, fila, detalhe do pedido, pedido manual, histórico e total do dia, esgotado e pausa.
- **Integração cliente e backend:** telas feitas sobre o contrato com stubs e um chunk de integração por cliente no fim, com um BFF entre os clientes e o backend (pedido do usuário; forma do BFF em definição).
- **Login do lojista:** e-mail e senha, com JWT, refresh token e recuperação por e-mail.
- **BFF:** uma aplicação Spring separada, única para site e painel, na frente do monólito modular. O backend só expõe API; o BFF também gera o HTML do site.
- **Portão do M0:** fundações correm em paralelo, mas chunks de funcionalidade só começam depois da fatia mínima e do protótipo da animação aprovados.

## Fase 4: rascunho do grafo

Julgamentos feitos no rascunho (a confirmar no portão 2):

- A fatia mínima virou chunks separados por código, fechados por `m0-gate`.
- A fatia usa o app Compose como painel; a web React não entra na fatia.
- A direção visual (`/design`) é um chunk da onda 1, porque três códigos de interface dependem dos tokens.
- A integração da web foi dividida em operação e configuração, por serem 16 unidades.
- Marca da loja e compartilhar ficaram no mesmo chunk da web.

### Portão 2: respostas do usuário

- Mantém os 71 chunks, sem versão enxuta. Sem prazo: o projeto também serve para estudar desenvolvimento guiado por IA, etapa por etapa.
- **Todo PR traz um entregável demonstrável** (print, vídeo, log, Swagger funcionando ou equivalente), como em uma review com gestores. Cada arquivo de chunk terá a seção "Entregável do PR".
- Loja do piloto: **Açaí do Brunão**, vende açaí. O primeiro modelo de montagem é o copo de açaí com toppings (o "copo" do CAR-07 vem para o M1 como o modelo inicial).
- A definir em `domain-rules`: opções incluídas grátis até um limite, com cobrança a partir daí. O CAR-02 só prevê mínimo, máximo e preço adicional.
- Pendente: o usuário citou um aplicativo nativo para o cliente final, que não está no PRD nem no grafo.
- **Portão 2 aprovado:** 71 chunks.
- **Nome do produto: MenuLabs.** É a marca da plataforma; cada loja mantém a própria marca no site (white label). Direciona o chunk `design-direction`.
- App para o cliente final: fora do M1 e do M2; no máximo uma possibilidade para o M3.
- Modelos de montagem: açaí primeiro. Hambúrguer e pizza são os próximos casos principais, em momento posterior (M2). A pizza não está no CAR-07 e pode exigir regra de preço para meio a meio; `domain-rules` não pode impedir isso.

## Depois do breakdown

- Disponibilidade do nome MenuLabs e domínio: verificada só em `deploy`.
- PRD atualizado para a versão 0.2, alinhada a estas decisões.
- Planejamento dos chunks: OpenSpec, escolhido para estudo.
- ADRs 0001 a 0004 registrados em `docs/decisions/`.
- **Site da loja, revisão (25/12/2026):** TypeScript no navegador no lugar de Kotlin/JS; o HTML continua gerado em Kotlin no BFF. Motivo: a IA escreve o código, e uma tecnologia comum gera menos erro e é mais fácil de conferir. As regras de prévia passam a existir também em TypeScript, testadas com a mesma tabela de exemplos.
- **Montagem animada opcional (CAR-08, P0):** o lojista liga ou desliga para a loja inteira nas configurações do painel, para qualquer tipo de produto. Desligada, o site usa a montagem simples, no formato convencional do mercado com visual moderno. A opção fica em `be-store-profile` e `web-store-identity`; o site a respeita em `site-assembly`. Em uma loja nova, começa ligada.
