# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jcl/ide/eclipse/sirius/runtime/eef/ui`

EEF widget support: the resource set behind the embedded JCL editor and the widget that hosts it.

| File | Purpose |
| --- | --- |
| `JclSiriusEditedResourceProvider.java` | `IEditedResourceProvider` that builds the resource set for the widget. It copies the enclosing `Model` into `model_synthetic`, stores the operation's fragment path in `path_synthetic` and adds `jcl_synthetic.<ext>`. `refreshModel()` returns a Command that the caller must run. |
| `JclSiriusWidget.java` | Embedded Xtext editor for one operation body, set non-editable in `createEditor`. `setValue` updates the text and resets the dirty stamp. `isNew()` is true while the stamp is -1. `dispose()` and `setEnabled()` dereference the editor without null checks. |
