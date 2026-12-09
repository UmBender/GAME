---
id: ADR-T03-1
title: Progress stored as a versioned JSON file
status: accepted
kind: decision
date: 2026-12-09
task: T03
builds_on: ["[[ADR-0002 Pure core module and Android app module]]", "[[ADR-T01-1 Toolchain versions and test wiring]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T03-1 Progress stored as a versioned JSON file

## Context

A T03 guarda no aparelho o progresso de cada jogo (nível, recorde, derrotas
seguidas) e o histórico de partidas. O formato precisa de versão, e dados
corrompidos ou de versão desconhecida têm de voltar ao padrão sem quebrar o
app. A nota da task deixou a escolha entre DataStore e um arquivo JSON com
kotlinx.serialization para este ADR, e toda dependência nova pede um.

## Decision

- Um arquivo só, `progress.json`, no armazenamento privado do app
  (`filesDir`), codificado com **kotlinx.serialization** (JSON). O dono
  escolheu esta opção em 2026-12-09.
- Dependências novas: `org.jetbrains.kotlinx:kotlinx-serialization-json`
  **1.13.0** (implementação do `:app`) e o plugin do compilador
  `org.jetbrains.kotlin.plugin.serialization`, na versão do Kotlin (2.5.0).
  O plugin é declarado no `build.gradle.kts` raiz com `apply false`, como os
  outros, e aplicado só no `:app`.
- O `:core` não ganha a dependência: os tipos do domínio (`GameProgress`,
  `MatchRecord`) ficam sem anotações, e o pacote `dev.game.app.storage` tem
  DTOs `@Serializable` próprios e o mapeamento para o domínio. Assim o
  formato gravado é explícito e não muda quando um tipo do `:core` muda.
- Formato da versão 1:
  `{"version":1,"progress":{"<gameId>":{"level":..,"best":..,"lossStreak":..}},"history":[{"gameId":..,"level":..,"seed":..,"durationMillis":..,"result":"Won|Lost|Abandoned","metrics":{..}}]}`.
  Um teste fixa esse texto literal.
- Leitura: primeiro só o campo `version` (ignorando o resto). Arquivo
  ausente → padrão. JSON inválido, versão diferente de 1 ou valor que o
  domínio recusa (nível 0, resultado desconhecido) → padrão, e o arquivo
  ruim é copiado para `progress.json.bad` antes que um `save` o sobrescreva.
- Escrita com `android.util.AtomicFile` (da plataforma, sem dependência):
  um app morto no meio da escrita deixa o arquivo antigo inteiro.
- Leitura e escrita são síncronas: o arquivo é pequeno, é lido uma vez na
  abertura e escrito uma vez por partida terminada.

## Alternatives considered

- **DataStore (Preferences)** — leitura assíncrona com `Flow`, mas o
  histórico ainda precisaria de um serializador, e as telas ganhariam
  corrotinas só para isso.
- **Arquivo JSON com `org.json` da plataforma** — nenhuma dependência nova,
  mas toda a codificação e decodificação escrita e testada à mão.
- **Anotar os tipos do `:core` com `@Serializable`** — menos código, mas
  põe a biblioteca e o plugin no `:core` e amarra o formato gravado aos
  nomes dos campos do domínio.

## Consequences

- Mudar o formato é criar a versão 2 e migrar a 1 na leitura; sem migração,
  um arquivo novo demais volta ao padrão (e fica guardado em `.bad`).
- O histórico não tem limite e o arquivo inteiro é reescrito a cada
  partida. Com ~150 bytes por partida, 10 000 partidas dão ~1,5 MB: se a
  escrita ficar perceptível, um ADR novo move o histórico para um arquivo
  só de acréscimo (*append-only*) ou para fora da thread principal.

## Rollback plan

Um ADR que reverta este troca o `ProgressStore` por outra implementação de
`ProgressStorage` (ver [[ADR-T03-2 Level rules and progress wiring]]); o
`:core` e as telas não mudam. A dependência sai do catálogo.
