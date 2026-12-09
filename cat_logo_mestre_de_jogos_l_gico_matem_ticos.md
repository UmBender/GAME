# Catálogo Mestre: Jogos Lógico-Matemáticos Offline

Este guia consolida **48 jogos e quebra-cabeças** voltados ao desenvolvimento amplo do raciocínio lógico-matemático. Todos os títulos selecionados operam **100% offline**, possuem regras determinísticas discretas (sem necessidade de motores de física complexos) e podem ser escalados progressivamente.

---

## 1. Taxonomia dos Domínios Cognitivos

Para evitar o vício em um único tipo de heurística (como apenas preencher grids numéricos), os jogos foram divididos em **6 categorias fundamentais**:

1. **Aritmética, Álgebra e Teoria dos Números:** Fatoração, aritmética modular, partições de inteiros e operações bit a bit.
2. **Quadrados Latinos e Restrições Locais:** Permutações restritas, relações de ordem e propagação de limites.
3. **Teoria dos Grafos, Ciclos e Caminhos:** Conectividade, graus de vértices, caminhos Hamiltonianos e planariedade.
4. **Particionamento Espacial e Poliominós:** Cobertura exata, isometrias no plano, área e contagem de componentes conexos.
5. **Lógica Proposicional, Conjuntos e Emparelhamento:** Bijeções, inferência estatística, teoria da informação e espaços vetoriais finitos.
6. **Jogos Combinatórios, Invariantes e Tempo Real:** Teoria de grupos, busca em árvore (*minimax*), invariantes de estado e sobrecarga sob pressão de tempo.

---

## 2. Guia de Engenharia: Geração de Fases e Progressão

Ao implementar esses jogos, a validação das regras costuma ser simples, enquanto a **geração procedural de fases com solução única** e a **curva de dificuldade** exigem estratégias específicas:

### Estratégias para Criação de Novas Fases
* **Engenharia Reversa (Construtiva):** Gere primeiro um estado final 100% válido (ex: crie uma matriz binária válida no *Takuzu*, trace um ciclo aleatório no *Slitherlink* ou preencha um tabuleiro no *Rullo*), extraia as pistas a partir desse gabarito e remova informações gradualmente.
* **Embaralhamento por Movimentos Válidos (Reversível):** Ideal para quebra-cabeças de estado (*15-Puzzle, Lights Out, Cubo Mágico, Loopover*). Parta do estado resolvido e aplique $K$ movimentos aleatórios válidos. Isso garante matematicamente que 100% das fases têm solução.
* **Pré-computação e Bancos Compactos:** Para jogos onde garantir solução única em tempo real é custoso (como *Sudoku, Kakuro, Nonogram*), utilize um gerador offline para criar milhares de tabuleiros e armazene-os comprimidos em JSON/SQLite dentro do app.

### Eixos de Crescimento Progressivo da Dificuldade
1. **Escala Dimensional:** Aumento do tamanho da matriz ($5 \times 5 \to 7 \times 7 \to 9 \times 9 \to 15 \times 15$) ou do alfabeto de símbolos.
2. **Esparsidade de Pistas:** Redução da densidade de informações iniciais, exigindo cadeias de dedução mais longas (profundidade de busca sem tentativa e erro).
3. **Restrições Negativas e Acopladas:** Introdução de regras onde a *ausência* de um símbolo transmite informação (ex: *Kropki*) ou onde duas mecânicas operam juntas (ex: *Yajilin*).
4. **Pressão Temporal e Sobrecarga (DDA - *Dynamic Difficulty Adjustment*):** Introdução de cronômetro regressivo, gravidade acelerada ou *shot-clock* por lance, penalizando erros com perda de tempo em vez de encerramento abrupto.

---

## 3. Catálogo Completo Organizado por Categoria

### Categoria A: Aritmética, Álgebra e Teoria dos Números

