# Catálogo Mestre: Jogos de Memória e Raciocínio Lógico-Matemático

Este guia organiza **41 jogos e desafios** (17 clássicos e 24 menos conhecidos) projetados para desenvolver simultaneamente a **memória** (de trabalho, espacial e episódica) e o **raciocínio lógico-matemático**. Todos operam **100% offline** e baseiam-se em estruturas de dados discretas.

---

## 1. Eixos Cognitivos de Treinamento

Para evitar o desenvolvimento isolado de apenas um tipo de retenção (como memorização puramente mecânica), os jogos foram estruturados em **5 categorias cognitivas**:

1. **Memória de Trabalho Sequencial e Atualização (Fila / Buffer):** Exige manter um fluxo contínuo de dados em movimento na mente, descartando informações antigas e realizando operações sobre as recentes (*FIFO* / atualização ativa).
2. **Memória Espacial, Topologia e Navegação Cega:** Envolve mapear coordenadas, grafos, labirintos e trajetórias em tabuleiros que desaparecem ou ocultam o rastro de estados anteriores.
3. **Dedução de Estados Ocultos e Informação Imperfeita:** Combina memória de tentativas/descartes passados com teoria dos conjuntos, lógica booleana e inferência combinatória.
4. **Permutações Dinâmicas e Rastreamento de Transformações:** Exige acompanhar o deslocamento, rotação ou troca de posição de elementos ocultos aplicando composição de permutações mentalmente.
5. **Compressão Simbólica (*Chunking*), Equivalência e Codificação:** Estimula transformar dados brutos em representações algébricas, vetoriais ou bijetivas para driblar o limite natural da memória de curto prazo.

---

## 2. Catálogo Organizado por Categoria Cognitiva

### Categoria 1: Memória de Trabalho Sequencial e Atualização Ativa

| Jogo | Tipo | Mecânica e Raciocínio | Complexidade de Implementação | Geração de Novas Fases e Progressão |
| :--- | :--- | :--- | :--- | :--- |
| **N-Back e Dual N-Back** | Clássico | Sinalizar quando o estímulo atual (posição $3 \times 3$ e/ou áudio/número) coincide com o de $N$ passos atrás. Treina gestão de fila circular e inibição de interferência. | **Trivial** (*buffer* circular de tamanho $N+1$) | Gerar sequência aleatória com ~30% de coincidências forçadas. Escalar $N$ ($2 \to 3 \to 4 \to 5$) ao atingir >80% de acerto. |
| **Arithmetic N-Back** | Não tão conhecido | Exige calcular mentalmente a soma, diferença ou produto modular entre o número atual e o exibido há $N$ passos enquanto atualiza a fila. | **Trivial** (*buffer* circular + operação aritmética) | Sortear dígitos de $1$ a $9$ continuamente. Aumentar $N$, introduzir operações alternadas e reduzir o intervalo entre estímulos. |
| **Digit Span (Direto e Inverso)** | Clássico | Memorizar cadeias crescentes de dígitos exibidos rapidamente e reproduzi-los na ordem exata ou invertida (recrutando o executivo central). | **Trivial** (array de inteiros) | Sortear $K$ dígitos sem repetições consecutivas triviais. Escalar $K$ de 4 até 12+ dígitos e acelerar a taxa de exibição. |
| **Simon Modular / Inverso** | Não tão conhecido | Variante do *Genius* onde se deve repetir a sequência de trás para frente, deslocada em $+1 \pmod 4$ ou ignorando uma cor proibida. | **Muito Baixa** (array de estados + regra de transformação) | Acrescentar 1 novo elemento aleatório a cada rodada e alternar a regra modular a cada 3 níveis. |
| **Genius (Simon)** | Clássico | Reproduzir sequências crescentes de luzes e sons usando agrupamento em blocos (*chunking*) e codificação numérica ($1$ a $4$). | **Trivial** (lista dinâmica + temporizador) | Adicionar 1 estímulo aleatório por rodada e acelerar a velocidade de reprodução progressivamente. |
| **Conta-Gotas / Baldes às Cegas** | Não tão conhecido | Medir exatos $K$ litros usando recipientes de capacidades coprimas (ex: $5\text{L}$ e $7\text{L}$) sem exibir os volumes atuais na tela. | **Muito Baixa** (variáveis inteiras `(v1, v2)` ocultas na UI) | Sortear pares de capacidades coprimas $(A, B)$ e um alvo $K \le \max(A, B)$ solucionável pelo algoritmo de Euclides. |

---

