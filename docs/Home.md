---
tags: [moc]
---

# GAME — Home

App Android de uso pessoal com jogos curtos de pensamento lógico-matemático
e memória. Partidas geradas por código, com seed reproduzível, relógio
injetável e dificuldade que acompanha o desempenho.

## Mapa

| Área | Entrada |
|------|---------|
| O que construir | `tasks/` |
| Por que é assim | `decisions/` |
| Como é construído | `architecture/` |
| Ideias para decidir | `proposals/` |
| O que o app faz | `features/` |
| Modelos de nota | `templates/` |

## Tasks

Primeira leva decidida em [[Primeira leva de jogos]] (5 de memória, 5 de
lógica, escolhidos pelo menor custo de implementação). Segunda leva em
[[Segunda leva de jogos]] (12 jogos, T23–T34, depois da T22 de opções).

| Id | Título | Onda | Depende de | Status |
|----|--------|------|------------|--------|
| T01 | [[T01 Fundação do projeto Android]] | 0 | — | done |
| T02 | [[T02 Catálogo de jogos e partida comum]] | 1 | T01 | done |
| T03 | [[T03 Progressão de nível e histórico]] | 2 | T02 | done |
| T04 | [[T04 Fases de exibição e recordação]] | 2 | T02 | done |
| T05 | [[T05 Grade e tabuleiro comum]] | 2 | T02 | done |
| T06 | [[T06 Span de dígitos]] (memória) | 3 | T03, T04 | done |
| T07 | [[T07 Teste do chimpanzé]] (memória) | 3 | T03, T04, T05 | done |
| T08 | [[T08 Padrão visual]] (memória) | 3 | T03, T04, T05 | done |
| T09 | [[T09 Dual N-Back]] (memória) | 3 | T03, T04, T05 | done |
| T10 | [[T10 Senha oculta]] (memória) | 3 | T03 | done |
| T11 | [[T11 Apaga-luzes]] (lógica) | 3 | T03, T05 | done |
| T12 | [[T12 Deslizante]] (lógica) | 3 | T03, T05 | done |
| T13 | [[T13 Somas de linha e coluna]] (lógica) | 3 | T03, T05 | done |
| T14 | [[T14 Nim contra o app]] (lógica) | 3 | T03 | done |
| T15 | [[T15 Blitz binário]] (lógica) | 3 | T03 | done |
| T16 | [[T16 Batch de tasks sem acompanhamento]] (ferramenta) | 0 | T01 | done |
| T17 | [[T17 Memória do Gradle medida]] (ferramenta) | 0 | T01, T16 | done |
| T18 | [[T18 Ensaio do batch]] (ensaio) | 0 | T01, T16 | done |
| T19 | [[T19 Dependências em wikilink no batch]] (correção) | 0 | T16 | done |
| T20 | [[T20 Teste do runner herda BATCH_ROOT]] (correção) | 0 | T16 | done |
| T21 | [[T21 Ícones dos jogos]] (feature) | 3 | T06, T07, T10, T11, T12, T14, T15 | done |
| T22 | [[T22 Opções de partida]] (feature) | 4 | T08, T09, T13 | done |
| T23 | [[T23 Jogo do 24]] (lógica) | 4 | T22 | done |
| T24 | [[T24 Nonograma]] (lógica) | 4 | T22 | done |
| T25 | [[T25 Quadrado latino com blocos]] (lógica) | 4 | T22 | done |
| T26 | [[T26 Gaiolas aritméticas]] (lógica) | 4 | T22, T25 | done |
| T27 | [[T27 Trincas]] (lógica) | 4 | T22 | done |
| T28 | [[T28 Pontes]] (lógica) | 4 | T22 | done |
| T29 | [[T29 Robôs deslizantes]] (lógica) | 4 | T22 | done |
| T30 | [[T30 Lâmpadas]] (lógica) | 4 | T22 | done |
| T31 | [[T31 Pares ocultos]] (memória) | 4 | T22 | done |
| T32 | [[T32 Sequência transformada]] (memória) | 4 | T22 | review |
| T33 | [[T33 Rainha no canto]] (lógica) | 4 | T22 | review |
| T34 | [[T34 Campo minado sem chute]] (lógica) | 4 | T22 | done |
| T35 | [[T35 Rotação não perde a partida]] (correção) | 4 | T02 | done |
| T36 | [[T36 Layout dos jogos em tablet]] (correção) | 4 | T35 | ready |
| T37 | [[T37 N-back aritmético]] (memória) | 5 | T09, T22 | ready |
| T38 | [[T38 Campo minado relâmpago]] (memória) | 5 | T04, T05, T22 | review |
| T39 | [[T39 Labirinto invisível]] (memória) | 5 | T04, T05, T22 | review |
| T40 | [[T40 Jarras às cegas]] (memória) | 5 | T22 | review |
| T41 | [[T41 Passeio do cavalo]] (lógica) | 5 | T05, T22 | ready |
| T42 | [[T42 Desigualdades]] (lógica) | 5 | T22, T25 | review |
| T43 | [[T43 Arranha-céus]] (lógica) | 5 | T22, T25 | review |
| T44 | [[T44 Barracas e árvores]] (lógica) | 5 | T05, T22 | review |
| T45 | [[T45 Retângulos de área]] (lógica) | 5 | T05, T22 | review |

Ordem de implementação, com a justificativa de cada posição:
[[Primeira leva de jogos#Ordem de implementação]]. Resumo da onda 3: T10,
T15, T06, T14, T11, T07, T12, T13, T08, T09. Toda task de
jogo mexe no registro de jogos (`GameRegistry`): integrar uma de cada vez
na `main`.

## Decisões de fundação

- [[ADR-0001 Native Android app in Kotlin and Jetpack Compose]]
- [[ADR-0002 Pure core module and Android app module]]

## Decisões das tasks

- [[ADR-T01-1 Toolchain versions and test wiring]]
- [[ADR-T01-2 Compile against SDK 37]] (emenda o ADR-0001)
- [[ADR-T02-1 Game contract and match flow]]
- [[ADR-T03-1 Progress stored as a versioned JSON file]]
- [[ADR-T03-2 Level rules and progress wiring]] (emenda o ADR-T02-1)
- [[ADR-T04-1 Flash phases driven by the injected clock]]
- [[ADR-T05-1 Grid coordinates and board sizing]]
- [[ADR-T07-1 Chimp test starts on the one and stands upright]]
- [[ADR-T10-1 Games reveal text on the result screen]] (emenda o ADR-T02-1)
- [[ADR-T11-1 Giving up is a game action that loses]]
- [[ADR-T14-1 Opponent replies are actions after a clock pause]]
- [[ADR-T15-1 Timed games read the match clock]] (emenda o ADR-T02-1)
- [[ADR-T16-1 Unattended batch runner ported from popis]]
- [[ADR-T16-2 Gradle and Android inside the batch sandbox]]
- [[ADR-T17-1 Minimal Gradle memory and CPU]] (emenda o ADR-T16-1)
- [[ADR-T21-1 Every game has its own icon]] (emenda o ADR-T02-1)

## Convenções do vault

- Links são wikilinks do Obsidian (`[[Nota]]`); toda nota tem frontmatter YAML.
- Decisões são **append-only**: uma decisão revista ganha um ADR novo que a substitui.
- A nota da task é a fonte da verdade do status dela.