| Jogo | Raciocínio Principal | Complexidade de Implementação | Geração de Novas Fases | Progressão de Dificuldade | Pressão de Tempo |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Rullo** | Soma de subconjuntos (*Subset Sum*) | **Muito Baixa** (matriz + máscara booleana) | Gere matriz aleatória, sorteie células ativas e some linhas/colunas. | Aumentar grid ($5 \times 5 \to 8 \times 8$), incluir números negativos e intervalos maiores. | Opcional (Modo Blitz) |
| **24 Game** | Árvores de expressão e fatoração | **Muito Baixa** (avaliador de expressão) | Pré-filtrar quádruplas com solução válida ou sortear 4 números e testar via força bruta rápida. | Introduzir soluções que exigem frações intermediárias (ex: `3, 3, 8, 8`). | **Nativa** (Sobrevivência) |
| **Countdown Numbers** | Aproximação modular e decomposição | **Baixa** (cálculo de distância ao alvo) | Sortear 6 números (mix de pequenos e múltiplos de 25) e um alvo aleatório entre 101 e 999. | Reduzir tempo limite ($45\text{s} \to 15\text{s}$) e gerar alvos primos ou não múltiplos. | **Nativa** (30s por rodada) |
| **Prime / Factor Slicer** | Divisibilidade e Algoritmo de Euclides | **Trivial** (módulo e `gcd`) | Gerador contínuo de números compostos a partir do produto de primos selecionados. | Aumentar velocidade de queda e introduzir fatores primos maiores ($11, 13, 17$). | **Nativa** (Tempo real) |
| **Bitwise / Binary Blitz** | Conversão de bases e álgebra booleana | **Trivial** (operadores bit a bit) | Sortear inteiros de $N$ bits e converter para decimal ou hexadecimal como alvo. | Escalar de 4 bits para 8/16 bits e exigir operadores (`XOR`, `AND`, `SHIFT`). | **Nativa** (Tempo real) |
| **Drop7** | Contagem combinatória e cadeias | **Baixa** (matriz $7 \times 7$ e checagem de linha/coluna) | Fluxo aleatório de discos ($1$ a $7$ + discos ocultos) respeitando estado atual. | Diminuir o número de jogadas necessárias para subir uma nova linha do fundo. | **Nativa** (Por turnos/pressão) |
| **Kakuro** | Partições de inteiros e intersecção | **Média-Baixa** (segmentos + *bitmasks*) | Gerar topologia de blocos pretos/brancos, preencher números válidos e somar segmentos. | Aumentar tamanho do grid e usar blocos longos (6 a 9 células) com somas intermediárias. | Opcional |
| **Quadrados Mágicos** | Álgebra linear e simetrias ($D_4$) | **Trivial** (matriz $N \times N$) | Aplicar rotações, reflexões e transformações lineares ($aX + b$) em quadrados base. | Passar de $3 \times 3$ para $4 \times 4$ ou $5 \times 5$ com menos células reveladas. | Opcional |

---

### Categoria B: Quadrados Latinos e Restrições Locais

| Jogo | Raciocínio Principal | Complexidade de Implementação | Geração de Novas Fases | Progressão de Dificuldade | Pressão de Tempo |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Sudoku** | Teoria dos conjuntos e implicações | **Baixa** (matriz $9 \times 9$ + *bitmasks*) | Permutar linhas/colunas/blocos de um gabarito válido e remover dígitos simetricamente. | Exigir técnicas avançadas (*X-Wing, Swordfish*) removendo mais pistas iniciais. | Opcional |
| **Killer Sudoku** | Regra dos 45 e soma de gaiolas | **Média-Baixa** (Sudoku + grupos disjuntos) | Particionar um Sudoku resolvido em poliominós aleatórios e calcular suas somas. | Criar gaiolas que cruzam múltiplos quadrantes e eliminar gaiolas de 1 célula. | Opcional |
| **KenKen (Calcudoku)** | Aritmética modular e fatoração | **Média-Baixa** (Quadrado Latino + operações) | Gerar Quadrado Latino via permutação, agrupar vizinhos e sortear operação válida. | Aumentar de $4 \times 4$ até $9 \times 9$ e ocultar os operadores matemáticos nas gaiolas. | Opcional |
| **Futoshiki** | Ordem parcial e transitividade | **Baixa** (matriz + operadores `<` e `>`) | Gerar Quadrado Latino, inserir sinais de desigualdade entre vizinhos e apagar números. | Aumentar grid ($5 \times 5 \to 8 \times 8$) e deixar quase nenhum número inicial, só sinais. | Opcional |
| **Skyscrapers** | Prefixos máximos e permutações | **Baixa** (contagem de máximos nas bordas) | Gerar Quadrado Latino e calcular quantos prédios são visíveis nas 4 bordas. | Omitir pistas de algumas bordas e aumentar dimensão até $7 \times 7$ ou $8 \times 8$. | Opcional |
| **Kropki** | Restrições positivas e negativas | **Baixa** (diferença `1` e razão `2`) | Gerar Quadrado Latino e marcar **todos** os pares adjacentes que satisfazem $|a-b|=1$ ou $a=2b$. | Aumentar grid ($6 \times 6 \to 9 \times 9$) sem nenhum dígito inicial revelado. | Opcional |
| **Str8ts** | Conjuntos consecutivos em compartimentos | **Baixa** (checar $\max - \min = k - 1$) | Gerar layout simétrico de células pretas, preencher sequências válidas e apagar dígitos. | Compartimentos maiores e menos números fixos nas células pretas/brancas. | Opcional |

