# AGENTS.md — `sirius/src/main/epsilon/validations`

EVL constraints that run the JCL script validator on ESM operations.

| File | Purpose |
| --- | --- |
| `esm-jcl-evl-validator.evl` | Entry file: imports `esmjcl.evl` and declares `jclValidator` as a `Native` bound to the Java class name `hu.blackbelt.judo.jcl.ide.eclipse.sirius.validation.JclEvlValidator`. The class name is a string, so a typo is not caught at build time. |
| `esmjcl.evl` | Constraint `ScriptValid` on `ESMJCL!Operation`, guarded by `not self.customImplementation`. The check calls `isOk` on `jclValidator` with the operation and fails when the result is not null. `errors` is declared in `check` and read in `message`. |
