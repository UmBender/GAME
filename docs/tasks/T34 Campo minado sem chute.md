---
id: T34
title: Campo minado sem chute
status: done
wave: 4
branch: task/T34-minesweeper
depends_on: ["[[T22 Opções de partida]]"]
adrs: ["[[ADR-T34-1 Generators prove a win needs no luck]]"]
feature:
tutorial:
tags: [task, game, logic]
---

# T34 Campo minado sem chute

## Goal

Campo minado em que **todo** tabuleiro se resolve só com dedução, do
início ao fim. O jogador nunca precisa chutar, e só perde se errar uma
conta. Esta task cria também o padrão de "garantia de vitória sem sorte"
(I2 em [[Segunda leva de jogos]]): o gerador só entrega fases que um
resolvedor lógico termina. Catálogo lógico-matemático, categoria E (N9).

## Spec

Pacotes `dev.game.core.games.minesweeper` e
`dev.game.app.ui.games.minesweeper`. Id `minesweeper`, nome "Campo
minado", em Lógica.

Decisão nova de arquitetura, em ADR na etapa de spec:
`ADR-T34-1 Generators prove a win needs no luck`. Ele diz que, em jogos
com informação oculta, o gerador roda um resolvedor que só aplica regras
lógicas e descarta a fase se o resolvedor empacar. Define também o
orçamento de tentativas e o que acontece quando ele acaba.

Pelo dono, aqui a dificuldade não sobe com o tamanho, só a duração. Por
isso o jogo tem `maxLevel = 1` e só opções (T22):

- `board`, **visível**, valores com texto: `1` → "9 × 9, 10 minas", `2` →
  "16 × 16, 40 minas", `3` → "16 × 30, 99 minas". `fromLevel` = 1.

**A primeira abertura vem pronta.** Para o `generate` continuar puro e
reproduzível pela seed, o gerador escolhe a casa inicial, que tem 0 minas
em volta, e o jogo começa com ela e sua região já abertas e destacadas.

Gerador, com o `Rng` da seed e uma tentativa `t = 0, 1, 2, …`:

1. sorteia a casa inicial;
2. sorteia as minas fora da casa inicial e de suas 8 vizinhas;
3. roda o resolvedor a partir da abertura inicial;
4. se ele abre todas as casas seguras, a fase está pronta; senão, tenta
   de novo com o mesmo `Rng`.

Resolvedor (só lógica, sem tentativa e erro), repetido até não mudar
mais nada:

- **regra simples:** se um número já tem todas as suas minas marcadas, as
  outras vizinhas são seguras; se as vizinhas fechadas são exatamente as
  minas que faltam, todas são minas;
- **regra de subconjunto:** para dois números vizinhos A e B, se as
  vizinhas fechadas de A estão contidas nas de B, as casas de B fora de A
  têm `minas(B) − minas(A)` minas, e as regras acima valem para essa
  diferença;
- **contagem total:** quando as casas fechadas restantes e as minas que
  faltam definem tudo (todas minas ou todas seguras).

Orçamento: no máximo 2000 tentativas por partida. Se acabar, o gerador
usa uma fase reserva determinística, com a seed e uma tentativa fixa, e o
`check` prova, para as seeds testadas, que o orçamento basta nos três
tamanhos. O tempo de geração no 16 × 30 precisa caber num celular. O spec
mede quantas tentativas são usadas em média e registra no *Log*.

**Sem sorte:** o resolvedor termina todo tabuleiro entregue, então o
jogador sempre tem uma casa deduzível para abrir.

Jogadas: toque abre a casa. Toque longo põe ou tira bandeira. Toque num
número cujas bandeiras em volta já batem abre as outras vizinhas
("acorde"). Abrir uma casa 0 abre a região. Abrir uma mina perde e mostra
o campo. Vence quando todas as casas seguras estão abertas. "Desistir" é
`Lost`.

