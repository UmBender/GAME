---
title: Primeira leva de jogos
task: "[[T02 Catálogo de jogos e partida comum]]"
date: 2026-12-08
status: decided
tags: [proposal]
---

# Primeira leva de jogos

O dono pediu 5 jogos de cada catálogo, priorizando os mais rápidos de
implementar:

- `cat_logo_de_jogos_de_mem_ria_e_l_gica_matem_tica.md` (memória, **M**)
- `cat_logo_mestre_de_jogos_l_gico_matem_ticos.md` (lógico-matemático, **L**)

## Limits every idea is measured against

- Só entram candidatos com complexidade **Trivial** ou **Muito Baixa/Baixa**
  no catálogo; o resto (motores de xadrez, IA de cartas, Mahjong, gráficos
  3D) fica fora desta leva.
- Jogo que aparece nos dois catálogos (Dual N-Back, Mastermind, Passeio do
  Cavalo) conta para um só.
- Tudo em `:core` puro, com seed (ADR-0002). Nada de áudio, rede ou física.
- Nome no app é genérico (ex.: "Senha oculta", não "Mastermind"): o app
  implementa a mecânica, não copia marca, arte ou fases de um produto.

## How the ideas are scored

- **Value** 1–5: quanto treina lógica/memória sem repetir outro jogo da leva.
- **Cost** = size (S 1, M 2, L 4) + risk (low 0, medium 1, high 2).
  Size M = precisa de entrada ou desenho novo além de grade e teclado
  numérico (cartas, expressões, animação, tempo real).
- **Score** = value ÷ cost. Empates: o que mais reaproveita a infraestrutura
  comum (T04 fases de exibição, T05 grade).

## Ranking

### Memória (M)

| # | Idea | Value | Size | Risk | Cost | Score | Verdict |
|---|------|-------|------|------|------|-------|---------|
| M1 | Senha oculta (Mastermind sem histórico) | 5 | S | low | 1 | 5.00 | accepted |
| M2 | Dual N-Back (posição + dígito) | 5 | S | low | 1 | 5.00 | accepted |
| M3 | Span de dígitos (direto e inverso) | 4 | S | low | 1 | 4.00 | accepted |
| M4 | Teste do chimpanzé | 4 | S | low | 1 | 4.00 | accepted |
| M5 | Padrão visual | 4 | S | low | 1 | 4.00 | accepted |
| M6 | Matriz de Corsi | 3 | S | low | 1 | 3.00 | later |
| M7 | Jogo de Kim | 3 | S | low | 1 | 3.00 | later |
| M8 | Sequência de cores (Simon) e variante modular | 3 | S | low | 1 | 3.00 | later |
| M9 | Tabela de Schulte dinâmica | 3 | S | low | 1 | 3.00 | later |
| M10 | Passeio do cavalo invisível | 3 | S | low | 1 | 3.00 | later |
| M11 | Pares ocultos (Concentration) | 3 | S | low | 1 | 3.00 | later |
| M12 | Baralho mental (Speed Cards) | 3 | S | low | 1 | 3.00 | later |
| M13 | Segunda aparição (Déjà Vu) | 3 | S | low | 1 | 3.00 | later |
| M14 | Arithmetic N-Back | 4 | S | medium | 2 | 2.00 | later |
| M15 | Grade de trocas em movimento | 4 | M | low | 2 | 2.00 | later |
| M16 | Carta faltante em F₃⁴ (Blind Set) | 4 | M | low | 2 | 2.00 | later |
| M17 | Baldes às cegas | 4 | S | medium | 2 | 2.00 | later |
| M18 | Contagem Hi-Lo | 2 | S | low | 1 | 2.00 | later |
| M19 | Cobra invisível | 3 | M | low | 2 | 1.50 | later |

### Lógico-matemático (L)

