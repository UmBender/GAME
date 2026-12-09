---
id: T02
title: Catálogo de jogos e partida comum
status: done
wave: 1
branch: task/T02-game-catalog
depends_on: ["[[T01 Fundação do projeto Android]]"]
adrs: ["[[ADR-T02-1 Game contract and match flow]]"]
feature:
tutorial:
tags: [task]
---

# T02 Catálogo de jogos e partida comum

## Goal

O contrato que todo jogo implementa no `:core`, o registro dos jogos e as
telas comuns do `:app`: lista de jogos na Home (agrupada em Memória e
Lógica), tela de partida e tela de resultado. Um jogo de exemplo só para
teste (`FakeGame`) prova o caminho inteiro; nenhum jogo real entra aqui.

## Spec

Forma do contrato, motor da partida, navegação e origem da seed:
[[ADR-T02-1 Game contract and match flow]]. Pacotes `dev.game.core.game`
e `dev.game.app.ui.{home,match,result}`.

`FakeGame` (id `fake`, "Jogo de teste", `LOGIC`, nível máximo 5): o nível
`L` sorteia um alvo em `[L, 10·L]`; a ação `FakeAction(n)`, `n >= 1`, soma
`n` ao total; total igual ao alvo vence, acima dele perde. Métrica
`Jogadas`. A solução canônica é uma ação com o alvo inteiro.

- **AC-1** — Contrato `Game<P, S, A>` em `core`: `generate(level, seed): P`
  (parâmetros + estado inicial, com a seed guardada), `apply(state, action):
  S`, `outcome(state): Outcome` (`Playing`, `Won`, `Lost`). `apply` é pura:
  mesmo estado + ação → mesmo resultado.
  *Testes:*
  `GameContractTest > generate with same level and seed yields same params`,
  `GameContractTest > generate keeps level and seed in the params`,
  `GameContractTest > generate rejects level outside one to max`,
  `GameContractTest > apply is pure for the same state and action`,
  `GameContractTest > outcome is playing until the target is reached`,
  `GameContractTest > outcome is won when the target is reached`,
  `GameContractTest > outcome is lost when the target is overshot`,
  `FakeGamePropTest > canonical solution wins for any seed and level`,
  `FakeGamePropTest > target stays within level bounds for any seed and level`,
  `FakeGamePropTest > same seed yields same params for any seed and level`,
  `FakeGamePropTest > apply is pure for any state and action`.
- **AC-2** — `GameRegistry` lista os jogos com id estável, nome em
  português, categoria (`MEMORY`, `LOGIC`) e nível máximo; ids repetidos
  falham na criação.
  *Testes:*
  `GameRegistryTest > registry lists games in the given order`,
  `GameRegistryTest > registry groups games by category memory first`,
  `GameRegistryTest > registry rejects duplicate ids`,
  `GameRegistryTest > registry finds a game by id`,
  `GameRegistryTest > registry returns null for an unknown id`,
  `GameRegistryTest > game info rejects blank id or name`,
  `GameRegistryTest > game info rejects max level below one`.
- **AC-3** — `MatchRecord` registra id do jogo, nível, seed, duração (pelo
  `Clock`), resultado e métricas do jogo (mapa nome → número).
  *Testes:*
  `MatchRecordTest > won match records game, level, seed and metrics`,
  `MatchRecordTest > match duration comes from the injected clock`,
  `MatchRecordTest > lost match records a loss`,
  `MatchRecordTest > abandoned match records abandon with metrics so far`,
  `MatchRecordTest > playing after the match ended throws`,
  `MatchRecordTest > abandoning after the match ended throws`,
  `MatchRecordTest > record before the match ends throws`,
  `MatchRecordTest > match record rejects negative duration`.
- **AC-4** — Home mostra os jogos do registro agrupados por categoria;
  tocar abre a partida no nível atual.
  *Testes:* `HomeScreenTest > home groups games by category`,
  `HomeScreenTest > tapping a game opens its match`,
  `HomeScreenTest > home shows empty game list` (da T01, segue valendo:
  a lista do app é vazia).
- **AC-5** — Tela de resultado mostra vitória/derrota, nível, duração, as
  métricas e a seed; botões "De novo" e "Voltar".
  *Testes:* `ResultScreenTest > result shows outcome, level and seed`,
  `ResultScreenTest > result shows defeat`,
  `ResultScreenTest > result buttons trigger again and back`,
  `GameAppTest > winning a match shows its result`,
  `GameAppTest > again starts a new match with a new seed`,
  `GameAppTest > back on result returns home`.
