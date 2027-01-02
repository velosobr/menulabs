# Design brief: MenuLabs

Status: fase 2, fase 3, concluído, com as três etapas aprovadas
Página do design: [`design.html`](design.html)

## Produto
- **O que é:** delivery próprio, barato, completo e open source para pequenos negócios de comida. Cada loja usa a sua marca.
- **Três produtos:** site da loja (cliente final), painel web (lojista, 16 telas) e app do painel (lojista, só a operação do dia).
- **Cliente final:** recebe um link no WhatsApp, abre no celular pelo 4G, pede sem conta.
- **Lojista:** começa vendendo pelo WhatsApp, muitas vezes sozinho e pelo celular.
- **Plataformas:** site no celular e no computador; painel web responsivo; app em Android e desktop. O iOS fica para o M2.
- **Acessibilidade:** WCAG 2.2 AA, leitor de tela e fonte ampliada.
- **Implementação:** HTML com TypeScript no site, React no painel, Compose no app.

## Clima e marca
- **Site da loja:** apetitoso e alegre. Cor viva, formas arredondadas e comida em destaque.
- **Fotos:** quase todas as lojas do piloto terão fotos boas, então a foto pode ser protagonista. A foto continua opcional no produto, então a página sem foto também precisa funcionar.
- **Uso do painel:** celular na mão e computador no balcão. Tablet não é prioridade.
- **Painel e app:** mesma família do site, mais calmos. Na fila, a cor forte fica só para o que precisa de ação.
- **Personalização da loja:** logo, cor e foto de capa. A capa é nova e precisa entrar no domínio e no contrato.
- **Temas:** painel e app em claro e escuro, seguindo o sistema; site só claro.
- **Marcas fixas:** nenhuma. O símbolo e o azul atuais da MenuLabs não foram escolha do usuário e saem.
- **Referências:** iFood e Uber Eats. O que agrada em cada um não foi detalhado.

## Identidade da MenuLabs
- **Transmite:** parceira do pequeno negócio, independência e tecnologia confiável.
- **Logo:** símbolo e nome. O símbolo sozinho vira o ícone do app e do navegador.
- **Ideias a explorar:** montagem em camadas e cardápio.
- **Entrega:** símbolo, nome desenhado, versões em uma cor e em fundo escuro, tamanho mínimo e ícone do app.

## Conteúdo
- **Idioma:** pt-BR, com textos preparados para inglês e espanhol. Moeda: real.
- **Dados de exemplo:** quatro lojas fictícias: hamburgueria, marmitaria, açaí e sorvetes, e pizzaria. Nunca uma loja só. Pizza meio a meio é do M2 e não aparece. Preços ilustrativos.

- **Tom:** próximo e claro, sem gíria. "Seu pedido foi aceito. Já vamos começar o preparo."

## Restrições
- Site utilizável em até 3 s em um Android intermediário com 4G.
- O M1 tem só a montagem simples. A animada fica para o M3.
- Regras, limites e estados do pedido em `docs/domain/rules.md`.

## Telas

### Etapa 1: site da loja
| Tela | O que a pessoa faz |
|---|---|
| Página da loja | Escolher um produto |
| Montagem do produto, animada e simples | Montar e adicionar ao pedido |
| Carrinho | Revisar e continuar |
| Checkout | Informar contato, entrega e pagamento, e confirmar |
| Acompanhamento | Pagar o Pix e saber o status |

### Etapa 2: operação (painel web e app)
| Tela | O que a pessoa faz |
|---|---|
| Entrar; na web, também criar conta e recuperar acesso | Acessar a loja |
| Fila de pedidos | Ver e aceitar o próximo pedido |
| Detalhe do pedido | Avançar o status e confirmar o pagamento |
| Pedido manual | Lançar um pedido da conversa |
| Histórico e total do dia | Conferir as vendas |
| Esgotado e pausa; na web, na lista do cardápio e nos horários | Parar de vender um item ou a loja |

### Etapa 3: configuração (só painel web)
| Tela | O que a pessoa faz |
|---|---|
| Assistente de criação da loja | Publicar a loja |
| Lista do cardápio | Organizar e marcar esgotado |
| Editor de produto | Salvar um produto |
| Editor de grupos de opções | Definir escolhas e limites |
| Marca da loja | Definir logo, cor e capa |
| Compartilhar | Copiar o link ou baixar o QR code |
| Horários e pausa | Definir quando a loja abre |
| Entrega | Definir taxa e bairros |
| Pagamento | Informar a chave Pix e os meios aceitos |
| Conta e dados | Exportar ou excluir |

## Formatos
- Celular em pé e computador. Celular deitado funciona, sem desenho próprio.

## Estados do site

T1 a T6 são os níveis de erro da skill: campo, resumo do formulário, aviso rápido, aviso fixo, tela inteira e diálogo.

