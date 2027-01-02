# Spec Delta

## Purpose

Define como a equipe da loja marca no app o que acabou e o que voltou a ser vendido, sem mostrar como feita uma mudança que o servidor não confirmou.

## ADDED Requirements

### Requirement: Lista do que se vende
A aba Esgotados SHALL mostrar os produtos por categoria, na ordem do cardápio, e depois as opções, cada um com um interruptor ligado quando está à venda. A mesma opção em vários produtos SHALL aparecer uma vez, com o grupo e a quantidade de produtos.

#### Scenario: Opção em vários produtos
- **WHEN** dois produtos têm a opção "Ovo", com os mesmos identificadores de grupo e de opção
- **THEN** ela aparece uma vez, como usada em 2 produtos

#### Scenario: Opções que só se parecem
- **WHEN** duas opções têm o mesmo nome e identificadores diferentes, ou os mesmos identificadores e nomes diferentes
- **THEN** elas aparecem separadas, e mudar uma não muda a outra

#### Scenario: Opção esgotada só em parte dos produtos
- **WHEN** uma opção está esgotada em um de três produtos
- **THEN** o interruptor continua ligado, e o texto diz em quantos ela acabou

#### Scenario: Cardápio vazio
- **WHEN** a loja não tem produtos
- **THEN** o app diz que falta cadastrar o primeiro, e onde

### Requirement: Busca e filtros
A aba SHALL oferecer busca por nome, sem diferenciar maiúsculas nem acentos, e os filtros Produtos, Opções e Esgotados. Produtos mostra a lista inteira, começando pelos produtos. Esgotados SHALL dizer quantos são e juntar produtos e opções.

#### Scenario: Busca sem acento
- **WHEN** a pessoa busca "pao"
- **THEN** "Pão de queijo" aparece

#### Scenario: Busca sem resultado
- **WHEN** nada tem o nome buscado
- **THEN** o app diz isso e oferece limpar a busca

#### Scenario: Nada esgotado
- **WHEN** a pessoa escolhe Esgotados e tudo está à venda
- **THEN** o app diz que nada está esgotado

### Requirement: Um toque para mudar
Um toque no interruptor SHALL enviar a mudança, sem outra pergunta. Uma opção SHALL mudar em todos os produtos que a usam, em um envio só. Enquanto espera a resposta, o item MUST continuar como estava e ignorar outros toques.

#### Scenario: Opção em três produtos
- **WHEN** a pessoa desliga uma opção usada em três produtos
- **THEN** sai um envio com os três, e o interruptor só desliga depois da confirmação

#### Scenario: Toque duplo
- **WHEN** a pessoa toca duas vezes seguidas
- **THEN** sai um envio só, e o item não volta ao que era

#### Scenario: Dois itens seguidos
- **WHEN** a pessoa desliga outro item antes da resposta do primeiro
- **THEN** os dois mudam, cada um com a sua resposta

### Requirement: Desfazer
Depois de cada mudança confirmada, o app SHALL dizer o que mudou e oferecer Desfazer. Desfazer SHALL devolver cada produto ou opção ao que era antes, com um envio novo.

#### Scenario: Desfazer
- **WHEN** a pessoa toca em Desfazer depois de esgotar um item
- **THEN** ele volta a ser vendido quando o servidor confirma

#### Scenario: Opção que já estava esgotada em um produto
- **WHEN** a pessoa esgota a opção nos outros dois produtos e desfaz
- **THEN** ela volta só nesses dois

### Requirement: Mudança que falha
O app MUST NOT mostrar como feita uma mudança que o servidor não confirmou. Sem resposta, SHALL ler o cardápio antes de dizer que falhou. Cada falha SHALL dizer o item e oferecer tentar de novo, quando adianta.

#### Scenario: Resposta perdida, mudança feita
- **WHEN** a resposta se perde e o cardápio mostra o item como pedido
- **THEN** o app trata como feita, com Desfazer

#### Scenario: Resposta perdida, mudança não feita
- **WHEN** a resposta se perde e o cardápio mostra o item como era
- **THEN** o app diz que o item não mudou e oferece tentar de novo

#### Scenario: Ninguém responde
- **WHEN** o cardápio também não pode ser lido
- **THEN** o app diz que não deu para saber

#### Scenario: Cardápio mudou na web
- **WHEN** o servidor responde que um dos produtos não existe mais
- **THEN** o app lê o cardápio e envia de novo, uma vez, só com o que ainda existe

#### Scenario: Item que saiu do cardápio
- **WHEN** nada do item existe mais
- **THEN** ele sai da lista, e o app diz por quê

### Requirement: Cardápio atualizado
Com a aba na tela, o app SHALL ler o cardápio ao abrir, ao voltar a conexão e a cada minuto. Uma leitura que começou antes de uma mudança MUST NOT apagar o resultado dela.

#### Scenario: Mudança em outro aparelho
- **WHEN** alguém esgota um item na web
- **THEN** o app mostra isso em até um minuto

#### Scenario: Leitura atrasada
- **WHEN** uma leitura antiga chega depois de uma mudança confirmada
- **THEN** o item continua como o servidor confirmou

#### Scenario: Cardápio que não abre
- **WHEN** a primeira leitura falha
- **THEN** o app explica, oferece tentar de novo e continua tentando

### Requirement: Nada sem conexão
Sem conexão, os interruptores e o Desfazer MUST NOT enviar nada, e a aba SHALL dizer desde quando. Nada fica guardado para enviar depois.

#### Scenario: Queda com a aba aberta
- **WHEN** a conexão cai
- **THEN** os interruptores desligam, a lista continua na tela e um aviso diz para esperar

#### Scenario: Desfazer depois da queda
- **WHEN** a pessoa toca em Desfazer sem conexão
- **THEN** nada é enviado, e o app diz que o item não mudou

### Requirement: Foto do produto
Um produto com foto SHALL mostrá-la na menor versão que serve. A foto MUST NOT atrasar a lista, e o pedido dela MUST NOT levar a sessão da pessoa.

#### Scenario: Foto que não carrega
- **WHEN** a foto falha
- **THEN** o produto continua na lista e pode ser marcado

### Requirement: Somente onde o servidor atende
A aba, a situação da loja e a pausa SHALL aparecer só quando a configuração diz que o servidor as atende. Sem isso, o app MUST NOT fazer essas chamadas.

#### Scenario: Ambiente real de hoje
- **WHEN** o app aponta para um servidor que ainda não as atende
- **THEN** ele funciona como antes, só com Pedidos
