---
id: T03
title: Progressão de nível e histórico
status: done
wave: 2
branch: task/T03-level-progress
depends_on: ["[[T02 Catálogo de jogos e partida comum]]"]
adrs: ["[[ADR-T03-1 Progress stored as a versioned JSON file]]", "[[ADR-T03-2 Level rules and progress wiring]]"]
feature:
tutorial:
tags: [task]
---

# T03 Progressão de nível e histórico

## Goal

Cada jogo lembra o nível atual e o recorde, sobe e desce de nível por uma
regra com## Spec

Armazenamento: [[ADR-T03-1 Progress stored as a versioned JSON file]].
Regras de nível, livro de progresso e ligação com as telas:
[[ADR-T03-2 Level rules and progress wiring]]. Pacotes
`dev.game.core.progress` e `dev.game.app.storage`. `best` (recorde) é o
maior nível já alcançado.

- **AC-1** — `LevelLadder` (escada) padrão: vitória sobe 1 nível; duas
  derrotas seguidas descem 1; nunca abaixo de 1 nem acima do máximo do
  jogo. Um jogo pode trocar a regra (ex.: N-Back por percentual de acerto).
  *Testes:*
  `LevelLadderTest > win raises the level by one`,
  `LevelLadderTest > win at max level keeps the level`,
  `LevelLadderTest > best keeps the highest level reached`,
  `LevelLadderTest > one loss keeps the level and counts the streak`,
  `LevelLadderTest > two losses in a row lower the level by one`,
  `LevelLadderTest > two losses at level one keep level one`,
  `LevelLadderTest > win resets the loss streak`,
  `LevelLadderTest > ladder brings a level above max back to max`,
  `LevelLadderTest > game progress rejects invalid values`,
  `LevelLadderTest > games use the ladder unless they override the rule`,
  `LevelLadderPropTest > level stays within one and max for any results`,
  `LevelLadderPropTest > best never drops below the level for any results`,
  `ProgressBookTest > unknown game starts at level one`,
  `ProgressBookTest > recording a match updates progress and history`,
  `ProgressBookTest > recording keeps other games untouched`,
  `ProgressBookTest > recording uses the game's own level rule`,
  `ProgressBookTest > recording rejects a record from another game`,
  `ProgressBookTest > in memory storage returns what was saved`.
- **AC-2** — Persistência de `GameProgress` (nível, recorde, derrotas
  seguidas) e do histórico de `MatchRecord`, num formato com versão.
  Dados corrompidos ou de versão desconhecida voltam ao padrão sem quebrar
  o app; o arquivo ruim fica guardado em `progress.json.bad`.
  *Testes:*
  `ProgressStoreTest > missing file loads defaults`,
  `ProgressStoreTest > saved book loads back equal`,
  `ProgressStoreTest > stored format is versioned json`,
  `ProgressStoreTest > corrupt data falls back to defaults`,
  `ProgressStoreTest > unknown version falls back to defaults`,
  `ProgressStoreTest > invalid values fall back to defaults`,
  `ProgressStoreTest > bad file is kept aside before falling back`,
  `ProgressStoreTest > saving after a fallback replaces the bad data`.
- **AC-3** — Resultado mostra "Nível 4 → 5" ou "Nível mantido"; Home mostra
  nível e recorde de cada jogo. A partida abre no nível salvo (limitado ao
  máximo atual do jogo) e toda partida terminada é gravada.
  *Testes:* `ResultScreenTest > result shows level change`,
  `ResultScreenTest > result shows kept level`,
  `HomeScreenTest > home shows level and best per game`,
  `GameAppTest > match starts at the saved level`,
  `GameAppTest > saved level above max starts at max`,
  `GameAppTest > winning raises the level of the next match`,
  `GameAppTest > finished match is saved to storage`.
- **AC-4** — Partida abandonada não muda o nível.
  *Testes:* `LevelLadderTest > abandon keeps level`,
  `LevelLadderPropTest > abandon never changes progress`,
  `GameAppTest > abandoned match is saved without changing the level`.

## Out of scope

- Gráficos de evolução e exportação do histórico.
- Limite de tamanho do histórico (ver *Consequences* do ADR-T03-1).

## Files owned

- `core/src/main/kotlin/**/progress/**` e testes
- `app/src/main/kotlin/**/storage/**` e testes
- `app/src/main/kotlin/**/ui/home/**`, `app/src/main/kotlin/**/ui/result/**`
- `gradle/libs.versions.toml`, `app/build.gradle.kts` (dependência do ADR-T03-1)
- `build.gradle.kts` (raiz) — declarar o plugin de serialização com
  `apply false`, como os outros plugins (ADR-T03-1).
- `core/src/main/kotlin/**/game/Game.kt` — `levelRule` com padrão
  `LevelLadder` (ADR-T03-2).