### Categoria 2: Memória Espacial, Topologia e Navegação Cega

| Jogo | Tipo | Mecânica e Raciocínio | Complexidade de Implementação | Geração de Novas Fases e Progressão |
| :--- | :--- | :--- | :--- | :--- |
| **Xadrez às Cegas** | Clássico | Jogar partidas ou resolver mates sem visualizar o tabuleiro, mantendo a matriz $8 \times 8$ atualizada pela notação algébrica. | **Média** (motor de regras de xadrez + UI sem tabuleiro) | Usar banco offline de problemas táticos (*Mate em 1, 2, 3*) ou IA leve. Progredir do número de peças no tabuleiro ($4 \to 10 \to 32$). |
| **Labirinto Invisível** | Clássico | O labirinto é exibido por alguns segundos e depois as paredes somem; o jogador navega até a saída usando apenas o mapa mental do grafo. | **Baixa** (gerador de labirinto DFS + renderização condicional) | Gerar labirintos perfeitos via *Recursive Backtracker*. Aumentar grid ($6 \times 6 \to 15 \times 15$) e reduzir tempo de pré-visualização. |
| **Sokoban Fantasma** | Não tão conhecido | Após visualizar a sala, caixas e alvos por alguns segundos, os alvos ou paredes internas desaparecem ao iniciar o primeiro movimento. | **Baixa** (grid estático oculto + posições dinâmicas de caixas) | Usar gerador reverso de Sokoban (puxando caixas a partir dos alvos). Aumentar de 1 para 4 caixas e reduzir tempo de visão. |
| **Passeio do Cavalo Invisível** | Não tão conhecido | Percorrer um tabuleiro $N \times N$ com o movimento em "L" sem repetir casas, mas sem marcação visual das casas já visitadas. | **Muito Baixa** (matriz booleana oculta + validação $|\Delta x \cdot \Delta y|=2$) | Tabuleiro vazio $N \times N$ ou com bloqueios validados. Escalar de $5 \times 5$ para $8 \times 8$ e exigir ciclo fechado. |
| **Snake / Tron Invisível** | Não tão conhecido | Jogo da cobrinha onde os segmentos do corpo tornam-se invisíveis 1 segundo após passarem por cada célula, exigindo memorizar a geometria da cauda. | **Muito Baixa** (fila de coordenadas com *timestamp* de renderização) | Tabuleiro aberto ou com obstáculos fixos. Aumentar velocidade de deslocamento e o crescimento por alimento coletado. |
| **Campo Minado Flash** | Clássico | Os números revelados ao abrir células desaparecem após 2 segundos, obrigando a manter as equações locais de adjacência na memória. | **Baixa** (Campo Minado padrão + *timer* de ocultação por célula) | Sortear minas após o primeiro clique. Aumentar densidade de minas e diminuir o tempo em que os números permanecem visíveis. |
| **Matriz de Corsi** | Clássico | Blocos distribuídos irregularmente no espaço acendem em sequência e devem ser tocados na ordem direta ou inversa. | **Muito Baixa** (lista de coordenadas 2D sem sobreposição) | Sortear $M$ posições aleatórias na tela e iluminar um subconjunto de tamanho $K$. Escalar $K$ ($3 \to 9$) e ativar modo inverso. |
| **Visual Pattern Test** | Não tão conhecido | Um grid $M \times N$ com células pintadas pisca por 1 segundo; exige decompor o desenho em eixos de simetria e padrões binários para reconstruí-lo. | **Trivial** (matriz booleana) | Gerar matrizes com metade das células preenchidas (alternando padrões simétricos e aleatórios). Aumentar de $4 \times 4$ para $8 \times 8$. |
| **Tabela de Schulte Dinâmica** | Não tão conhecido | Tocar números de $1$ a $25$ em ordem crescente em um grid $5 \times 5$, mas a cada acerto duas células ainda não tocadas trocam de lugar. | **Muito Baixa** (matriz 2D + *swap* aleatório pós-clique) | Embaralhar $1..N^2$. Escalar grid ($4 \times 4 \to 6 \times 6$) e aumentar o número de trocas simultâneas por clique. |

---

### Categoria 3: Dedução de Estados Ocultos e Informação Imperfeita

