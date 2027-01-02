# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jcl/ide/eclipse/sirius`

Plug-in root of the JCL Sirius integration: the UI plug-in activator and the accessor for its injector.

| File | Purpose |
| --- | --- |
| `Activator.java` | `Activator` (AbstractUIPlugin) creates the Guice injector in `start()` from `SiriusJclDslRuntimeModule`, `SharedStateModule` and `SiriusJclDslUiModule`; failures become `RuntimeException`. `getDefault()` returns null before `start()` and after `stop()`. |
| `JclSiriusLanguageInjector.java` | `getInjector()` returns `Activator.getDefault().getInjector()`. It throws a NullPointerException if the plug-in is not started. |
