# AGENTS.md — `sirius-test/src/test/java/hu/blackbelt/judo/jcl/ide/eclipse/sirius/ui/test`

Content-assist tests and Xtext injector provider for the Sirius JCL editor.

| File | Purpose |
| --- | --- |
| `JclContentAssistTest.java` | JUnit 5 `AbstractContentAssistTest`: `testStarting`, `testDeclarationRight`, `testFunctionCall` assert proposals on the `demo` model from `testModel()`. `interactive` runs only with system property `interactive=true`. `getResourceFor` refreshes `SiriusJclDslProposalProvider` on each call. |
| `JclSiriusUiInjectorProvider.java` | `IInjectorProvider` for the tests. `getInjector()` returns `Activator.getDefault().getInjector()` with no null check, so the tests need the Sirius plug-in activated. |
