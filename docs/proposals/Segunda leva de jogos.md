---
title: Segunda leva de jogos
task: "[[T02 Catálogo de jogos e partida comum]]"
date: 2026-12-10
status: decided
tags: [proposal]
---

# Segunda leva de jogos

O dono pediu mais jogos para o app. A primeira leva
([[Primeira leva de jogos]]) tem 7 jogos `done` (T06, T07, T10, T11, T12,
T14, T15) e 3 ainda `ready` (T08, T09, T13). Esta nota ranqueia os
candidatos seguintes: os `later` da primeira leva e jogos novos dos dois
catálogos (`cat_logo_*.md` na raiz). Também traz as duas peças de
infraestrutura que o dono pediu (I1, I2). O dono escolhe o que vira task.

## Decisões do dono já tomadas (2026-12-10)

1. **Ganhar nunca depende de sorte.** Em toda partida existe uma sequência
   de jogadas que garante a vitória para quem joga certo. Várias soluções
   são aceitas: o verificador confere as regras, não um gabarito. O que
   não pode existir é um passo em que o jogador precisa escolher sem
   informação e pode perder por isso (ex.: o chute do campo minado
   clássico). Nos jogos com informação oculta, o gerador prova a garantia
   com um resolvedor (I2).
2. **Jogos de sorte por natureza** (ex.: Mahjong, vinte-e-um) não são
   proibidos. Se entrarem, ficam num tópico próprio, fora de Memória e
   Lógica (ver *Sorte e probabilidade*).
3. **Opções de partida** (I1). Onde aumentar o tabuleiro só alonga a
   sessão, o tamanho e a duração viram configuração do jogador, separada
   do nível.
4. **Histórico e recordes separados por configuração**, com um nível só por
   jogo.
5. **Jogos já prontos:** onde a opção faz sentido, ela fica visível. Onde
   há dúvida, o parâmetro vira uma opção **oculta**, que segue a tabela de
   níveis. Torná-la visível depois é mudar uma linha. Isso deixa os jogos
   seguirem sem esperar essa decisão. Virou a
   [[T22 Opções de partida]].

## Limits every idea is measured against

- `:core` puro com seed (ADR-0002), sem áudio, rede, física nem IA de
  busca pesada (xadrez, Go, MCTS).
- Nome genérico no app: o app implementa a mecânica, não copia marca, arte
  ou fases de um produto.
- Ganhar sem sorte (decisão 1).
- Opções mudam o tamanho e a duração da sessão, nunca o que o nível mede
  (decisão 3).
- Cada jogo novo precisa de um ícone próprio (ADR-T21-1), com cor e
  desenho escolhidos no spec.
- Não repetir a mecânica de um jogo que já existe.

## How the ideas are scored

- **Value** 1–5: quanto treina lógica/memória sem repetir outro jogo do app.
- **Cost** = size (S 1, M 2, L 4) + risk (low 0, medium 1, high 2).
  Size S = cabe na infraestrutura que já existe: grade (T05), fases de
  exibição (T04), teclado numérico, bordas com pistas (T13). Size M =
  precisa de entrada, desenho ou gerador novo.
- **Score** = value ÷ cost. Empates: o que mais reaproveita código pronto.
- **Opções**: ✓ quando o jogo tem opção visível (I1).

## Ranking

O dono preenche *Verdict* com `accepted`, `later` ou `rejected`.

### Infraestrutura

| # | Peça | Size | Risk | Necessária para | Verdict |
|---|------|------|------|-----------------|---------|
| I1 | Opções de partida → [[T22 Opções de partida]] | M | low | todo jogo com ✓ | accepted |
| I2 | Garantia de vitória sem sorte → dentro da T34 | M | medium | N9, N16 | accepted (T34) |

### Jogos

