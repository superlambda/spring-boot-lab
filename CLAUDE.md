# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Important: user writes the examples by hand

The labs in `docs/interview/spring-boot-interview-20-examples.md` are written **manually by the user**. Do not auto-generate, extract, materialize, or scaffold example projects, test classes, or `pom.xml` copies unless the user explicitly asks. The repository intentionally contains only the minimal base `pom.xml` and docs. Do not run the extractor script embedded in the doc as project code.

The user's emphasis: they want to preserve the "手感" (hands-on feel) of writing each example themselves. Provide analysis/explanations when asked, not code generation.

## Project overview

- A hand-written Spring Boot lab based on the 20 interview examples doc (`docs/interview/spring-boot-interview-20-examples.md`, Chinese).
- Baseline: Spring Boot 4.2.1 (parent/BOM), Java 21 (`java.version=21`; doc examples are Java 17+ compatible), Maven 3.10+.
- Local JDKs are Oracle 26 / Homebrew 27; Maven compiles with release 21.
- Root `pom.xml` is an aggregator only (`<packaging>pom</packaging>` + `<modules>`, no parent, no dependencies) so VS Code imports all experiments and Maven can batch-build them. Each experiment's own `pom.xml` (e.g. `ex01-a/pom.xml`) is the doc's "公共最小底座" (`spring-boot-starter` + `spring-boot-starter-test`) copied with its own `artifactId`; when a new experiment is added, its module entry must be added to the root `<modules>`.- Docker is available locally (needed by `ex15-c` Testcontainers; it may be skipped if unavailable).

## Commands

```bash
mvn test                          # run tests in current project
mvn -Dtest=Ex01ATest test         # run a single test class
mvn -f exNN-x/pom.xml test        # run one experiment project once it exists
```

There is no lint step configured. Validate the POM with `mvn validate`.

## Commit message rule

Do **not** add `Co-Authored-By: Claude Code <noreply@anthropic.com>` or any similar AI attribution / "Generated with Claude Code" lines to commit messages. The user explicitly does not want them.

## Experiment structure and isolation rules

Each `exNN-x` (A/B/C/D, 64 total) is an independent Maven project; do not combine experiments into one module. Expected layout (paths in the doc are relative to the lab root):

```text
spring-boot-lab/
├── pom.xml                  # minimal base, kept as template
├── docs/
└── exNN-x/
    ├── pom.xml              # copy of base + this example's dependencies
    └── src/test/java/ExNNXTest.java
```

### Why experiments must stay separate

- **Dependencies alter auto-configuration**: MVC + WebFlux in one module makes Boot pick MVC; Security changes access behavior on existing routes; JDBC/JPA adds DataSource/JPA auto-configuration.
- **Resources are classpath-global**: `ex01-d`'s `AutoConfiguration.imports` would make every `@EnableAutoConfiguration` app in the same module discover `Ex01DTest$Acme`; likewise `application.properties` (`ex18`), `validationmessages*.properties` (`ex16-c`), `pricing/default.properties` (`ex19-c`).
- **Scanning / default package**: most tests sit in the default package with explicit configuration; a default-package `@SpringBootApplication` could scan other experiments' classes.
- **Different build plugins**: `ex19-d` uses `spring-boot-maven-plugin` (prod profile) and `native-maven-plugin`; other experiments must not inherit these.

### Rules and workflow

- Copy the base `pom.xml` per experiment, change `artifactId` to the directory name, and add only that example's declared dependencies (`templates/exNN-dependencies.xml` in the doc). Never put all starters together (e.g. 04/13 add `spring-boot-starter-jdbc` + `h2`; 14 adds `spring-boot-starter-webflux` + `reactor-test`).
- Keep each experiment's resources local (`src/test/resources`): `ex01-d`'s `AutoConfiguration.imports`, `ex16-c`'s `validationmessages*.properties`, `ex18`'s `application.properties`, `ex19-c`'s `pricing/default.properties`.
- Tests are mostly in the default package with explicit `@Configuration`/`ApplicationContextRunner`/`classes`; do not add a default-package `@SpringBootApplication` that scans the whole classpath. `ex08` and `ex19-d` use named packages (`interview.boot.ex08a`, `interview.boot.ex19d`, etc.).
- `ex19-d`'s AOT/native build plugin config lives only in its own POM.
- Test class names are unique across the doc; H2 in-memory DB names (`ex04a`, `ex13b`, …) are unique too — keep them unique, and avoid fixed ports. Each project runs in its own Maven process/JVM.
- Start by confirming the environment with base-only examples (`ex01-a`, `ex02-a`, `ex03-x`, `ex06-x`, `ex18-a`, `ex20-x`). Then follow the doc's Part 1–2 (01–07), Part 3–4 (08–13), Part 5–6 (14–20) order. Java code in the doc uses Tab indentation.
- Per experiment: create directory → copy base POM and edit `artifactId` → add only that example's dependencies → write the test at the doc's path → create `src/test/resources` only if needed → run `mvn -Dtest=ExNNXTest test` (or `mvn -f exNN-x/pom.xml test`). Batch runs invoke each project separately; never merge them into one module.
- The project targets Java 21 (LTS) while the doc's own snippets mention a Java 17 baseline; release 21 is compatible with all examples. Don't downgrade `java.version`; keep 21 unless the user asks to change it.
