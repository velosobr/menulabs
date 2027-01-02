# PRD macro: delivery próprio, barato, completo e open source

| Campo | Valor |
|---|---|
| Nome | MenuLabs (neste documento: "a plataforma") |
| Versão | 0.3, com o modelo de plano único |
| Data | 01/01/2027 |
| Responsável | Velosobr |

## Como usar este documento

Este é um PRD **macro**. Ele define problema, escopo, regras e limites, e deixa o desenho técnico detalhado para a etapa de planejamento.

Instruções para o Claude Code:

1. Leia o documento inteiro antes de propor qualquer coisa. Não comece pelo código.
2. Respeite as marcações:
   - **[DECIDIDO]**: definido pelo responsável. Não mude sem perguntar.
   - **[PROPOSTA]**: recomendação ainda não confirmada. Pode ser questionada, com justificativa.
   - **[ABERTO]**: falta resposta. Pergunte antes de depender disso.
3. Planeje em detalhe só os marcos M0 e M1. Os demais ficam em nível de épico.
4. Use os IDs de requisito (ex.: `PED-03`) em issues, testes e commits.
5. Os itens da seção 5.2 estão fora do escopo do M1, mesmo que pareçam fáceis.

---

## 1. Visão

**Uma frase:** qualquer pequeno negócio de comida cria seu próprio delivery, com a sua marca, por um preço baixo e único, sem comissão e sem limite de pedidos.

**Pitch em inglês:** *"Affordable, open-source food delivery for small businesses. One plan, everything included, zero commission."*

### 1.1 Problema

Quem vende comida de casa ou está começando costuma resolver tudo no WhatsApp: manda foto do cardápio, anota o pedido à mão, calcula o total, envia a chave Pix e avisa quando saiu. Funciona com poucos pedidos, mas gera erro, demora e nenhum histórico.

As alternativas têm barreiras:

- **Marketplaces:** o iFood publica comissão de 12% ou 23%, mais taxa de pagamento online [1].
- **Sistemas de canal próprio:** planos completos chegam a cerca de R$ 300 por mês [2].
- **Planos gratuitos:** existem, mas com limite. O da Goomer vai até 30 pedidos por mês [3].
- **Código aberto:** o Enatega abre os apps, mas mantém o backend proprietário e pago [4].

### 1.2 Objetivos

1. **Produto [DECIDIDO]:** entregar um delivery barato e completo para o pequeno lojista.
2. **Negócio [DECIDIDO]:** viver a experiência de vender um produto que se paga e reinvestir nele o que sobrar. Não precisa ser uma segunda renda agora.
3. **Portfólio [DECIDIDO]:** demonstrar, em um produto real, domínio de KMP, Compose Multiplatform e backend para vagas internacionais.

Em caso de conflito no M1, a ordem de prioridade é a listada acima. **[PROPOSTA]**

### 1.3 Relação com a ONU

O projeto apoia a **meta 8.3 dos ODS**, que trata do crescimento e da formalização de micro, pequenas e médias empresas. A ligação é indireta. Use apenas texto, sem logos da ONU ou dos ODS, e declare que não há afiliação.

### 1.4 O que a plataforma não é

Não é um marketplace. Não há vitrine com várias lojas, busca de restaurantes nem frota de entregadores da plataforma. Cada loja divulga o próprio link e atende os próprios clientes.

---

## 2. Usuários

| Persona | Situação | O que precisa |
|---|---|---|
| **Lojista iniciante** (principal) | Vende pelo WhatsApp, muitas vezes sozinho e pelo celular | Começar rápido, errar menos, não pagar para testar |
| **Cliente final** | Recebe um link no WhatsApp, usando 4G | Abrir na hora, pedir sem cadastro, saber o status |
| **Entregador da loja** | O próprio dono, um familiar ou um parceiro | Endereço claro, contato e botão de "entregue" |
| **Desenvolvedor da comunidade** | Quer usar, estudar ou contribuir | Rodar localmente com facilidade e entender a arquitetura |

O responsável conhece empreendedores que hoje resolvem tudo pelo WhatsApp e testariam o produto. Eles formam o grupo piloto. **[DECIDIDO]**