| # | Jogo | Cat. | Value | Size | Risk | Cost | Score | Opções | Depende de | Verdict |
|---|------|------|-------|------|------|------|-------|--------|------------|---------|
| 1 | N1 Fatoração rápida | L | 4 | S | low | 1 | 4.00 | ✓ | I1 | later |
| 2 | N26 Rainha no canto contra o app | L | 4 | S | low | 1 | 4.00 |  | — | accepted (T33) |
| 3 | N3 N-back aritmético | M | 4 | S | low | 1 | 4.00 |  | T09 | accepted (T37) |
| 4 | N4 Matriz de Corsi | M | 3 | S | low | 1 | 3.00 |  | — | pending |
| 5 | N5 Pares ocultos com espiada | M | 3 | S | low | 1 | 3.00 |  | — | accepted (T31) |
| 6 | N6 Quadrado mágico | L | 3 | S | low | 1 | 3.00 | ✓ | I1 | pending |
| 7 | N7 Passeio do cavalo | L | 3 | S | low | 1 | 3.00 | ✓ | I1 | accepted (T41) |
| 8 | N8 Segunda aparição | M | 3 | S | low | 1 | 3.00 | ✓ | I1 | pending |
| 9 | N28 Tabela de números embaralhada | M | 3 | S | low | 1 | 3.00 | ✓ | I1 | pending |
| 10 | N29 Objeto sumido | M | 3 | S | low | 1 | 3.00 |  | — | pending |
| 11 | N30 Sequência transformada | M | 3 | S | low | 1 | 3.00 |  | — | accepted (T32) |
| 12 | N31 Campo minado relâmpago | M | 3 | S | low | 1 | 3.00 | ✓ | I1 | accepted (T38) |
| 13 | N10 Jogo do 24 | L | 5 | M | low | 2 | 2.50 | ✓ | I1 | accepted (T23) |
| 14 | N11 Desigualdades | L | 4 | M | low | 2 | 2.00 | ✓ | I1 | accepted (T42) |
| 15 | N18 Gaiolas aritméticas | L | 5 | M | low | 2 | 2.50 | ✓ | I1, N11 | accepted (T26) |
| 16 | N12 Arranha-céus | L | 4 | M | low | 2 | 2.00 | ✓ | I1, N11 | accepted (T43) |
| 17 | N27 Quadrado latino com blocos | L | 4 | M | low | 2 | 2.00 | ✓ | I1, N11 | accepted (T25) |
| 18 | N2 Nonograma | L | 4 | M | low | 2 | 2.00 | ✓ | I1 | accepted (T24) |
| 19 | N20 Lâmpadas | L | 4 | M | low | 2 | 2.00 | ✓ | I1 | accepted (T30) |
| 20 | N21 Barracas e árvores | L | 4 | M | low | 2 | 2.00 | ✓ | I1 | accepted (T44) |
| 21 | N22 Frota oculta | L | 4 | M | low | 2 | 2.00 | ✓ | I1 | pending |
| 22 | N13 Caminho numerado | L | 4 | M | low | 2 | 2.00 | ✓ | I1 | pending |
| 23 | N15 Retângulos de área | L | 4 | M | low | 2 | 2.00 | ✓ | I1 | accepted (T45) |
| 24 | N24 Pontes | L | 4 | M | low | 2 | 2.00 | ✓ | I1 | accepted (T28) |
| 25 | N14 Trincas de cartas (F₃⁴) | L | 4 | M | low | 2 | 2.00 | ✓ | I1 | accepted (T27) |
| 26 | N25 Robôs deslizantes | L | 4 | M | low | 2 | 2.00 |  | — | accepted (T29) |
| 27 | N32 Labirinto invisível | M | 4 | M | low | 2 | 2.00 | ✓ | I1 | accepted (T39) |
| 28 | N33 Jarras às cegas | M | 4 | M | low | 2 | 2.00 |  | — | accepted (T40) |
| 29 | N23 Rede girada | L | 3 | M | low | 2 | 1.50 | ✓ | I1 | pending |
| 30 | N9 Campo minado sem chute | L | 4 | M | medium | 3 | 1.33 | ✓ | I1, I2 | accepted (T34) |
| 31 | N16 Caixa-preta de raios | L | 4 | M | medium | 3 | 1.33 | ✓ | I1, I2 | pending |
| 32 | N19 Somas cruzadas | L | 4 | M | medium | 3 | 1.33 | ✓ | I1 | pending |
| 33 | N17 Alvo com seis números | L | 4 | M | medium | 3 | 1.33 |  | N10 | pending |

