# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jcl/ide/eclipse/sirius/validation`

Validators that report JCL script build errors in the editor and to the EVL rule that calls them.

| File | Purpose |
| --- | --- |
| `JclEvlValidator.java` | `JclEvlValidator` exposes `isOk(Object)` to EVL. It returns null for valid operations and for non-`Operation` input. Script errors join with `,`, parse errors with `, `. Other exceptions print a stack trace and return the message, which may be null. |
| `JclScriptBuildingValidationError.java` | Value class with `description` and nullable `source` (an `EObject`), read through `getDescription()` and `getSource()`. Arguments are not checked. |
| `JclScriptBuildingValidator.java` | `collectScriptBuildingErrors(JclAction, EObject, boolean)` builds the script and returns its errors. The `ScriptBuilderProvider` is created on the first call only, from that call's container and `resolveDerived`; later calls reuse it. Non-build exceptions from script creation are returned with a null source; those from creating the provider propagate. |
| `SiriusJclDslValidator.java` | Extends `JclDslValidator`. `@Check collectScriptBuildingErrors(JclAction)` runs only for actions without a container and reports with `error(...)`. Validators are cached per `Resource`; `refreshModel()` clears the cache. |
