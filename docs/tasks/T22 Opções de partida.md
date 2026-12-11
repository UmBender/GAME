---
id: T22
title: Opções de partida
status: done
wave: 4
branch: task/T22-match-options
depends_on: ["[[T08 Padrão visual]]", "[[T09 Dual N-Back]]", "[[T13 Somas de linha e coluna]]"]
adrs: ["[[ADR-T22-1 Match options beside the level]]"]
feature:
tutorial:
tags: [task, feature]
---

# T22 Opções de partida

## Goal

Cada jogo pode ter **opções de partida**: parâmetros de tamanho ou duração
que alongam a sessão sem mudar a dificuldade (decisão 3 de
[[Segunda leva de jogos]]). Uma opção **visível** aparece numa tela de
opções antes da partida, e o app lembra a última escolha. Uma opção
**oculta** segue a tabela de níveis do jogo, como hoje, e não aparece na
tela. Tornar visível uma opção oculta é mudar uma linha da declaração do
jogo, sem mexer no gerador. As partidas guardam as opções junto da seed, e
o histórico se separa por configuração. Os dez jogos da primeira leva
passam a declarar suas opções pela tabela de *Jogos já prontos*.

## Spec

Decisão nova de arquitetura, em ADR na etapa de spec:
`ADR-T22-1 Match options beside the level`. Ele faz `amends` de
[[ADR-T02-1 Game contract and match flow]] (o `generate` recebe as
opções) e de [[ADR-T03-1 Progress stored as a versioned JSON file]] (o
registro guarda as opções, e o formato sobe de versão). O que ele decide:

- O **nível** mede a dificuldade. A **opção** mede tamanho e duração.
- Uma opção é um inteiro com uma lista finita de valores permitidos, um
  rótulo em português e um **valor por nível** (`fromLevel`). Cada valor
  pode ter um texto próprio (ex.: no campo minado, `1` → "9 × 9, 10
  minas"). Sem texto, a tela mostra o número. Nenhum parâmetro de jogo usa
  texto livre nem números contínuos.
- `exposed = false` (oculta): o valor vem sempre de `fromLevel(level)`,
  e o jogo se comporta exatamente como antes da T22. `exposed = true`
  (visível): o valor vem da escolha do jogador. Sem escolha salva, vem de
  `fromLevel(level)`.
- O nível continua um só por jogo, qualquer que seja a configuração.
- Um jogo novo pode ter `maxLevel = 1` e só opções, quando nele a
  dificuldade não sobe.

### Jogos já prontos

Os níveis, os geradores e os testes atuais ficam como estão. A única
mudança é que o parâmetro passa a ser lido da opção resolvida.

| Jogo | Opção (id) | Valores | Visível | Por quê |
|------|------------|---------|---------|---------|
| T11 Apaga-luzes | `side` (lado) | 3–7 | **sim** | O lado só alonga a varredura. A dificuldade é o embaralhamento `K` do nível, limitado a `lado² − 1` |
| T15 Blitz binário | `minutes` (duração) | 1, 2, 3 | **sim** | A rodada mais longa só alonga a sessão. A meta fica proporcional: 10 acertos por minuto |
| T12 Deslizante | `side` | 3–5 | não | No 5×5 o lado também é dificuldade (paridade, profundidade) |
| T13 Somas de linha e coluna | `side` | 4–7 | não | Mais casas também é mais subconjuntos a considerar |
| T08 Padrão visual | `side` | 3–8 | não | Carga de memória |
| T09 Dual N-Back | `steps` (passos além de N) | 20, 30, 40 | não | Talvez seja só duração. A decidir depois |
| T14 Nim | `piles` (pilhas) | 3–6 | não | Muda a conta do XOR. A decidir depois |
| T06, T07, T10 | — | — | — | Todo parâmetro deles é carga de memória ou de dedução, ou seja, o nível |

O valor por nível de cada opção oculta é a coluna atual da tabela de
níveis da task do jogo. Exemplo: Deslizante, nível 3 → `side` 4.

### Critérios

- **AC-1** — Modelo: `GameOption` exige id não vazio, rótulo não vazio,
  valores não vazios e sem repetição, e `fromLevel(n)` dentro dos valores
  para todo nível do jogo. Ids repetidos num jogo são erro. Um texto de
  valor precisa ser de um valor permitido.
  *Testes:* `GameOptionTest > value text must belong to an allowed value`,
  `GameOptionTest > option rejects empty or repeated values`,
  `GameOptionTest > game rejects two options with the same id`,
  `GameOptionsRegistryTest > every option gives an allowed value for every level of every game`.
- **AC-2** — Resolução: `resolveOptions(game, level, chosen)` dá um valor
  para cada opção do jogo. Uma oculta ignora `chosen` e usa
  `fromLevel(level)`. Uma visível usa `chosen` quando o valor é permitido,
  e senão usa `fromLevel(level)`. Ids desconhecidos em `chosen` são
  ignorados.
  *Testes:* `OptionResolutionTest > hidden option follows the level even when chosen`,
  `OptionResolutionTest > exposed option uses an allowed choice`,
  `OptionResolutionTest > exposed option without a valid choice follows the level`,
  `OptionResolutionTest > unknown chosen ids are ignored`.
- **AC-3** — Contrato: `generate(level, seed, options)` recebe as opções
  resolvidas, e os mesmos nível, seed e opções dão os mesmos parâmetros em
  todo jogo. Com todas as opções ocultas, cada jogo gera exatamente o que
  gerava antes da T22 (os testes de propriedade existentes passam com as
  opções de `fromLevel`, sem afrouxar nada).
  *Testes:* `GameOptionsRegistryTest > same level seed and options give the same params for every game`,
  `GameOptionsRegistryTest > hidden options reproduce the level table for every game`.
- **AC-4** — Jogos com opção visível:
  - Apaga-luzes: `side` define o lado. O embaralhamento usa
    `min(K do nível, side² − 1)` toques.
  - Blitz binário: `minutes` define a rodada (`minutes × 60 000` ms) e a
    meta (`10 × minutes`).

  *Testes:* `LightsOutGameTest > side option sets the board side`,
  `LightsOutGameTest > scramble is capped below the cell count of a small side`,
  `BinaryBlitzGameTest > minutes option scales the round and the target`.
- **AC-5** — Registro: `MatchRecord` ganha `options: Map<String, Int>`
  (as opções resolvidas). O arquivo de progresso sobe de versão. Um
  arquivo da versão anterior carrega cada registro com as opções de
  `fromLevel(level)` do jogo, e um jogo desconhecido fica com opções
  vazias.
  *Testes:* `ProgressStoreTest > record keeps its options across save and load`,
  `ProgressStoreTest > previous version file loads with options derived from the level`.
- **AC-6** — Histórico por configuração: `ProgressBook.historyOf(gameId,
  options)` devolve só as partidas daquele jogo com exatamente aquelas
  opções, na ordem. O nível (`progressOf`) não depende das opções.
  *Testes:* `ProgressBookTest > history of a configuration keeps only its matches`,
  `ProgressBookTest > level is shared by every configuration of a game`.
- **AC-7** — Escolha salva: a última escolha das opções visíveis de cada
  jogo fica salva no arquivo de progresso e volta ao abrir o app.
  *Testes:* `ProgressStoreTest > chosen options survive save and load`.
- **AC-8** — Tela: a tela do jogo mostra o botão "Opções" só quando o jogo
  tem pelo menos uma opção visível. Na tela de opções, cada opção visível
  tem seus valores (ou os textos deles) para tocar. A escolha vale para a próxima partida e
  fica salva (AC-7). Opção oculta nunca aparece.
  *Testes:* `OptionsScreenTest > options button appears only with an exposed option`,
  `OptionsScreenTest > hidden option is never listed`,
  `OptionsScreenTest > chosen value starts the next match with it`.
- **AC-9** — Resultado: a tela de resultado mostra as opções da partida
  ao lado da seed, com rótulo e valor, ou o texto do valor quando houver
  (ex.: "Lado: 5", "Campo: 9 × 9, 10 minas").
  *Testes:* `ResultScreenTest > result shows the match options next to the seed`.

### Assinaturas

- `core.game.GameOption(id, label, values, valueTexts = emptyMap(), exposed = false, fromLevel)`, com `textOf(value)`.
- `GameInfo.options: List<GameOption> = emptyList()`.
- `core.game.resolveOptions(info: GameInfo, level: Int, chosen: Map<String, Int>): Map<String, Int>`.
- `Game.generate(level, seed, options: Map<String, Int>)`; `generate(level, seed)` vira atalho com `resolveOptions(info, level, emptyMap())`.
- `MatchRecord.options: Map<String, Int> = emptyMap()`.
- `ProgressBook.chosen: Map<String, Map<String, Int>>`, `chosenOf(gameId)`, `choose(gameId, options)`, `historyOf(gameId, options)`.
- `ProgressStore(file, optionsFromLevel: (gameId, level) -> Map<String, Int>)`; formato versão 2 (`StoredFileV2`), versão 1 migrada ao carregar.
- `app.ui.options.OptionsScreen`: lista as opções visíveis; o `MatchScreen` mostra o botão "Opções" (tag `options-button`) quando há alguma.

## Out of scope

- Uma tela de histórico. A T22 só deixa o histórico pronto para ser
  filtrado por configuração (AC-6).
- Decidir de vez as opções ocultas da tabela (Deslizante, Somas, Padrão,
  N-Back, Nim). Tornar uma delas visível é uma mudança de uma linha com um
  teste, numa task futura.
- Opções dos jogos da segunda leva: cada task de jogo declara as suas.

## Files owned

- `core/src/main/kotlin/dev/game/core/game/` (`Game.kt`, `MatchRecord.kt`,
  novo `GameOption.kt`)
- `core/src/main/kotlin/dev/game/core/progress/ProgressBook.kt`
- Os `*Game.kt` dos dez jogos (declaração das opções e leitura delas)
- `app/src/main/kotlin/dev/game/app/storage/`
- `app/src/main/kotlin/dev/game/app/MainActivity.kt` e `GameApp` (ligar o
  `ProgressStore` às opções dos jogos e a navegação para a tela de opções)
- `app/src/main/res/values/strings.xml` (textos novos)
- `app/src/main/kotlin/dev/game/app/ui/match/`,
  `app/src/main/kotlin/dev/game/app/ui/result/` e uma tela nova de opções
  (`app/src/main/kotlin/dev/game/app/ui/options/`)
- Os testes nomeados nos ACs (e os que constroem `GameInfo`/`ProgressStore`)

## Subtasks (one commit each)

- [x] spec — `docs(T22): specify match options`
- [x] tests — `test(T22): add failing tests for match options`
- [x] models — `feat(T22): add match option models`
- [x] behaviour — `feat(T22): resolve and store match options`
- [x] quality — `chore(T22): pass check`
- [x] docs — `docs(T22): record match options log`

## Learning path

Depois da T03 (progressão) e dos dez jogos da primeira leva.

## Log

- 2026-12-10 — Criada a partir da decisão 5 de [[Segunda leva de jogos]].
  Depende de T08, T09 e T13 para migrar os dez jogos de uma vez. Os jogos
  T23–T34 dependem dela.
- 2026-12-10 — TEST REPAIR: `OptionsScreenTest > options button appears only with an exposed option` chamava `setContent` duas vezes (o Compose não deixa); a segunda configuração virou mudança de estado. Mesmo AC-8, mesmas asserções.
- 2026-12-10 — DECISÃO PENDENTE DO DONO: a tela do Blitz binário (`ui/games/binary/BinaryScreen.kt`, `BinaryTexts.kt`, fora dos *Files owned*) passou a ler `state.roundMillis`/`state.target`; sem isso a opção `minutes` acabaria a rodada em 60 s. O botão "Opções" fica no topo da partida; abrir as opções descarta a partida em curso sem registro, e "Voltar" começa uma partida nova com a escolha. As opções ocultas (Deslizante, Somas, Padrão, N-Back, Nim) só são declaradas: o gerador ainda lê a tabela de níveis, então torná-las visíveis exige ler a opção no gerador.
- 2026-12-10 — Passo 6: `koverVerify` do `:app` estava em 95,67 % (< 97 %). Cobertura nova: `GameAppTest > options chosen during a match are saved and start a new match` (Partida → Opções → nova partida, escolha salva) e `MainActivityTest > legacy options …` (a migração da versão 1 saiu de um lambda do `MainActivity` para `legacyOptionsOf`, sem mudar o comportamento). `@Suppress("LongParameterList")` no `MatchScreen`, com o motivo no KDoc; constantes no lugar dos números mágicos das opções do Blitz binário e do N-Back (detekt). `./gradlew check koverVerify` e `./gradlew :core:test -Pfuzz` verdes.
- 2026-12-10 — Passo 7: status `review`. Commits: `5e5f1a3` spec, `db659b6` testes, `eeb9b8a` modelos, `58027e0` reparo de teste, `d6487a2` comportamento, `6cf51bf` qualidade. A task não mudou testes instrumentados. Verificação manual pendente no aparelho: abrir "Opções" numa partida do Apaga-luzes e do Blitz binário, escolher outro valor, voltar e conferir que a partida nova usa a escolha e que ela continua depois de reabrir o app; conferir que um `progress.json` antigo (versão 1) carrega com as opções do nível.
- 2026-12-10 — O dono pediu a integração da onda 4: status `done`,
  integrada na `main`. As decisões pendentes e checagens manuais acima
  continuam abertas para o dono conferir no celular.
- 2026-12-10 — O dono aceitou as escolhas das decisões pendentes acima,
  como implementadas. Decisões pendentes da T22 resolvidas.
