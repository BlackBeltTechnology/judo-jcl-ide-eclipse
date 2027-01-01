# JUDO JCL IDE Eclipse - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-jcl-ide-eclipse
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21 (Zulu JDK)
**Build System:** Maven 3.8.x with Tycho 4.0.13 (Eclipse/OSGi plugin packaging)

1. Eclipse IDE plugin that integrates JCL (JUDO Configuration Language) script editing into the Sirius-based JUDO modeler
2. Provides embedded Xtext editors with syntax highlighting, error markers, and smart content assistance aware of ESM model types
3. Supports dual editing: standalone script editor (`ScriptEditorPart`) and in-place EEF properties panel widget (`JclSiriusWidget`)
4. Implements multi-layer validation: Xtext syntax, semantic script building, and Epsilon EVL constraints
5. Includes code templates for common JCL patterns (control flow, variable declarations, instance management)

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
judo-jcl-ide-eclipse/
├── sirius/                  # Core Eclipse plugin (editors, validators, content assist)
│   ├── META-INF/            # OSGi bundle manifest and plugin.xml extensions
│   ├── src/main/java/       # Java source (31 classes across 6 packages)
│   ├── src/main/epsilon/    # Epsilon EVL validation scripts
│   └── templates/           # JCL code templates (11 snippets)
├── feature/                 # Eclipse feature descriptor
├── site/                    # P2 update site repository
├── sirius-test/             # Test module (currently disabled)
├── .github/                 # CI/CD workflows and templates
├── .mvn/                    # Maven wrapper config, JVM options, extensions
├── openspec/                # OpenSpec change management
└── pom.xml                  # Root POM (multi-module)
```

## Core Modules

### Plugin Layer

| Module | Type | Purpose |
|--------|------|---------|
| `sirius/` | `eclipse-plugin` | Core plugin: Xtext-based script editors, Sirius/EEF integration, content assist providers, validation pipeline, Guice DI configuration |

### Packaging Layer

| Module | Type | Purpose |
|--------|------|---------|
| `feature/` | `eclipse-feature` | Feature descriptor listing included plugins for Eclipse installation |
| `site/` | `eclipse-repository` | P2 update site for distributing the plugin via Eclipse update mechanism |

### Test Layer

| Module | Type | Purpose |
|--------|------|---------|
| `sirius-test/` | `eclipse-test-plugin` | Content assist tests (`JclContentAssistTest`); currently commented out in root pom.xml |

## Technology Stack

### Core Technologies
- **Xtext 2.39.0** — Language framework providing parser, editor infrastructure, content assist, and validation for JCL grammar
- **Eclipse Sirius** — Graphical modeling framework; plugin integrates via EEF custom widgets and external Java actions
- **Eclipse EEF** — Properties panel framework; `JclSiriusEefLifecycleManagerProvider` manages custom "operationBody" widget lifecycle
- **Epsilon 2.8.0** — Model validation via EVL (Epsilon Validation Language) constraints in `.evl` files
- **Eclipse EMF** — Metamodeling framework; all JUDO domain models (JCL, JQL, ESM, Expression, Script, Measure) are EMF-based
- **Google Guice** — Dependency injection; configured via `SiriusJclDslRuntimeModule` and `SiriusJclDslUiModule`

### JUDO Meta Dependencies
- **judo-meta-jcl** — JCL metamodel and DSL grammar
- **judo-meta-jql** — JQL (JUDO Query Language) metamodel
- **judo-meta-esm** — Entity Structure Model (domain model types, operations, attributes)
- **judo-meta-expression** — Expression language metamodel
- **judo-meta-script** — Script metamodel and builders (JclScriptBuilder)
- **judo-meta-measure** — Measure/unit metamodel

### Build & Quality
- **Maven 3.8.x** with `./mvnw` wrapper
- **Tycho 4.0.13** — Eclipse/OSGi build, P2 repository management
- **Xtend Maven Plugin** — Xtend code generation
- **JaCoCo 0.8.16** — Code coverage
- **SonarQube** — Code quality metrics (sonar.judo.technology)
- **Flatten Maven Plugin 1.1.0** — CI-friendly POM flattening for `${revision}` support
- **Lombok 1.18.48** — Java boilerplate reduction
- **JUnit 5.8.1** — Testing framework

## Build Commands

All commands use the Maven wrapper (`./mvnw`). Standard `mvn` works if Maven 3.8.x is on the PATH.

```bash
# Full build and local install
./mvnw clean install

# Run tests (enable sirius-test in root pom.xml first)
./mvnw clean test

# Build with signing and Nexus deployment
./mvnw -B -Drevision=<version> -Psign-artifacts -Prelease-judong deploy

# Deploy P2 update site only
./mvnw -B -Dtycho.mode=maven -Prelease-dummy,release-p2-judong -DdeployOnly -DskipTests=true -DskipModules=true deploy

