# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jcl/ide/eclipse/sirius/ui/preferences`

Spell-checking and validator preference support for the JCL editor.

| File | Purpose |
| --- | --- |
| `SiriusJclSpellingReconcileStrategy.java` | `SiriusJclSpellingReconcileStrategy` extends `XtextSpellingReconcileStrategy`. Nested `Factory` injects `PreferenceStoreAccessImpl` and sets its store. `isSpellingEnabled()` needs a problem collector and `SPELL_CHECKING` set to true. |
| `SiriusJclValidatorConfigurationBlock.java` | Settings page extending `JclDslValidatorConfigurationBlock`. `fillSettingsPage` adds one "Spell checking" checkbox bound to `SPELL_CHECKING` (`spell_checking`) with `BOOLEAN_VALUES`. |
