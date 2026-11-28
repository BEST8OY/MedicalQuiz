# Layered Refactor Plan — MedQB

Target dependency direction (arrows = "may depend on"):

```
ui ──► viewmodel ──► domain ──► data ──► platform
 │         │            │          │
 └─────────┴────────────┴──────────┴──► model (shared kernel: Question, Answer, TextHighlight, …)
di ──► (wires everything, depends on all)
navigation ──► model + orchestration
orchestration ──► domain + model + platform
```

Rules:

1. `platform` depends on nothing in the app (stdlib, coroutines, Compose runtime at most).
2. `data` owns Room, DAOs, DataStore, and repository implementations. Nothing outside `data` imports `data.database.*` or `data.dao.*`.
3. `domain` owns use cases and repository **interfaces**. No Compose, no UI state.
4. `viewmodel` owns UI state types and intent handling. No Compose imports, no UI package imports.
5. `ui` renders state and forwards intents. No repository or database imports.
6. `di` is the only package allowed to know every layer.
7. `model` (new) is the shared kernel — plain Kotlin data classes, no Room/Compose annotations.

## Current state (measured)

| Layer | Files | Lines | Problems |
|---|---|---|---|
| `ui` | 78 | 14,991 | 25 files import `data.*`; imports `di` (6), `navigation` (6), `orchestration` (2) |
| `data` | 44 | 3,377 | 9 files import `di.AppScope` (scope marker leaks inward); models double as domain models |
| `viewmodel` | 6 | 1,732 | imports `ui.state` (2 files) — inverted dependency; `QuizViewModel` is 42.6 KB |
| `orchestration` | 5 | 420 | imports `ui.media.MediaType` |
| `domain` | 4 | 284 | only 2 use cases; most business logic lives in ViewModels |
| `navigation` | 4 | 333 | imports `data` (1) |
| `platform` | 8 | 141 | healthy |
| `di` | 3 | 149 | fine, becomes the enforcement point |
| `utils` | 3 | 459 | imports `ui.media.MediaType` |

## Phase order

Bottom-up. Each phase must end with `./gradlew :shared:desktopTest` green and a compilable tree. Never run two phases at once.

| Phase | Scope | Why here | Dump |
|---|---|---|---|
| 0 | Baseline, import matrix, architecture test skeleton | You cannot measure progress without a baseline | `dumps/refactor/phase-00-baseline-and-guardrails.txt` |
| 1 | `platform` + `MediaType` relocation | Smallest layer; removes 2 illegal edges; stabilises contracts everything else uses | `phase-01-platform.txt` |
| 2 | `data` → `model` + repository interfaces | Domain can only be written against stable interfaces | `phase-02-data.txt` |
| 3 | `domain` use cases | Moves business logic out of ViewModels | `phase-03-domain.txt` |
| 4 | `viewmodel` (split `QuizViewModel`, fix `ui.state` import) | Consumes the new use cases; removes the inverted UI dependency | `phase-04-viewmodel.txt` |
| 5 | `orchestration` + `navigation` | App-level state machines and routes stop touching data/UI types | `phase-05-orchestration-navigation.txt` |
| 6a | `ui/screens`, `ui/entry`, `ui/components`, `ui/state` | Largest call-site migration; needs stable VMs | `phase-06a-ui-screens.txt` |
| 6b | `ui/richtext` (5.9 k lines) | Self-contained subsystem; candidate for its own module | `phase-06b-ui-richtext.txt` |
| 6c | `ui/dialogs`, `ui/media`, `ui/theme`, `ui/adaptive` | Remaining UI leaf packages | `phase-06c-ui-dialogs-media.txt` |
| 7 | `di` split + strict enforcement | Only meaningful after boundaries are clean | `phase-07-di-and-enforcement.txt` |

## How to execute each phase (strangler pattern)

For every phase:

1. **Add, don't move.** Create the new package/interface next to the old one.
2. **Migrate call sites file-by-file**, compiling after each file (`./gradlew :shared:compileKotlinDesktop`).
3. **Run the full desktop suite** before deleting anything.
4. **Delete the old symbol** and re-run the suite.
5. **Update `ArchitectureRulesTest`** so the phase's rule becomes enforced, not aspirational.
6. **Commit** with the phase number in the message, e.g. `refactor(phase-02): move repository interfaces to domain`.

Keep phases short (one sitting each). A phase that spans days reintroduces the dual-API problem layer-by-layer refactors are prone to.

## Verification

```bash
./gradlew :shared:desktopTest --stacktrace        # primary gate (all phases)
./gradlew :shared:compileKotlinDesktop            # inner loop during migration
./gradlew :desktopApp:compileKotlin               # after phase 5 and 7 (wiring)
./gradlew lint                                    # CI only, no local Android SDK
```

## Risks and mitigations

- **Dual APIs drift.** Mitigation: delete the old API in the same commit as the last call-site migration.
- **`QuizViewModel` split breaks UI tests.** Mitigation: keep the public `QuizViewModel` facade delegating to new controllers; the split is internal.
- **Moving models breaks Room schemas.** Do not rename Room `@Entity` classes in phase 2 — move the *non-entity* models first; entities stay in `data/database` with their exported schema intact.
- **Nav3 routes carrying data types.** Routes must keep primitives/ids; check `MedQBNavEntries` serialization after phase 5.
- **Coverage regressions.** Capture `jacocoDesktopTestReport` at phase 0 and compare at phase 7.