---

### Categoria C: Teoria dos Grafos, Ciclos e Caminhos

| Jogo | Raciocínio Principal | Complexidade de Implementação | Geração de Novas Fases | Progressão de Dificuldade | Pressão de Tempo |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Slitherlink (Loopy)** | Ciclos simples e topologia planar | **Média-Baixa** (matriz de arestas + BFS) | Gerar um ciclo simples aleatório no grid, contar arestas por célula e apagar números. | Aumentar tabuleiro ($7 \times 7 \to 15 \times 15$) e deixar grandes áreas sem pistas numéricas. | Opcional |
| **Hashiwokakero** | Grafos planares e conectividade | **Média-Baixa** (vértices + interseção ortogonal) | Construir uma árvore geradora planar, duplicar arestas aleatórias e somar graus. | Aumentar número de ilhas e criar pontes longas que bloqueiam múltiplas regiões. | Opcional |
| **Masyu** | Curvatura local e ciclo Hamiltoniano | **Média-Baixa** (arestas + regra das pérolas) | Traçar ciclo fechado no grid e posicionar pérolas pretas nas curvas e brancas nas retas. | Tabuleiros maiores com pérolas agrupadas que forçam longas sequências de borda. | Opcional |
| **Yajilin** | Paridade e restrições acopladas | **Média-Baixa** (células pretas + ciclo único) | Posicionar células pretas não adjacentes, traçar ciclo nas brancas e gerar setas. | Grids maiores com setas apontando `0` ou apontando umas para as outras. | Opcional |
| **Hidato / Numbrix** | Caminho Hamiltoniano em grid | **Muito Baixa** (array de sequência $1..N$) | Realizar um passeio aleatório autoevitante (*self-avoiding walk*) e apagar passos intermediários. | Aumentar $N$ ($25 \to 64 \to 100$) e deixar lacunas de 8 a 12 números consecutivos. | Opcional |
| **Signpost** | Grafos dirigidos e alinhamento vetorial | **Baixa** (matriz de direções + índices) | Gerar caminho Hamiltoniano, apontar cada célula para a próxima e ocultar números. | Grids maiores ($6 \times 6 \to 8 \times 8$) revelando apenas o início (`1`) e o fim (`N`). | Opcional |
| **Netwalk (Net)** | Árvores geradoras (*Spanning Trees*) | **Baixa** (*bitmask* de 4 direções + BFS) | Gerar árvore geradora via Prim/Kruskal aleatório e rotacionar cada célula aleatoriamente. | Aumentar grid e ativar envoltório toroidal (bordas conectadas entre si). | Opcional |
| **Numberlink** | Caminhos disjuntos em vértices | **Baixa** (matriz de IDs e graus) | Preencher o grid com caminhos aleatórios disjuntos e manter apenas as pontas. | Grids maiores ($8 \times 8 \to 12 \times 12$) com pares distantes que exigem contornos longos. | Opcional |
| **Untangle (Planarity)** | Imersão planar e interseção de segmentos | **Baixa** (produto vetorial 2D) | Gerar triangulação de Delaunay plana e embaralhar as coordenadas $(x, y)$ dos vértices. | Aumentar vértices ($6 \to 12 \to 25 \to 40$) e reduzir o tempo limite no modo Blitz. | Opcional / Blitz |
| **Passeio do Cavalo** | Grafos esparsos e Regra de Warnsdorff | **Muito Baixa** (validação $|\Delta x \cdot \Delta y| = 2$) | Tabuleiro vazio $N \times N$ ou com casas bloqueadas pré-validadas por *backtracking*. | Aumentar tabuleiro ($6 \times 6 \to 8 \times 8 \to 10 \times 10$) ou exigir ciclo fechado. | Opcional |
| **Sprouts** | Topologia planar e Fórmula de Euler | **Média** (multigrafos planares e faces) | Apenas definir o número inicial $N$ de pontos na tela ($N = 2, 3, 4, 5\dots$). | Aumentar $N$ (o espaço de estados cresce fatorialmente com cada ponto adicionado). | Opcional |

