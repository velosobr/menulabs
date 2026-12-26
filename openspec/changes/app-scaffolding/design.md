# Design

Decisões tomadas por um agente Opus em 2026-12-26, a pedido do mantenedor, e provadas em um protótipo. A D8 mudou na revisão.

## Context

O app cuida da operação do dia no balcão, em Android e desktop. Fala só com o BFF, que não repete chamadas. Uma versão instalada pode ficar meses sem atualizar (ADR 6).

## Goals / Non-Goals

**Goals:** mesma base para Android, desktop e, depois, iOS; falha sempre explicada; escrita enviada uma vez só; build do backend sem Android.

**Non-Goals:** componentes, sessão, instaladores e publicação em loja.

## Decisions

### D1. Dois módulos

`:app:dashboard` tem o painel, e `:app:android` só a casca. Módulos por funcionalidade foram descartados: há uma tela, e o ArchUnit já impede que uma funcionalidade use outra ou pule camadas.

### D2. O app depende do SDK, o repositório não

`settings.gradle.kts` inclui o app quando existe `ANDROID_HOME` ou `local.properties`. Sem isso, avisa e segue. O ADR 7 compara as alternativas.

### D3. DTO à mão, com reserva para o desconhecido

O app usa poucos campos. Campo novo é ignorado, e enum novo vira `UNKNOWN`. Os testes leem os exemplos do contrato.

### D4. Uma repetição, e só para leitura

Leitura repete uma vez quando falta rede ou o serviço está fora do ar, com 10 s de limite por tentativa. Escrita nunca repete sozinha. O OkHttp reenviava um POST quando a conexão caía, o que duplicaria um pedido; essa opção foi desligada.

### D5. Simulação fora do app

Um servidor local responde com os exemplos do contrato. Assim, não há nada a retirar da versão publicada. Emulador, aparelho e desktop usam o mesmo endereço, com `adb reverse`.

### D6. Seguro por padrão

Só a permissão de internet, sem backup automático e sem log de rede. Conexão sem TLS só na versão de teste e só para `localhost`. A versão de publicação aponta para um endereço inválido até `deploy`.

### D7. Testes na JVM, sem emulador no CI

Os testes de tela rodam no desktop, com o mesmo código do Android. O iOS compila em Linux, sem runner macOS.

### D8. Ferramentas do Android com versões corrigidas

O plugin do Android traz netty, bouncycastle e guava com falhas conhecidas. As versões foram fixadas nas ferramentas dele. O protótipo tirava essas ferramentas da verificação de dependências; foi recusado, porque esconderia falhas futuras.

## Risks / Trade-offs

- [Uma versão fixada pode não servir a uma ferramenta] → O lint roda no CI. As ferramentas de teste em aparelho não são usadas ainda.
- [O AGP 9.3.3 é um patch acima do que o Kotlin 2.4.21 declara suportar] → O Dependabot segura versões maiores e menores.
- [Android só foi aberto na API 36, e o desktop só no macOS] → Conferir os demais em `app-design-system` e `app-desktop`.

## Notas para outros chunks

- `app-order-queue` e `app-desktop`: com a tela do computador apagada, o desenho parou, mas o app continuou recebendo dados. O alerta de pedido não pode depender do desenho.
- `app-auth`: reavaliar a entrada do app no CodeQL.
- O identificador `io.github.velosobr.menulabs` é definitivo depois da primeira publicação.
