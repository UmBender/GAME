---
id: T36
title: Layout dos jogos em tablet
status: ready
wave: 4
branch: fix/tablet-layout
depends_on: ["[[T35 Rotação não perde a partida]]"]
adrs: []
feature:
tutorial:
tags: [task, bug]
---

# T36 Layout dos jogos em tablet

## Goal

Depois da T35, o app gira em tablet, e as telas dos jogos mostraram que
foram feitas para um celular em pé de ~360 dp. Ao fim desta task, toda
partida, em celular em pé, tablet em pé e tablet deitado: cabe inteira
na janela sem rolar; usa o espaço livre (o tabuleiro cresce até o limite
da largura ou da altura); e mantém os controles (contadores, tempo,
"Desistir") junto do tabuleiro, não na borda oposta da tela.

## Bug

Achados pelo dono num tablet (lado curto ≥ 600 dp), em 2026-12-11.

### Campo minado: tabuleiro pequeno num canto, "Desistir" longe

![[T36 campo minado tablet retrato.png|300]]
![[T36 campo minado tablet paisagem.png|400]]

- **Reprodução:** tablet, em pé ou deitado; abrir *Campo minado* no
  tamanho 9 × 9.
- **Esperado:** o tabuleiro ocupa a largura (em pé) ou a altura
  (deitado) disponível, com os controles logo acima dele.
- **Obtido:** o tabuleiro fica com ~1/3 da largura, no canto de cima à
  esquerda; "Minas: 10" fica à esquerda e "Desistir" na borda direita da
  tela, longe do tabuleiro; o resto da tela fica vazio.
- **Causa:** `MinesScreen` desenha cada casa com tamanho fixo
  (`CELL_SIZE = 34` dp) dentro de rolagens horizontal e vertical, em vez
  de usar o `GridBoard`, que ajusta o lado das casas ao espaço
  (ADR-T05-1). A linha do contador usa `fillMaxWidth` com
  `SpaceBetween`, que leva o botão à borda da tela.

### Trincas deitado: cartas enormes, contador, tempo e "Desistir" fora da tela

![[T36 trincas tablet paisagem.png|400]]
![[T36 trincas tablet retrato.png|250]]

- **Reprodução:** tablet deitado; abrir *Trincas*.
- **Esperado:** as 9 cartas, "Trincas: 0 / 4", "Tempo" e "Desistir"
  visíveis ao mesmo tempo, como no tablet em pé (segunda foto, que está
  certa).
- **Obtido:** as cartas ocupam a largura toda e passam da altura da tela;
  a terceira coluna sai pela direita, a linha do contador e do tempo
  some, e "Desistir" fica abaixo da dobra. Como o jogo tem tempo, o
  jogador perde de vista o relógio.
- **Causa:** `TriosScreen` dá às cartas largura por peso
  (`weight(1f).aspectRatio(1.4)`) dentro de um `verticalScroll`: a altura
  das cartas segue a largura da tela, sem limite pela altura.

### Mesmo padrão nos outros jogos (auditoria do código)

Não visto ainda no aparelho, mas com a mesma causa: tamanho fixo em dp ou
rolagem no lugar de ajuste ao espaço, e linhas de controles com
`fillMaxWidth`.

| Jogo | O que há no código | Risco em tablet |
|------|--------------------|-----------------|
| Dual N-Back | `BOARD_WIDTH = 300` dp fixo, rolagem | tabuleiro pequeno |
| Jogo do 24 | cartas 68 × 88 dp fixas, rolagem | cartas pequenas |
| Nim | palitos 20 × 40 dp fixos, rolagem | pequeno |
| Blitz binário, Span de dígitos, Senha oculta | teclas de 48–52 dp fixas, rolagem | teclado pequeno; cabe |
| Jogos com `GridBoard` (Apaga-luzes, Lâmpadas, Deslizante, Somas, Nonograma, Quadrado latino, Gaiolas, Pontes, Padrão visual, Pares, Chimpanzé, Robôs) | casa ajustada a largura e altura | só a linha de controles na borda |

## Spec

Decisão nova de arquitetura, a escrever no passo de spec:
`ADR-T36-1 Match content fits the window` (faz `amends` do
[[ADR-T05-1 Grid coordinates and board sizing]]). Proposta, a confirmar
com o dono antes de implementar:

- **A área do jogo é uma coluna centrada.** O `MatchScreen` centraliza o
  conteúdo do jogo na horizontal. Os controles de cada jogo (contador,
  tempo, "Desistir") ficam na largura do tabuleiro, não na da tela.
- **O tabuleiro se ajusta ao espaço que sobra.** Depois do cabeçalho e
  dos controles, o tabuleiro (grade, cartas, palitos) cresce até o menor
  limite entre largura e altura, como o `GridBoard` já faz. Nada de
  tamanho fixo em dp para o tabuleiro.
- **Rolar só quando não cabe com casa tocável.** Se, para caber, a casa
  ficasse menor que o mínimo de toque (40 dp; ex.: campo minado 16 × 30
  num celular), o tabuleiro mantém o mínimo e rola, e os controles ficam
  fixos fora da rolagem.
- **Teclados** (dígitos, binário, 24) podem crescer até um teto (ex.:
  teclas de no máximo 72 dp) e ficam centrados; não precisam ocupar a
  tela toda.
