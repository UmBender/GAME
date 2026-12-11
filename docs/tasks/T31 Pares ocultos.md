---
id: T31
title: Pares ocultos
status: done
wave: 4
branch: task/T31-hidden-pairs
depends_on: ["[[T22 Opções de partida]]"]
adrs: []
feature:
tutorial:
tags: [task, game, memory]
---

# T31 Pares ocultos

## Goal

O jogo da memória sem a sorte do começo. Todas as cartas aparecem viradas
para cima por alguns segundos e depois se viram. O jogador vira duas por
vez e acha os pares de memória. Catálogo de memória, categoria 2 (N5 em
[[Segunda leva de jogos]]).

## Spec

Pacotes `dev.game.core.games.pairs` e `dev.game.app.ui.games.pairs`. Id
`hidden_pairs`, nome "Pares ocultos", em Memória. Grade da T05; a espiada
usa as fases de exibição da T04
([[ADR-T04-1 Flash phases driven by the injected clock]]).

Sem opções visíveis: o número de pares é a carga de memória, ou seja, o
nível. Declara a opção oculta `pairs` = coluna "Pares" da tabela, para
poder ser exposta depois (T22).

Tabela de níveis (`maxLevel = 6`):

| Nível | Pares | Grade (linhas × colunas) | Espiada (ms) | Erros permitidos |
|-------|-------|--------------------------|--------------|------------------|
| 1 | 6 | 3 × 4 | 6000 | 6 |
| 2 | 8 | 4 × 4 | 7000 | 6 |
| 3 | 10 | 4 × 5 | 8000 | 6 |
| 4 | 12 | 4 × 6 | 8000 | 5 |
| 5 | 15 | 5 × 6 | 9000 | 5 |
| 6 | 18 | 6 × 6 | 10000 | 4 |

Gerador: embaralha os símbolos (dois de cada) nas casas com o `Rng` da
seed. Os símbolos são formas e cores simples desenhadas no Compose, todas
distinguíveis.

**Sem sorte:** a espiada mostra tudo. Depois dela, todo par pode ser
lembrado, e nenhum erro é obrigatório.

Partida: fase de espiada (cartas abertas, sem toque) → recordação. Tocar
uma carta a vira. A segunda carta virada: se forma par, as duas ficam
abertas. Se não, as duas ficam visíveis por 800 ms (pelo relógio) e
voltam, contando um erro. Vence quando todos os pares estão abertos.
Perde quando os erros passam do permitido. "Desistir" é `Lost`.

Contrato (`core`): `HiddenPairsGame` (`levelRow(level)` devolve a linha da
tabela, `PairsLevel`; `FLIP_BACK_MILLIS = 800`), `PairsParams`, `PairsState`
e `PairsAction` (`Flip(cell)`, `FlipBack`, `GiveUp`). As cartas são uma lista
por linhas de símbolos `0 until pares`. `FlipBack` é enviada pela tela
quando o relógio da partida passa 800 ms; enquanto há duas cartas erradas
abertas, `Flip` não muda nada. A partida acaba no erro que passa do
permitido, sem esperar a virada.

Símbolos: o símbolo `i` tem a forma `i % 6` (círculo, quadrado, triângulo,
losango, estrela, cruz) e a cor `(i / 6 + i % 6) % 3` (azul, laranja,
verde). São 18 combinações distintas, e até o nível 1 usa as seis formas.
O leitor de tela diz "<forma> <cor>" na carta aberta e "Virada para baixo"
na fechada.

- **AC-1** — Gerador: cada símbolo aparece exatamente duas vezes; pares e
  grade pelo nível; mesma seed → mesma disposição. Nível fora de `1..6` é
  erro.
  *Testes:*
  `PairsGeneratorPropTest > every symbol appears exactly twice for any seed and level`,
  `PairsGeneratorPropTest > same seed yields same layout for any seed and level`,
  `PairsGameTest > generate rejects a level outside the game`,
  `PairsGeneratorPropTest > layout and limits follow the level table for any seed and level`,
  `PairsGeneratorPropTest > opening the pairs of the layout wins for any seed and level`,
  `PairsGameTest > pairs is a hidden option following the level table`.
