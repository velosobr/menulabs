# Design

## Context

- `npm run test:local-order` vai do Chrome ao backend. `:bff:localEnvironmentTest` vai da API ao canal do BFF, com um leitor escrito para o teste. O app só foi testado com um servidor simulado.
- Existem duas lojas locais, `brasa-27` e `massa-da-praca`, com o mesmo produto.
- O backend ainda não reconhece a chave repetida. Só o site impede o envio duplo, até `be-orders`.
- O app não tem login: a loja vem da configuração de desenvolvimento.

## Goals / Non-Goals

**Goals:**
- Usar o site e o app de verdade, sem atalho entre eles.
- Medir com um só relógio, do toque do cliente até o texto na tela do lojista.
- Falhar por ausência, repetição, loja errada e atraso, sem esperas fixas.

**Non-Goals:**
- Testar em emulador no CI.
- Repetir o que os testes de cada parte já cobrem: cursor vencido, versões, campos inválidos.

## Decisions

### D1. O teste vive no app e comanda o Chrome

| | Teste no app, com o Chrome em outro processo | Teste no Node, com o app em outro processo | App no emulador |
|---|---|---|---|
| O que prova | Página real, rede real, tela real | O mesmo, mas a tela precisa de um canal só para o teste | O mesmo, no Android |
| Relógio | Um só, o do computador | Um só | Dois |
| Custo no CI | Minutos, sem peça nova | Uma porta de teste dentro do app | Emulador lento e instável |

Escolhido o primeiro. A tela é desenhada pelo Compose sem janela, como nos testes atuais, com o cliente HTTP de produção. O envio pelo Chrome fica em `storefront/`, em um arquivo usado também por `test:local-order`. Os dois conversam por linhas de JSON na entrada e na saída do processo.

O Android fica para `release-e2e`: o código da fila é o mesmo, e a diferença é o sistema, já conferida em `app-order-slice`.

### D2. Como cada falha aparece

As duas lojas ficam abertas lado a lado, na mesma tela de teste. Os clientes têm nomes únicos por execução, então pedidos antigos do banco não atrapalham.

- **Perdido:** o pedido confirmado não aparece em 10 s.
- **Atrasado:** aparece, mas depois de 5 s, ou a mediana passa de 1 s. O limite de espera maior que a meta separa "atrasou" de "sumiu".
- **Repetido e loja errada:** conferidos no fim, depois de um último pedido em cada loja. O canal entrega em ordem, então, quando o último chega, tudo o que veio antes já chegou. Dispensa espera fixa.

O envio usa toque duplo, como em `test:local-order`.

### D3. Queda de rede

Um repasse TCP entre o app e o BFF, dentro do teste, derruba as conexões e recusa novas. O site segue direto ao BFF. Os pedidos enviados na queda precisam aparecer depois dela, sem toque. O limite aqui é de 30 s, o teto de espera do app, e não os 5 s da NF-02, que vale com o painel conectado.

### D4. No CI

O passo entra em `local-environment`, que já sobe tudo. O serviço passa a rodar também quando `app/` muda. Um serviço separado construiria as mesmas imagens duas vezes.

### D5. Medida no celular

O comando fala direto com o Chrome do aparelho, pelo cabo, em vez de usar o Playwright. Ao conectar, o Playwright se liga a todas as abas, e o celular é pessoal. O comando cria uma aba, mede e fecha.

- **Utilizável** é o mesmo do CI: o maior conteúdo visível apareceu e o script terminou.
- **Rede:** a do CI, limitada pelo próprio Chrome. O processador é o do aparelho, sem limite.
- **Também sem limite de rede**, para separar o que é do aparelho.
- **Cinco primeiras visitas** por página, sem cache. A tabela mostra a mediana e a pior.

O 4G real da operadora exigiria publicar o ambiente. Fica para `pilot-readiness`.

O começo de comando em `estudo-montagem-animada/` serve de base para as medidas. A parte da animação sai.

### D6. Metas e decisões

As metas só mudam com as medidas na mão. O critério: uma meta é promessa ao usuário, não o melhor tempo local. Folga grande no computador não a aperta. O que pode mudar é a forma de medir, e o limite do teste, que pega regressão antes da meta.

Os ADRs aceitos não são reescritos. Quando um posterior muda parte de outro, a situação do antigo aponta para ele.

## Risks / Trade-offs

- [O teste fica instável no CI] → sem esperas fixas, e folga entre o típico medido e o limite de 1 s. Se a máquina do CI não couber em 1 s, o limite é revisto com os números.
- [Mudanças só no app ficam mais lentas no CI] → alguns minutos, em paralelo com o build do app.
- [`app-auth` e `bff-auth` vão exigir login] → o teste abre o app pelo mesmo ponto de entrada, e só ali muda.
- [O celular disponível não é intermediário] → a tabela diz o modelo. Se for topo de linha, uma segunda medida reduz o processador, identificada assim.
- [Medida por cabo não tem as variações do 4G real] → a meta é medida de novo em `pilot-readiness`.