- **Sem layout próprio de paisagem**: em tablet deitado é a mesma coluna,
  só que limitada pela altura. Cabeçalho ao lado do tabuleiro fica fora
  do escopo.

### Configurações de teste

Robolectric com `@Config(qualifiers = …)`:

- **Celular em pé:** `w360dp-h640dp-port`
- **Tablet em pé:** `sw800dp-w800dp-h1280dp-port`
- **Tablet deitado:** `sw800dp-w1280dp-h800dp-land`

Um helper de teste compartilhado
(`app/src/test/.../ui/layout/LayoutAssertions.kt`) mede os nós pelo
`boundsInRoot` e falha com o nome do nó e as medidas.

### Critérios

- **AC-1** — Regressão do campo minado: em tablet em pé e deitado, 9 × 9,
  o tabuleiro ocupa pelo menos 80 % da dimensão que o limita (largura em
  pé, altura livre deitado), e o "Desistir" fica dentro da faixa
  horizontal do tabuleiro. Commitado vermelho antes da correção.
  *Testes:* `T36MinesTabletBoardRegressionTest > portrait tablet board fills the width`,
  `T36MinesTabletBoardRegressionTest > landscape tablet board fills the height`,
  `T36MinesTabletBoardRegressionTest > give up sits beside the board`.
- **AC-2** — Regressão das trincas: em tablet deitado, as 9 cartas, o
  contador, o tempo e o "Desistir" estão inteiros dentro da janela, sem
  rolar. Commitado vermelho antes da correção.
  *Teste:* `T36TriosLandscapeRegressionTest > landscape tablet shows every card and control`.
- **AC-3** — Campo minado em celular: 9 × 9 cabe sem rolar; 16 × 30 rola
  com casas de pelo menos 40 dp, e o contador e o "Desistir" continuam
  visíveis depois de rolar até o fim.
  *Testes:* `MinesLayoutTest > small board fits a phone`,
  `MinesLayoutTest > largest board scrolls with touchable cells`.
- **AC-4** — Auditoria: para cada jogo instalado (`installedGames`), no
  nível 1 e nas opções padrão, nas três configurações: todo nó com
  clique, o contador e o tempo (quando houver) estão inteiros na janela;
  e o conteúdo do jogo está centrado (margens esquerda e direita iguais,
  ± 1 dp). Um teste parametrizado por jogo e configuração.
  *Teste:* `MatchLayoutAuditTest > every game fits <configuração>`.
- **AC-5** — Uso do espaço: nos jogos de tabuleiro (os de `GridBoard`,
  campo minado, trincas, N-Back, 24, Nim), em tablet, o tabuleiro ocupa
  pelo menos 70 % da dimensão que o limita.
  *Teste:* `MatchLayoutAuditTest > boards use the tablet space`.
- **AC-6** — Celular em pé sem regressão: os testes de tela existentes
  continuam verdes, sem mudar expectativas (AGENTS.md: nunca enfraquecer
  um teste).
  *Testes:* suíte `app` atual.

## Out of scope

- Layout de paisagem com cabeçalho ao lado do tabuleiro.
- O botão de ajuda (pedido em 2026-12-10, adiado pelo dono; ganha nota
  própria).
- Celular deitado (travado em retrato pela T35).

## Files owned

- `app/src/main/kotlin/dev/game/app/ui/match/MatchScreen.kt`
- `app/src/main/kotlin/dev/game/app/ui/grid/GridBoard.kt`
- `app/src/main/kotlin/dev/game/app/ui/games/*/*Screen.kt` e
  `*View.kt`/`*Card.kt` dos jogos (só layout: tamanho, rolagem,
  alinhamento)
- `app/src/main/kotlin/dev/game/app/ui/digits/DigitPad.kt`
- `app/src/test/kotlin/dev/game/app/ui/layout/LayoutAssertions.kt`
- `app/src/test/kotlin/dev/game/app/ui/layout/MatchLayoutAuditTest.kt`
- `app/src/test/kotlin/dev/game/app/ui/games/minesweeper/MinesLayoutTest.kt`
- `app/src/test/kotlin/dev/game/app/regressions/T36MinesTabletBoardRegressionTest.kt`
- `app/src/test/kotlin/dev/game/app/regressions/T36TriosLandscapeRegressionTest.kt`
- `docs/decisions/ADR-T36-1 Match content fits the window.md`
- `docs/attachments/T36 *.png`
- `docs/Home.md`

## Subtasks (one commit each)

- [ ] spec — `docs(T36): specify tablet layout acceptance criteria`
- [ ] tests — `test(T36): add regression tests for tablet layout`
- [ ] models — pulado se não houver tipo novo (helper de layout entra no
      comportamento)
- [ ] behaviour — `fix(T36): fit match content to the window`
- [ ] quality — `chore(T36): pass lint and format`
- [ ] docs — `docs(T36): record tablet layout log`

Sugestão: por ser grande, os commits de comportamento podem sair um por
grupo (campo minado, trincas, coluna do `MatchScreen`, demais jogos),
todos `fix(T36)`.

## Log

- **2026-12-11.** Nota criada a partir das fotos do dono (tablet,
  campo minado em pé e deitado, trincas deitado; trincas em pé como
  referência do certo). Decisões do *Spec* são proposta; confirmar com o
  dono no passo de spec.
- Ao final, instalar no tablet (`installDebug`) e conferir os dois jogos
  das fotos nas duas orientações.