---

## 3. Proposta de valor e diferenciais

1. **Tudo incluído por um preço único**, com pedidos ilimitados e sem comissão. **[DECIDIDO]**
2. **Código aberto de ponta a ponta**, incluindo o backend. **[DECIDIDO]** As licenças estão na seção 9.2.
3. **WhatsApp integrado**, sem obrigar o lojista a abandonar o canal que já usa. **[DECIDIDO]**
4. **White label:** o cliente vê a marca da loja. **[DECIDIDO]**

Visão futura, no M3: montagem animada do pedido, opcional para cada loja ([ADR 13](docs/decisions/0013-postpone-the-animated-assembly-to-m3.md)).

---

## 4. Componentes do produto

| Componente | Público | Tecnologia |
|---|---|---|
| **Site da loja** | Cliente final | HTML gerado em Kotlin no BFF, com TypeScript no navegador **[DECIDIDO]** |
| **Painel web** | Lojista | React responsivo, com todas as telas do painel **[DECIDIDO]** |
| **App do painel** | Lojista | Compose Multiplatform: Android e desktop no M1, iOS no M2; só a operação do dia **[DECIDIDO]** |
| **App do entregador** | Entregador | Compose Multiplatform: Android e iOS **[PROPOSTA]** |
| **BFF** | Site, painel web e app do painel | Aplicação Spring separada e única, na frente do backend **[DECIDIDO]** |
| **Backend** | BFF | Spring Boot com Kotlin **[DECIDIDO]** e PostgreSQL **[DECIDIDO]** |

**Por que o site da loja não usa Compose na web:** o cliente chega pelo 4G e precisa abrir na hora. Há relatos de devs sobre downloads iniciais de 6 a 8 MB com Compose Wasm [5]. Além disso, a prévia do link no WhatsApp depende de metadados presentes no HTML. O painel web usa React porque o Compose para web ainda está em beta. As telas de operação existem em dois códigos, custo aceito pelo responsável.

---

## 5. Escopo

### 5.1 Dentro do M1 (piloto)

Uma loja real consegue: criar o cardápio, divulgar o link, receber pedidos, confirmar o Pix, atualizar o status e ver o histórico.

- Site da loja, com montagem simples para qualquer produto
- Painel web completo, que também funciona no navegador do celular
- App do painel em Android e desktop, com a operação do dia
- BFF e backend multiloja
- Endpoints administrativos da plataforma, sem tela
- Métricas de produto próprias, sem dados pessoais
- Pix com confirmação manual, dinheiro e cartão na entrega
- WhatsApp por link
- Entrega própria e retirada

### 5.2 Fora do M1

- Marketplace ou busca de lojas
- App do entregador (entra no M2)
- App do painel em iOS (entra no M2; no M1, quem usa iPhone acessa pelo navegador)
- App para o cliente final (no máximo uma possibilidade para o M3)
- Montagem animada do produto (M3)
- Rastreamento em mapa ao vivo
- Pagamento online com confirmação automática
- API oficial do WhatsApp e robô de atendimento
- Emissão fiscal, controle de estoque e integração com iFood
- Aplicativo publicado com a marca de cada loja
- Cobrança automática da mensalidade (M2). No piloto, o controle é manual

---

## 6. Jornadas principais

**J1. Lojista cria a loja:** cadastra-se → informa nome, logo, cor, horário e área de entrega → cadastra produtos → informa a chave Pix → recebe link e QR code → compartilha no WhatsApp.

**J2. Cliente faz o pedido:** abre o link → escolhe o produto → escolhe tamanho e opções → revisa o carrinho → informa nome, telefone e endereço → escolhe o pagamento → confirma → vê a página de acompanhamento → se quiser, abre a conversa com o resumo pronto.

**J3. Lojista atende:** ouve o alerta → aceita ou recusa → confirma o Pix → prepara → envia ou libera para retirada → conclui.

**J4. Pedido que chega pela conversa:** o lojista responde com o link ou lança o pedido manualmente no painel. Assim, todos os pedidos ficam no mesmo lugar.

---

## 7. Requisitos funcionais

