# Design

Decisões tomadas por um agente Opus em 2026-12-26, a pedido do mantenedor, e provadas em um protótipo fora do repositório.

## Context

O backend roda em Java 25. O app será Compose Multiplatform, para Android e desktop, com iOS compilando. O site e o painel web usam TypeScript. As regras e seus exemplos já existem em `docs/domain/rules.md` e `domain-examples/`.

## Goals / Non-Goals

**Goals:** a mesma conta no backend e no app; quem só mexe no backend não precisa do SDK do Android nem do Kotlin/Native.

**Non-Goals:** regra sem consumidor em Kotlin, serialização, texto de erro e persistência.

## Decisions

### D1. Só entra o que tem consumidor

Preço, total e estados são usados pelo backend e pelo app. O horário só é calculado pelo backend, e a cor da loja é usada pelo site e pela web. Levar todos os exemplos para o módulo foi descartado: seria código sem uso, e o horário ainda exigiria uma biblioteca de data.

O BFF não usa o módulo agora, porque repassa o que o backend calcula. A permissão de dependência continua.

### D2. Alvos: JVM e iOS

- **JVM com bytecode 17**, e as APIs do Java limitadas à 17, porque Android e desktop também consomem o módulo.
- **iOS:** `iosArm64` e `iosSimulatorArm64`. Só compila, inclusive em Linux.
- **Android usa o artefato JVM.** Um alvo próprio não traria nada, porque o módulo não usa API do Android, e o build passaria a exigir o SDK.

### D3. Resultado com todos os erros

Uma escolha inválida devolve `Validated.Invalid`, com todos os erros juntos, como a especificação pede. Exceção foi descartada, porque só levaria um erro por vez e não aparece na assinatura.

Um cardápio impossível, como preço negativo, é erro de programação e falha com `require`. `be-catalog` valida antes, com as mesmas constantes.

O erro tem código, caminho e parâmetros, como o `ApiError` do backend. O módulo não conhece HTTP: a conversão nasce no primeiro consumidor.

### D4. Dinheiro em `Long`, sem moeda

O maior pedido permitido fica perto de 1,5 × 10¹³, muito abaixo do limite de `Long` e do inteiro seguro do JavaScript. A moeda pertence à loja e ao pedido.

### D5. Exemplos lidos na JVM

JUnit cria um teste por caso, com o `id` no relatório. O Jackson, que o projeto já usa, lê o JSON direto nos tipos do domínio, só no código de teste. `kotlinx.serialization` foi descartado: exigiria plugin e DTOs.

Um campo desconhecido falha. Um arquivo novo em `domain-examples/` também, até ser coberto ou declarado como de outro módulo.

## Risks / Trade-offs

- [A lógica não roda em iOS nos testes, só compila] → O código é Kotlin comum, sem API de plataforma.
- [O Kotlin/Native é baixado em cada build do módulo no CI] → Aceito; o CI é gratuito, e quem só muda o backend não paga esse tempo.
- [O Kotlin 2.4.21 documenta o Gradle até a 9.7.0, e o projeto usa a 9.7.1] → É uma correção pequena, e o build passou.

## Migration Plan

Duas entregas: plugin, dinheiro, erros e preço do produto; depois, total e estados.

## Notas para outros chunks

- `app-scaffolding`: plugin `com.android.kotlin.multiplatform.library`, AGP até 9.3.x com o Kotlin 2.4.
- `be-orders`: sempre informar o total esperado nos pedidos do site. No pedido manual, passar mínimo zero e comparar depois, só para avisar.
- `be-payments`: a mudança de pagamento inválida é decidida com `nextStatuses`.
