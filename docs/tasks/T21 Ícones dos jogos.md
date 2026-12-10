---
id: T21
title: Ícones dos jogos
status: done
wave: 3
branch: task/T21-game-icons
depends_on: ["[[T10 Senha oculta]]", "[[T15 Blitz binário]]", "[[T06 Span de dígitos]]", "[[T14 Nim contra o app]]", "[[T11 Apaga-luzes]]", "[[T07 Teste do chimpanzé]]", "[[T12 Deslizante]]"]
adrs: ["[[ADR-T21-1 Every game has its own icon]]"]
feature: "[[Ícones dos jogos]]"
tutorial:
tags: [task, ui]
---

# T21 Ícones dos jogos

## Goal

Cada jogo ganha um ícone próprio, que mostra a mecânica dele, para ser
reconhecido só de bater o olho. O ícone aparece no cartão da Home, no topo
da partida e no topo do resultado. A partir desta task o ícone é parte do
contrato de um jogo no `app` ([[ADR-T21-1 Every game has its own icon]]):
um jogo sem ícone não compila, e um teste falha se dois jogos tiverem o
mesmo desenho ou a mesma cor.

## Ícones

Vetor de 48 × 48 em `app/src/main/res/drawable/ic_game_<id>.xml`: um
quadrado de cantos arredondados na cor do jogo, com o desenho em branco.

| Jogo | Arquivo | Cor | Desenho |
|------|---------|-----|---------|
| Senha oculta | `ic_game_hidden_code` | roxo `#6A1B9A` | quatro pinos da senha numa barra, com a resposta (dois cheios, dois vazados) embaixo |
| Span de dígitos | `ic_game_digit_span` | azul `#1565C0` | três cartas em fila, com 1, 2 e 3 pontos (a sequência que cresce) |
| Teste do chimpanzé | `ic_game_chimp_test` | marrom `#5D4037` | quadrados espalhados, cobertos, e o primeiro aberto mostrando o 1 |
| Blitz binário | `ic_game_binary_blitz` | verde-azulado `#00695C` | os bits `1 0 1` e um raio |
| Nim contra o app | `ic_game_nim` | laranja `#BF360C` | palitos em pirâmide: 1, 3 e 5 |
| Apaga-luzes | `ic_game_lights_out` | índigo `#283593` | grade 3 × 3 de luzes, acesas em cruz e apagadas nos cantos |
| Deslizante | `ic_game_sliding` | verde `#2E7D32` | grade 3 × 3 de peças com a casa vazia e uma seta |

Todas as cores dão contraste de pelo menos 4,5 : 1 com o branco.

## Spec

- **AC-1** — Todo jogo instalado tem um ícone, e os ícones são únicos:
  recursos diferentes, cores de fundo diferentes e desenhos diferentes.
  *Testes:* `GameIconsTest > installed games have distinct icon drawables`,
  `GameIconsTest > installed game icons have distinct background colors`,
  `GameIconsTest > installed game icons have distinct drawings`.
- **AC-2** — Cada ícone é um vetor de 48 × 48 com o fundo na cor do jogo e
  o desenho em branco, com contraste de pelo menos 4,5 : 1.
  *Testes:* `GameIconsTest > every game icon is a 48 by 48 vector`,
  `GameIconsTest > every game icon draws white on a background with enough contrast`.
- **AC-3** — O cartão de cada jogo na Home mostra o ícone dele, ao lado do
  nome. O ícone é decorativo (sem descrição para o leitor de tela, porque o
  nome está ao lado).
  *Testes:* `HomeScreenTest > game card shows the game icon`,
  `HomeScreenTest > game icon has no content description`,
  `GameAppTest > home shows the icon of each installed game`.
- **AC-4** — O topo da partida mostra o ícone do jogo ao lado do nome.
  *Teste:* `MatchScreenTest > header shows the game icon`.