Prioridade: **P0** = obrigatório no M1. **P1** = M2. **P2** = depois. **M3** = só no M3.

### 7.1 Loja e conta (LOJ)

| ID | Requisito | Prioridade |
|---|---|---|
| LOJ-01 | Criar conta e loja, com recuperação de acesso | P0 |
| LOJ-02 | Personalizar nome, logo, cor, foto de capa e link | P0 |
| LOJ-03 | Definir horários e pausar a loja manualmente | P0 |
| LOJ-04 | Definir taxa de entrega por bairro ou valor fixo, e pedido mínimo | P0 |
| LOJ-05 | Exportar os dados da loja e excluir a conta | P0 |
| LOJ-06 | Convidar funcionários com permissões diferentes | P1 |
| LOJ-07 | Calcular taxa de entrega por distância | P2 |

### 7.2 Cardápio e montagem (CAR)

| ID | Requisito | Prioridade |
|---|---|---|
| CAR-01 | Criar categorias e produtos com foto, descrição e preço | P0 |
| CAR-02 | Criar grupos de opções com mínimo, máximo e preço adicional | P0 |
| CAR-03 | Marcar produto ou opção como esgotado com um toque | P0 |
| CAR-04 | Escolher um modelo visual de montagem pronto, sem desenhar nada | M3 |
| CAR-05 | Usar a montagem simples, com foto, tamanhos e opções, em qualquer produto | P0 |
| CAR-06 | Informar alergênicos em texto | P0 |
| CAR-07 | Oferecer modelos visuais para tipos diferentes de comida, como copo, hambúrguer e pizza | M3 |
| CAR-08 | Ligar ou desligar a montagem animada da loja inteira, nas configurações do painel | M3 |
| CAR-09 | Destacar um produto por categoria, escolhido pela loja | P0 |

A montagem simples é a do M1: escolha de tamanho e opções no formato convencional do mercado, com visual moderno, para qualquer comida. **[DECIDIDO]**

**Montagem animada, no M3:** só começa depois de responder o que aparece quando um ingrediente não tem desenho e como atender comidas de combinações infinitas, como pizza e hambúrguer ([ADR 13](docs/decisions/0013-postpone-the-animated-assembly-to-m3.md)). **[DECIDIDO]** Quando existir:

- É opcional, e quem decide é o lojista.
- A montagem simples continua sendo uma experiência completa, não uma versão de reserva.
- Com ou sem animação, opções, regras e preço são os mesmos.
- Nunca bloqueia nem atrasa a compra. O cliente pode tocar na próxima opção durante o movimento.
- Respeita a preferência de "reduzir movimento" do sistema.
- Preço e regras não dependem da animação. Se ela falhar, o pedido continua funcionando.
- Os desenhos são originais ou têm licença compatível com o projeto.

**Regras das opções [PROPOSTA]** (detalhes em `docs/domain/rules.md`):

- Um produto pode ter tamanhos, cada um com preço e limites próprios.
- Um grupo pode incluir unidades sem custo. As mais caras escolhidas são as inclusas.
- Um grupo pode permitir repetir a mesma opção.

### 7.3 Pedido (PED)

| ID | Requisito | Prioridade |
|---|---|---|
| PED-01 | Pedir sem criar conta | P0 |
| PED-02 | Calcular o total no servidor, ignorando preços enviados pelo cliente | P0 |
| PED-03 | Guardar no pedido uma cópia dos nomes e preços do momento da compra | P0 |
| PED-04 | Impedir pedido duplicado em caso de novo toque ou queda de rede | P0 |
| PED-05 | Acompanhar o status por um link difícil de adivinhar | P0 |
| PED-06 | Aceitar, recusar com motivo e cancelar | P0 |
| PED-07 | Lançar pedido manualmente no painel | P0 |
| PED-08 | Repetir um pedido anterior | P1 |
| PED-09 | Agendar pedido | P2 |

**Estados do pedido [PROPOSTA]:**

`RECEBIDO → ACEITO → EM_PREPARO → PRONTO → SAIU_PARA_ENTREGA → CONCLUIDO`

