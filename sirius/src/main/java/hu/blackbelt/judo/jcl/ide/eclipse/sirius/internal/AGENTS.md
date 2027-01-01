# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jcl/ide/eclipse/sirius/internal`

EEF widget controller and lifecycle classes that back the JCL operation-body editor in Sirius forms.

| File | Purpose |
| --- | --- |
| `JclSiriusController.java` | Extends `AbstractEEFCustomWidgetController`. `refresh()` evaluates the custom expression with identifier `value` and passes the consumer set by `onNewValue`; with no consumer, `null` is passed. `onValidation` only calls super. |
| `JclSiriusEefLifecycleManager.java` | Creates `JclSiriusWidget` and `JclSiriusController`. `commit` evaluates the `setBody` expression, and calls `get()` on the optional, so a missing `setBody` throws a NoSuchElementException. `aboutToBeShown` adds a model listener that `aboutToBeHidden` never removes. Field `log` is unused. |
| `JclSiriusEefLifecycleManagerProvider.java` | `canHandle` accepts custom widgets whose identifier ends with `operationBody`. `getLifecycleManager` returns a `JclSiriusEefLifecycleManager`. |
