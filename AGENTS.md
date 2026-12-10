# GAME — jogos de lógica matemática e memória

App Android de uso pessoal (APK instalado à mão, sem Play Store) com um
conjunto de jogos curtos de pensamento lógico-matemático e memória. Stack
(ADR-0001): Kotlin + Jetpack Compose, com JUnit 5, Kotest (propriedades),
Robolectric (telas na JVM) e testes instrumentados no aparelho.

## Onde as coisas ficam

- `docs/`: vault do Obsidian com tasks, decisões (ADRs), arquitetura e
  modelos de nota. Comece por `docs/Home.md`.
  - `docs/tasks/`: uma nota por task. A nota é a fonte da verdade do status.
  - `docs/decisions/`: ADRs, append-only (ver *Decisões*).
  - `docs/templates/`: modelos de Task, ADR, Feature, Proposal e Tutorial.
  - `docs/proposals/`: ideias ranqueadas para o dono decidir.
- `core/`: módulo **Kotlin/JVM puro** (sem Android). RNG com seed, relógio
  injetável, tipos base, geradores de jogos, verificadores, motor da partida
  e regras de pontuação.
- `app/`: módulo Android. **Só aqui** entram Compose, `Context`, Activity e
  persistência.
- `core/src/test/.../regressions/` e `app/src/test/.../regressions/`: um
  arquivo por bug corrigido (ver *Testes de regressão*).
- `app/src/androidTest/`: testes instrumentados, só fluxos críticos.

Tudo em `core/` é Kotlin puro. Não usa Android, `kotlin.random.Random`
padrão, `java.util.Random`, `Math.random`, `System.currentTimeMillis`,
`System.nanoTime` nem `Instant.now()`/`LocalDateTime.now()`. Por isso roda
e é testado na JVM, sem emulador. A separação em módulos Gradle garante
que `core` nem compila se importar Android.

## Skills de agente

- **`implement-task`** (`/implement-task T02`): implementa uma task de
  `docs/tasks/` seguindo este fluxo, um commit por passo.
- **`batch-tasks`** (`/batch-tasks plan T13 T08 …`): planeja com o dono uma
  fila de tasks e entrega o comando `.claude/skills/batch-tasks/batch.sh
  run`, que as implementa sem ninguém olhando, uma sessão por fase, num
  sandbox `bwrap` (ADR-T16-1, ADR-T16-2). O estado fica em `.batch/`
  (ignorado pelo git); `batch.sh status|report` de manhã.

## Jogos

Todo jogo tem um ícone próprio (ADR-T21-1): um vetor
`app/src/main/res/drawable/ic_game_<id>.xml` com um desenho branco que
mostra a mecânica do jogo sobre uma cor só dele. O `PlayableGame` exige o
ícone, e o `GameIconsTest` recusa cor ou desenho repetido. A task de um
jogo novo tem um AC de ícone no spec, com a cor e o desenho escolhidos.

## Idioma

- Código, identificadores, nomes de teste e mensagens de commit: inglês.
- Notas do vault (`docs/`) e textos do app: português.

## Fluxo de uma task (SDD + TDD)

O spec é escrito antes do código, e os testes são escritos e commitados
**antes** do código que os faz passar.

Status: `todo` → `ready` → `in-progress` → `review` → `done`
(ou `rolled-back`). Uma task fica `ready` quando todas as `depends_on`
estão `done`.

`dropped` é a task que o dono decidiu não fazer. A nota é mantida, com o
motivo no *Log*. Quem dependia dela precisa ter o spec e o `depends_on`
revistos.

Cada passo é um commit:

1. **Branch**: `git switch -c task/<ID>-<slug> main`.
2. **Spec** (`docs`): cada critério `AC-n` da nota nomeia o(s) teste(s) que
   o provam. Decisões novas de arquitetura viram ADRs. O status vai para
   `in-progress`.
3. **Testes** (`test`): um ou mais testes para cada `AC-n`. Rode-os e
   confirme que falham **pelo motivo certo** (comportamento ausente, não
   erro de digitação). Este commit é vermelho de propósito.
4. **Modelos** (`feat`): tipos, interfaces e assinaturas. Os corpos podem
   ser `TODO()`. Compila; os testes de comportamento ainda falham.
5. **Comportamento** (`feat`): implemente até todos os testes passarem.
6. **Qualidade** (`refactor`/`chore`): `./gradlew check` verde. Refatore sem
   mudar comportamento e remova todo `TODO()` deixado no passo 4.