- Na retirada, `PRONTO` vai direto para `CONCLUIDO`.
- `RECEBIDO` pode ir para `RECUSADO`.
- `ACEITO`, `EM_PREPARO`, `PRONTO` e `SAIU_PARA_ENTREGA` podem ir para `CANCELADO`, com motivo.
- O pagamento tem estado próprio: `PENDENTE`, `CONFIRMADO` ou `DEVOLVIDO`.
- Toda mudança registra quem fez e quando.
- Só a loja muda o estado. O cliente pede o cancelamento pela conversa. **[PROPOSTA]**
- Pix precisa estar confirmado antes de `EM_PREPARO`, e todo pagamento, antes de `CONCLUIDO`. **[PROPOSTA]**
- Pedido pago e cancelado fica com devolução pendente, até a loja marcar `DEVOLVIDO`. **[PROPOSTA]**

Regras completas, nomes em inglês e exemplos em `docs/domain/rules.md`.

### 7.4 Pagamento (PAG)

| ID | Requisito | Prioridade |
|---|---|---|
| PAG-01 | Gerar Pix "copia e cola" e QR code com o valor, direto para a chave da loja | P0 |
| PAG-02 | Confirmar o recebimento manualmente no painel | P0 |
| PAG-03 | Aceitar dinheiro, com campo de troco, e cartão na entrega | P0 |
| PAG-04 | Confirmar o Pix automaticamente, pela conta da própria loja em um provedor | P1 |

- A plataforma **não recebe nem repassa dinheiro** dos pedidos. No PAG-04, a tarifa do provedor é paga pela loja.
- O painel orienta o lojista a conferir o Pix no extrato do banco, não no comprovante enviado pelo cliente.
- A chave Pix fica visível para quem paga. O cadastro recomenda usar chave aleatória em vez de CPF ou telefone.

### 7.5 Painel e alertas (PAI)

| ID | Requisito | Prioridade |
|---|---|---|
| PAI-01 | Ver a fila de pedidos em tempo real, por status | P0 |
| PAI-02 | Tocar alerta sonoro repetido até o pedido ser visto | P0 |
| PAI-03 | Receber notificação push no Android com o app fechado | P0 |
| PAI-04 | Avisar com clareza quando o painel estiver sem conexão | P0 |
| PAI-05 | Consultar histórico e total vendido no dia | P0 |
| PAI-06 | Consultar pedidos já carregados sem internet | P1 |
| PAI-07 | Imprimir pedido em impressora térmica | P1 |

**Limite conhecido:** no navegador, o alerta sonoro depende de o painel estar aberto. O produto precisa dizer isso ao lojista.

### 7.6 WhatsApp (WPP)

| ID | Requisito | Prioridade |
|---|---|---|
| WPP-01 | Abrir a conversa com o resumo do pedido preenchido, por link | P0 |
| WPP-02 | Salvar o pedido **antes** de abrir o WhatsApp | P0 |
| WPP-03 | Enviar ao cliente, com um toque do lojista, a mensagem de status pronta | P0 |
| WPP-04 | Mostrar prévia do link com logo e nome da loja | P0 |
| WPP-05 | Enviar avisos automáticos pela API oficial, cobrados à parte | P2 |
| WPP-06 | Receber pedidos por um robô na conversa, cobrado à parte | P2 |

- Use somente meios oficiais. Automação não oficial do WhatsApp Web é proibida no projeto, pelo risco de bloqueio do número da loja.
- Pela API oficial, há referência de R$ 0,035 por mensagem de serviço ou utilidade no Brasil desde outubro de 2026 [6]. Por isso, os avisos automáticos são cobrados à parte.

### 7.7 Entrega (ENT)

| ID | Requisito | Prioridade |
|---|---|---|
| ENT-01 | Abrir o endereço no app de mapas do aparelho | P0 |
| ENT-02 | Convidar entregador por link, sem cadastro longo | P1 |
| ENT-03 | Mostrar ao entregador somente os pedidos atribuídos a ele | P1 |
| ENT-04 | Marcar como entregue, com suporte a falta de rede | P1 |
| ENT-05 | Mostrar a localização ao vivo durante a entrega | P2 |

---