| Jogo | Tipo | Mecânica e Raciocínio | Complexidade de Implementação | Geração de Novas Fases e Progressão |
| :--- | :--- | :--- | :--- | :--- |
| **Hanabi** | Clássico | Você vê as cartas dos outros, mas não as suas; memoriza dicas recebidas de cor/número e deduz por exclusão qual carta jogar. | **Média-Baixa** (baralho de 50 cartas + estado de conhecimento por carta) | Embaralhar baralho padrão (5 cores, números $1\text{--}5$). Adicionar naipe arco-íris (coringa) e reduzir fichas de dica. |
| **Turing Machine (Sem Papel)** | Não tão conhecido | Testar códigos de 3 dígitos contra verificadores lógicos sem anotações externas, mantendo uma tabela verdade 3D mentalmente. | **Média** (gerador de códigos + banco de verificadores booleanos) | Sortear código secreto e selecionar 4 a 6 regras verificadoras que isolem uma única solução. Aumentar para códigos de 4 dígitos. |
| **Mastermind (Sem Histórico)** | Clássico | Descobrir senha secreta via *Bulls & Cows* sem exibir as tentativas anteriores na tela, exigindo interseção mental de conjuntos. | **Trivial** (comparação de arrays + ocultação de histórico) | Sortear sequência secreta de $K$ símbolos. Aumentar tamanho do código ($4 \to 6$) e alfabeto ($6 \to 10$ símbolos). |
| **Trio (Nana)** | Não tão conhecido | Cartas $1\text{--}12$ ocultas na mesa e ordenadas nas mãos (revelando só extremos). Usa memória espacial e desigualdades ($a < x < b$) para formar trios. | **Baixa** (baralho de 36 cartas + ordenação de mãos) | Embaralhar 3 cópias de $1$ a $12$ e distribuir entre mesa e bots. Aumentar nível de memória dos oponentes virtuais. |
| **Kriegspiel / Phantom Go** | Não tão conhecido | Xadrez ou Go sem ver as peças do oponente; um árbitro informa apenas lances ilegais e capturas, exigindo reconstruir o tabuleiro por dedução. | **Média** (motor de regras + estado oculto + árbitro de colisão) | Partida contra IA ou cenários de final reduzidos. Escalar tamanho do tabuleiro no Go ($5 \times 5 \to 7 \times 7 \to 9 \times 9$). |
| **Bridge / Truco / Sueca / Buraco** | Clássico | Jogos de vazas onde memorizar cartas jogadas permite calcular a distribuição restante nos naipes dos oponentes. | **Média** (regras de vaza + IA baseada em contagem de cartas) | Distribuição aleatória de baralho. Escalar inteligência dos bots para explorarem falhas de contagem do jogador. |
| **Blackjack (Contagem Hi-Lo)** | Clássico | Atualizar continuamente o *Running Count* ($+1, 0, -1$) a cada carta revelada e dividir pelos baralhos restantes para estimar vantagem. | **Muito Baixa** (baralho múltiplo + contador real oculto para validação) | Simular sapato de 4 a 8 baralhos. Acelerar o ritmo de distribuição das cartas e cobrar o *True Count* em momentos aleatórios. |
| **Dominó (Clássico 28 Peças)** | Clássico | Rastrear as 7 peças de cada número ($0\text{--}6$) e os momentos em que o oponente passa para travar o jogo matematicamente. | **Baixa** (lista de 28 pares + grafo linear de extremidades) | Distribuição aleatória de 7 peças por jogador. Aumentar dificuldade da IA usando rastreamento completo de peças restantes. |
| **Mahjong Tradicional** | Clássico | Memorizar descartes de 3 oponentes (4 cópias de cada peça) para calcular probabilidade de descarte seguro e espera. | **Média-Alta** (baralho de 136 peças + detector de combinações *Mahjong*) | Distribuição aleatória da muralha. Escalar agressividade e leitura defensiva dos oponentes virtuais. |
| **Paciência (Klondike / FreeCell)** | Clássico | Memorizar a ordem cíclica do monte de descarte (no *Klondike* compra-3) ou profundidade de colunas ocultas (no *Spider*). | **Baixa** (pilhas de cartas + validação de naipes/ordem) | Embaralhar 1 ou 2 baralhos. Progredir de 1 naipe para 4 naipes (no *Spider*) ou limitar passagens pelo monte. |
| **Decrypto** | Não tão conhecido | Memorizar dicas associativas dadas pelos oponentes ao longo das rodadas para quebrar o mapeamento numérico ($1\text{--}4$) de suas palavras-chave. | **Baixa** (banco de palavras + gerador de códigos de 3 dígitos) | Sortear 4 palavras por equipe e sequências aleatórias de 3 números sem repetição. Reduzir limite de rodadas. |
| **Zendo Mental** | Não tão conhecido | Induzir uma regra lógica oculta observando exemplos rotulados como Verdadeiro/Falso que desaparecem após cada teste. | **Média-Baixa** (avaliador de predicados lógicos sobre listas/formas) | Selecionar regra de um catálogo parametrizado (paridade, primalidade, ordem, soma) e gerar contraexemplos automaticamente. |

