# sirius-plugin Specification

## Purpose

The sirius plugin module (`hu.blackbelt.judo.jcl.ide.eclipse.sirius`) provides JCL script editing capabilities within the Eclipse-based JUDO modeler. It embeds Xtext editors into Sirius EEF properties panels and standalone editor views, with smart content assistance, multi-layer validation, and code templates.

## Architecture

The plugin is structured around these key components:

- **Activator** — OSGi bundle lifecycle; creates a shared Guice injector from `SiriusJclDslRuntimeModule` and `SiriusJclDslUiModule`
- **ScriptEditorPart / ScriptEditorAction / ScriptEditorInput** — Standalone editor for JCL scripts, triggered from Sirius diagrams via `IExternalJavaAction`
- **JclSiriusEefLifecycleManagerProvider / JclSiriusEefLifecycleManager / JclSiriusWidget / JclSiriusController** — EEF custom widget pipeline for in-place operation body editing in properties panels
- **JclSiriusEditedResourceProvider** — Creates synthetic Xtext resources (model copy + self path + JCL resource) for embedded editors
- **SiriusJclDslValidator / JclScriptBuildingValidator / JclEvlValidator** — Multi-layer validation (syntax, semantic, constraint)
- **SiriusJclDslProposalProvider** and 9 proposal collector classes — Context-aware content assistance
- **ScriptBuilderProvider** — Bridges JCL script building with ESM model adapters

## Requirements

### Requirement: Plugin activation SHALL be lazy

The plugin SHALL activate only when its classes are first accessed, using OSGi lazy activation policy.

#### Scenario: First access triggers activation
- **GIVEN** the plugin bundle is installed but not yet started
- **WHEN** any class from the plugin is first loaded
- **THEN** the `Activator.start()` method creates the Guice injector and initializes the plugin

### Requirement: Guice injector SHALL combine runtime and UI modules

The `Activator` SHALL create a single Guice injector that merges `SiriusJclDslRuntimeModule`, `SiriusJclDslUiModule`, and shared state bindings.

#### Scenario: Injector provides all bindings
- **GIVEN** the plugin has been activated
- **WHEN** a component requests the injector via `Activator.getDefault().getInjector()`
- **THEN** bindings from both runtime and UI modules are available for injection

### Requirement: EEF lifecycle manager SHALL handle operationBody widgets

`JclSiriusEefLifecycleManagerProvider.canHandle()` SHALL return true only for widget descriptions whose ID contains `operationBody`.

#### Scenario: operationBody widget is recognized
- **GIVEN** a Sirius EEF form with a custom widget description
- **WHEN** the description ID contains the string `operationBody`
- **THEN** `canHandle()` returns true and creates a `JclSiriusEefLifecycleManager`

#### Scenario: Non-matching widget is rejected
- **GIVEN** a Sirius EEF form with a custom widget description
- **WHEN** the description ID does not contain `operationBody`
- **THEN** `canHandle()` returns false

### Requirement: Embedded editor SHALL use synthetic Xtext resources

`JclSiriusEditedResourceProvider` SHALL create a resource set containing three resources: a model copy, a self-path navigation resource, and a JCL Xtext resource.

#### Scenario: Editor resource creation
- **GIVEN** an Operation object selected for editing
- **WHEN** `JclSiriusEditedResourceProvider.createResource()` is invoked
- **THEN** a resource set is returned containing a model copy resource, a self-path resource pointing to the Operation, and an editable JCL Xtext resource

### Requirement: Validation SHALL operate on three layers

The plugin SHALL validate JCL scripts through syntax checking (Xtext parser), semantic checking (`SiriusJclDslValidator` via `JclScriptBuildingValidator`), and constraint checking (`JclEvlValidator` via Epsilon EVL).

#### Scenario: Syntax error detection
- **GIVEN** a JCL script with a syntax error
- **WHEN** the Xtext parser processes the script
- **THEN** syntax error markers appear in the embedded editor

#### Scenario: Semantic error detection
- **GIVEN** a JCL script referencing a non-existent type
- **WHEN** `SiriusJclDslValidator` invokes `JclScriptBuildingValidator`
- **THEN** a `JclScriptBuildingValidationError` is created with the error description and source EObject

#### Scenario: EVL constraint validation
- **GIVEN** an Operation with a non-custom script body
- **WHEN** Epsilon runs the `ScriptValid` constraint from `esmjcl.evl`
- **THEN** `JclEvlValidator.isOk(operation)` is called and errors are reported as constraint violations

### Requirement: Content assist SHALL provide context-aware proposals

`SiriusJclDslProposalProvider` SHALL delegate to specialized proposal collectors that use the ESM model and current cursor context to provide relevant proposals.

#### Scenario: Local variable proposals
- **GIVEN** a JCL script with declared variables
- **WHEN** the user triggers content assist inside the script body
- **THEN** `LocalVariablesProposalCollector` proposes in-scope variables (excluding the variable currently being declared)

#### Scenario: Operation proposals on object expressions
- **GIVEN** a JCL expression referencing an object of a known type
- **WHEN** the user triggers content assist after a dot operator
- **THEN** `OperationProposalCollector` proposes callable operations from the type's definition

#### Scenario: Script function proposals
- **GIVEN** a JCL script editing context
- **WHEN** the user triggers content assist
- **THEN** `ScriptFunctionProposals` offers ISASSIGNABLE, PRINCIPAL, and ISCURRENTACTOR functions

#### Scenario: Qualified name proposals
- **GIVEN** a JCL script with a partial qualified name
- **WHEN** the user triggers content assist
- **THEN** `ScriptQualifiedNameElementCompletionProvider` proposes matching packages, transfer objects, actors, enums, and primitives

### Requirement: Script editor SHALL track model changes

`ScriptEditorPart` SHALL listen for model changes via a `ResourceSetListener` on the transactional editing domain and refresh its content when the underlying Operation changes externally.

#### Scenario: External model change
- **GIVEN** a script editor is open for an Operation
- **WHEN** another part of the modeler modifies the Operation's script body
- **THEN** the editor refreshes to display the updated content

### Requirement: Code templates SHALL be available

The plugin SHALL provide code templates (defined in `templates/templates.xml`) for common JCL patterns.

#### Scenario: Template insertion
- **GIVEN** the user is editing a JCL script
- **WHEN** the user triggers template-based content assist
- **THEN** templates for if, while, for-each, var, new, delete, and unset are available for insertion

### Requirement: Standalone editor SHALL be openable from Sirius diagrams

`ScriptEditorAction` SHALL implement `IExternalJavaAction` to open `ScriptEditorPart` when triggered from a Sirius diagram context menu or toolbar action.

#### Scenario: Open editor from diagram
- **GIVEN** an Operation is selected in a Sirius diagram
- **WHEN** the user triggers the script editor action
- **THEN** `ScriptEditorAction.execute()` creates a `ScriptEditorInput` and opens `ScriptEditorPart` with the selected Operation