As linhas estão em ordem de prioridade, não só de score: um jogo que
destrava outros sobe (N11 vem antes do N12, do N18 e do N27).

## Decided (2026-12-10)

O dono aceitou 12 jogos, que viraram as tasks T23–T34, todas depois da
T22. A I2 nasce dentro da T34 (Campo minado sem chute). A Fatoração
rápida ficou `later` (já existe um site que faz isso). Os outros
candidatos continuam `pending` para uma próxima leva.

## Decided (2026-12-14)

O dono aceitou mais 9 jogos equilibrados entre Memória e Lógica (onda 5):
T37 (N3), T38 (N31), T39 (N32), T40 (N33), T41 (N7), T42 (N11),
T43 (N12), T44 (N21) e T45 (N15). Os demais seguem `pending`.

## Recommended short list (antes da decisão)

1. **T22 Opções de partida**: já escrita como task. Vem depois de T08, T09
   e T13, para migrar os dez jogos de uma vez.
2. **N1 Fatoração rápida**: mesmo formato do Blitz binário. É o primeiro
   jogo novo com opção visível (duração).
3. **N26 Rainha no canto contra o app**: o app joga certo sem busca,
   porque a estratégia é uma fórmula fechada. Complementa o Nim.
4. **N4 Matriz de Corsi**: o jogo de memória mais barato.
5. **N10 Jogo do 24**: o de maior valor.

Depois: N11 Desigualdades (abre a família do quadrado latino), N2
Nonograma e o par I2 + N9 Campo minado sem chute.

## Decisions for the owner

- **Quantos e quais jogos viram tasks agora?** Sugestão: os quatro jogos da
  lista acima, como T23–T26, para o próximo batch.
- **Tópico de sorte e probabilidade:** criar a categoria agora ou só quando
  o primeiro jogo dela for aceito? Sugestão: só quando o primeiro for
  aceito, porque é uma mudança no `Category` que pede ADR.

## Sorte e probabilidade (tópico próprio, decisão 2)

Jogos em que a sorte faz parte da natureza do jogo. Para continuarem
treinando raciocínio, a pontuação mede a **qualidade da decisão**, não o
resultado da mão: o app compara cada jogada com a melhor jogada
esperada.

| # | Jogo | Value | Size | Risk | Nota |
|---|------|-------|------|------|------|
| P1 | Vinte-e-um com contagem | 4 | M | low | Cada decisão (pedir, parar, dobrar) é comparada com a estratégia básica ajustada pela contagem corrente. Treina probabilidade e memória (contagem Hi-Lo, M18 da primeira leva). |
| P2 | Paciência de pares de pedras | 3 | M | medium | Remover pares de pedras livres de uma pilha em camadas. Desenho próprio, sem a arte tradicional. Dá para gerar só pilhas resolvíveis, montando a pilha de trás para frente, e aí a partida sai do tópico de sorte. |
| P3 | Mahjong de quatro jogadores | 3 | L | high | Precisa de três oponentes com IA e de regras de pontuação longas. Fica fora até haver um ADR de IA de oponentes. |

## Ideas

## Infraestrutura

### I1 Opções de partida

Especificada em [[T22 Opções de partida]].

- **Problem** — Em vários jogos o tamanho só muda a duração da sessão, não
  a dificuldade. Hoje tudo isso é nível.
- **In use** — A tela do jogo ganha um botão "Opções" antes de começar,
  com escolhas discretas (ex.: lado 3 a 7; rodada de 1, 2 ou 3 min). O app
  lembra a última escolha de cada jogo.