- **AC-1** — Resolvedor: em tabuleiros feitos à mão, resolve os casos de
  regra simples, de subconjunto (o padrão "1-2-1" numa borda) e de
  contagem total, e **empaca** num tabuleiro que exige chute (o par 50/50
  clássico).
  *Testes:* `MinesSolverTest > solver applies the single cell rule`,
  `MinesSolverTest > solver applies the subset rule`,
  `MinesSolverTest > solver applies the total mine count`,
  `MinesSolverTest > solver stops on a board that needs a guess`.
- **AC-2** — Gerador: tamanho e minas pela opção; casa inicial com 0
  vizinhas minadas; o resolvedor termina o tabuleiro sem chute; mesma
  seed e opções → mesmo tabuleiro.
  *Testes:*
  `MinesGeneratorPropTest > board fits the option and starts on a zero for any seed and board`,
  `MinesGeneratorPropTest > solver clears every safe cell without guessing for any seed and board`,
  `MinesGeneratorPropTest > same seed yields same board for any seed and board`.
- **AC-3** — Orçamento: para as seeds do teste de propriedade, nenhum
  tamanho esgota as 2000 tentativas; esgotar usa a fase reserva, que é
  determinística.
  *Testes:* `MinesGeneratorPropTest > generation stays within the attempt budget for any seed and board`,
  `MinesGeneratorTest > exhausted budget falls back to a deterministic board`.
- **AC-4** — Jogadas: abrir número mostra o número; abrir 0 abre a região;
  bandeira liga e desliga; acorde abre as vizinhas quando as bandeiras
  batem e não faz nada quando não batem; abrir mina perde; abrir todas as
  seguras vence; desistir perde; ação depois do fim é erro.
  *Testes:* `MinesGameTest > opening a zero opens its region`,
  `MinesGameTest > flag toggles`,
  `MinesGameTest > chord opens neighbours when flags match`,
  `MinesGameTest > chord does nothing when flags do not match`,
  `MinesGameTest > opening a mine loses`,
  `MinesGameTest > opening every safe cell wins`,
  `MinesGameTest > giving up loses`,
  `MinesGameTest > action after the end is rejected`.
- **AC-5** — Métricas: `Campo` (valor da opção), `Aberturas`,
  `Bandeiras`.
  *Testes:* `MinesGameTest > record carries board openings and flags`.
- **AC-6** — Tela: campo que rola nos dois sentidos quando não cabe (16 ×
  30), números com cores distintas, bandeira com toque longo, contador de
  minas restantes (minas − bandeiras) e abertura inicial destacada; o
  leitor de tela diz o estado de cada casa.
  *Testes:* `MinesScreenTest > tap opens and long press flags`,
  `MinesScreenTest > clearing the field wins`.
- **AC-7** — Ícone `ic_game_minesweeper.xml`
  ([[ADR-T21-1 Every game has its own icon]]): carmim `#9A0036`, uma mina
  redonda com pontas e uma bandeirinha ao lado. Cor e desenho podem mudar
  no spec, desde que não repitam os de outro jogo e o branco tenha
  contraste.
  *Testes:* `GameIconsTest`.
- **AC-8** — O jogo está instalado: aparece na Home, em Lógica.
  *Testes:* `MainActivityTest > main activity lists minesweeper under logic`.

## Out of scope

- Tamanho livre (só os três valores da opção).
- Regras de dedução além das três (o resolvedor pode empacar em
  tabuleiros que um humano resolveria com mais esforço; esses são só
  descartados).
- O campo minado relâmpago de memória (N31).

## Files owned

- `core/src/main/kotlin/**/games/minesweeper/**` e testes
- `app/src/main/kotlin/**/ui/games/minesweeper/**` e testes
- registro em `GameRegistry` e em `MainActivity.kt` (`installedGames`)
- `app/src/main/res/values/strings.xml`, `app/src/main/res/drawable/ic_game_minesweeper.xml`
- `app/src/test/kotlin/dev/game/app/MainActivityTest.kt`
- `app/build.gradle.kts`: limiar de cobertura, se ela subir
- `docs/decisions/ADR-T34-1 Generators prove a win needs no luck.md`