---

### Categoria D: Particionamento Espacial e Poliominós

| Jogo | Raciocínio Principal | Complexidade de Implementação | Geração de Novas Fases | Progressão de Dificuldade | Pressão de Tempo |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Nonogram (Picross)** | Dedução por interseção de intervalos | **Baixa** (matriz 2D + contagem de blocos) | Gerar matriz binária (ou imagem pixelada) e extrair os vetores de dicas das bordas. | Aumentar de $5 \times 5$ para $20 \times 20$ com blocos fragmentados (ex: `1 1 2 1`). | Opcional |
| **Nurikabe** | Particionamento e conexidade dual | **Média-Baixa** (Flood Fill + checagem $2 \times 2$) | Esculpir ilhas brancas separadas por um rio sem blocos $2 \times 2$ e marcar tamanhos. | Criar grandes áreas vazias sem números onde o rio precisa contornar bordas. | Opcional |
| **Shikaku** | Fatoração e cobertura por retângulos | **Baixa** (lista de coordenadas de retângulos) | Dividir recursivamente um retângulo $L \times C$ em sub-retângulos e sortear posição da pista. | Números primos ou grandes ($12, 16, 18$) com múltiplas fatorações possíveis. | Opcional |
| **Fillomino** | Componentes conexos e tamanho de área | **Baixa** (Flood Fill por valor de célula) | Preencher grid com poliominós aleatórios sem tocar iguais e apagar parte dos números. | Grids maiores com regiões grandes ($7, 8, 9$) formadas sem nenhuma pista dentro. | Opcional |
| **LITS** | Isometrias de tetraminós e conexidade | **Média-Baixa** (normalização de formas) | Particionar grid em regiões, encaixar tetraminós conectados e remover as peças. | Regiões maiores e mais irregulares exigindo análise global de paridade e bloqueio. | Opcional |
| **Tentai Show (Galaxies)** | Simetria rotacional de $180^\circ$ | **Média-Baixa** (espelhamento pontual) | Particionar grid em regiões simétricas e posicionar um ponto no centro geométrico de cada. | Centros localizados em arestas/vértices e regiões alongadas em espiral. | Opcional |
| **Cave (Bag)** | Visibilidade ortogonal e conexidade | **Média-Baixa** (varredura em cruz + BFS) | Gerar caverna conexa sem ilhas internas e calcular visibilidade em células selecionadas. | Reduzir a quantidade de pistas e aumentar o comprimento dos corredores. | Opcional |
| **Dominoes (Dominosa)** | Emparelhamento e unicidade de pares | **Baixa** (*set* de pares não ordenados) | Posicionar peças de um conjunto completo de dominó no grid e apagar as divisórias. | Aumentar conjunto máximo de `0-4` (15 peças) para `0-9` (55 peças). | Opcional |
| **Tetris / Pentris** | Empacotamento e paridade de tabuleiro | **Baixa** (matriz + rotação de peças) | Gerador pseudoaleatório *7-Bag* (permutação dos 7 tetraminós ou 18 pentaminós). | Aceleração progressiva da gravidade até *20G* e inclusão de pentaminós (18 formas). | **Nativa** (Tempo real) |
| **Pipe Mania** | Roteamento planar sob fila | **Baixa** (*bitmasks* + ponteiro de fluido) | Sortear entrada/saída nas bordas e fornecer fila aleatória ponderada de canos. | Aumentar velocidade do fluido, exigir comprimento mínimo e adicionar obstáculos. | **Nativa** (Tempo real) |

---

### Categoria E: Lógica Proposicional, Conjuntos e Emparelhamento