- **Opção visível ou oculta** — Todo parâmetro de tamanho e duração é uma
  opção com um valor por nível. A opção visível usa a escolha do jogador. A
  oculta usa o valor do nível, como hoje, e não aparece na tela. Trocar de
  oculta para visível é mudar uma linha.
- **Size** — M. **Risk** — low.

### I2 Garantia de vitória sem sorte

- **Problem** — Garantir a decisão 1 nos jogos com informação oculta, onde
  um passo sem informação suficiente pode fazer perder.
- **Onde vale** — N9 Campo minado e N16 Caixa-preta. Nos quebra-cabeças de
  informação completa a garantia sai de graça: o gerador parte de um
  gabarito (então existe solução) e o verificador confere as regras
  (então qualquer solução vale).
- **Como** — O jogo tem um resolvedor que só aplica regras lógicas, sem
  tentativa e erro. O gerador só entrega uma fase que esse resolvedor
  termina. Se ele empaca, o gerador sorteia de novo.
- **Testes** — O teste de propriedade do gerador ganha um quarto item: o
  resolvedor termina a fase sem chute.
- **Size** — M, junto com o N9. **Risk** — medium: campos grandes e densos
  podem pedir muitas tentativas de geração, e o orçamento de tempo entra no
  ADR.

## Aritmética e números

### N1 Fatoração rápida

- **Value** — 4. Divisibilidade e primos sob tempo.
- **In use** — O app mostra um número composto. O jogador toca os primos
  (2, 3, 5, 7, 11, 13…) que o dividem, com repetição, até o produto fechar.
- **Opções** — Duração da rodada.
- **Size** — S. Gerador: produto de primos sorteados. Verificador: o
  multiconjunto dos fatores, em qualquer ordem.
- **Risk** — low.

### N10 Jogo do 24

- **Value** — 5. Busca em árvore de expressões.
- **In use** — O jogador toca número, operador, número. O resultado vira
  uma carta nova, até sobrar uma. Há um botão para desfazer.
- **Opções** — Rodadas por partida.
- **Size** — M. A entrada passo a passo é nova. O gerador confirma por
  força bruta que há solução, e a aritmética usa frações exatas.
- **Risk** — low.

### N17 Alvo com seis números

- **Value** — 4. Chegar o mais perto de um alvo entre 101 e 999 com seis
  números.
- **Size** — M, mais barato depois do N10.
- **Risk** — medium: a pontuação precisa do melhor resultado possível, que
  exige uma busca maior.

### N6 Quadrado mágico

- **Value** — 3. Somas iguais em linhas, colunas e diagonais.
- **In use** — Uma grade com algumas casas dadas. O jogador completa com o
  teclado numérico.
- **Opções** — Ordem 3×3 / 4×4.
- **Size** — S. O verificador confere as somas.
- **Risk** — low.

### N26 Rainha no canto contra o app

- **Value** — 4. Teoria de jogos combinatórios com outra estrutura que não
  a do Nim: as posições perdedoras seguem a razão áurea.
- **In use** — Uma peça num tabuleiro, que cada um move para a esquerda,
  para baixo ou na diagonal, quantas casas quiser. Quem chega ao canto
  vence. O app joga perfeito e sempre deixa uma posição vencedora para o
  jogador (como o Nim, que começa com XOR diferente de zero).
- **Size** — S. A estratégia é uma fórmula fechada, sem busca.
- **Risk** — low.

## Quadrados latinos (família, depois do N11)

### N11 Desigualdades

- **Value** — 4. Ordem parcial e transitividade.
- **In use** — Uma grade N×N com sinais `<`/`>` entre vizinhos. Cada linha
  e cada coluna tem 1..N uma vez só. O jogador toca a casa e depois o
  dígito.
- **Opções** — Tamanho 4×4 a 7×7.
- **Size** — M. Gerador de quadrado latino e entrada de dígito por célula,
  as duas novas e reusadas pelo resto da família.
