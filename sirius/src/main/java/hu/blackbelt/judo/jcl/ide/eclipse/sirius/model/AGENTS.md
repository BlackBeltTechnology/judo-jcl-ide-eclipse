# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jcl/ide/eclipse/sirius/model`

Builds the JCL script builder for an element, on top of the JQL expression builder provider.

| File | Purpose |
| --- | --- |
| `ScriptBuilderProvider.java` | `ScriptBuilderProvider` extends `ExpressionBuilderProvider` and creates a `JclScriptBuilder` over `EsmScriptModelAdapter`. Constructor takes `resolveDerived` and passes it to the superclass. `getScriptBuilder()` returns the builder. |
