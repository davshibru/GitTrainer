# Git Learning App Project Plan

## 1. Project Overview

**Working title:** Git Learning App / Git Trainer

**Platform:** Android

**Tech baseline:** Kotlin, Jetpack Compose

**Core idea:** build a mobile app that teaches Git through interactive levels, a visual commit graph, terminal-like commands, challenge tasks, and a sandbox mode.

The product should feel less like a static tutorial and more like a game-like Git simulator that teaches the user how Git really works as a graph of commits, branches, and references.

## 2. Product Goal

Create an Android application that helps users understand and practice Git through:

- guided learning levels
- logic-based challenges
- free sandbox experimentation
- visual commit graph interaction
- built-in reference materials

The app must teach both:

- command syntax
- mental model of Git as a graph

## 3. Product Positioning

This app is not "just another Git tutorial".

Its unique value is the combination of:

- gameplay-like progression
- visual Git graph representation
- command-based interaction
- safe environment for experimentation

Core product statement:

> Git as a game + visualization + practice.

## 4. Main User Modes

### 4.1 Campaign

Purpose:

- teach Git step by step
- explain concepts progressively
- unlock mechanics gradually

Characteristics:

- guided levels
- explanations and hints
- limited command set per level
- clear win conditions

### 4.2 Challenge

Purpose:

- test Git understanding without hand-holding

Characteristics:

- minimal or no hints
- logic-focused tasks
- stronger emphasis on repository state reasoning

### 4.3 Sandbox

Purpose:

- allow free experimentation with Git operations

Characteristics:

- open-ended interaction
- user creates branches, commits, merges, rebases
- safe practice without fear of breaking a real repository

### 4.4 Reference

Purpose:

- provide an in-app Git command handbook

Characteristics:

- command descriptions
- examples
- scenario-based explanations

## 5. Monetization Model

### Free Tier

- basic levels
- basic Git commands
- limited sandbox

### PRO Tier

- advanced levels
- advanced commands such as `rebase`, `reset`, and conflict scenarios
- unlimited sandbox
- explain mode
- sandbox persistence

Monetization principle:

- free version must be useful on its own
- PRO expands depth and freedom, not basic usability

## 6. Product Scope

### In Scope for Initial Product

- Android app
- local Git simulation engine
- learning levels
- graph visualization
- terminal-style command input
- local progression
- optional Firebase-backed sync later
- Google Play Billing later

### Out of Scope for MVP

- real Git repository integration
- backend-heavy architecture
- collaborative or multiplayer features
- desktop/iOS support
- full Git command parity

## 7. Core Product Principles

### Do

- keep the Git engine independent from UI
- model Git as graph + references
- keep levels simple and deterministic
- build features in small vertical slices
- prioritize teaching clarity over raw feature count

### Do Not

- implement every Git feature at once
- couple engine logic to Android framework
- overbuild backend infrastructure early
- model Git through diffs if snapshots solve the problem more clearly

## 8. High-Level Architecture

```text
App
 ├── Core
 ├── Domain
 ├── Data
 ├── Features
 └── Platform
```

### Layer Responsibilities

**Core**

- shared abstractions
- common utilities
- base presentation contracts
- design system

**Domain**

- Git engine
- learning rules
- user-related business logic

**Data**

- level sources
- persistence
- billing state
- remote config

**Features**

- user-facing screens and flows

**Platform**

- Android-specific implementations

## 9. Planned Gradle Modules

Target modular structure:

```text
core:essentials
core:common
core:common-android
core:ui
core:design-system

domain:git-engine
domain:learning
domain:user

data:levels
data:progress
data:billing
data:remote-config

feature:home
feature:campaign
feature:level
feature:sandbox
feature:challenge
feature:reference
feature:settings

app
```

### Current State

The repository currently contains only the `:app` module. Modularization should happen incrementally, starting with the domain foundation instead of creating all modules upfront with empty content.

### Build Logic Direction

The modular project should also adopt a dedicated `build-logic` setup with convention plugins, similar in spirit to the `TaskFlow` project.

Recommended target structure:

```text
build-logic/
  settings.gradle.kts
  convention/
```

Recommended integration approach:

- connect `build-logic` through `includeBuild("build-logic")` in the root `settings.gradle.kts`
- keep reusable Gradle configuration inside convention plugins instead of duplicating module build scripts
- move Android app, Android library, Kotlin library, Compose, DI, and test defaults into named convention plugins over time