- **Risk** — low.

### N12 Arranha-céus

- **Value** — 4. A pista na borda diz quantos prédios se veem dali.
- **Opções** — Tamanho.
- **Size** — M, ou S depois do N11.
- **Risk** — low.

### N18 Gaiolas aritméticas

- **Value** — 5. Quadrado latino dividido em gaiolas, cada uma com um alvo
  e uma operação (ex.: "12×", "3−"). Junta fatoração e dedução.
- **Opções** — Tamanho 4×4 a 7×7.
- **Size** — M depois do N11: o novo é sortear as gaiolas e as operações.
- **Risk** — low.

### N27 Quadrado latino com blocos

- **Value** — 4. O quebra-cabeça clássico de linhas, colunas e blocos sem
  repetir. É o melhor exemplo de "nível = técnica exigida".
- **Opções** — Tamanho 4×4 / 6×6 / 9×9.
- **Size** — M depois do N11.
- **Risk** — low.

## Grade e dedução

### N9 Campo minado sem chute

- **Value** — 4. Equações locais e conjuntos.
- **In use** — Um toque abre a casa, um toque longo põe bandeira. O
  primeiro toque abre uma região segura.
- **Opções** — Tamanho do campo e número de minas. Pelo dono, o tamanho
  só alonga a sessão. O nível, se houver, mede a regra mais difícil
  exigida.
- **Sem sorte** — O gerador sorteia as minas depois do primeiro toque e
  roda o resolvedor (regra de uma casa, depois de subconjuntos entre
  vizinhos). Se ele empacar, sorteia de novo.
- **Size** — M (resolvedor e geração repetida).
- **Risk** — medium: campos densos e grandes rejeitam muitas tentativas.

### N2 Nonograma

- **Value** — 4. Dedução por sobreposição de intervalos.
- **In use** — Ligar e desligar casas, com as pistas de blocos nas bordas.
- **Opções** — Tamanho 5×5 a 15×15.
- **Size** — M (pistas nas bordas como na T13, entrada de liga/desliga).
  **Risk** — low.

### N20 Lâmpadas

- **Value** — 4. Lâmpadas iluminam linha e coluna até uma parede. Paredes
  numeradas dizem quantas lâmpadas têm em volta. Tudo aceso, e nenhuma
  lâmpada vê outra.
- **Opções** — Tamanho. **Size** — M. **Risk** — low.

### N21 Barracas e árvores

- **Value** — 4. Emparelhamento: uma barraca ao lado de cada árvore,
  barracas não se tocam, e os totais das bordas batem.
- **Opções** — Tamanho. **Size** — M. **Risk** — low.

### N22 Frota oculta

- **Value** — 4. Achar uma frota conhecida a partir dos totais por linha e
  coluna e de alguns pedaços revelados.
- **Opções** — Tamanho. **Size** — M. **Risk** — low.

### N13 Caminho numerado

- **Value** — 4. Ligar 1..N por casas vizinhas, com alguns números dados.
- **Opções** — Tamanho. **Size** — M (entrada de arrastar). **Risk** —
  low.

### N15 Retângulos de área

- **Value** — 4. Cada número é a área do retângulo que o contém.
- **Opções** — Tamanho. **Size** — M (arrastar retângulos). **Risk** —
  low.

### N24 Pontes

- **Value** — 4. Ligar ilhas numeradas com pontes retas (até 2 entre o
  mesmo par), sem cruzar, num grafo conexo. O número é o grau da ilha.
- **Opções** — Tamanho. **Size** — M. **Risk** — low.

### N16 Caixa-preta de raios

- **Value** — 4. Problema inverso: achar átomos ocultos pelos raios
  disparados das bordas.
- **Sem sorte** — O gerador garante que os raios determinam os átomos de
  forma única. O jogador escolhe quais raios disparar, e a pontuação conta
  quantos usou.
- **Opções** — Tamanho e número de átomos. **Size** — M. **Risk** —
  medium.

### N19 Somas cruzadas

