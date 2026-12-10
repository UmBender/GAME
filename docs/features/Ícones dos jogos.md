---
title: Ícones dos jogos
task: "[[T21 Ícones dos jogos]]"
adrs: ["[[ADR-T21-1 Every game has its own icon]]"]
tutorial:
shortcuts: []
tags: [feature]
---

# Ícones dos jogos

## What it does

Cada jogo tem um ícone próprio: um desenho branco que mostra a mecânica do
jogo, sobre uma cor só dele. O ícone aparece ao lado do nome no cartão da
Home, no topo da partida e no topo do resultado, para reconhecer o jogo de
relance.

## How to use

| Action | Shortcut / gesture |
|--------|--------------------|
| Achar um jogo na Home | procurar pela cor e pelo desenho do ícone |

## How it works

- O ícone é o parâmetro obrigatório `icon` do `PlayableGame`
  (`app/src/main/kotlin/dev/game/app/ui/match/PlayableGame.kt`); o
  composable `GameIcon` (`app/src/main/kotlin/dev/game/app/ui/icon/`) o
  desenha nas três telas.
- Os desenhos são vetores em `app/src/main/res/drawable/ic_game_<id>.xml`.
- O `GameIconsTest` garante que não há dois iguais (recurso, cor e
  desenho) e que o branco tem contraste com o fundo.
- Regra para jogos novos: [[ADR-T21-1 Every game has its own icon]].

## Limits

- O ícone do app no launcher não muda.
- Sem animação; as cores são as mesmas no tema claro e no escuro.