## 8. Requisitos não funcionais

As metas numéricas foram medidas no M0, em 31/12/2026, e mantidas **[DECIDIDO]**. Os números estão na [revisão do M0](docs/decisions/m0-review.md).

| ID | Requisito |
|---|---|
| NF-01 | Site da loja utilizável em até 3 s em um Android intermediário com 4G, na primeira visita: o maior conteúdo apareceu e a página responde ao toque |
| NF-02 | Pedido aparece no painel aberto e conectado em até 5 s, contados do toque do cliente em "Enviar pedido" |
| NF-03 | Nenhum pedido confirmado ao cliente pode ser perdido, nem quando o painel fica sem rede |
| NF-04 | Site e painel acessíveis: leitor de tela, contraste e fonte ampliada |
| NF-05 | Interface em pt-BR no M1, com textos preparados para inglês e espanhol |
| NF-06 | Moeda, fuso, telefone e meio de pagamento não ficam fixos no domínio |
| NF-07 | Backup automático diário, com restauração testada |
| NF-08 | Projeto completo roda localmente com um comando documentado |
| NF-09 | Logs, métricas e rastreamento sem dados pessoais |

### 8.1 Segurança

O código é público, então a segurança não pode depender de segredo no código.

| ID | Requisito |
|---|---|
| SEG-01 | Isolamento entre lojas em todas as consultas, com testes automáticos que tentam acessar dados de outra loja |
| SEG-02 | Segunda barreira de isolamento no banco, como Row Level Security, obrigatória antes do piloto **[DECIDIDO]** |
| SEG-03 | Nenhum segredo no repositório; varredura no CI e antes do commit |
| SEG-04 | Análise de dependências e de código no CI |
| SEG-05 | Limite de requisições em login, criação de pedido e consulta de status |
| SEG-06 | Validação de tipo e tamanho em imagens enviadas |
| SEG-07 | `SECURITY.md` com canal privado para reportar falhas |
| SEG-08 | Registro de ações sensíveis, como mudança da chave Pix, com nova autenticação |

### 8.2 Privacidade (LGPD)

- Coletar só o necessário: nome, telefone e endereço de entrega.
- Definir prazo de retenção e anonimizar pedidos antigos. Prazo: **[ABERTO]**.
- Permitir exclusão de dados do cliente e da loja. No M1, o cliente pede à loja, que aciona a exclusão no painel. **[DECIDIDO]**
- Definir em termos de uso o papel da plataforma e o da loja sobre os dados. Exige revisão jurídica antes da abertura ao público.

---

## 9. Modelo de negócio

### 9.1 Plano único

Um plano só, barato e com tudo incluído. Não há versão gratuita permanente nem plano mais caro. **[DECIDIDO]**

| Item | Regra |
|---|---|
| Preço | R$ 39,90 por mês **[PROPOSTA]** |
| Teste | Os primeiros 30 pedidos concluídos são grátis, sem prazo e sem cartão **[PROPOSTA]** |
| Pedidos | Ilimitados, sem comissão |
| Várias unidades | Uma assinatura por loja **[PROPOSTA]** |
| Contrato | Mensal, sem fidelidade. A loja cancela quando quiser **[PROPOSTA]** |

**Incluído:** site com a marca da loja, painel completo, app do painel, histórico, exportação dos dados, Pix direto na conta da loja e WhatsApp por link. Os recursos dos próximos marcos, como Pix automático, app do entregador, relatórios, cupons e domínio próprio, entram no mesmo plano quando ficarem prontos.

**Cobrado à parte, só o que tem custo por uso:** avisos automáticos pela API oficial do WhatsApp. Com a referência de R$ 0,035 por mensagem, 300 pedidos com 3 avisos custam R$ 31,50 por mês, quase a mensalidade inteira.

**App com a marca da loja:** fora do plano. A Apple exige que apps criados a partir de modelos sejam enviados pelo dono do conteúdo, na prática pela conta de desenvolvedor do próprio negócio [7]. Isso torna o recurso caro de operar.

**Princípios:**

