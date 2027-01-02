# storefront-pages Specification

## Purpose

Define como as páginas do site da loja chegam prontas do servidor, continuam úteis sem JavaScript, abrem rápido no celular e protegem o cliente.

## Requirements

### Requirement: Página pronta no HTML
O link público da loja SHALL responder uma página com a marca e o conteúdo da loja já no HTML.

#### Scenario: Loja existente
- **WHEN** o cliente abre o link de uma loja
- **THEN** o HTML recebido traz o nome, as cores da loja e os produtos

#### Scenario: Loja não encontrada
- **WHEN** o link não corresponde a uma loja
- **THEN** a resposta é 404, com a página "Não achamos esta loja", sem a marca de nenhuma loja

#### Scenario: Falha ao montar a página
- **WHEN** a página não pode ser montada
- **THEN** a resposta mantém o código do erro e mostra "Não conseguimos abrir o cardápio", com um meio de tentar de novo
- **AND** nenhum detalhe da falha aparece

### Requirement: Uso sem JavaScript
Ler a página, ir até uma categoria e seguir links MUST funcionar sem JavaScript. Enviar um pedido MAY exigir JavaScript, e a página SHALL avisar quando for o caso.

#### Scenario: Script bloqueado ou que não chegou
- **WHEN** o cliente abre a página sem JavaScript
- **THEN** ele vê a loja e todos os produtos, e as categorias levam à parte certa da página

#### Scenario: Script ativo
- **WHEN** o script roda e o cliente rola até outra categoria
- **THEN** a categoria visível fica marcada na navegação

#### Scenario: Envio de pedido sem JavaScript
- **WHEN** o cliente abre o checkout sem JavaScript
- **THEN** ele vê o aviso de que o envio precisa de JavaScript e o caminho para o cardápio, sem formulário

### Requirement: Texto da loja nunca vira código
Todo texto informado pela loja SHALL aparecer como texto.

#### Scenario: Nome com HTML malicioso
- **WHEN** o nome da loja ou de um produto contém uma marcação com script
- **THEN** a página mostra os caracteres como foram digitados, e nada é executado

#### Scenario: Cor malformada
- **WHEN** a cor guardada não está no formato `#RRGGBB`
- **THEN** a página usa a cor padrão, e o valor não chega ao HTML

### Requirement: Política de segurança da página
Toda página do site SHALL proibir script embutido, conteúdo de outro endereço e exibição dentro de outro site.

#### Scenario: Página aberta
- **WHEN** o cliente abre qualquer página do site
- **THEN** ela funciona sem violar a própria política, e nenhum terceiro é chamado

### Requirement: Peso e tempo da página
Os scripts de uma página SHALL somar no máximo 30 KB comprimidos, e o estilo no máximo 15 KB. A página MUST ficar utilizável em até 3 segundos em um celular intermediário com 4G.

#### Scenario: Script pesado demais
- **WHEN** os scripts passam de 30 KB comprimidos
- **THEN** o CI falha

#### Scenario: Primeira visita em 4G simulado
- **WHEN** o CI abre a página com a rede e o processador limitados, sem nada em cache
- **THEN** ela fica utilizável em até 3 segundos, ou o CI falha

#### Scenario: Segunda visita
- **WHEN** o cliente volta à página
- **THEN** fontes, estilo e scripts que não mudaram não são baixados de novo

### Requirement: Página acessível
As páginas do site SHALL atender ao WCAG 2.2 AA e funcionar com teclado, leitor de tela, fonte ampliada em 200% e redução de movimento.

#### Scenario: Verificação automática
- **WHEN** uma página do site muda
- **THEN** o CI a verifica no celular e no computador, e falha com qualquer violação

#### Scenario: Fonte ampliada
- **WHEN** o cliente usa letras com o dobro do tamanho em um celular
- **THEN** o conteúdo se reorganiza, sem rolagem horizontal da página

#### Scenario: Navegação por teclado
- **WHEN** o cliente usa só o teclado
- **THEN** ele pode pular direto para o cardápio, e o foco está sempre visível

### Requirement: Textos prontos para tradução
Os textos da interface SHALL ficar em um catálogo por idioma, separado das páginas, e a moeda MUST seguir a configuração da loja.