---

### Categoria 4: Permutações Dinâmicas e Rastreamento de Transformações

| Jogo | Tipo | Mecânica e Raciocínio | Complexidade de Implementação | Geração de Novas Fases e Progressão |
| :--- | :--- | :--- | :--- | :--- |
| **That's Not a Hat** | Não tão conhecido | Cartas viradas circulam entre jogadores com declarações que podem ser verdade ou blefe; exige rastrear permutações em um grafo dirigido oculto. | **Baixa** (grafo de posse + histórico real vs. declarado) | Sortear cartas iniciais e simular trocas aleatórias com bots. Aumentar número de jogadores ($3 \to 6$) e ritmo das trocas. |
| **Grid de Paridade em Movimento** | Não tão conhecido | Um grid mostra símbolos por 3s, oculta-os e executa uma sequência visível de trocas (*swaps*) ou rotações de linha/coluna antes de perguntar a posição final. | **Trivial** (matriz 2D + fila de animações de permutação) | Preencher grid com símbolos únicos e sortear $K$ permutações elementares. Aumentar grid ($3 \times 3 \to 4 \times 4$) e número de trocas $K$. |
| **Ricochet Robots Mental** | Não tão conhecido | Encontrar o menor caminho para o robô-alvo usando outros robôs como bloqueios sem mover nada na tela, memorizando posições virtuais intermediárias. | **Baixa** (grid com paredes + BFS para validar caminho mínimo) | Posicionar barreiras e 4 robôs aleatoriamente, escolhendo alvo com solução mínima em $D$ lances. Escalar $D$ ($3 \to 5 \to 8$ lances). |
| **Quarto Oculto** | Não tão conhecido | Variante do *Quarto* onde cada peça ($4$ bits) é virada de cabeça para baixo após ser jogada, exigindo lembrar os atributos de todo o tabuleiro $4 \times 4$. | **Baixa** (operações bit a bit em 4 bits + estado oculto na UI) | Tabuleiro vazio $4 \times 4$ contra IA (*Minimax*). Aumentar profundidade de busca da IA e reduzir tempo por lance. |
| **Shepard-Metzler Flash** | Não tão conhecido | Um policubo 3D assimétrico pisca por 2s e some; você deve identificar qual das 4 opções é uma rotação rígida em $\mathbb{R}^3$ (e não uma reflexão espelhada). | **Média** (matrizes de rotação 3D em voxel grid + projeção isométrica) | Gerar policubo conectado aleatório de $N$ blocos, aplicar rotações de $90^\circ$ para a resposta certa e espelhar para os distratores. |
| **Jogo de Kim** | Clássico | Um arranjo estruturado de números/símbolos é exibido brevemente; na tela seguinte, itens foram removidos, trocados ou rotacionados. | **Trivial** (comparação entre estado inicial e estado perturbado) | Sortear $N$ itens em grid, aplicar $K$ mutações (remoção, troca ou rotação) e ocultar o original. Escalar $N$ e reduzir tempo de exposição. |

---

### Categoria 5: Compressão Simbólica (*Chunking*), Equivalência e Codificação