- **AC-2** — Jogadas: par certo fica aberto; par errado conta erro e volta
  depois de 800 ms; tocar uma carta aberta ou uma terceira carta durante os
  800 ms não faz nada; todos os pares vencem; erros acima do permitido
  perdem; desistir perde.
  *Testes:* `PairsGameTest > matching pair stays open`,
  `PairsGameTest > wrong pair counts a mistake and flips back`,
  `PairsGameTest > taps during the flip back are ignored`,
  `PairsGameTest > opening every pair wins`,
  `PairsGameTest > too many mistakes lose`,
  `PairsGameTest > giving up loses`,
  `PairsScreenTest > wrong pair flips back after 800 ms`,
  `PairsScreenTest > giving up loses`.
- **AC-3** — Espiada: as cartas ficam abertas pelo tempo do nível e não
  aceitam toque; depois viram.
  *Testes:* `PairsScreenTest > cards show during the peek and hide after it`,
  `PairsScreenTest > taps during the peek are ignored`.
- **AC-4** — Métricas: `Pares` (pares na mesa), `Erros`, `Viradas` (cartas
  viradas pelo jogador; toques ignorados não contam).
  *Testes:* `PairsGameTest > record carries pairs mistakes and flips`.
- **AC-5** — Tela: grade de cartas com o verso liso e a frente com o
  símbolo, contador "Erros: 2 / 6"; o leitor de tela diz o símbolo da
  carta aberta.
  *Testes:* `PairsScreenTest > finding every pair wins`,
  `PairsCardTest > every symbol and the back of a card look different`.
- **AC-6** — Ícone `ic_game_hidden_pairs.xml`
  ([[ADR-T21-1 Every game has its own icon]]): ameixa `#6A1B4D`, duas
  cartas abertas com o mesmo símbolo e uma virada. Cor e desenho podem
  mudar no spec, desde que não repitam os de outro jogo e o branco tenha
  contraste.
  *Testes:* `GameIconsTest`.
- **AC-7** — O jogo está instalado: aparece na Home, em Memória.
  *Testes:* `MainActivityTest > main activity lists hidden pairs under memory`.

## Out of scope

- A versão clássica sem espiada.
- Dois jogadores.

## Files owned

- `core/src/main/kotlin/**/games/pairs/**` e testes
- `app/src/main/kotlin/**/ui/games/pairs/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_hidden_pairs.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir

## Subtasks (one commit each)

- [x] spec — `docs(T31): specify hidden pairs acceptance criteria`
- [x] tests — `test(T31): add failing tests for hidden pairs`
- [x] models — `feat(T31): add hidden pairs types`
- [x] behaviour — `feat(T31): implement hidden pairs`
- [x] quality — `chore(T31): pass check`
- [x] docs — `docs(T31): record hidden pairs log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N5).
- 2026-12-10 — DECISÃO PENDENTE DO DONO: a métrica `Pares` é o número de
  pares na mesa (como `Lado` e `Células` em outros jogos), não os pares
  achados. Opções: tamanho ou achados; fica o tamanho, e os achados são
  todos numa vitória.
- 2026-12-10 — DECISÃO PENDENTE DO DONO: a opção `pairs` fica oculta (plano
  do batch). Expor exigirá definir a grade e o limite de erros por número de
  pares.
- 2026-12-10 — Implementada. Gerador por Fisher–Yates com o `Rng` da seed;
  a espiada usa `FlashPhases` e a virada de volta segue o relógio da
  partida. O jogo entra no `GameRegistry` por `installedGames`.
- 2026-12-10 — As cores das cartas ficam em `PairsCard.kt`, não em
  `colors.xml` (fora de *Files owned*).
- 2026-12-10 — Teste a mais no passo 6 (`PairsCardTest`, commit próprio):
  o Robolectric sem gráficos nativos não executa o `Canvas`, e a cobertura
  do `app` caía para 95,99% (mínimo 97). O teste desenha as 18 cartas e o
  verso e exige que todas sejam diferentes. Cobertura final do `app`:
  97,58%; o limiar fica em 97. `core` segue em 100%.
- 2026-12-10 — `./gradlew check koverVerify` verde.
- 2026-12-10 — PENDENTE: `./gradlew connectedDebugAndroidTest` (sem
  aparelho no batch).
- *Manual checks:* no celular, conferir se as formas e cores se distinguem
  no nível 6 (6 × 6), se o tempo de espiada é confortável e o ícone na Home.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
- 2026-12-10 — O dono aceitou as escolhas das decisões pendentes acima,
  como implementadas. Decisões pendentes da T31 resolvidas.