7. **Docs** (`docs`): marque os subtasks e preencha o *Log* da nota. O status
   vai para `review`, e os ADRs são atualizados.

Pule um passo só se ele não produzir nada (ex.: task sem modelos novos) e
diga o porquê no *Log* da nota.

Regras:

- `main` está sempre verde. Commits vermelhos só existem em branches de task
  (passos 3–4).
- Precisou de algo fora do spec? Pare e corrija a nota da task antes.
- Ao terminar, informe a branch, os commits (`git log --oneline main..`), o
  resultado de `./gradlew check` e qualquer desvio do spec.

## Testes

### Camadas

| Camada | Ferramenta | Onde | Para quê |
|--------|------------|------|----------|
| Unitário | JUnit 5 + Kotest assertions | `core/src/test/` | funções puras: geradores, verificadores, motor, pontuação |
| Propriedade | Kotest property | `core/src/test/`, arquivos `*PropTest.kt` | invariantes sobre muitas entradas aleatórias |
| Tela | Compose UI test + Robolectric | `app/src/test/` | comportamento da tela na JVM: tocar, acertar, fim do tempo |
| Regressão | JUnit (ou instrumentado) | pacote `regressions` | um arquivo por bug corrigido, para sempre |
| Instrumentado | Compose UI test no aparelho | `app/src/androidTest/` | o app de verdade, só fluxos críticos |

### Regras para escrever testes

- Nome no formato `<sujeito> <condição> <resultado esperado>`, com nomes
  entre crases: ``fun `checker accepts digits in any order`()``. Estrutura
  Arrange–Act–Assert.
- **Determinismo.** Toda aleatoriedade vem do RNG com seed de `core`, e todo
  tempo vem do relógio injetado. Nos testes, use uma seed fixa e um relógio
  falso (`mainClock` manual nos testes de Compose). Um teste que passa às
  vezes é um bug: corrija a causa, não tente de novo.
- **Pureza verificada.** Um teste (`PurityTest`) falha se fontes de acaso ou
  de tempo do sistema aparecerem em `core/src/main` fora de `core/Rng.kt` e
  `core/Clock.kt`, ou em `app/src/main` fora do ponto único que injeta o
  relógio real.
- **Todo gerador** tem um teste de propriedade. Para muitas seeds e cada
  nível, ele verifica três coisas:
  1. a resposta canônica é aceita;
  2. o problema respeita os limites do nível (faixas, solução única,
     tamanho da sequência);
  3. a mesma seed gera o mesmo problema.
- **Todo verificador de resposta** tem uma tabela de casos que inclui formas
  equivalentes aceitas e quase-acertos rejeitados.
- Teste pelo comportamento público, não por detalhes internos.
- **Nunca enfraqueça um teste para ele passar.** Isso inclui trocar o valor
  esperado, afrouxar uma asserção, apagar um caso, adicionar `@Disabled`/
  `@Ignore` ou reduzir o número de iterações de propriedade. Se o teste
  estiver errado, explique no *Log* da task e corrija em commit próprio,
  antes da mudança de código.
- Testes focados ou desligados (`@Disabled`, `@Ignore`, `f`-prefix do
  Kotest, `enabled = false`) nunca são commitados: `FocusedTest` falha.

### Testes de regressão

Todo bug corrigido ganha um teste de regressão escrito **antes** da
correção. Isso vale para bugs achados ao usar o app, por um teste de
propriedade, em revisão ou durante outra task. Um bug sem task ganha uma
nota nova em `docs/tasks/` (para ter um `<ID>`) e a branch `fix/<slug>`.

**Bug achado durante uma task.** Primeiro decida de quem ele é: se não
aparece na base da branch, foi a task que o introduziu.

- **Da própria feature:** corrija na branch da task, com o teste de
  regressão antes da correção. Não crie task nova.
- **De fora da feature:** crie uma task de correção dedicada (nota com
  status `todo`: como reproduzir, esperado, obtido) e **não** o corrija na
  branch da feature. Commit: `docs(<ID novo>): record bug found during <ID>`.
  Se o bug impede os gates da task, pare e informe o dono.

1. **Reproduza.** Toda partida carrega a `seed` e os parâmetros que a
   geraram, e a tela de resultado os mostra. Para bugs de tela, anote a
   sequência de toques e o momento em que o bug aparece.