Expected benefits:

- cleaner module `build.gradle.kts` files
- one place for shared Android/Kotlin configuration
- easier scaling when the project grows from `:app` into many modules
- lower risk of config drift between features and core modules

## 10. Git Engine Vision

The Git engine is the heart of the project.

It should simulate Git concepts in a deterministic, testable, platform-independent way.

### Core Mental Model

Git should be represented as:

- objects
- commit graph
- references

Not as:

- patch history
- UI-driven mutable state

### Main Domain Models

```kotlin
data class Blob(...)
data class Tree(...)
data class Commit(...)
data class Repository(...)
```

Suggested commit model:

```kotlin
data class Commit(
    val id: String,
    val treeId: String,
    val parents: List<String>,
    val message: String
)
```

### Additional Repository Concepts

- branches: `Map<String, String>` where branch name points to commit id
- `HEAD`: current symbolic or detached position
- working state only if required by command simulation depth

### Modeling Rules

- store snapshots, not diffs
- keep identifiers deterministic where useful for tests
- separate repository mutation from command parsing
- support "dummy" file content for logic levels
- support "real" content only where conflict mechanics require it

## 11. Command System

The command layer should translate user input into deterministic engine mutations.

Base contract:

```kotlin
interface GitCommand {
    fun execute(repo: Repository, args: List<String>): Result
}
```

Executor example:

```kotlin
CommandExecutor.execute("commit")
```

### MVP Commands

- `commit`
- `branch`
- `checkout`
- `log`

### Phase 2+ Commands

- `merge`
- `rebase`
- `reset`
- `diff`

### Command System Responsibilities

- parse command input
- validate arguments
- call domain operations
- return user-facing result state

## 12. Level System

Suggested model:

```kotlin
data class Level(
    val id: String,
    val title: String,
    val initialRepo: Repository,
    val goal: Goal,
    val allowedCommands: List<String>
)
```

Goal examples:

```kotlin
sealed class Goal {
    data class ReachCommit(...)
    data class BranchEquals(...)
}
```

### Level Types

**Logic levels**

- use dummy blobs
- focus on graph reasoning
- lower implementation cost

**Conflict levels**

- use real blob content
- focus on merge/rebase conflicts
- introduced after core engine stabilizes

## 13. UI and Presentation Architecture

### Technology Choices

- Jetpack Compose
- MVVM
- Koin
- Coroutines + Flow

### Key Level Screen

```text
[ Explanation ]
[ Git Graph ]
[ Terminal Input ]
[ Goal ]
```

### Main Presentation Needs

- graph rendering
- repository state updates
- command execution feedback
- level completion handling
- hint/explanation rendering

### Internal Demo Surface

Inspired by the `TaskFlow` approach, the project should eventually support an internal demo/prototype surface for feature validation that is not exposed to production users.

Recommended direction:

- keep production user flows in the main app
- add demo-only entry points or a dedicated demo app/module later
- use flavors or demo-specific modules to validate feature screens in isolation
- keep reusable UI elements inside feature/core modules so demo work can graduate into production instead of being rewritten

First candidate for this flow:

- a simple terminal prototype screen with command history list and input field for engine-driven experiments

### GitGraphView Responsibilities

- render commits and edges
- show branches and `HEAD`
- support state transitions and lightweight animations
- remain readable on mobile screens

## 14. Data and Backend Strategy

### Firebase Usage

Planned services:

- Firestore for progress
- Auth for user identity
- Remote Config for feature flags and content control
- Analytics for product learning

### Proposed User Shape

```text
users/{userId}
  isPro: Boolean
  progress: {...}
```

### Strategy

Firebase should not block the MVP. The app should function locally first, then gain sync and analytics once the core learning loop is solid.

## 15. Billing Strategy

Use Google Play Billing for PRO access.

Billing unlocks:

- advanced levels
- advanced commands
- unlimited sandbox
- premium explanation and persistence features

Implementation note:

- keep billing state abstracted behind a repository/use case
- avoid spreading `isPro` checks across UI code

## 16. Data Flows

### Command Execution Flow

```text
UI -> ViewModel -> UseCase -> Engine -> UI
```

### Level Flow

```text
Level source -> Domain model -> ViewModel -> UI
```

