# feature-site Specification

## Purpose

The feature and site modules package the sirius plugin as an installable Eclipse feature and publish it via a P2 update site repository. These modules contain no source code — they are pure packaging and distribution artifacts.

## Architecture

- **feature/** — Contains `feature.xml` declaring the plugin and its dependencies, `build.properties` for Tycho build, and `p2.inf` for additional P2 metadata
- **site/** — Contains `category.xml` defining the P2 repository category structure, used by Eclipse update manager to present the feature to users

The packaging chain: `sirius` (eclipse-plugin) → `feature` (eclipse-feature) → `site` (eclipse-repository)

## Requirements

### Requirement: Feature SHALL include the sirius plugin

The `feature.xml` SHALL declare `hu.blackbelt.judo.jcl.ide.eclipse.sirius` as an included plugin.

#### Scenario: Feature contents
- **GIVEN** the feature module is built
- **WHEN** the feature JAR is inspected
- **THEN** it references the sirius plugin bundle as a required component

### Requirement: P2 site SHALL categorize the feature

The `site/category.xml` SHALL assign the feature to a named category for display in Eclipse update manager.

#### Scenario: Category listing
- **GIVEN** the P2 site is deployed
- **WHEN** a user adds the site URL to Eclipse > Install New Software
- **THEN** the JUDO JCL IDE feature appears under its designated category

### Requirement: P2 site SHALL be deployable to Nexus WebDAV

Using the `release-p2-judong` Maven profile, the site module SHALL deploy the generated P2 repository to `dav:https://nexus.judo.technology/repository/p2-judong/`.

#### Scenario: P2 deployment
- **WHEN** `./mvnw deploy -Prelease-p2-judong` is executed
- **THEN** the P2 repository artifacts are uploaded to the Nexus WebDAV endpoint
