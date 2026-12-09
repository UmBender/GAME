---
id: T10
title: Senha oculta
status: done
wave: 3
branch: task/T10-hidden-code
depends_on: ["[[T03 Progressão de nível e histórico]]"]
adrs: ["[[ADR-T10-1 Games reveal text on the result screen]]"]
feature:
tutorial:
tags: [task, game, memory]
---

# T10 Senha oculta

## Goal

Descobrir uma senha de K símbolos. Cada palpite recebe "certos no lugar" e
"certos fora do lugar", mas **só o último palpite fica na tela**: o
histórico precisa ficar na memória. Catálogo de memória, categoria 3 (M1
em [[Primeira leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.hiddencode` e `dev.game.app.ui.games.hiddencode`.
No `:core` um símbolo é um inteiro em `0 until alfabeto`. Na tela, o
símbolo `s` aparece como o dígito `(s + 1) % 10`: 1 a 9 e depois 0, a ordem
do teclado do telefone, e cada dígito tem uma cor própria. A senha aparece
no resultado pelo gancho do
[[ADR-T10-1 Games reveal text on the result screen]].

Tabela de níveis (`maxLevel = 8`, sempre 10 palpites):

| Nível | Casas (K) | Símbolos | Repetição |
|-------|-----------|----------|-----------|
| 1 | 3 | 6 | não |
| 2 | 4 | 6 | não |
| 3 | 4 | 6 | sim |
| 4 | 4 | 8 | sim |
| 5 | 5 | 8 | não |
| 6 | 5 | 8 | sim |
| 7 | 5 | 10 | sim |
| 8 | 6 | 10 | sim |

O jogador pode repetir símbolos num palpite mesmo quando a senha não os
repete. O estado da partida guarda só o último palpite e o retorno dele:
não existe histórico para mostrar.

- **AC-1** — Gerador: o nível define `(K, alfabeto, repetição)` pela
  tabela, de (3, 6, sem) até (6, 10, com); limite de 10 palpites. Nível
  fora de `1..8` é erro.
  *Testes:*
  `HiddenCodeGeneratorPropTest > secret has the level length and symbols for any seed and level`,
  `HiddenCodeGeneratorPropTest > secret has no repeated symbol when the level forbids it for any seed`,
  `HiddenCodeGeneratorPropTest > same seed yields same params for any seed and level`,
  `HiddenCodeGeneratorPropTest > guessing the secret wins at once for any seed and level`,
  `HiddenCodeGameTest > levels go from three of six without repeats to six of ten with repeats`,
  `HiddenCodeGameTest > levels with repeats can draw a repeated symbol`,
  `HiddenCodeGameTest > generate rejects a level outside the game`.
- **AC-2** — Retorno `(exatos, deslocados)`: `exatos + deslocados ≤ K`;
  `exatos = K` ⇔ palpite = senha; o retorno é simétrico (trocar senha e
  palpite dá o mesmo). Códigos de tamanhos diferentes são erro.
  *Testes:*
  `HiddenCodeFeedbackTest > feedback counts exact and misplaced symbols`
  (tabela com repetições: `1122` vs `1212`, `1111` vs `1234`…),
  `HiddenCodeFeedbackTest > feedback rejects codes of different lengths`,
  `HiddenCodeFeedbackPropTest > exact plus misplaced never exceeds the length for any codes`,
  `HiddenCodeFeedbackPropTest > all exact only when the guess equals the secret for any codes`,
  `HiddenCodeFeedbackPropTest > feedback is symmetric for any codes`.
- **AC-3** — Vitória com `exatos = K`; derrota ao esgotar os palpites, com
  a senha revelada no resultado ("Senha: 3 1 4"). Palpite de tamanho
  errado, com símbolo fora do alfabeto ou depois do fim da partida é erro.
  *Testes:*
  `HiddenCodeGameTest > guessing the secret wins`,
  `HiddenCodeGameTest > wrong guess keeps playing with its feedback`,
  `HiddenCodeGameTest > state keeps only the last guess`,
  `HiddenCodeGameTest > tenth wrong guess loses`,
  `HiddenCodeGameTest > guess with the wrong length or an unknown symbol is rejected`,
  `HiddenCodeGameTest > guess after the match ended is rejected`,
  `ResultScreenTest > result shows the revealed text`,
  `GameAppTest > result shows what the game reveals`,
  `HiddenCodeScreenTest > lost match reveals the secret on the result`.
- **AC-4** — Métricas: `Palpites` (usados), `Casas` (K) e `Símbolos`
  (alfabeto).
  *Testes:* `HiddenCodeGameTest > record carries guesses`.
- **AC-5** — Tela: regras do nível ("3 casas · 6 símbolos · sem
  repetição"), contador "Palpites restantes: N", o último palpite com o
  retorno dele ("No lugar: 1 · Fora do lugar: 2", ou "Nenhum palpite
  ainda"), as K casas do palpite em edição ("1 2 _"), teclado com uma
  tecla colorida por símbolo, "Apagar" e "Enviar" (só com as K casas
  cheias). Palpites anteriores não aparecem em lugar nenhum.
  *Testes:*
  `HiddenCodeScreenTest > only last guess is shown`,
  `HiddenCodeScreenTest > screen shows the rules of the level`,
  `HiddenCodeScreenTest > keypad has one key per symbol of the level`,
  `HiddenCodeScreenTest > send is enabled only with a full code`,
  `HiddenCodeScreenTest > erase removes the last symbol`,
  `HiddenCodeScreenTest > remaining guesses count down`,
  `HiddenCodeScreenTest > guessing the secret wins the match`.
- **AC-6** — O jogo está instalado: aparece na Home, em Memória, no lugar
  de "Nenhum jogo ainda".
  *Testes:* `MainActivityTest > main activity lists hidden code under memory`,
  `HomeFlowTest > appLaunchesOnHome` (instrumentado).

## Out of scope

- Modo com histórico visível; dica de palpites inconsistentes.

## Files owned

- `core/src/main/kotlin/**/games/hiddencode/**` e testes
- `app/src/main/kotlin/**/ui/games/hiddencode/**` e testes
- registro do jogo em `GameRegistry` e no mapa de telas:
  `app/src/main/kotlin/dev/game/app/MainActivity.kt` (`installedGames`).
- `app/src/main/res/values/strings.xml` — textos da tela e da senha
  revelada.
- Gancho do resultado (ADR-T10-1):
  `app/src/main/kotlin/dev/game/app/ui/match/PlayableGame.kt`,
  `app/src/main/kotlin/dev/game/app/ui/GameApp.kt`,
  `app/src/main/kotlin/dev/game/app/ui/result/ResultScreen.kt` e os testes
  `app/src/test/kotlin/dev/game/app/ui/result/ResultScreenTest.kt`,
  `app/src/test/kotlin/dev/game/app/ui/GameAppTest.kt`,
  `app/src/test/kotlin/dev/game/app/ui/FakePlayable.kt`.
- A Home deixa de ficar vazia no app (AC-6):
  `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`,
  `app/src/androidTest/kotlin/dev/game/app/HomeFlowTest.kt`.
- `app/build.gradle.kts` — subir o limiar de cobertura do `:app`, se ela
  subir.
- `app/src/main/res/values/colors.xml` — as cores dos símbolos (ver
  *Log*).
- `docs/decisions/ADR-T10-1 Games reveal text on the result screen.md`

## Subtasks (one commit each)

- [x] spec — `docs(T10): specify hidden code acceptance criteria`
- [x] tests — `test(T10): add failing tests for hidden code`
- [x] models — `feat(T10): add hidden code types`
- [x] behaviour — `feat(T10): implement hidden code`
- [x] quality — `chore(T10): pass lint and coverage ratchet`
- [x] docs — `docs(T10): record hidden code log`

## Log

- 2026-12-08 — Proposta em [[Primeira leva de jogos]].
- 2026-12-09 — T03 `done`: dependências cumpridas, status `ready`.
- 2026-12-09 — Spec detalhado. A tabela de níveis (8 níveis) e os textos
  da tela foram fixados aqui. O resultado só mostrava métricas inteiras, e
  o dono escolheu revelar a senha por um gancho comum a todos os jogos:
  [[ADR-T10-1 Games reveal text on the result screen]], que emenda o
  ADR-T02-1. Por isso *Files owned* ganhou `PlayableGame`, `GameApp`,
  `ResultScreen` e os testes deles. Também ganhou os testes que esperavam
  a Home vazia no app (`MainActivityTest`, `HomeFlowTest`): eles passam a
  esperar a Senha oculta em Memória. Nenhuma asserção fica mais fraca: a
  de "Nenhum jogo ainda" continua no `HomeScreenTest`, que monta uma Home
  sem jogos. As métricas usam rótulos em português, como as do `FakeGame`
  ("Jogadas").
- 2026-12-09 — **Testes além dos nomeados no spec:**
  `HiddenCodeGameTest > game is a memory game named hidden code` (id, nome,
  categoria e nível máximo) e
  `HiddenCodeScreenTest > last guess shows its feedback` (o texto "No lugar:
  1 · Fora do lugar: 2").
- 2026-12-09 — **Testes corrigidos em commits `test` próprios** (nenhum
  afrouxado):
  - `HiddenCodeGeneratorPropTest`: chamadas infixas se ligam da esquerda
    para a direita, e `it shouldBeInRange 0 until n` não compilava. O
    intervalo ganhou parênteses; a asserção é a mesma.
  - `HiddenCodeScreenTest`: a tela padrão do Robolectric (320 × 470 dp,
    menos as barras do sistema) é menor que qualquer celular do app. Com
    ela, o "Enviar" ficava fora da tela depois do primeiro palpite e os
    toques erravam. A classe roda em `w360dp-h640dp`, o menor celular
    comum, com as mesmas asserções. A tela também rola, para o caso de
    telas ainda menores.
- 2026-12-09 — **Implementação:** a senha sem repetição sai de um sorteio
  sem reposição. O retorno conta os exatos e, por símbolo, o mínimo das
  ocorrências nos dois códigos, menos os exatos. O estado tem só
  `last: LastGuess?`: palpites anteriores não existem em lugar nenhum,
  nem no modelo. `PlayableGame.revealOf` guarda (`remember`) os parâmetros
  refeitos do registro. Para os gates: os auxiliares de símbolo
  (rótulo, cores, textos coloridos) foram para `HiddenCodeSymbols.kt`,
  porque o detekt limita o número de funções por arquivo. As cores dos
  símbolos ficam em `colors.xml`, que entrou em *Files owned*: como
  literais, o detekt as acusava de números mágicos. As contagens "3 casas"
  e "6 símbolos" usam `plurals` (`PluralsCandidate` do Android Lint).
  `ResultScreen` tem um `@Suppress("LongParameterList")` com o motivo no
  KDoc, como o `@Suppress` que já existe no `ProgressStore`.
- 2026-12-09 — **Cobertura:** o `:app` subiu de 91,75% para 93,93%, e o
  limiar foi de 91% para 93% em `app/build.gradle.kts`.
- 2026-12-09 — **Gates:**
  - `./gradlew check`: verde no último commit. 175 testes: core 125
    (incluindo 23 de propriedade), app 50 (Robolectric).
  - `./gradlew koverVerify`: verde. `:core` 100%; `:app` 93,93% (limiar
    93%).
  - `./gradlew :core:test -Pfuzz`: verde, 100 000 iterações, seed
    `8733598161606107323`.
  - `./gradlew connectedDebugAndroidTest`: verde no aparelho (`HomeFlowTest`
    mostra a Senha oculta em Memória).
- 2026-12-09 — Branch base das próximas tasks da onda 3 (branches
  empilhadas, por decisão do dono para trabalho sem acompanhamento): a T15
  sai de `task/T10-hidden-code`.
- 2026-12-09 — Revisão aprovada pelo dono, que aceitou as decisões
  marcadas como pendentes neste *Log*. Testes instrumentados rodados no aparelho depois da integração (ver o merge da T12). Status `done`, integrada na `main`.
