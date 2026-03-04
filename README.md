# JUDO JCL IDE Eclipse

An Eclipse IDE plugin that integrates JCL (JUDO Configuration Language) script editing into the Sirius-based JUDO modeler. It provides embedded Xtext editors, smart content assistance, model validation, and property sheet integration for composing JCL scripts within Eclipse.

## What This Plugin Provides

- **Embedded script editor** with syntax highlighting, error markers, and line numbers for JCL scripts
- **Smart code completion** with context-aware proposals based on the ESM (Entity Structure Model) — knows about types, operations, variables, and functions
- **Dual editing modes**: in-place editing via Sirius EEF properties panel, or standalone via a dedicated script editor
- **Multi-layer validation**: Xtext syntax checking, semantic validation via script building, and Epsilon EVL constraint checking
- **Code templates** for common JCL patterns (if/while/for-each, variable declarations, instance management)

## Module Structure

```mermaid
graph TD
    S[sirius<br/>Eclipse Plugin] --> F[feature<br/>Feature Descriptor]
    F --> SITE[site<br/>P2 Update Site]
    ST[sirius-test<br/>Tests] -.->|tests| S
```

| Module | Packaging | Description |
|--------|-----------|-------------|
| `sirius/` | `eclipse-plugin` | Core plugin — editors, validators, content assist, Sirius/EEF integration |
| `feature/` | `eclipse-feature` | Eclipse feature descriptor listing included plugins |
| `site/` | `eclipse-repository` | P2 update site for Eclipse installation |
| `sirius-test/` | `eclipse-test-plugin` | Unit tests (currently disabled in root pom.xml) |

## Architecture

The plugin embeds Xtext editors into two contexts: a standalone `ScriptEditorPart` and an EEF properties panel widget (`JclSiriusWidget`). Both use `JclSiriusEditedResourceProvider` to create synthetic Xtext resources backed by EMF model snapshots.

```mermaid
graph LR
    subgraph Editing
        SEP[ScriptEditorPart<br/>Standalone Editor]
        JSW[JclSiriusWidget<br/>EEF Properties Widget]
    end
    subgraph Resources
        JSERP[JclSiriusEditedResourceProvider]
        XR[Xtext Resource<br/>JCL Script]
        MC[Model Copy Resource<br/>EMF Snapshot]
    end
    subgraph Validation
        XV[Xtext Syntax]
        SV[SiriusJclDslValidator<br/>Semantic]
        EV[JclEvlValidator<br/>Epsilon EVL]
    end
    subgraph ContentAssist
        PP[SiriusJclDslProposalProvider]
        LV[Local Variables]
        OP[Operations]
        FN[Script Functions]
        TY[Types & Packages]
    end

    SEP --> JSERP
    JSW --> JSERP
    JSERP --> XR
    JSERP --> MC
    XR --> XV
    XR --> SV
    MC --> EV
    PP --> LV
    PP --> OP
    PP --> FN
    PP --> TY
```

### Validation Pipeline

1. **Syntax** — Xtext parser validates JCL grammar
2. **Semantic** — `SiriusJclDslValidator` invokes `JclScriptBuildingValidator` which attempts to build the script via `JclScriptBuilder`, collecting errors
3. **Constraint** — `JclEvlValidator` runs Epsilon EVL constraints (`esmjcl.evl`) against Operation objects in the ESM model

### Content Assistance

`SiriusJclDslProposalProvider` delegates to specialized proposal collectors:
- **LocalVariablesProposalCollector** — scoped variables from the current script context
- **OperationProposalCollector** — callable operations on object expressions
- **ScriptFunctionNameProposalProvider** — JCL-specific functions (ISASSIGNABLE, PRINCIPAL, ISCURRENTACTOR)
- **ScriptQualifiedNameElementCompletionProvider** — packages, types, actors, enums, primitives
- **FeatureHeadNameProposalProvider** — features and operations based on expression type

### Dependency Injection

Google Guice configured via `SiriusJclDslRuntimeModule` (runtime bindings) and `SiriusJclDslUiModule` (UI bindings). The injector is created in `Activator` at plugin startup and shared across all components.

## Build & Development

```bash
# Full build
./mvnw clean install

# Run tests (enable sirius-test module in root pom.xml first)
./mvnw clean test

# Deploy to Nexus with signing
./mvnw -B -Drevision=<version> -Psign-artifacts -Prelease-judong deploy

# Deploy P2 update site
./mvnw -B -Dtycho.mode=maven -Prelease-dummy,release-p2-judong -DdeployOnly -DskipTests=true -DskipModules=true deploy
```

## Technology Stack

```mermaid
graph LR
    subgraph External
        EMF[Eclipse EMF]
        Xtext[Xtext 2.39.0]
        Sirius[Eclipse Sirius]
        EEF[Eclipse EEF]
        Epsilon[Epsilon 2.8.0]
        Guice[Google Guice]
    end
    subgraph JUDO Meta
        JCL[judo-meta-jcl]
        JQL[judo-meta-jql]
        ESM[judo-meta-esm]
        EXPR[judo-meta-expression]
        SCRIPT[judo-meta-script]
        MEASURE[judo-meta-measure]
    end
    subgraph This Plugin
        Plugin[sirius plugin]
    end
    Plugin --> Xtext
    Plugin --> Sirius
    Plugin --> EEF
    Plugin --> Epsilon
    Plugin --> EMF
    Plugin --> Guice
    Plugin --> JCL
    Plugin --> JQL
    Plugin --> ESM
    Plugin --> EXPR
    Plugin --> SCRIPT
```

- **Build**: Maven 3.8.x + Tycho 4.0.13 (Eclipse plugin packaging)
- **Java**: JDK 21 (Zulu)
- **Language framework**: Xtext 2.39.0
- **Graphical modeling**: Eclipse Sirius + EEF
- **Validation**: Epsilon 2.8.0 (EVL constraints)
- **Logging**: SLF4J 2.0.16 + Logback 1.5.12

## Requirements

- Java 21 JDK (Zulu recommended)
- Maven 3.8.x
- Eclipse dependencies are resolved automatically from Maven-hosted P2 repositories

## License

Eclipse Public License 2.0 (EPL-2.0) — see [LICENSE.txt](LICENSE.txt)
