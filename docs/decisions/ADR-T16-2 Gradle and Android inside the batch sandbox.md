---
id: ADR-T16-2
title: Gradle and Android inside the batch sandbox
status: accepted
kind: decision
date: 2026-12-09
task: T16
builds_on: ["[[ADR-T16-1 Unattended batch runner ported from popis]]", "[[ADR-T01-1 Toolchain versions and test wiring]]"]
amends: []
supersedes: []
reverts: []
superseded_by:
reverted_by:
tags: [adr]
---

# ADR-T16-2 Gradle and Android inside the batch sandbox

## Context

O `sandbox.sh` do popis deixa o `$HOME` inteiro só leitura e esconde as
credenciais. Um build Android precisa de mais: o Gradle grava caches,
wrapper e arquivos temporários em `~/.gradle`, e o plugin Android grava
em `~/.android`. Três coisas de fora do sandbox continuam alcançáveis
pela rede local, que o sandbox mantém aberta para a API:

- **daemons do Gradle e do Kotlin** do dono: o cliente do Gradle acha um
  daemon compatível pelo registro em `~/.gradle/daemon` e manda o build
  para ele por `localhost`; o build rodaria fora do `bwrap`. O compilador
  do Kotlin faz o mesmo com `~/.local/share/kotlin/daemon`;
- **init scripts**: um `~/.gradle/init.d/*` ou `~/.gradle/init.gradle`
  deixado por uma sessão rodaria em todo build, inclusive nos gates que o
  runner roda e nos builds do dono;
- **o servidor do `adb`** em `localhost:5037`, com o celular do dono
  plugado: `installDebug`, `uninstallAll` e os testes instrumentados
  (que desinstalam o app) mexem nele. A lista de negação é de texto e não
  pega `./gradlew iD` (abreviação de `installDebug`).

## Decision

Dentro de `sandbox.sh`:

1. **`GRADLE_USER_HOME`** (`~/.gradle` por padrão): a raiz continua só
   leitura; as subpastas de trabalho (`caches`, `wrapper`, `native`,
   `jdks`, `.tmp`, `workers`, `notifications`, `kotlin-profile`,
   `android`, e as que já existirem) são montadas graváveis, criadas
   antes se faltarem. `init.d/` fica só leitura. Assim `init.gradle*` e
   `gradle.properties` não podem ser criados nem mudados.
2. **Daemons isolados:** `~/.gradle/daemon` e `~/.local/share/kotlin`
   viram `tmpfs` privados. Um build no sandbox sobe os próprios daemons,
   que morrem com o sandbox (`--unshare-pid`, `--die-with-parent`).
3. **Android:** `ANDROID_USER_HOME=/tmp/android-user` (no `/tmp`
   privado); `~/.android` escondido (`adbkey`, `debug.keystore`). O APK
   de debug de um build no batch é assinado por uma chave descartável,
   o que também impede instalá-lo por cima do app do dono. A SDK
   (`ANDROID_HOME`) e o Java do sdkman ficam só leitura, como o resto do
   sistema.
4. **`adb` sem servidor:** `ANDROID_ADB_SERVER_PORT` e
   `ADB_SERVER_SOCKET` apontam para uma porta onde não há servidor; o
   `/dev` mínimo do `bwrap` não tem `/dev/bus/usb`, então um servidor que
   o build suba ali não vê aparelho nenhum. A lista de negação também
   recusa `adb`, `installDebug`, `uninstall…` e `connected…` pelo texto.
5. **Autoteste:** `batch.sh check` roda `./gradlew --offline -q help` no
   sandbox, para provar que o Gradle funciona com essas montagens.

## Alternatives considered

- **`~/.gradle` inteiro gravável** com `init.d`/`init.gradle*` só leitura
  — o `bwrap` cria no `$HOME` do dono o ponto de montagem de um arquivo
  que não existe, deixando lixo; e qualquer arquivo novo na raiz ficaria
  livre.
- **`GRADLE_USER_HOME` separado para o batch** — baixaria de novo todas
  as dependências (sem rede para a SDK, o build falharia) e dobraria o
  disco.
- **`--unshare-net`** — corta o `adb` e os daemons, mas também a API do
  agente.
- **`org.gradle.daemon.registry.base` por propriedade** — não cobre o
  daemon do Kotlin, e um `-D` a mais na linha de comando da sessão pode
  ser desfeito por ela; a montagem não.

## Consequences

- O primeiro build de cada sessão sobe daemons frios (mais lento, mais
  memória no escopo do batch).
- Uma dependência nova que precise de download funciona (os caches são
  graváveis), mas continua exigindo ADR, pela regra de processo.
- Um componente novo da SDK não pode ser instalado no batch: a task fica
  `blocked-env`, e o dono instala no plano.
- Uma pasta nova que o Gradle queira criar na raiz de `~/.gradle` falha
  no sandbox; o autoteste do `check` mostra isso antes da noite.

## Rollback plan

Voltar o `sandbox.sh` à versão do popis (o `$HOME` inteiro só leitura)
torna o batch inútil para builds Android; o rollback de verdade é o do
[[ADR-T16-1 Unattended batch runner ported from popis]].
