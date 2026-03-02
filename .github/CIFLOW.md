# Development Version and Branch Handling

This document describes the branching strategy, versioning policy, and CI/CD pipeline for judo-jcl-ide-eclipse.

## Branches

The versioning policy is based on [GitFlow](https://www.atlassian.com/git/tutorials/comparing-workflows/gitflow-workflow).

| Branch | Purpose |
|--------|---------|
| `develop` | Main development branch — contains latest development sources of the active version |
| `feature/JNG-NUMBER_summary` | Feature branches based on `develop` — new features for the active version |
| `release/1.0-beta1` | Release branches (the `release/` prefix is reserved for CI) |
| `bugfix/JNG-NUMBER_summary` | Bugfix branches based on release branches — must be applied to newer release and development branches too |
| `support/JNG-NUMBER_summary` | Support branches based on release branches — same merge-forward rules as bugfix |
| `master` | Latest released sources of the active version |

### Branch Diagram

```mermaid
gitGraph
    commit id: "init"
    branch develop
    checkout develop
    commit id: "dev-1"
    branch feature/JNG-1
    commit id: "feat-1a"
    commit id: "feat-1b"
    checkout develop
    merge feature/JNG-1 id: "merge-feat-1"
    branch feature/JNG-3
    commit id: "feat-3a"
    checkout develop
    merge feature/JNG-3 id: "merge-feat-3"
    branch release/1.0-beta1
    commit id: "rc-1"
    branch bugfix/JNG-4
    commit id: "fix-4a"
    checkout release/1.0-beta1
    merge bugfix/JNG-4 id: "merge-fix-4"
    checkout develop
    merge release/1.0-beta1 id: "merge-release"
    checkout master
    merge release/1.0-beta1 id: "release-1.0"
```

## Version Numbers

Version numbers follow semantic versioning with these rules:

| Situation | Action |
|-----------|--------|
| Starting a `feature/` branch | Do **not** change version numbers |
| Starting a release branch from `develop` | Increment the 2nd number on `develop` |
| `bugfix/` branches on release branches | Do **not** change version numbers |
| Starting a `support/` branch | Increment the 3rd number — used for minor changes to a previous release |
| Starting a `hotfix/` branch | Increment the 4th number — applied to both release and master |

### CI Version Format

| Branch type | Version format |
|-------------|---------------|
| `master`, `release/*` | `major.minor.qualifier` (from pom.xml, without `-SNAPSHOT`) |
| `develop`, `increment/*` | `major.minor.qualifier.YYYYMMdd_HHmmss_commitId_branchName` |

## GitHub Actions Workflows

The CI/CD pipeline consists of several GitHub Actions workflows that work together:

### build.yml — Main Build Pipeline

Triggered on push to `develop` or pull request on `develop`, `master`, `increment/*`, `release/*`.

```mermaid
flowchart TD
    START([Push / PR event]) --> BRANCH{Branch type?}
    BRANCH -->|master, release/*| VER1[Set version from pom.xml<br/>without -SNAPSHOT]
    BRANCH -->|develop, increment/*| VER2[Set version with timestamp:<br/>major.minor.qualifier.date_commitId_branch]
    VER1 --> BUILD[Build and deploy to Nexus]
    VER2 --> BUILD
    BUILD --> TAG[Create git tag v-version]
    TAG --> CHECK{Branch type?}
    CHECK -->|increment/*, release/*| MERGETAG[Create merge-pr/version tag]
    MERGETAG --> TRIGGER1([Trigger merge-pr-tagged.yml])
    CHECK -->|develop| CHANGELOG[Build change log]
    CHANGELOG --> RELEASE[Create GitHub prerelease]
```

### merge-pr-tagged.yml — Merge PR Handler

Triggered when a `merge-pr/*` tag is created.

```mermaid
flowchart TD
    START([merge-pr/* tag pushed]) --> EXTRACT[Extract version from tag name]
    EXTRACT --> CHECK{Version format?}
    CHECK -->|major.minor.qualifier| MASTER[Merge PR to master]
    MASTER --> TRIGGER1([Trigger create-release-on-master.yml])
    CHECK -->|timestamped| DEVELOP[Squash PR to develop]
    DEVELOP --> TRIGGER2([Trigger build.yml])
    CHECK --> CLEANUP[Delete merge-pr/* tag]
```

### create-release-on-master.yml — Release Creator

Triggered on push to `master`.

```mermaid
flowchart LR
    START([Push to master]) --> VERSION[Get version from tag]
    VERSION --> CHANGELOG[Build change log]
    CHANGELOG --> RELEASE[Create GitHub release<br/>with change log]
```

### release.yml — Release Initiator

Triggered manually with a version parameter (`auto` or `major.minor.qualifier`).

```mermaid
flowchart TD
    START([Manual trigger]) --> CHECK{Version param?}
    CHECK -->|auto| AUTO[Use version from pom.xml<br/>without -SNAPSHOT]
    CHECK -->|specific| SPECIFIC[Use provided version]
    AUTO --> NEXT[Calculate next version:<br/>qualifier + 1]
    SPECIFIC --> NEXT
    NEXT --> PR1[Create PR on master<br/>with release version]
    NEXT --> PR2[Create PR on develop<br/>with next version]
    PR1 --> BUILD1([Trigger build.yml])
    PR2 --> BUILD2([Trigger build.yml])
```

### Other Workflows

| Workflow | Trigger | Purpose |
|----------|---------|---------|
| `delete-old-draft-releases.yml` | Scheduled | Cleans up old draft releases |
| `bump-version.yml` | Manual | Bumps version numbers |
| `build-dependabot.yml` | Dependabot PRs | Handles security update PRs |
| `jira-description-to-pr.yml` | PR creation | Links JIRA issue descriptions to PRs |
| `sync-labels.yml` | Scheduled | Synchronizes GitHub labels |

## Development Rules

> **Important:** There is no commit without a ticket number. Every commit and pull request must reference a JIRA ticket (`JNG-xxx`).

Issue tracking uses [JIRA](https://blackbelt.atlassian.net/jira/dashboards).