| Jogo | Raciocínio Principal | Complexidade de Implementação | Geração de Novas Fases | Progressão de Dificuldade | Pressão de Tempo |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Campo Minado** | Equações lineares locais e probabilidade | **Baixa** (contagem 8-vizinhos + Flood Fill) | Sortear posições de minas após o primeiro clique (garantindo abertura inicial). | Aumentar dimensões e densidade de minas ($10 \times 10$ com 15 minas $\to 30 \times 16$ com 99). | Opcional / Speedrun |
| **Akari (Light Up)** | Lógica de cobertura e restrições locais | **Baixa** (propagação em 4 direções) | Posicionar paredes, distribuir lâmpadas válidas e numerar paredes selecionadas. | Paredes sem números que exigem dedução por cobertura indireta de corredores. | Opcional |
| **Hitori** | Conjuntos independentes em grafos | **Baixa** (adjacência + BFS branca) | Gerar Quadrado Latino, pintar células pretas não adjacentes e duplicar números nelas. | Grids maiores ($8 \times 8 \to 12 \times 12$) com triplas ou quádruplas na mesma linha. | Opcional |
| **Star Battle** | Princípio da Casa dos Pombos | **Média-Baixa** (contagem por região + vizinhança) | Posicionar $K$ estrelas válidas por linha/coluna e crescer regiões em torno delas. | Passar de 1 estrela por região para 2 ou 3 estrelas em grids $10 \times 10$ ou $14 \times 14$. | Opcional |
| **Tents and Trees** | Bijeção (emparelhamento bipartido) | **Média-Baixa** (emparelhamento 1-para-1) | Posicionar barracas não adjacentes, colocar 1 árvore ao lado de cada e somar bordas. | Grids maiores com árvores agrupadas que compartilham múltiplas posições candidatas. | Opcional |
| **Battleship Solitaire** | Empacotamento de frota e restrições | **Baixa** (componentes conexos + contadores) | Sortear posicionamento válido da frota, contar linhas/colunas e revelar 1 ou 2 dicas. | Aumentar frota e remover todas as dicas iniciais reveladas no tabuleiro. | Opcional |
| **SET** | Espaço vetorial finito $\mathbb{F}_3^4$ | **Trivial** (soma módulo 3 de vetores) | Embaralhar baralho de 81 cartas ($3^4$) e distribuir 12 cartas na mesa. | Adicionar 5º atributo ($3^5 = 243$ cartas) ou jogar com barra de tempo decrescente. | Opcional / Blitz |
| **Mastermind** | Teoria da informação e distância Hamming | **Trivial** (comparação de arrays) | Sortear sequência secreta de $K$ dígitos/cores. | Aumentar tamanho do código ($4 \to 6$ posições) e alfabeto ($6 \to 10$ símbolos). | Opcional |
| **Black Box** | Problemas inversos e óptica discreta | **Baixa** (máquina de estados de raios) | Sortear posições de $N$ átomos ocultos em um grid $8 \times 8$. | Aumentar número de átomos ($3 \to 5 \to 6$) e penalizar quantidade de raios disparados. | Opcional |
| **Dual N-Back** | Memória de trabalho e fila circular | **Trivial** (*buffer* circular) | Gerar fluxo contínuo de estímulos visuais e numéricos com 30% de coincidências. | Escalar automaticamente $N$ ($2\text{-Back} \to 3\text{-Back} \to 4\text{-Back}$) ao atingir >80% de acerto. | **Nativa** (Ritmo fixo) |

---

### Categoria F: Jogos Combinatórios, Invariantes e Tabuleiro Clássico

