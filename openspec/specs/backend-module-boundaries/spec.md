# backend-module-boundaries Specification

## Purpose

Mantém os módulos de negócio do backend separados, para que o monólito continue modular sem depender de disciplina.

## Requirements

### Requirement: Módulos de negócio não dependem entre si
O build SHALL falhar quando um módulo de negócio do backend depender de outro módulo do backend que não seja o comum.

#### Scenario: Dependência entre módulos de negócio
- **WHEN** o módulo de pedidos declara dependência do módulo de cardápio
- **THEN** o build falha e informa a origem, o destino e o que é permitido

#### Scenario: Dependência do módulo comum
- **WHEN** um módulo de negócio depende do módulo comum
- **THEN** o build passa

### Requirement: Módulo comum não depende de módulos do backend
O build SHALL falhar quando o módulo comum depender de qualquer outro módulo do backend.

#### Scenario: Comum depende de negócio
- **WHEN** o módulo comum declara dependência de um módulo de negócio
- **THEN** o build falha

### Requirement: Só a aplicação reúne os módulos
O módulo da aplicação SHALL poder depender de todos os módulos do backend, e nenhum outro MUST depender dele.

#### Scenario: Dependência da aplicação
- **WHEN** um módulo de negócio depende do módulo da aplicação
- **THEN** o build falha
