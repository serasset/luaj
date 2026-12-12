# CLAUDE.md

LuaJ: a Lua 5.2 interpreter and compiler written in Java. This is a personal fork
(version `3.0.6-GS`, `org.luaj` groupId) of the original luaj, targeting Java 11.
Work happens on `develop`; `master` is the release branch.

## Build & test

Maven multi-module project (parent `pom.xml`, packaging `pom`).

```sh
mvn clean install                 # build all modules + run tests
mvn -pl luaj-jse -am test         # test a single module (with its deps)
mvn -pl luaj-jse test -Dtest=TableConcatTest
```

Tests use JUnit 5 (Jupiter). `luaj-test` produces an aggregated JaCoCo report at `verify`.

## Deploy (`getalp` profile)

Artifacts are published only through the `getalp` profile in the parent `pom.xml`;
there is no default `distributionManagement`.

- Repository `getalp.repository` → `scpexe://getalp.imag.fr/opt/getalp/m2`
- Site `kaiko.getalp.org` → `scpexe://getalp.imag.fr/opt/dbnary/static/reports/${project.version}/`
- `scpexe://` uses the system `ssh`/`scp` (`wagon-ssh-external` build extension), so it needs
  working SSH access to `getalp.imag.fr`. You can set a username or key for those server ids in `~/.m2/settings.xml`.
- The profile also adds `gitflow-maven-plugin` (git-flow releases: `develop` → `release/x.y.z-GS` → `master` + tag).

```sh
mvn -Pgetalp clean deploy                     # build, test, attach sources, upload to getalp m2
mvn -Pgetalp site site:deploy                 # optional: publish reports
mvn -Pgetalp gitflow:release-start / gitflow:release-finish   # version bump, merge, tag
```

Versions use a `-GS` suffix (tags `3.0.2-GS`, `3.0.4-GS`). Release versions are not `-SNAPSHOT`.

## Modules

| Module | Depends on | Purpose |
|---|---|---|
| `luaj-core` | — | Platform-neutral VM: values, interpreter, bytecode compiler, standard libs. Must stay CLDC-compatible (no JSE-only APIs). |
| `luaj-jse` | core, BCEL | Java SE platform: JSE libs, `luajava` reflection bridge, Lua→JVM bytecode compiler, JSR-223 script engine, JavaCC parser, CLI tools. |
| `luaj-jme` | core (CLDC 1.1 stubs, provided) | Java ME platform bindings. |
| `luaj-test` | core, jse, jme, microemulator | Cross-platform integration tests: compatibility, regressions, errors, Lua 5.2.1 test suite (scripts in `src/test/resources`). |

`examples/` (jse, jme, android, maven, lua scripts) is not part of the Maven build.

## Packages

### luaj-core (`luaj-core/src/main/java`)
- `org.luaj.vm2` — core VM. `LuaValue` is the root of the value hierarchy
  (`LuaNil`, `LuaBoolean`, `LuaNumber`/`LuaInteger`/`LuaDouble`, `LuaString`,
  `LuaTable`, `LuaFunction`/`LuaClosure`, `LuaUserdata`, `LuaThread`).
  `Varargs` / `TailcallVarargs` for multiple values; `Globals` is the global
  environment + loader/compiler hooks; `LuaClosure` is the bytecode interpreter;
  `Prototype`, `LoadState` (undump), `UpValue`, `Metatable`, `WeakTable`, `LuaError`.
- `org.luaj.vm2.compiler` — Lua source → Lua 5.2 bytecode (`LuaC`, `LexState`,
  `FuncState`, `DumpState`).
- `org.luaj.vm2.lib` — standard libraries (`BaseLib`, `StringLib`, `TableLib`,
  `MathLib`, `OsLib`, `IoLib`, `CoroutineLib`, `DebugLib`, `PackageLib`, `Bit32Lib`)
  plus function base classes (`ZeroArgFunction` … `VarArgFunction`, `LibFunction`).

### luaj-jse (`luaj-jse/src/main/java`)
- default package — CLI entry points `lua`, `luac`, `luajc`.
- `org.luaj.vm2.lib.jse` — `JsePlatform` (standard globals setup), JSE overrides
  of base/io/os/math/string libs, `LuajavaLib` and the Java interop layer
  (`CoerceJavaToLua`, `CoerceLuaToJava`, `JavaClass`, `JavaInstance`, `JavaMethod`, …).
- `org.luaj.vm2.luajc` — compiles Lua prototypes directly to JVM bytecode via BCEL
  (`LuaJC`, `JavaGen`, `JavaBuilder`, `JavaLoader`).
- `org.luaj.vm2.ast` — AST node types and `Visitor` used by the JavaCC parser.
- `org.luaj.vm2.parser` (+ `.lua51`, `.lua52`) — generated at build time from
  `src/main/javacc/*.jj` into `target/generated-sources/javacc`. Edit the `.jj`, not the output.
- `org.luaj.vm2.script` — JSR-223 `LuaScriptEngine` (registered in `META-INF/services`).
- `org.luaj.vm2.server` — `Launcher` / `LuajClassLoader` for isolated per-classloader Lua instances.

### luaj-jme (`luaj-jme/src/main/java`)
- `org.luaj.vm2.lib.jme` — `JmePlatform`, `JmeIoLib`.

## Tests
- `luaj-core/src/test` — unit tests of core types (`LuaTable`, strings, varargs, metatables, weak tables).
- `luaj-jse/src/test` — `org.luaj.jse` (fragments, require, string matching, table lib) and
  `org.luaj.vm2.lib` / `script` tests.
- `luaj-test/src/test` — script-driven suites comparing output against expected results.
