# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jcl/ide/eclipse/sirius/ui`

Eclipse UI entry point that supplies the plug-in's bundle and injector to the JCL executable-extension factory.

| File | Purpose |
| --- | --- |
| `SiriusJclExecutableExtensionFactory.java` | Extends `JclDslExecutableExtensionFactory`. `getBundle()` looks up `Activator.PLUGIN_ID`. `getInjector()` returns `Activator.getDefault().getInjector()` with no null check. |