- Nunca cobrar comissão nem limitar os pedidos de quem assina.
- Nunca cobrar para exportar dados ou corrigir falhas de segurança.
- Avisar antes do fim do teste. Nenhuma loja descobre a cobrança no meio do movimento.
- Sem assinatura, a loja deixa de receber pedidos novos, mas termina os que estão em andamento e mantém o acesso ao histórico e à exportação. Isso é diferente da suspensão por abuso, que fecha o painel.
- Pagamento atrasado tem um prazo de tolerância antes de a loja parar de receber pedidos. Prazo: **[ABERTO]**.

### 9.2 Licenças [PROPOSTA]

O código continua aberto. A loja paga pelo serviço pronto: hospedagem, atualização, backup e suporte.

- **Backend, BFF, site da loja e painel web:** AGPL-3.0. Qualquer pessoa pode copiar, usar e até vender. Quem modificar e oferecer como serviço precisa abrir as mudanças.
- **App, módulo compartilhado e contrato da API:** Apache-2.0, para evitar conflito com lojas de aplicativos e facilitar o reuso.
- **Sem módulos fechados:** tudo o que a plataforma oferece está no repositório público.
- **Contribuições:** sem módulos fechados, o acordo de contribuição (CLA) deixa de ser obrigatório. Ele só seria necessário para mudar a licença depois.
- **Marca:** as licenças do código não dão direito ao nome MenuLabs.

Validar com alguém especializado antes de aceitar a primeira contribuição externa.

### 9.3 Sustentabilidade

O objetivo é o produto se pagar. O que sobrar volta para ele, primeiro em infraestrutura e depois em divulgação.

Conta **hipotética**, com R$ 200 de custo fixo por mês e R$ 35 líquidos por loja:

| Lojas pagantes | Entrada líquida | Sobra por mês |
|---|---|---|
| 6 | R$ 210 | R$ 10 |
| 10 | R$ 350 | R$ 150 |
| 30 | R$ 1.050 | R$ 850 |

Faltam nessa conta os impostos fixos da empresa, o tempo de suporte e o custo real do servidor, que será medido desde o M1.

- **Tráfego pago só depois de cerca de 10 lojas** vendidas em conversa direta e que continuem pagando. **[PROPOSTA]**
- O suporte é o maior risco de custo. Prioridade para autoatendimento e guias curtos.
- Há limites de uso justo para imagens e abuso, nunca para pedidos legítimos.

### 9.4 Mercado

Preço baixo não basta como diferencial: já há opções gratuitas e uma de R$ 29. A promessa é ter tudo incluído por um preço único e previsível.

| Sistema | Preço por mês |
|---|---|
| Pitch | Grátis até 20 itens; R$ 29 sem limite de itens [9] |
| Goomer | Grátis até 30 pedidos; pagos de R$ 59,94 a R$ 299,90 [3] |
| InstaDelivery | Grátis até R$ 2.000 de faturamento; depois, a partir de R$ 67,90 [10] |
| Anota AI | A partir de R$ 99,99, até 150 pedidos; as fontes divergem [3] |
| Eu Cardápio | R$ 129,90 [11] |

Levantamento de 01/01/2027, feito a partir de resultados de busca. Conferir nos sites oficiais antes de usar.

### 9.5 Validação

Antes de fixar o preço, oferecer o plano a 5 lojistas por R$ 39,90. O que valida é o primeiro mês pago, não a intenção. **[PROPOSTA]**

O roteiro das conversas está em [docs/validation/shop-owner-interviews.md](docs/validation/shop-owner-interviews.md).

---

## 10. Diretrizes técnicas

Orientam o planejamento, mas não substituem os ADRs.