2. **Reduza ao mínimo.** Falha de propriedade: use o contraexemplo reduzido
   (shrink) que o Kotest imprime, com a seed dele. Bug em verificador:
   guarde o **problema literal**, não só a seed. Use a seed sozinha só
   quando o bug estiver no próprio gerador.
3. **Escreva o teste.** Crie `regressions/T<ID><Slug>RegressionTest.kt`.
   O arquivo começa com um comentário que descreve o bug em uma frase e diz
   o que deveria acontecer. Os dados ficam inline no teste.
4. **Confirme que falha** pelo motivo do bug e commite vermelho:
   `test(<ID>): add regression test for <bug>`.
5. **Corrija**: `fix(<ID>): <correção>`.
6. **Registre** no *Log* da task: o bug, a causa e o nome do teste.

Testes de regressão **nunca são apagados nem afrouxados**. Se uma mudança de
formato quebrar os dados de um deles, migre os dados e mantenha o teste.

### Quality gates

`./gradlew check` é o comando único (criado na T01). Ele roda:

| Gate | Tarefa | Precisa |
|------|--------|---------|
| Compilação | `compileKotlin` / `compileDebugKotlin` | zero erros, `allWarningsAsErrors` |
| Lint Kotlin | `ktlintCheck` + `detekt` | zero avisos |
| Android Lint | `lintDebug` | zero erros, `warningsAsErrors` |
| Testes | `test` (core + app via Robolectric) | tudo passa, incluindo propriedade e regressões |
| Build | `assembleDebug` | gera o APK |
| Runner do batch | `batchToolTest` (`python3 -m unittest` do skill `batch-tasks`) | tudo passa; em dia enquanto o skill não muda |

Fora do `check`:

- `./gradlew connectedDebugAndroidTest`: testes instrumentados (aparelho
  plugado via `adb` ou emulador), para tasks grandes ou integração.
- `./gradlew :core:test -Pfuzz`: propriedades com muito mais iterações e
  seed nova; no `check` a seed é fixa. Para reproduzir, `-PpropSeed=<seed>`.
- `./gradlew koverVerify`: cobertura com limiares por módulo. A cobertura
  só sobe: quando subir, atualize o limiar; baixar exige um ADR.
- `./gradlew installDebug`: instala no celular plugado.

### Definition of Done

- [ ] Todo `AC-n` tem pelo menos um teste passando.
- [ ] Todo bug corrigido tem um teste de regressão, commitado vermelho antes
      da correção.
- [ ] Todo gerador novo tem seu teste de propriedade.
- [ ] `./gradlew check` verde no último commit da branch.
- [ ] A cobertura não caiu.
- [ ] Decisões novas de arquitetura registradas como ADRs.
- [ ] Um commit por passo, seguindo *Commits*.
- [ ] Nota da task com status `review` e *Log* preenchido.

## Commits

Conventional Commits, com o id da task como escopo e um commit por passo do
fluxo:

```
<type>(<ID>): <resumo no imperativo, até 72 caracteres>

<opcional: o quê e por quê, quebrado em 72>

Refs: docs/tasks/<ID> <Título>.md
```

- Tipos: `docs` (spec, docs), `test` (testes, regressão), `feat` (modelos,
  comportamento), `fix` (correção de bug), `refactor`/`chore` (qualidade),
  `revert` (rollback).
- Branches: `task/<ID>-<slug>` e `fix/<slug>`. Integre na `main` com
  `git merge --no-ff`.
- **Autoria: os commits são só do usuário (o git user configurado).** Nunca
  adicione `Co-Authored-By`, "Generated with" ou qualquer menção a IA ou
  agente em commits, branches, PRs ou docs. Não use `--author` nem trailers.
- Nunca reescreva o histórico da `main`: sem force-push e sem squash.

## Decisões

Decisões de arquitetura são ADRs em `docs/decisions/`, feitos a partir de
`docs/templates/ADR.md`. O conjunto é um log **append-only**:

- Um ADR `accepted` nunca tem *Context*, *Decision* ou *Consequences*
  reescritos. Só mudam o `status` e os campos `superseded_by`/`reverted_by`.
- Mudar uma decisão é escrever um ADR novo com `amends`, `supersedes` ou
  `reverts` apontando para o antigo. Um rollback é um ADR `kind: rollback`
  junto com um commit `revert(...)`.
- Ids: `ADR-NNNN` para as decisões de fundação, `ADR-<task>-<n>` para as
  que nascem dentro de uma task.
- Status: `proposed` → `accepted` → (`superseded` | `reverted`).
- Dependência nova só entra com ADR.