## Subtasks (one commit each)

- [x] spec — `docs(T34): specify minesweeper acceptance criteria`
- [x] tests — `test(T34): add failing tests for minesweeper`
- [x] models — `feat(T34): add minesweeper types`
- [x] behaviour — `feat(T34): implement minesweeper`
- [x] quality — `chore(T34): pass check`
- [x] docs — `docs(T34): record minesweeper log`

## Log

- 2026-12-10 — Aceita pelo dono em [[Segunda leva de jogos]] (N9, com a
  I2). Dono: sem chute, nunca; o tamanho só alonga a sessão, então é
  opção e não nível.
- 2026-12-10 — Spec (batch): ADR-T34-1 escrito como `accepted` conforme o
  plano do dono (decisão já tomada na nota). Branch a partir de
  `task/T22-match-options`.
- 2026-12-10 — Modelos (batch): `Mines.kt` (tamanho, campo, estado,
  ações, params), `MinesRules.kt` (`MinesRules.reveal`, `MinesSolver`,
  `MinesGenerator`), `MinesGame.kt`, `MinesScreen.kt` +
  `minesweeperPlayable`, ícone carmim. Os 21 testes do core falham por
  `NotImplementedError`.
- 2026-12-10 — DECISÃO PENDENTE DO DONO: a fase reserva (orçamento
  esgotado) é construída de forma determinística — casa inicial (0, 0) e
  as minas nas últimas casas em ordem de linha — em vez de "seed + uma
  tentativa fixa", porque assim o resolvedor a termina sempre (ADR-T34-1
  pede reserva verificada); o teste `exhausted budget falls back…` prova
  isso. Alternativa: sortear com tentativa fixa (pode exigir chute).
- Falta (fase 2): corpos dos `TODO()`, tela (rolagem nos dois sentidos,
  `contentDescription` "Linha r, coluna c: fechada|bandeira|vazia|N",
  contador "Minas: N", toque em número = acorde), medir tentativas médias
  no *Log*. Instrumentados: PENDENTE (nenhum novo).
- 2026-12-10 — Comportamento (batch): core verde (21 testes; o
  `MinesGeneratorPropTest` leva ~105 s com 1000 iterações).
- 2026-12-10 — O commit de comportamento deixou o `MinesScreenTest`
  travado: `verticalScroll` e `horizontalScroll` no mesmo nó faziam o
  `performScrollTo` não convergir. Correção (não commitada, entra no
  passo 6): rolagem vertical num `Column` externo e horizontal no
  interno; os 2 testes da tela passam em 37 s.
- 2026-12-10 — Qualidade (batch): a correção da rolagem entrou no passo
  6. O detekt pediu as cores dos números em `colors.xml`
  (`mines_number_1..8`), `cellLabel`/`cellBackground` fora do `MineCell`,
  os tamanhos nomeados em `MinesSize` (`OPTIONS`, textos derivados) e um
  só `continue` no `singleCellRule`. A cobertura do core exigia 100%:
  novos testes `opening an open or flagged cell changes nothing` e
  `generate without options uses the small board`. `./gradlew check` e
  `./gradlew koverVerify` verdes; app em 97,44% de linhas (limiar 97,
  inteiro, mantido).
- 2026-12-10 — Tentativas do gerador (seeds 1–100, orçamento 2000):
  9 × 9 média 1,24 (máx. 3); 16 × 16 média 2,01 (máx. 9); 16 × 30 média
  21,07 (máx. 97). Nenhuma caiu na reserva.
- Instrumentados: PENDENTE (nenhum teste novo em `androidTest`); o dono
  roda `./gradlew connectedDebugAndroidTest` com o aparelho plugado.
- Checagens manuais: no aparelho, ver a rolagem nos dois sentidos no
  16 × 30, o toque longo para bandeira e as cores dos números.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
- 2026-12-10 — O dono aceitou as escolhas das decisões pendentes acima,
  como implementadas. Decisões pendentes da T34 resolvidas.