| Jogo | Raciocínio Principal | Complexidade de Implementação | Geração de Novas Fases | Progressão de Dificuldade | Pressão de Tempo |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Lights Out** | Álgebra linear sobre $\mathbb{F}_2$ | **Muito Baixa** (`XOR` em vizinhança) | Partir do grid apagado e aplicar $K$ cliques aleatórios únicos. | Aumentar número de cliques $K$, tamanho do grid ou usar 3 estados de cor ($\mathbb{F}_3$). | Opcional |
| **15-Puzzle / Loopover** | Grupos de permutação e paridade | **Muito Baixa** (array 1D/2D + *shift*) | Aplicar $K$ movimentos aleatórios válidos a partir da configuração ordenada. | Escalar de $3 \times 3$ para $4 \times 4$, $5 \times 5$ ou modo *Loopover* toroidal. | Opcional / Speedrun |
| **Sokoban / Klotski** | Análise de alcançabilidade e *deadlocks* | **Baixa** (grid estático + lista de caixas) | Gerar sala e puxar caixas a partir dos alvos usando um algoritmo de busca reversa. | Aumentar número de caixas e criar corredores estreitos que exigem troca de ordem. | Opcional |
| **Ricochet Robots** | Busca em espaço de estados compacto | **Baixa** (pré-cálculo de parada nas paredes) | Posicionar barreiras e robôs aleatoriamente e sortear um alvo alcançável via BFS. | Selecionar alvos que exijam profundidade mínima de BFS maior ($5 \to 8 \to 12$ lances). | Opcional / Blitz |
| **Nim / Wythoff / Chomp** | Teorema de Sprague-Grundy e `XOR-sum` | **Trivial** (operações `XOR` em vetor) | Sortear tamanhos de pilhas garantindo que a `XOR-sum` inicial não seja zero. | Aumentar quantidade de pilhas, tamanhos e reduzir o *shot-clock* por turno. | Opcional / Blitz |
| **Hex / Bridg-It** | Topologia combinatória e *Union-Find* | **Baixa** (grafo hexagonal + DSU) | Tabuleiro vazio $N \times N$ contra IA (*Monte Carlo Tree Search* leve ou heurística). | Aumentar dimensão do tabuleiro ($7 \times 7 \to 11 \times 11$) e profundidade da IA. | Opcional / Blitz |
| **Quarto / Sim / Yavalath** | Hipercubo $\{0,1\}^4$, Ramsey e tática | **Baixa** (operações bit a bit / grafos) | Tabuleiro inicial vazio contra IA (*Minimax* com poda alfa-beta). | Aumentar profundidade de busca da IA e reduzir tempo por lance (*shot-clock*). | Opcional / Blitz |
| **Xadrez / Go ($9\times9$) / Othello** | Busca em árvore, paridade e estabilidade | **Média** (gerador de lances + Flood Fill) | Partida completa ou problemas táticos (*Mate em N* / *Tsumego*) de banco offline. | Aumentar profundidade da IA e reduzir relógio (*Clássico $\to$ Rápido $\to$ Blitz*). | Opcional / Blitz |
| **Cubo Mágico (2D/3D)** | Teoria de grupos não abelianos e ciclos | **Baixa** (array de 54 faces + permutações) | Aplicar 20 a 25 giros aleatórios ortogonais ao cubo resolvido. | Passar do $2 \times 2 \times 2$ para $3 \times 3 \times 3$, $4 \times 4 \times 4$ e modo cronometrado. | Opcional / Speedrun |

---

## 4. Sugestão de Arquitetura Unificada (Para Desenvolvimento)

Se o objetivo for construir um **aplicativo único offline** reunindo vários desses jogos, a estrutura mais eficiente para evitar retrabalho é modularizar o sistema em três camadas desacopladas:

1. **Núcleo de Motor de Grid e Grafos (`CoreEngine`):**
   * Uma estrutura única de `Grid2D<T>` com suporte nativo a vizinhança ortogonal (4 direções), vizinhança de Moore (8 direções), coordenadas hexagonais, *Flood Fill* (BFS/DFS) e *Union-Find*. Mais de 80% dos jogos desta lista compartilham exatamente essas primitivas.
2. **Interface de Contrato por Jogo (`IPuzzleModule`):**
   * `Generate(difficultyLevel)` $\to$ Retorna o estado inicial e o gabarito.
   * `ValidateMove(state, action)` $\to$ Verifica regras locais em tempo real.
   * `CheckVictory(state)` $\to$ Valida condições globais (conexidade, somas, ciclos).
3. **Controlador de Sessão e Sobrecarga (`SessionDirector`):**
   * Gerencia o modo de treino: **Modo Zen** (sem relógio, foco em dedução pura) ou **Modo Treino Cruzado / Sobrecarga** (alterna automaticamente entre categorias diferentes a cada rodada vencida, reduzindo o tempo limite progressivamente e escalando a dificuldade).