#### Scenario: Outro idioma
- **WHEN** a página é montada com outro catálogo
- **THEN** todo texto da interface muda, inclusive os lidos só por leitor de tela, e o texto da loja não muda

#### Scenario: Moeda sem centavos
- **WHEN** a moeda da loja não tem centavos
- **THEN** o preço aparece sem casas decimais

### Requirement: Tempo medido em celular real
O projeto SHALL oferecer um comando que mede, em um celular Android conectado, o tempo até as páginas da loja, do produto e do pedido ficarem utilizáveis na primeira visita, com a rede limitada como a do CI.

#### Scenario: Celular conectado
- **WHEN** a pessoa roda o comando com um celular conectado
- **THEN** ele mostra o aparelho e o tempo de cada página ao lado da meta, e falha se alguma passar dela

#### Scenario: Só emulador
- **WHEN** só há um emulador conectado
- **THEN** o comando recusa medir, a menos que a pessoa peça um ensaio, e o resultado do ensaio fica identificado

#### Scenario: Navegador pessoal
- **WHEN** o navegador do celular tem outras abas abertas
- **THEN** o comando usa só a aba que abriu, não lê as outras e fecha a sua no fim

### Requirement: Fotos com carga leve
A página SHALL oferecer cada foto nos tamanhos disponíveis, baixar primeiro o que está na tela e deixar as outras para quando o cliente chegar perto delas. Uma foto que chega MUST NOT mudar nada de lugar.

#### Scenario: Muitos produtos com foto
- **WHEN** o CI abre, na primeira visita e em 4G simulado, uma loja com capa e 50 produtos com foto ou mais
- **THEN** ela fica utilizável em até 3 segundos, ou o CI falha

#### Scenario: Foto fora da tela
- **WHEN** a página abre e o cliente não rola
- **THEN** as fotos do fim do cardápio não são baixadas

#### Scenario: Foto do tamanho certo
- **WHEN** a página abre em um celular
- **THEN** cada foto vem no menor tamanho que serve para a tela

#### Scenario: Fotos pesadas demais
- **WHEN** as fotos da primeira tela pesam a ponto de a página passar de 3 segundos
- **THEN** o CI falha

#### Scenario: Página do produto com foto
- **WHEN** o CI abre, na primeira visita e em 4G simulado, a página de um produto com foto perto do peso máximo
- **THEN** ela fica utilizável em até 3 segundos, ou o CI falha

### Requirement: Carrinho com carga leve
O carrinho SHALL ficar utilizável em até 3 segundos, com itens e fotos, em um celular intermediário com 4G.

#### Scenario: Carrinho cheio de uma loja grande
- **WHEN** o CI abre o carrinho com itens com foto, na primeira visita e em 4G simulado, em uma loja com 50 produtos ou mais
- **THEN** ele fica utilizável em até 3 segundos, ou o CI falha

### Requirement: Carrinho sem JavaScript
Sem JavaScript, a página do carrinho SHALL dizer que precisa dele e levar ao cardápio, e MUST NOT dizer que o carrinho está vazio.

#### Scenario: Script bloqueado
- **WHEN** o cliente abre o carrinho sem JavaScript
- **THEN** ele vê o aviso e o caminho para o cardápio, sem total nem botão ativo

### Requirement: Dados digitados fora do armazenamento
O que o cliente digita MUST NOT ir para endereço, console ou armazenamento do navegador, com duas exceções: a observação do item, que SHALL ficar só na aba, e nome, celular e endereço, que SHALL ficar no aparelho só quando o cliente pede.

#### Scenario: Dados do cliente
- **WHEN** o cliente preenche nome, celular e endereço, sem pedir para lembrar
- **THEN** nenhum armazenamento do navegador os contém

### Requirement: Checkout com carga leve
O checkout SHALL ficar utilizável em até 3 segundos, com o carrinho cheio, em um celular intermediário com 4G.

#### Scenario: Carrinho cheio de uma loja grande
- **WHEN** o CI abre o checkout com itens, na primeira visita e em 4G simulado, em uma loja com 50 produtos ou mais
- **THEN** ele fica utilizável em até 3 segundos, ou o CI falha
