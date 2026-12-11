---
id: T35
title: Rotação não perde a partida
status: review
wave: 4
branch: fix/rotation-keeps-match
depends_on: ["[[T02 Catálogo de jogos e partida comum]]"]
adrs: ["[[ADR-T35-1 Phones stand upright and rotation keeps the activity]]"]
feature:
tutorial:
tags: [task, bug]
---

# T35 Rotação não perde a partida

## Goal

Girar o aparelho não perde mais a partida. Em celular, o app fica sempre
em pé (retrato). Em tablet (lado curto ≥ 600 dp), o app gira livremente e
a tela em curso (partida, opções, resultado) continua onde estava.

## Bug

- **Reprodução:** abrir qualquer jogo, girar o celular.
- **Esperado:** a partida continua.
- **Obtido:** o app gira e volta para o menu principal; a partida em curso
  se perde.
- **Causa:** a `MainActivity` não declara `configChanges`, então o Android
  recria a activity a cada rotação. A navegação de `GameApp` e o estado da
  partida vivem em `remember`, que não sobrevive à recriação, e a tela
  volta para `Screen.Home`.

## Spec

Decisão em [[ADR-T35-1 Phones stand upright and rotation keeps the activity]].

- **AC-1** — Regressão: num tablet, girar com uma partida aberta mantém a
  partida na tela (o nome do jogo e o nível continuam lá, o título da tela
  inicial não volta). Commitado vermelho antes da correção.
  *Teste:* `T35RotationKeepsMatchRegressionTest > rotating a tablet keeps the open match`.
- **AC-2** — Em celular (lado curto < 600 dp), a activity pede orientação
  retrato. *Teste:* `MainActivityOrientationTest > phone stands upright`.
- **AC-3** — Em tablet (lado curto ≥ 600 dp), a activity não trava a
  orientação. *Teste:* `MainActivityOrientationTest > tablet rotates freely`.
- **AC-4** — A regra é função pura do lado curto, com o limite em 600 dp.
  *Testes:* `MainActivityOrientationTest > orientation for 599dp is portrait`,
  `MainActivityOrientationTest > orientation for 600dp is unspecified`.

## Out of scope

- Sobreviver à morte do processo ou a outras mudanças de configuração
  (idioma, tamanho da fonte, tema escuro). O app usa tema claro fixo.
- Layouts próprios para paisagem em tablet: a tela só se redimensiona.

## Files owned

- `app/src/main/AndroidManifest.xml`
- `app/src/main/kotlin/dev/game/app/MainActivity.kt`
- `app/src/test/kotlin/dev/game/app/MainActivityOrientationTest.kt`
- `app/src/test/kotlin/dev/game/app/regressions/T35RotationKeepsMatchRegressionTest.kt`
- `docs/decisions/ADR-T35-1 Phones stand upright and rotation keeps the activity.md`
- `docs/Home.md`

## Subtasks (one commit each)

- [x] spec — `docs(T35): specify rotation acceptance criteria`
- [x] tests — `test(T35): add regression test for rotation losing the match`
- [x] models — `feat(T35): add orientation rule signature`
- [x] behaviour — `fix(T35): keep the activity on rotation and lock phones upright`
- [x] quality (pulado, ver *Log*) — `chore(T35): pass lint and format`
- [x] docs — `docs(T35): record rotation fix log`

## Log

- **2026-12-10/11.** Pedido do dono: celular trava em retrato, tablet
  gira, e girar nunca volta ao menu (ADR-T35-1, `proposed` até o dono
  aprovar).
- **Teste vermelho.** Antes da correção, o
  `T35RotationKeepsMatchRegressionTest` falha na asserção depois da rotação
  (linha 39): o `configurationChange` do Robolectric recria a activity, e
  a partida aberta some (a nova activity nem chega a ter hierarquia Compose
  no teste). Com `configChanges`, a mesma activity recebe
  `onConfigurationChanged` e a partida continua.
- **Commit `fix` no lugar de `feat`** no passo de comportamento, por ser
  correção de bug (AGENTS.md, *Testes de regressão*).
- **Qualidade pulada:** `./gradlew check` e `./gradlew koverVerify` verdes
  no commit da correção, sem nada a formatar nem `TODO()` restante. Sem
  mudança em `core`, então o `-Pfuzz` não se aplica.
- **Não verificado no aparelho:** não há teste instrumentado; vale girar um
  celular e, se houver, um tablet depois do `installDebug`.