| # | Idea | Value | Size | Risk | Cost | Score | Verdict |
|---|------|-------|------|------|------|-------|---------|
| L1 | Apaga-luzes (Lights Out) | 4 | S | low | 1 | 4.00 | accepted |
| L2 | Somas de linha e coluna (Rullo) | 4 | S | low | 1 | 4.00 | accepted |
| L3 | Nim contra o app | 4 | S | low | 1 | 4.00 | accepted |
| L4 | Blitz binário | 4 | S | low | 1 | 4.00 | accepted |
| L5 | Deslizante (15-puzzle) | 3 | S | low | 1 | 3.00 | accepted |
| L6 | Passeio do cavalo | 3 | S | low | 1 | 3.00 | later |
| L7 | Quadrados mágicos | 3 | S | low | 1 | 3.00 | later |
| L8 | Jogo do 24 | 5 | M | low | 2 | 2.50 | later |
| L9 | Caminho numerado (Hidato) | 4 | M | low | 2 | 2.00 | later |
| L10 | Trincas em F₃⁴ (SET) | 4 | M | low | 2 | 2.00 | later |
| L11 | Fatiador de primos | 4 | M | low | 2 | 2.00 | later |

## Recommended short list

**Memória:** M1, M2, M3, M4, M5. Cobrem quatro das cinco categorias do
catálogo (fila/atualização, espacial, dedução oculta, chunking), e M3–M5
compartilham as fases memorizar → recordar (T04).

**Lógico-matemático:** L1–L5. Todos geram fases por construção (sem banco
pré-computado e sem busca de solução única): embaralhar a partir do estado
resolvido (L1, L5), extrair as pistas de um gabarito (L2), XOR das pilhas
(L3) e sorteio de operandos (L4). L5 ganhou o empate com L6/L7 por reusar a
grade (T05) e treinar paridade de permutação.

## Ordem de implementação

Na tabela, os 10 escolhidos empatam em custo (tamanho S, risco baixo,
custo 1). A ordem abaixo desempata do mais barato ao mais caro por dois
critérios que a tabela não mostra. A sequência alterna memória e lógica.

1. **Dependências:** jogos que só precisam da T03 vêm antes dos que também
   precisam da T04 (fases de exibição) e/ou da T05 (grade).
2. **Diferenças dentro do tamanho S:** entrada, temporização e verificador.

| Ordem | Task | Depende de | Por que nesta posição |
|-------|------|------------|-----------------------|
| 1 | T10 Senha oculta | T03 | Só a T03; regra de retorno simples, sem relógio nem grade |
| 2 | T15 Blitz binário | T03 | Só a T03; teclado e aceite automático, como o Zetamac do popis |
| 3 | T06 Span de dígitos | T03, T04 | Primeiro uso da T04; só teclado numérico |
| 4 | T14 Nim contra o app | T03 | Só a T03, mas tem estratégia do app e resposta com pausa pelo relógio |
| 5 | T11 Apaga-luzes | T03, T05 | Primeiro uso da T05; regra XOR local, sem derrota |
| 6 | T07 Teste do chimpanzé | T03, T04, T05 | Junta a T04 e a T05; memorizar termina no primeiro toque |
| 7 | T12 Deslizante | T03, T05 | Deslizar a fileira inteira e o invariante de paridade |
| 8 | T13 Somas de linha e coluna | T03, T05 | O verificador aceita soluções diferentes do gabarito; somas nas bordas |
| 9 | T08 Padrão visual | T03, T04, T05 | Gerador com padrões simétricos, edição da grade e confirmação |
| 10 | T09 Dual N-Back | T03, T04, T05 | Ritmo pelo relógio, dois canais, pontuação por canal e escada própria; o mais caro |

As ondas 1 e 2 vêm antes: T02, depois T03, T04 e T05 (podem ser feitas em
qualquer ordem entre si, todas dependem só da T02). Ordem sugerida na onda
2: T03 (destrava T10, T15 e T14), T04, T05.

## Decisions for the owner

- Trocar algum escolhido por um `later` (ex.: o Jogo do 24 vale mais, mas
  custa o dobro por causa da entrada de expressões).
- Dual N-Back sem áudio: o segundo canal é um dígito na tela. Áudio por TTS
  fica para depois.

## Ideas

Ficha de cada escolhido: nas notas das tasks T06–T15.