- **Página da loja:** Aberta; Com itens no carrinho; Sem produto em destaque; Sem nenhuma foto; Produto esgotado; Fechada, com o próximo horário (T4); Pausada (T4); Cardápio ainda vazio; Nomes longos e muitas categorias; Foto que não carregou; Loja não encontrada (T5); Erro ao abrir (T5).
- **Montagem do produto:** Animada, no início; Animada, em andamento; Simples, com tamanhos e grupos; Simples, sem opções; Inclusos e adicionais cobrados; Opção repetida, com quantidade; Limite do grupo atingido; Falta escolher (T1); Opção esgotada; Produto esgotou durante a montagem (T4); Muitas opções e nomes longos; Edição de um item do carrinho.
- **Carrinho:** Com itens; Vazio; Um item só; Abaixo do pedido mínimo (T4); Item removido, com desfazer (T3); Item esgotou (T4); Preço mudou (T4); Loja fechou (T4); Muitos itens e nomes longos.
- **Checkout:** Entrega; Retirada; Pix; Dinheiro com troco; Cartão na entrega; Dados lembrados neste aparelho; Campos com erro (T1 e T2); Bairro não atendido (T4); Enviando; Sem internet ao enviar (T4); Total mudou (T6); Loja fechou antes do envio (T6); Muitas tentativas seguidas (T4).
- **Acompanhamento:** Recebido, Pix a pagar; Código Pix copiado (T3); Recebido, dinheiro ou cartão; Aceito, Pix confirmado; Em preparo; Pronto para retirada, com endereço; Saiu para entrega; Concluído; Recusado, com motivo; Cancelado, com devolução a receber; Loja sem WhatsApp; Sem internet, com o último status (T4); Pedido não encontrado (T5).

**Fluxo clicável:** página da loja, montagem, carrinho, checkout e acompanhamento.

## Estados da operação

66 situações, em claro e escuro: entrar e conta (13), fila (14), detalhe do pedido (14), pedido manual (9), histórico (7), esgotado e pausa (9). A lista completa está em `src/panel.py`.

O app usa as mesmas telas, com três abas: Pedidos, Esgotados e Histórico. Criar conta e recuperar a senha ficam só na web.

## Estados da configuração

73 situações, só no painel web: criação da loja (9), lista do cardápio (8), editor de produto (10), grupos de opções (7), marca (7), loja e compartilhar (5), horários (5), entrega e retirada (7), pagamento (7), conta e dados (8). A lista completa está em `src/config.py`.

## Onde cada tela é construída

| Página do design | Partes do plano |
|---|---|
| Página da loja, montagem, carrinho, checkout, acompanhamento | `site-menu`, `site-assembly`, `site-cart`, `site-checkout`, `site-tracking` |
| Entrar e conta | `web-auth`, `app-auth` |
| Fila, detalhe, pedido manual, histórico | `web-*` e `app-*` de mesmo nome |
| Esgotado e pausa | `web-menu-list`, `app-availability` |
| Criação da loja, cardápio, produto, grupos | `web-onboarding`, `web-menu-list`, `web-product-editor`, `web-option-groups` |
| Marca, loja e compartilhar | `web-store-identity` |
| Horários, entrega e retirada | `web-store-settings` |
| Pagamento | `web-payment-settings` |
| Conta e dados | `web-account-data` |

## Decisões
- 2026-12-26: o usuário pediu para refazer a direção visual com `/design`. A "Comanda" passa a ser uma opção, não uma decisão.
- 2026-12-26: o produto não é montado em torno do cliente piloto. Nenhuma tela, cor ou texto pode depender do Açaí do Brunão.
- 2026-12-26: desenhar por etapas, com o site primeiro. Cada etapa é aprovada antes da próxima.
- 2026-12-26: a identidade da MenuLabs, com logo, entra neste trabalho.
- 2026-12-26: brief aprovado, com foto de capa e sem desenho próprio para o celular deitado.
- 2026-12-26, rodada 1: A Quitanda (segura, foto grande), B Letreiro (ousada, blocos de cor) e C Comanda revista (compacta). Cada uma com uma proposta de logo. Fotos do Unsplash, só para a comparação.
- 2026-12-27: escolhida a direção A, Quitanda, com o painel de computador dela e o símbolo da B (cardápio aberto) nas cores da A. A rodada 2 mostra a mistura.
- 2026-12-28: o nome no logo usa Gabarito, a letra do design system.
- 2026-12-28: a loja escolhe um produto em destaque por categoria (CAR-09). Regras em `docs/domain/rules.md`.
- 2026-12-28: manga sobre verde foi recusada no logo. As cores do logo dependem do fundo, nunca do tema.
- 2026-12-28: logo em dois verdes. Arquivos em `logo/`, um por fundo. Tokens finais em `tokens.json`.
- 2026-12-29: site desenhado com quatro padrões ainda não confirmados um a um: com a loja fechada, o cliente monta o carrinho e envia quando abrir; "Lembrar meus dados" começa desmarcado; bairro vem de uma lista, sem busca por CEP; na recusa, o cliente vê só o motivo padrão.
- 2026-12-29: impressão do pedido na cozinha fica para o M2 (`app-order-printing`). Sai do app no computador.
- 2026-12-29: site aprovado, com os quatro padrões de 2026-12-29.
- 2026-12-29: no painel, confirmar o Pix pede uma segunda confirmação e lembra de conferir o extrato, porque libera o preparo.
- 2026-12-29: operação aprovada. Revisão de segurança da compra incluída no plano, obrigatória antes de publicar.
- 2026-12-29: na web, a aba Cardápio junta organizar, editar e marcar esgotado. A aba Loja reúne a configuração.
- 2026-12-29: configuração aprovada. Trocar o link derruba o antigo, sem redirecionar; categoria com produtos não pode ser excluída.
- 2026-12-29: o acompanhamento não mostra nome, celular nem endereço do cliente, porque o link pode ser repassado. As telas foram corrigidas depois da aprovação.
- 2026-12-30: a montagem animada foi adiada para o M3 (ADR 0013). As duas telas animadas continuam aqui só como referência; no M1 vale a montagem simples. O desenho plano do copo foi recusado: se ela voltar, o estilo preferido é o realista.
