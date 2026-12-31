# Tasks

## 1. Plano (PR 1)

- [x] 1.1 Escrever a proposta, as especificações, o design e o ADR 17; verificar com `openspec validate web-auth --strict`

## 2. Sessão (PR 2)

- [x] 2.1 Criar o simulador com contas, sessões e as regras do ADR 12; verificar rotação, resposta perdida e reutilização
- [x] 2.2 Criar a sessão do painel, com o acesso só na memória; verificar que nada é gravado e que o refresh token do corpo é ignorado
- [x] 2.3 Renovar uma vez por vez, na aba e entre abas; verificar com cinco requisições juntas e com duas sessões que dividem o cookie
- [x] 2.4 Avisar as outras abas; verificar saída, fim e outra conta
- [x] 2.5 Produzir o entregável: log dos testes e dos erros propositais; verificar que o CI passou

## 3. Entrar, sair e páginas protegidas (PR 3)

- [x] 3.1 Proteger as páginas e voltar para a pedida; verificar sem sessão, com destino de fora e com sessão aberta
- [x] 3.2 Criar Entrar, com as situações do design; verificar recusa, espera, 404 e toque duplo
- [x] 3.3 Criar Sair na página provisória; verificar sem internet e em outra aba
- [x] 3.4 Abrir o painel publicado no Chrome com o simulador e o cookie de verdade; verificar recarga, abas e nada gravado
- [x] 3.5 Produzir o entregável: vídeo de entrar e sair no celular; verificar que o CI passou

## 4. Criar conta e recuperar acesso (PR 4)

- [x] 4.1 Criar a conta e o que aparece depois; verificar campos com erro, e-mail indisponível e senha comum
- [x] 4.2 Pedir o link e criar a senha nova; verificar resposta igual, link vencido e código fora do endereço
- [x] 4.3 Produzir o entregável: vídeo dos dois fluxos no celular; verificar que o CI passou

## 5. Situações e guia (PR 5)

- [x] 5.1 Abrir cada situação no Chrome, em claro e escuro; verificar contraste, nome, foco, toque, 320 px e letra em 200%
- [x] 5.2 Atualizar `CONTRIBUTING.md` e o arquivo do chunk; verificar os comandos
- [x] 5.3 Produzir o entregável: vídeo dos três fluxos no celular e as 13 situações ao lado do design, em claro e escuro; verificar que o CI passou

## Workflow follow-up

- Atualizar com a `main`, arquivar a mudança e marcar o chunk como `done` em `docs/breakdown/graph.json` (PR 6).
