# Contributing to judo-jcl-ide-eclipse

## Development Environment Setup

This project requires the following tools to build and develop:

| Tool | Version | Notes |
|------|---------|-------|
| **JDK** | 21 | [Zulu JDK](https://www.azul.com/downloads/?version=java-21-lts&package=jdk) recommended |
| **Maven** | 3.8.x | [Download](https://maven.apache.org/download.cgi); or use the included `./mvnw` wrapper |

Verify your setup:

```bash
java -version
# Expected: openjdk version "21.x.x" ... Zulu ...

mvn -version
# Expected: Apache Maven 3.8.x ...
```

## Project Structure

This is a multi-module Maven/Tycho project that produces an Eclipse plugin for JCL script editing within the Sirius-based JUDO modeler. See [README.md](README.md) for architectural details.

## Build Commands

```bash
# Full build and install
./mvnw clean install

# Run tests
./mvnw clean test
```

## Submitting an Issue

Before creating a new issue, search the [issue tracker](https://github.com/BlackBeltTechnology/judo-jcl-ide-eclipse/issues) — a solution or workaround may already exist.

When reporting a bug, include:

- Output of `java -version` and `mvn -version`
- Your `pom.xml` or `.flattened-pom.xml` (when applicable)
- A minimal reproducible use-case that demonstrates the failure

A minimal reproduction lets maintainers quickly confirm and fix the bug without back-and-forth. File new issues using the [issue form](https://github.com/BlackBeltTechnology/judo-jcl-ide-eclipse/issues/new/choose).

## Submitting a Pull Request

This project follows [GitHub's standard forking model](https://guides.github.com/activities/forking/). Fork the project and submit pull requests from your fork.

For details on the CI/CD pipeline and branching strategy, see [CI Flow](.github/CIFLOW.md).

## Git Workflow

The project uses a GitFlow-based branching model. For full details including version numbering rules and CI pipeline diagrams, see [CI Flow](.github/CIFLOW.md).

> **Important:** Every commit must include a JIRA ticket number (`JNG-xxx`). Commits and pull requests without a ticket reference will not be accepted.

### Branch naming conventions

| Branch type | Pattern | Base branch |
|-------------|---------|-------------|
| Feature | `feature/JNG-NUMBER_short_summary` | `develop` |
| Bugfix | `bugfix/JNG-NUMBER_short_summary` | release branch |
| Support | `support/JNG-NUMBER_short_summary` | release branch |
| Hotfix | `hotfix/JNG-NUMBER_short_summary` | `master` |
| Release | `release/1.0-beta1` | `develop` |
