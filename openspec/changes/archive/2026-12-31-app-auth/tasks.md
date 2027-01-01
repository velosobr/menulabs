# Tasks

## 1. Plano (PR 1)

- [x] 1.1 Escrever a proposta, as especificações, o design e o ADR 22; verificar com `openspec validate app-auth --strict`

## 2. Área protegida (PR 2)

- [x] 2.1 Guardar e apagar um segredo no macOS, no Windows e no Linux; verificar com o sistema de verdade, no CI dos três
- [x] 2.2 Guardar e apagar um segredo no Android; verificar no emulador que o arquivo não tem o texto e não abre sem a chave
- [x] 2.3 Tratar a falta da área protegida; verificar que nada é gravado
- [x] 2.4 Produzir o entregável: log dos quatro sistemas e dos erros propositais; verificar que o CI passou

## 3. Sessão (PR 3)

- [x] 3.1 Criar o servidor simulado com as regras do ADR 12; verificar rotação, resposta perdida e reutilização
- [x] 3.2 Entrar, guardar e reabrir a sessão; verificar que token e senha não aparecem em arquivo, log ou texto de objeto
- [x] 3.3 Renovar uma vez por vez; verificar com requisições juntas, 401 atrasado, tela fechada e canal ao vivo
- [x] 3.4 Manter a sessão em falhas; verificar queda, resposta perdida, 5xx, 429, página de Wi-Fi e redirecionamento
- [x] 3.5 Encerrar e sair; verificar sem conexão, durante a renovação e com outra conta
- [x] 3.6 Produzir o entregável: log dos testes e dos erros propositais; verificar que o CI passou

## 4. Telas (PRs 4 e 5)

- [x] 4.1 Criar Entrar, com as situações do design; verificar recusa, espera, campos, toque duplo e leitor de tela
- [x] 4.2 Escolher a loja e lembrar a última; verificar conta com nenhuma, uma e várias
- [x] 4.3 Sair e fechar a fila; verificar canal fechado na hora e troca de conta
- [x] 4.4 Tirar a loja fixa do build e impedir dois apps abertos; verificar o app publicado e o segundo processo
- [x] 4.5 Produzir o entregável: telas ao lado do design, em claro e escuro, no Android e no desktop; verificar que o CI passou

## 5. Caminho real (PRs 5 e 6)

- [x] 5.1 Entrar de verdade no `OrderJourneyTest`, com renovação e saída; verificar contra o BFF e o backend
- [x] 5.2 Apagar `bff/local/signed-in.mjs` e os passos dele; verificar o CI e os comandos do `CONTRIBUTING.md`
- [x] 5.3 Produzir o entregável: vídeo do login no Android e no desktop, contra o BFF local, com renovação e saída; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json` (PR 6).