| Jogo | Tipo | Mecânica e Raciocínio | Complexidade de Implementação | Geração de Novas Fases e Progressão |
| :--- | :--- | :--- | :--- | :--- |
| **CHIMP Test (Teste de Ayumu)** | Não tão conhecido | Números de $1$ a $N$ surgem em um grid; ao tocar no `1`, todos os outros são cobertos e devem ser tocados em ordem crescente. | **Trivial** (matriz de coordenadas aleatórias + ocultação no 1º clique) | Sortear $N$ posições distintas em um grid $8 \times 5$. Escalar $N$ ($4 \to 7 \to 10 \to 15$) e limitar o tempo de exibição inicial. |
| **Memória de Equivalência Algébrica** | Não tão conhecido | Jogo da memória onde os pares ocultos são expressões equivalentes (ex: $2^5$ e $32$; $3x \equiv 1 \pmod 7$ e $x=5$), exigindo resolver antes de indexar. | **Baixa** (gerador parametrizado de pares `(expressão, valor)`) | Gerar pares a partir de templates matemáticos (potências, frações, congruências, trigonometria). Aumentar tamanho do grid e nível algébrico. |
| **Set com Carta Oculta (Blind Set)** | Não tão conhecido | Cartas do baralho *Set* ($\mathbb{F}_3^4$) são exibidas rapidamente e algumas são escondidas; você deduz os atributos faltantes por paridade módulo 3. | **Trivial** (vetores em $\{0,1,2\}^4$ + soma módulo 3) | Sortear um subconjunto de cartas (ex: 9, 12 ou 27 cartas) onde a soma por atributo é $\equiv 0 \pmod 3$, exibir $N-1$ e pedir a última. |
| **Ghost Blitz** | Não tão conhecido | Lembrar as cores canônicas de 5 objetos e aplicar negação lógica dupla para escolher o item ausente tanto na forma quanto na cor da carta exibida. | **Trivial** (5 pares `(forma, cor)` + gerador de cartas de negação) | Sortear cartas que coincidem exatamente com 1 objeto ou que cruzam 2 objetos distintos. Reduzir o tempo de reação permitido. |
| **Déjà Vu (Card Game)** | Não tão conhecido | Um baralho com 2 cópias de cada símbolo (menos 3 cartas removidas ocultamente) é virado carta a carta; você deve marcar apenas na 2ª aparição confirmada. | **Trivial** (array duplicado com 3 remoções aleatórias + contador) | Embaralhar baralho duplicado, remover $R$ cartas secretas e virar uma por vez. Aumentar número de símbolos distintos e ritmo de virada. |
| **Isomorfismo de Grafos Flash** | Não tão conhecido | Um grafo simples pisca por 3s e some; você deve identificar qual opção desenhada com vértices embaralhados preserva a mesma estrutura de adjacência. | **Média** (matriz de adjacência + permutação de vértices e distratores) | Gerar grafo aleatório de $V$ vértices, aplicar permutação nos rótulos para a opção correta e alterar 1 aresta nos distratores. Escalar $V$ ($5 \to 9$). |
| **Speed Cards (Baralho Mental)** | Clássico | Memorizar a ordem exata de 52 cartas no menor tempo possível usando sistemas de codificação bijetiva (*PAO* ou Palácio da Memória). | **Trivial** (embaralhamento Fisher-Yates de 52 cartas + cronômetro) | Embaralhar baralho padrão. Progredir aumentando o número de cartas ($10 \to 26 \to 52$) e reduzindo o tempo limite de memorização. |
| **Jogo da Memória (Concentration)** | Clássico | Encontrar pares ocultos em um grid no menor número de turnos, otimizando a exploração vs. explotação pela teoria da informação. | **Trivial** (matriz 2D embaralhada + contador de tentativas) | Sortear $P$ pares em grid $L \times C$. Escalar dimensões ($4 \times 4 \to 6 \times 6 \to 8 \times 8$) e introduzir penalidade por excesso de turnos. |

---

## 3. Guia Prático de Treinamento e Implementação

### Combinações Sinérgicas (Treino Cruzado)
Para maximizar a transferência cognitiva entre memória e lógica, evite treinar apenas uma categoria por dia. Combine blocos curtos de 15 minutos alternando os mecanismos:
* **Bloco A (Atualização + Espacial):** 5 min de *Dual N-Back* + 5 min de *CHIMP Test* + 5 min de *Labirinto Invisível*.
* **Bloco B (Dedução Oculta + Permutação):** 5 min de *Mastermind sem Histórico* + 5 min de *Grid de Paridade em Movimento* + 5 min de *Set com Carta Oculta*.
* **Bloco C (Codificação + Sobrecarga):** 5 min de *Arithmetic N-Back* + 5 min de *Memória de Equivalência Algébrica* + 5 min de *Ricochet Robots Mental*.

### Padrão de Implementação em Software
A quase totalidade dos jogos acima pode ser implementada sobre um único componente base de **Temporizador de Exposição (`FlashStateController`)** acoplado a uma matriz ou grafo:
1. **`PHASE_MEMORIZE`:** Exibe o estado inicial $S_0$ por um tempo $T_{\text{vis}}$ (ou até o primeiro toque do usuário, como no *CHIMP Test*).
2. **`PHASE_TRANSFORM` (Opcional):** Aplica e anima transformações visíveis sobre elementos já ocultos (como no *Grid de Paridade* ou *That's Not a Hat*).
3. **`PHASE_RECALL_DEDUCE`:** Oculta $S_0$, libera a entrada do usuário e valida a resposta comparando com a invariante matemática ou o estado final esperado $S_f$.