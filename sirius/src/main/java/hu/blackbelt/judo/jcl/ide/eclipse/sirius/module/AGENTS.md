# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jcl/ide/eclipse/sirius/module`

Guice modules that register the JCL Sirius runtime and Eclipse UI components.

| File | Purpose |
| --- | --- |
| `SiriusJclDslRuntimeModule.java` | Extends `JclDslRuntimeModule`. `bindJclDslValidator` returns `SiriusJclDslValidator` and `bindIParser` returns `JclDslParser`, both eager singletons. |
| `SiriusJclDslUiModule.java` | Extends `AbstractJclDslUiModule`. `bindIContentProposalProvider` returns `SiriusJclDslProposalProvider` as an eager singleton. Content assist uses an HTML information control. `configureSpellChecker` binds the `spellChecker` reconcile factory. Two methods end with a stray `;`. |