- **Value** — 4. Partições de inteiros: cada trecho soma o alvo, sem
  repetir dígito.
- **Opções** — Tamanho. **Size** — M. **Risk** — medium: o gerador também
  precisa desenhar o formato da grade.

### N23 Rede girada

- **Value** — 3. Girar peças até formar uma árvore que liga todas à fonte,
  sem ciclos.
- **Opções** — Tamanho. **Size** — M. **Risk** — low.

### N7 Passeio do cavalo

- **Value** — 3. Visitar todas as casas em saltos de cavalo. É
  planejamento, com desfazer, e não precisa de solução única: o jogador
  monta o próprio passeio.
- **Opções** — Lado do tabuleiro (5 a 8). **Size** — S. **Risk** — low.

### N25 Robôs deslizantes

- **Value** — 4. Robôs andam até bater numa parede. Levar um deles ao alvo
  em no máximo K movimentos. A busca em largura do gerador sabe o mínimo,
  e o jogador planeja.
- **Size** — M (desenho de paredes e animação). **Risk** — low.

## Memória

### N3 N-back aritmético

- **Value** — 4. Somar o número atual ao de N passos atrás.
- **Size** — S depois da T09. **Risk** — low.

### N4 Matriz de Corsi

- **Value** — 3. Casas acendem uma a uma. O jogador repete a ordem, direta
  ou inversa.
- **Size** — S (T04 + T05). **Risk** — low.

### N5 Pares ocultos com espiada

- **Value** — 3. Achar os pares de cartas viradas.
- **Sem sorte** — A versão clássica começa às cegas, e o número de jogadas
  depende de sorte.
  Aqui todas as cartas aparecem por alguns segundos antes de virar (T04),
  e a partida vira memória pura.
- **Size** — S. **Risk** — low.

### N8 Segunda aparição

- **Value** — 3. A cada estímulo, dizer se ele já apareceu nesta partida.
- **Opções** — Número de estímulos. **Size** — S. **Risk** — low.

### N14 Trincas de cartas (F₃⁴)

- **Value** — 4. Três cartas formam trinca quando, em cada atributo, são
  todas iguais ou todas diferentes. O gerador garante que a mesa tem pelo
  menos uma trinca.
- **Opções** — Duração ou número de trincas. **Size** — M (desenho das
  cartas). **Risk** — low.

### N28 Tabela de números embaralhada

- **Value** — 3. Tocar 1..N em ordem numa grade cujos números trocam de
  lugar a cada acerto. Atenção e busca visual.
- **Opções** — Tamanho da grade. **Size** — S. **Risk** — low.

### N29 Objeto sumido

- **Value** — 3. Memorizar um conjunto de símbolos. Um some ou troca de
  lugar, e o jogador aponta qual.
- **Size** — S (T04). **Risk** — low.

### N30 Sequência transformada

- **Value** — 3. Uma sequência de cores ou posições cresce a cada rodada,
  e o jogador a repete transformada: invertida, ou com cada posição
  deslocada em k.
- **Size** — S (T04 + T05). **Risk** — low.

### N31 Campo minado relâmpago

- **Value** — 3. As minas aparecem por um instante. Depois o jogador
  atravessa o campo de um lado ao outro de memória.
- **Opções** — Tamanho do campo. **Size** — S (T04 + T05). **Risk** — low.

### N32 Labirinto invisível

- **Value** — 4. O labirinto aparece e some. O jogador anda nele de
  memória, e uma parede batida aparece e conta erro.
- **Opções** — Tamanho. **Size** — M (gerador de labirinto e movimento).
  **Risk** — low.

### N33 Jarras às cegas

- **Value** — 4. Medir uma quantidade com duas ou três jarras (encher,
  esvaziar, despejar), sem ver o nível: o jogador acompanha de cabeça.
  Junta memória de trabalho e aritmética. O gerador garante que o alvo é
  alcançável.
- **Size** — M (entrada de despejo). **Risk** — low.
