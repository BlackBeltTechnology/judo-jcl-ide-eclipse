# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jcl/ide/eclipse/sirius/scripteditor`

Eclipse editor for an `Operation` body: the Sirius action that opens it, the editor input and the editor part.

| File | Purpose |
| --- | --- |
| `ScriptEditorAction.java` | `ScriptEditorAction` implements `IExternalJavaAction`. `execute` opens a `ScriptEditorInput` in the `ScriptEditorPart` editor for the `currentOperation` parameter or the selected `Operation` (or a `DSemanticDecorator` targeting one). Other selections throw `IllegalArgumentException`. `canExecute` always returns `true`. |
| `ScriptEditorInput.java` | `ScriptEditorInput` implements `IEditorInput` for one `Operation`. `getName` returns `getFQName()`. `getImageDescriptor` reads bundle `hu.blackbelt.judo.meta.esm.designer` without a null check. `getAdapter`, `getPersistable` and `getToolTipText` are TODO stubs returning null. |
| `ScriptEditorPart.java` | `ScriptEditorPart` (EditorPart, ResourceSetListener) edits an `Operation` body in an embedded Xtext editor. `doSave` calls `setBody` in a RecordingCommand. `isDirty` compares body with text; null text counts as dirty (no exception), a null body throws NPE. `transactionAboutToCommit` closes the editor on a root-transaction `REMOVE` of the operation itself. `doSaveAs` is an empty TODO. |