- **AC-6** — Voltar no meio da partida pede confirmação e registra
  `Abandoned`.
  *Testes:* `MatchScreenTest > back during match asks and records abandon`,
  `MatchScreenTest > back then continue keeps the match going`,
  `MatchScreenTest > finishing the match reports its record`,
  `GameAppTest > abandoning a match returns home`.

## Out of scope

- Persistência e regra de subir/descer de nível (T03).
- Fases memorizar/recordar (T04) e componente de grade (T05).

## Files owned

- `core/src/main/kotlin/**/game/**`, `core/src/test/kotlin/**/game/**`
- `app/src/main/kotlin/**/ui/home/**`, `app/src/main/kotlin/**/ui/match/**`,
  `app/src/main/kotlin/**/ui/result/**`, `app/src/main/kotlin/**/MainActivity.kt`
- testes correspondentes em `app/src/test/**`
- `app/src/main/kotlin/**/ui/GameApp.kt` — navegação entre as três telas
  (ADR-T02-1); não cabe em nenhuma delas.
- `app/src/main/kotlin/dev/game/app/HomeScreen.kt` — removido: a Home vai
  para `ui/home/` (o mesmo vale para o `HomeScreenTest`).
- `app/src/main/res/values/strings.xml` — textos das telas novas.
- `app/build.gradle.kts` — só o limiar do Kover, se a cobertura subir.
- `docs/decisions/ADR-T02-1 Game contract and match flow.md`

## Subtasks (one commit each)

- [x] spec — `docs(T02): specify game contract and shared screens`
- [x] tests — `test(T02): add failing tests for game contract and screens`
- [x] models — `feat(T02): add game contract, registry and match record`
- [x] behaviour — `feat(T02): implement home, match and result screens`
- [x] quality — `chore(T02): pass lint and coverage ratchet`
- [x] docs — `docs(T02): record game catalog log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-08 — T01 `done`: dependências cumpridas, status `ready`.
- 2026-12-08 — Spec detalhado: testes nomeados por AC, comportamento do
  `FakeGame` e [[ADR-T02-1 Game contract and match flow]]. *Files owned*
  ganhou `ui/GameApp.kt`, a remoção do `HomeScreen.kt` antigo,
  `strings.xml` e o limiar do Kover (motivo em cada item).
- 2026-12-08 — **Testes além do spec:**
  `GameContractTest > fake action rejects amounts below one`,
  `GameContractTest > metrics report the number of moves`,
  `GameRegistryTest > registry leaves out categories without games`.
- 2026-12-08 — **`HomeScreenTest` movido** para `ui/home/` junto com a
  tela. O caso `home shows empty game list` mantém as asserções da T01;
  só passa a chamar `HomeScreen(GameRegistry(emptyList()))`, porque a
  tela agora recebe o registro.
- 2026-12-08 — **Teste corrigido em commit `test` próprio** (nenhum
  afrouxado): `GameAppTest > abandoning a match returns home` apertava
  "voltar" logo depois do toque que abre a partida, antes de o Compose
  recompor para ela; o `BackHandler` da partida ainda não existia e o
  "voltar" ia para a activity. O teste espera ficar ocioso antes
  (`waitForIdle`), como uma pessoa que só aperta "voltar" numa tela já
  desenhada. Nenhuma asserção mudou.
- 2026-12-08 — **Decisões de implementação** (todas no
  [[ADR-T02-1 Game contract and match flow]]): o `FakeGame` mora em
  `core/src/main`, como o `FakeClock`; a lista de jogos do app
  (`installedGames` em `MainActivity.kt`) é vazia, então no aparelho a Home
  segue com "Nenhum jogo ainda"; a navegação é um estado simples em
  `ui/GameApp.kt`; a seed vem de um `Rng` criado na abertura do app a
  partir do `RealClock`; o nível de toda partida é 1 até a T03. Girar a
  tela no meio da partida a perde (o estado não é salvo): a persistência é
  da T03.
- 2026-12-09 — **Gates:**
  - `./gradlew check`: verde no último commit. 68 testes: core 54
    (incluindo 7 de propriedade), app 14 (Robolectric).
  - `./gradlew koverVerify`: verde. `:core` 100%; `:app` subiu de 80,77%
    para 88,20%, limiar de 80% para 88%.
  - `./gradlew :core:test -Pfuzz`: verde, 100 000 iterações, seed
    `-7252804804240986171`.
  - `./gradlew connectedDebugAndroidTest`: verde no aparelho `TB330FU`
    (Android 15), `HomeFlowTest > appLaunchesOnHome`. Nenhum teste
    instrumentado novo: o fluxo da partida só tem o `FakeGame`, que não
    entra no app.
- 2026-12-09 — Revisada pelo dono e integrada na `main` (`--no-ff`). Status `done`.