- **Backend:** monólito modular em Spring Boot com Kotlin. Sem microsserviços. **[DECIDIDO]**
- **BFF:** uma aplicação separada, sem regra de negócio nem banco próprio.
- **Módulos sugeridos:** identidade, loja, cardápio, pedido, pagamento, entrega, notificação e cobrança.
- **Multiloja:** um banco, com identificador da loja em todas as tabelas de negócio.
- **Dinheiro:** valores inteiros na menor unidade da moeda. Nunca ponto flutuante.
- **Código compartilhado (KMP):** contratos da API, validações, regras de montagem e prévia do total, comuns a backend, BFF e app do painel. O site da loja tem a própria versão dessas regras em TypeScript, testada com a mesma tabela de exemplos. O servidor sempre recalcula.
- **Tempo real:** preferir a opção mais simples que atenda NF-02, com recuperação após queda de conexão.
- **Pagamento e mensagens:** atrás de interfaces, para trocar provedor ou país.
- **Repositório:** monorepo, com código, commits e README principal em inglês.
- **Testes:** regras de domínio, contratos, integração com banco real em contêiner e o fluxo completo do pedido.

### 10.1 Entidades iniciais

`Loja`, `Usuario`, `Vinculo` (usuário, loja e papel), `Categoria`, `Produto`, `GrupoDeOpcoes`, `Opcao`, `ModeloVisual`, `Pedido`, `ItemDoPedido`, `EventoDoPedido`, `Pagamento`, `AreaDeEntrega`, `Entregador`.

### 10.2 Decisões que exigem ADR

1. Framework do site da loja: HTML em Kotlin no BFF com TypeScript no navegador, registrado no ADR 0004 [8]
2. Tecnologia da animação no site: adiada para o M3 (ADR 13)
3. Estratégia de isolamento entre lojas
4. Autenticação de lojista, entregador e link do cliente
5. Canal de tempo real e notificações: SSE com cursor, registrado no ADR 0009
6. Contrato da API e versionamento
7. Hospedagem, armazenamento de imagens e custo por loja
8. Cobrança da mensalidade: provedor, fim do teste e atraso
9. BFF separado na frente do monólito: registrado no ADR 0002
10. Painel em React e app em Compose: registrado no ADR 0003
11. Monólito modular no backend: registrado no ADR 0001

---

## 11. Marcos

Cada marco termina por critério de saída, não por data.

### M0. Fundação e prova técnica

- Monorepo, CI, ambiente local e ADRs 1 a 6
- Protótipo da montagem do produto no site
- Fatia mínima: site cria um pedido, backend salva, painel mostra

**Saída:** a fatia funciona em ambiente local e as metas NF-01 e NF-02 foram medidas, com nova medição no ambiente publicado antes do piloto.

### M1. Piloto

- Todos os requisitos P0
- Etapa final de publicação, com ADR 7, backup e domínio, antes do piloto
- De 3 a 5 lojas do grupo piloto **[PROPOSTA]**

**Saída:** pelo menos 3 lojas usam por duas semanas seguidas, com pedidos reais, sem perda de pedido e sem intervenção manual no banco.

### M2. Lançamento aberto

- App do entregador, app do painel em iOS e demais itens P1, com o Pix automático (PAG-04) entre os primeiros
- Cobrança automática da mensalidade e controle do teste de 30 pedidos
- Site do projeto, documentação e README em inglês, vídeo de demonstração e loja de exemplo
- Revisão geral de segurança, termos de uso e privacidade. A revisão da compra acontece antes, no M1 (`purchase-security-review`)

**Saída:** uma loja desconhecida se cadastra e recebe o primeiro pedido e assina o plano sem ajuda.

### M3. Crescimento

- Recursos que ajudam a loja a vender mais, como relatórios e cupons, escolhidos com base no uso. Entram no mesmo plano
- App para o cliente final, se o piloto mostrar necessidade
- Montagem animada do produto, se as perguntas do ADR 13 tiverem resposta

**Saída:** as mensalidades cobrem todos os custos fixos, e a sobra é reinvestida.

---

## 12. Métricas

**Principal:** lojas com pelo menos 5 pedidos concluídos na semana. **[PROPOSTA]**

| Área | Métrica |
|---|---|
| Ativação | Tempo entre cadastro e primeiro pedido real |
| Cliente | Percentual que abre o site e conclui o pedido |
| Retenção | Lojas ativas após 4 semanas |
| Qualidade | Pedidos perdidos, duplicados ou corrigidos à mão |
| Negócio | Lojas que assinam ao fim do teste, cancelamentos por mês e mensalidades menos custos |
| Custo | Infraestrutura e tempo de suporte por loja ativa |
| Portfólio | Contribuidores, lojas reais e menções em comunidades Kotlin |

