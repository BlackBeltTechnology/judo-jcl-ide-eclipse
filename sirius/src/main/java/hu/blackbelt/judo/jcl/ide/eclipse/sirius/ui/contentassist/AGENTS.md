# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jcl/ide/eclipse/sirius/ui/contentassist`

Content-assist proposals for the JCL script editor: the Xtext provider, the per-site proposal providers and the proposal collectors.

| File | Purpose |
| --- | --- |
| `ExtendedCallProposalProvider.java` | `ExtendedCallProposalProvider` proposes local variables at priority `1000` and `Package` and `TransferObjectType` elements. The previous model goes to `LocalVariablesProposalCollector` unless it equals `xtextModel`. |
| `FeatureHeadNameProposalProvider.java` | Proposes features and operations for a navigation or function head. Inside a function, the `baseExpression` taken from `insideFunction` is a dead assignment: `baseExpression = copy` after the if/else overwrites it. |
| `LocalVariablesProposalCollector.java` | `LocalVariablesProposalCollector(int basePriority)` proposes scoped variable names. It skips the `Declaration` being edited, and a null model builds the script from `""`. |
| `OperationProposalCollector.java` | Proposes `name()` for operations of an `ObjectExpression` or `ImmutableCollection`. The object type is cast to `TransferObjectType` without a check, so any other type throws a ClassCastException. |
| `ScriptFunctionNameProposalProvider.java` | Proposes function names for a `FunctionCall` or a `JqlFunction`. For a `JqlFunction` it casts `eContainer()` to `FunctionCall` without a check. |
| `ScriptFunctionProposalCollector.java` | Extends `FunctionProposalCollector`. Adds `ScriptFunctionProposals` and limits `ISDEFINED` and `ISUNDEFINED` to non-`TypeReference` expressions. Hides every `JclScriptBuilder.unsupportedFunctions` entry, including `CONTAINER` (its earlier filter is overwritten). `getProposals` only calls super. |
| `ScriptFunctionProposals.java` | Registers `ISASSIGNABLE` (not for `TypeReference`), `PRINCIPAL` and `ISCURRENTACTOR` (for `ActorReference`) with `addProposal`. |
| `ScriptNamespaceElementProposalCollector.java` | Namespace-element collector for scripts. Gives `ActorType` priority `8` and the `actor.png` icon. Both constructors call `addScriptExtensions()`. |
| `ScriptProposalProviderContext.java` | Wraps the content-assist context with a `ScriptBuilderProvider`. `createScript(EObject)` climbs to the nearest `JclAction` or `Statement`. `createExpression` adds lambda variables to scope and removes them afterwards. |
| `ScriptQualifiedNameElementCompletionProvider.java` | Completes a `QualifiedName` from `DEFAULT_NAMESPACE_ELEMENTS` and local variables. `createDeclarationQNamePartCompletion` ignores its `declaration` parameter and uses `xtextModel`. |
| `SiriusJclDslProposalProvider.java` | Xtext proposal provider. `templateMode` starts `true`, and `acceptProposals` returns nothing while it is set. `refreshModel()` clears the cached context. `completeKeyword` disables keyword proposals. |