# Run Sonar analysis
./mvnw -B -Dsonar.projectKey=judo-jcl-ide-eclipse -Dsonar.host.url=https://sonar.judo.technology sonar:sonar
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Activates submodules (active by default) |
| `sign-artifacts` | GPG-signs artifacts for release |
| `release-dummy` | Deploys to local dummy repository for testing |
| `release-judong` | Deploys to BlackBelt Nexus (judong-nexus-distribution) |
| `release-central` | Deploys to Maven Central via Sonatype OSSRH |
| `release-p2-judong` | Deploys P2 update site to Nexus WebDAV repository |
| `generate-github-asciidoc-diagrams` | Generates CI flow diagrams for documentation |
| `update-source-code-license` | Updates EPL-2.0 license headers in source files |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Root POM — module declarations, P2 repositories (via `mvn:` URLs), dependency versions, profiles |
| `sirius/META-INF/MANIFEST.MF` | OSGi bundle metadata — dependencies, exported packages, activation policy |
| `sirius/META-INF/plugin.xml` | Eclipse extension point registrations (EEF lifecycle, Epsilon tools, editors, preferences) |
| `sirius/build.properties` | Tycho build includes (source dirs, META-INF, templates) |
| `sirius/templates/templates.xml` | 11 JCL code templates for the embedded editor |
| `sirius/src/main/epsilon/validations/*.evl` | Epsilon EVL validation constraints for Operations |
| `feature/feature.xml` | Eclipse feature descriptor listing included plugins |
| `site/category.xml` | P2 update site category definitions |
| `.mvn/jvm.config` | JVM args for Maven build (memory, module opens, Tycho mirrors) |
| `.mvn/extensions.xml` | Maven extensions (tycho-pomless, wagon-webdav) |
| `logback-test.xml` | Logging configuration for test runs |

## Development Environment

**Required:**
- Java 21 JDK (Zulu recommended)
- Maven 3.8.x (or use `./mvnw`)

**P2 Repository Resolution:**
All Eclipse and JUDO dependencies are resolved from Maven-hosted P2 repositories using the `mvn:` URL scheme in the root `pom.xml` `<repositories>` section. When updating a dependency version, update both the version property and its corresponding P2 repository URL.

**JVM Configuration:**
The `.mvn/jvm.config` sets `-Xms1024m -Xmx2048m` and opens several `java.base` modules required by Tycho/OSGi.

## Git Workflow

- **Main Branch:** `develop`
- **Stable Branch:** `master`
- **Versioning:** `1.1.0-SNAPSHOT` (current); CI builds on develop use timestamp-qualified versions
- **Branching:** GitFlow — `feature/JNG-xxx_summary`, `bugfix/JNG-xxx_summary`, `release/x.y-betaN`, `hotfix/JNG-xxx_summary`
- **Commit Rule:** Every commit must reference a JIRA ticket (`JNG-xxx`)

See [CIFLOW.md](.github/CIFLOW.md) for full CI pipeline details.

## Important Notes

1. The `sirius-test` module is commented out in the root `pom.xml` — uncomment the `<module>sirius-test</module>` line to enable tests
2. P2 repositories use `mvn:` URL scheme to resolve Eclipse dependencies from Maven artifacts — this is a Tycho convention, not standard Maven
3. The plugin uses lazy activation (`Bundle-ActivationPolicy: lazy`) — it loads only when its classes are first accessed
4. Content assist creates a `PartialScript` context from the current cursor position, enabling type-aware proposals that understand the ESM model
5. The EEF integration specifically handles widgets with description ID containing `operationBody` — see `JclSiriusEefLifecycleManagerProvider.canHandle()`
6. Epsilon EVL validation runs via the `JclEvlValidator` native tool registered in `esm-jcl-evl-validator.evl`, which delegates to the `esmjcl.evl` constraints
7. The embedded Xtext editor uses `JclSiriusEditedResourceProvider` to create synthetic resources including a model copy and a self-path resource for navigating to the current operation

## Related Documentation

- [README.md](README.md) — Project overview and architecture diagrams
- [CONTRIBUTING.md](CONTRIBUTING.md) — Contribution guidelines and build commands
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD pipeline, branching strategy, version numbering

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.

<!-- dox-check -->
## Pull request check for `AGENTS.md` rows

Which files need a row: files in a directory that has an `AGENTS.md`. Files in the repository root need none, and files
in an existing directory without an `AGENTS.md` need none until it gets one; never add them to this file. A new source
directory gets its own `AGENTS.md`. Without the `kb_*` tools, search with `rg` and read the files directly.

`.github/workflows/dox.yml` reports on a pull request: a changed file whose row was not updated, a deleted file that still
has a row, and in `src/` also a new file without a row, a new directory without an `AGENTS.md`, and a new row that
names a missing file. It does not ask for changes to `pom.xml` rows. With `--mode warn` in the workflow it only reports, with `--mode fail` it fails the pull request.
Run it before you push: `python3 .github/scripts/check-dox.py --base origin/develop` (`origin/master` in a repository
without `develop`).

Rows still right after the change? End a commit message with an empty line and then this line:
`Dox-Unchanged: <reason>`
It counts for every unchanged row of the pull request, so read them all first.