---

## 13. Riscos

| Risco | Resposta |
|---|---|
| Lojista volta ao WhatsApp puro | Testar com o piloto cedo; o link precisa economizar trabalho já no primeiro dia |
| Preço baixo não diferencia | Destacar tudo incluído, preço único, marca própria e pedidos ilimitados |
| Lojista usa o teste e não assina | Perguntar o motivo a cada loja e validar o preço antes de investir em divulgação |
| Pedido chega e ninguém vê | Alerta repetido, push e aviso de falta de conexão |
| Golpe do falso comprovante de Pix | Confirmação manual com orientação para conferir o extrato |
| Vazamento entre lojas | SEG-01 e SEG-02 como condição para o piloto |
| Escopo grande demais para uma pessoa | Seguir a seção 5.2 e os critérios de saída |
| Suporte consome o projeto | Autoatendimento e crescimento controlado |
| Alguém copia e vende o produto | Aceito. A AGPL obriga a abrir as mudanças, e o serviço e a marca continuam próprios |

**Sinal para rever a ideia:** se, no piloto, as lojas não divulgarem o link por conta própria após a primeira semana, pare de adicionar recursos e descubra o motivo.

---

## 14. Perguntas em aberto

1. **O que as lojas do piloto vendem?** Respondida em parte: o Açaí do Brunão vende açaí. Faltam as outras lojas.
2. Quantas lojas aceitam participar e quantos pedidos recebem por dia?
3. Elas usam Android ou iPhone para atender?
4. O nome é MenuLabs. O domínio e a disponibilidade da marca serão verificados na etapa de publicação.
5. O modelo de licenças da seção 9.2 está aprovado?
6. Qual é o limite mensal de gasto com infraestrutura no piloto?
7. A comunidade poderá hospedar a própria instância com suporte oficial ou só com documentação?
8. Como formalizar a venda: tipo de empresa, nota fiscal e impostos? Precisa de resposta antes da primeira mensalidade.
9. As lojas do piloto pagam depois dos 30 pedidos ou têm uma condição própria?
10. Qual é o prazo de tolerância para pagamento atrasado?

---

## 15. Referências

Consultadas em dezembro de 2026 e janeiro de 2027. Várias são blogs de fornecedores; confirme preços e taxas na fonte oficial antes de usar em material público.

1. Taxas do iFood: https://cowimi.com.br/blog/ifood-99food-ou-keeta
2. Faixa de preço de cardápio digital: https://reidodelivery.com.br/blog/quanto-custa-cardapio-digital
3. Plano gratuito da Goomer: https://reidodelivery.com.br/blog/melhores-sistemas-de-cardapio-digital
4. Licenciamento do Enatega: https://github.com/enatega/food-delivery-multivendor
5. Relato sobre tamanho do Compose Wasm: https://slack-chats.kotlinlang.org/t/23146293/in-what-ways-are-compose-wasm-not-production-ready
6. Preços da API do WhatsApp no Brasil: https://vectalk.com.br/blog/en/whatsapp-api-pricing-brazil/
7. Regra 4.2.6 da App Store: https://appinstitute.com/apple-app-store-guidelines/
8. Opções de web em Kotlin: https://kotlinlang.org/docs/multiplatform/choosing-web-target.html
9. Plano do Pitch: https://www.tabnews.com.br/maisdennis/pitch-fizemos-um-cardapio-digital-em-que-o-pedido-chega-pronto-no-whatsapp-sem-taxa-por-pedido
10. Planos do InstaDelivery: https://www.ticket.com.br/ticket-instadelivery/
11. Plano do Eu Cardápio: https://www.b2bstack.com.br/product/eu-cardapio

---

## 16. Primeiro pedido sugerido ao Claude Code

> Leia o `PRD.md` inteiro. Liste contradições, lacunas e as perguntas que bloqueiam o M0. Depois proponha os ADRs da seção 10.2 com alternativas e recomendação. Só então quebre o M0 em épicos e tarefas com critérios de aceite e dependências. Não escreva código até eu aprovar o plano.