- **AC-5** — O topo do resultado mostra o ícone do jogo ao lado do nome.
  *Testes:* `ResultScreenTest > header shows the game icon`,
  `GameAppTest > result screen shows the icon of the game played`.
- **AC-6** — O ícone é obrigatório: `PlayableGame` recebe `icon` sem valor
  padrão, então um jogo sem ícone não compila. Os próximos jogos (T13,
  T08, T09) têm um AC de ícone no spec.
  *Prova:* a compilação; o AC de ícone nas notas da T13, T08 e T09.

## Out of scope

- O ícone do app no launcher (continua o atual).
- Animação do ícone e tema escuro com cores próprias: o fundo colorido
  com desenho branco funciona nos dois temas.

## Files owned

- `app/src/main/res/drawable/ic_game_*.xml`
- `app/src/main/kotlin/dev/game/app/ui/icon/**` e testes
- `app/src/main/kotlin/dev/game/app/ui/match/PlayableGame.kt`
- `app/src/main/kotlin/dev/game/app/ui/match/MatchScreen.kt` e teste
- `app/src/main/kotlin/dev/game/app/ui/home/HomeScreen.kt` e teste
- `app/src/main/kotlin/dev/game/app/ui/result/ResultScreen.kt` e teste
- `app/src/main/kotlin/dev/game/app/ui/GameApp.kt` e teste
- `app/src/main/kotlin/dev/game/app/ui/games/*/*Screen.kt` (só a linha do
  `PlayableGame`, para passar o ícone)
- `app/src/test/kotlin/dev/game/app/ui/FakePlayable.kt`
- `docs/tasks/T13 Somas de linha e coluna.md`, `docs/tasks/T08 Padrão visual.md`,
  `docs/tasks/T09 Dual N-Back.md` (AC do ícone)
- `docs/templates/Task.md`, `AGENTS.md`, `docs/Home.md`
- `docs/features/Ícones dos jogos.md`
- esta nota e o ADR-T21-1

## Subtasks (one commit each)

- [x] spec — `docs(T21): specify game icons acceptance criteria`
- [x] tests — `test(T21): add failing tests for game icons`
- [x] models — `feat(T21): add game icon models`
- [x] behaviour — `feat(T21): draw an icon for every game`
- [x] quality — `chore(T21): pass check`
- [x] docs — `docs(T21): record game icons log`

## Log

- 2026-12-09 — Pedido do dono: um ícone único por jogo, que reflita o
  jogo, como regra para todos os jogos. O dono escolheu: ícone na Home,
  na partida e no resultado; desenho chapado em branco sobre uma cor
  própria do jogo.
- 2026-12-09 — Modelos: o `MatchScreenTest > game content reads the match
  clock` monta um `PlayableGame` à mão e passou a dar o `icon` (mudança de
  contrato, nenhuma asserção mudou). Os vetores entraram como um quadrado
  igual para todos, e o desenho de cada um veio no passo de comportamento.
- 2026-12-09 — Teste corrigido em commit próprio
  (`test(T21): read the game name outside the merged card`): o cartão da
  Home é clicável e junta a semântica dos filhos, então o nó do nome
  cobria o cartão inteiro e sempre começava à esquerda do ícone. O teste
  passou a comparar os nós sem junção; a asserção continua a mesma.
- 2026-12-09 — Os desenhos foram conferidos numa prévia em PNG (o
  `pathData` dos vetores é o mesmo do SVG). Nenhum ADR além do ADR-T21-1.
- 2026-12-10 — Gates: `./gradlew check koverVerify` BUILD SUCCESSFUL;
  `connectedDebugAndroidTest` no aparelho (24094RAD4G): 1 teste, 0 falhas.
  O `installDebug` foi recusado pelo aparelho
  (`INSTALL_FAILED_USER_RESTRICTED`); instalar de novo com o dono
  aprovando no celular.
- 2026-12-10 — O dono viu os ícones no aparelho (instalado depois de
  aprovar no celular) e aprovou a revisão. Status `done`, integrada na
  `main`.