- `app/src/main/kotlin/**/ui/GameApp.kt`, `app/src/main/kotlin/**/MainActivity.kt`
  — trocar `levelOf` pelo `ProgressStorage` e criar o `ProgressStore`
  (ADR-T03-2).
- `app/src/main/res/values/strings.xml` — textos de nível e recorde.
- `core/build.gradle.kts` — `jvmDefault = NO_COMPATIBILITY` (ver *Log*).
- Testes correspondentes em `app/src/test/**` (`GameAppTest`,
  `HomeScreenTest`, `ResultScreenTest`, `ProgressStoreTest`).
- `docs/decisions/ADR-T03-1 Progress stored as a versioned JSON file.md`,
  `docs/decisions/ADR-T03-2 Level rules and progress wiring.md`

## Subtasks (one commit each)

- [x] spec — `docs(T03): specify level ladder and progress store`
- [x] tests — `test(T03): add failing tests for ladder and store`
- [x] models — `feat(T03): add ladder and progress types`
- [x] behaviour — `feat(T03): implement ladder, store and level display`
- [x] quality — `chore(T03): pass lint and coverage ratchet`
- [x] docs — `docs(T03): record progress log`

y`
- [x] quality — `chore(T03): pass lint and coverage ratchet`
- [x] docs — `docs(T03): record progress log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T02 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — O dono escolheu arquivo JSON com kotlinx.serialization:
  [[ADR-T03-1 Progress stored as a versioned JSON file]]. Spec detalhado e
  [[ADR-T03-2 Level rules and progress wiring]] (emenda o ADR-T02-1: o
  `levelOf` vira um `ProgressStorage`). *Files owned* ganhou o
  `build.gradle.kts` raiz, `Game.kt`, `GameApp.kt`, `MainActivity.kt` e
  `strings.xml` (motivo em cada item): o progresso só chega às telas pela
  navegação e pela activity, que a nota original não listava.
- 2026-12-09 — **Teste além do spec:**
  `LevelLadderTest > game progress starts at level one`. Os `GameAppTest`
  da T02 passaram a receber um `InMemoryProgressStorage` explícito, sem
  mudar nenhuma asserção.
- 2026-12-09 — **Teste corrigido em commit `test` próprio** (nenhum
  afrouxado): o `LevelLadderPropTest` descartava o resultado de um `fold`,
  e o Kotlin 2.5 acusa valor de retorno não usado (erro com
  `allWarningsAsErrors`). Virou um laço que confere cada passo.
- 2026-12-09 — **`LevelChange` mudou de lugar:** de `core/.../progress`
  para `app/.../ui/result`. Só a tela de resultado e o `GameApp` o usam, e
  no `:core` ele era a única classe sem teste (cobertura 97,1% < 100%). O
  `ResultScreenTest` só trocou o import. O ADR-T03-2 já descrevia o
  `LevelChange` só no lado do `GameApp`.
- 2026-12-09 — **`jvmDefault = NO_COMPATIBILITY` no `:core`:** o
  `Game.levelRule` é o primeiro membro com padrão numa interface do
  `:core`, e o Kotlin gerava uma ponte `Game$DefaultImpls` para chamadas
  vindas de Java, que nunca roda (o `:core` não tem código Java). Sem a
  ponte, a cobertura do `:core` volta a 100%. `core/build.gradle.kts`
  entrou em *Files owned*.
- 2026-12-09 — **Formato gravado:** um teste fixa o texto literal da
  versão 1 (`ProgressStoreTest > stored format is versioned json`).
  Qualquer mudança de formato precisa da versão 2 e de migração
  ([[ADR-T03-1 Progress stored as a versioned JSON file]]).
- 2026-12-09 — **Gates:**
  - `./gradlew check`: verde no último commit. 105 testes: core 75
    (incluindo 10 de propriedade), app 30 (Robolectric).
  - `./gradlew koverVerify`: verde. `:core` 100%; `:app` subiu de 88,20%
    para 90,42%, limiar de 88% para 90%.
  - `./gradlew :core:test -Pfuzz`: verde, 100 000 iterações, seed
    `-4302616411053712278`.
- 2026-12-09 — **Pendente:** `./gradlew connectedDebugAndroidTest` falhou
  com "No compose hierarchies found" porque o tablet plugado (`HVA7295T`)
  estava com a tela bloqueada por PIN (`isKeyguardShowing=true`, sem crash
  no logcat). O dono precisa desbloquear o aparelho e rodar de novo antes
  de marcar `done`.
- 2026-12-09 — **Verificado no aparelho** (`TB330FU`, Android 15,
  desbloqueado pelo dono): `./gradlew connectedDebugAndroidTest` passou com
  `HomeFlowTest > appLaunchesOnHome`. Nada mais pendente.
- 2026-12-09 — Revisada pelo dono e integrada na `main` (`--no-ff`). Status `done`.