### Purchase Flow

```text
Billing -> entitlement state -> feature unlock
```

## 17. Delivery Strategy

Development should happen in small milestones that always leave the project in a runnable state.

### Phase 0. Foundation

Goal:

- turn the empty app into a project foundation ready for feature work

Deliverables:

- agree on module roadmap
- define package conventions
- set up dependency injection baseline
- define `build-logic` strategy and convention plugin boundaries
- add project documentation

Suggested convention plugin scope for the first iteration:

- Android application convention
- Android library convention
- pure Kotlin library convention
- Compose convention
- test conventions if repeated setup starts appearing

### Phase 1. Git Engine MVP

Goal:

- build the first testable Git simulation core

Deliverables:

- repository model
- commit graph model
- branch handling
- `commit`, `branch`, `checkout`, `log`
- unit tests for engine behavior

Exit criteria:

- engine works without Android dependencies
- commands are test-covered

### Phase 2. First Playable Level

Goal:

- make one full learning loop playable

Deliverables:

- level domain model
- level screen
- command input
- basic graph rendering
- one tutorial level end-to-end

Exit criteria:

- user can open a level, execute commands, and complete a goal

### Phase 3. Content Slice

Goal:

- prove the app can teach, not just simulate

Deliverables:

- 10 beginner levels
- explanations/hints format
- level progression tracking

Exit criteria:

- beginner learning path is coherent and usable

### Phase 4. Sandbox

Goal:

- unlock self-directed practice

Deliverables:

- sandbox screen
- configurable repository state
- free/pro gating

### Phase 5. Backend Integration

Goal:

- support persistence and product control

Deliverables:

- Auth integration
- Firestore progress sync
- Remote Config flags
- Analytics events

### Phase 6. Billing

Goal:

- enable sustainable monetization

Deliverables:

- Play Billing integration
- entitlement sync
- PRO unlock behavior

## 18. Recommended Technical Order

To reduce risk, the implementation order should be:

1. project foundation and docs
2. domain Git engine with tests
3. command execution layer
4. single playable level
5. basic graph UI
6. beginner content
7. sandbox
8. Firebase
9. Billing
10. advanced Git mechanics

This order keeps the highest-risk core logic early and postpones platform/service complexity until the product loop already works.

## 19. Key Risks

### Risk 1. Git engine complexity grows too fast

Mitigation:

- start with small command set
- keep repository model minimal
- write tests before advanced commands

### Risk 2. Graph UI becomes harder than expected on mobile

Mitigation:

- start with static readable layout
- postpone advanced animations
- optimize clarity before beauty

### Risk 3. Level authoring becomes expensive

Mitigation:

- standardize level schema early
- design reusable goal types
- prefer logic levels first

### Risk 4. Monetization pressure distorts the MVP

Mitigation:

- ensure the free core loop is genuinely valuable
- add PRO only after the teaching loop works

## 20. Definition of Success

The first successful version should allow a user to:

- understand that Git is a graph
- complete several guided levels
- execute basic Git commands in-app
- see repository changes visually
- experiment safely in sandbox mode

Business success for early versions means:

- users finish the first learning path
- users return to practice
- some users convert to PRO for deeper learning

## 21. Immediate Next Steps

The next practical development steps for this repository are:

1. create the initial modularization plan in Gradle
2. introduce `build-logic` with the first convention plugins
3. extract a pure Kotlin `domain:git-engine` module
4. implement repository, commit, branch, and `HEAD` models
5. add unit tests for `commit`, `branch`, and `checkout`
6. wire the engine into a minimal level prototype in `:app`

## 22. Branching Recommendation

The current branch `git-learning-app-foundation` is a good integration branch for the project foundation stage.

Recommended short-lived child branches from it:

- `codex/domain-git-engine`
- `codex/command-system-mvp`
- `codex/level-screen-prototype`
- `codex/sandbox-foundation`

Workflow recommendation:

- keep foundation docs and structural work on the current branch
- create focused feature branches for implementation slices
- merge back only after each slice is runnable or testable

## 23. Summary

This project should be built around one central truth:

**Git is a graph, and the app must teach that graph visually and interactively.**

If this principle stays stable, the rest of the product decisions become much easier:

- engine stays clean
- levels stay meaningful
- UI stays educational
- monetization stays additive instead of intrusive
