# Layered Refactor Plan — MedQB

Target dependency direction (enforced strict 9-layer DAG; arrows = "may depend on"):

```
ui ──► viewmodel ──► domain ◄── data (domain.repository.* only)
 │         │            │          │
 ├─────────┴────────────┴──────────┴──► model + platform (leaf layers: no internal deps)
 ├──► navigation ──► model
orchestration ──► domain + model + platform + navigation
di ──► (wires all layers via DataGraph, DomainGraph, FeatureGraph, AppGraph)
```

> `utils` was completely dissolved in Phase 6b (`MediaTypeUtils` / `MediaPathResolver` → `platform`, `Resource` / `HtmlSanitizer` → `model`, `QuestionHtmlExtractor` → `ui/richtext/parser`).

Rules:

1. `platform` and `model` are pure leaf layers with zero internal package dependencies (`model` also forbids Compose, Ksoup, Room, and Metro).
2. `data` owns Room 3, DAOs, DataStore, and repository implementations (`data -> model + platform + domain.repository.*`; may not import use cases). Nothing outside `data` imports Room 3 (`androidx.room3.*`), SQLite (`androidx.sqlite.*`), or `data.*` in production sources.
3. `domain` owns use cases, `SnackbarDispatcher`, and repository/gateway **interfaces** (`domain -> model + platform`; no Compose, no Metro).
4. `viewmodel` owns UI state types, intent handling, and feature controllers (`viewmodel -> domain + model + platform`; no Compose, no UI, no Metro).
5. `orchestration` owns app-level workflow, startup, history, and media navigation coordinators (`orchestration -> domain + model + platform + navigation`; no `data`, `di`, or Metro).
6. `navigation` owns pure serializable Nav3 routes, transitions, and `AppNavigator` (`navigation -> model`).
7. `ui` renders state and forwards intents (`ui -> viewmodel + model + navigation + platform`; no `data`, `domain`, `orchestration`, or `di` except root composition wiring).
8. `di` is the only production layer allowed to depend on all layers (`dev.zacsweers.metro.*` is confined exclusively to `di/` in shared sources).

## Final state (post-Phase 7, measured in `commonMain`)

- **Cross-layer violations (`ArchitectureRulesTest`)**: **83 → 0** (`ALLOWLIST` removed; 5 strict multi-source-set checks across `commonMain`, `androidMain`, and `desktopMain`).
- **Tests (`:shared:desktopTest`)**: **307 → 393** passing tests across 79 suites (`0` failures, `0` errors, `0` skipped).
- **Line coverage (`:shared:jacocoDesktopTestReport`)**: **73.4% → 77.2%** (`10,162 / 13,843` → `11,006 / 14,249` lines covered; see [`docs/baselines/coverage-phase-00.md`](baselines/coverage-phase-00.md) and [`docs/baselines/coverage-phase-07.md`](baselines/coverage-phase-07.md)).

| Layer | Files | Lines | Status |
|---|---:|---:|---|
| `ui` | 86 | 15,231 | Pure UI (`viewmodel`, `model`, `navigation`, `platform` only) |
| `data` | 28 | 2,953 | Owns Room 3, DAOs, DataStore, repository impls (`domain.repository.*` only) |
| `viewmodel` | 17 | 2,209 | Split controllers (`quiz/`, `filter/`), pure Kotlin state, zero Compose/Metro |
| `domain` | 30 | 1,029 | 15 focused use cases + repository/gateway interfaces |
| `model` | 21 | 686 | Pure shared kernel + `HtmlSanitizer`, zero external framework deps |
| `di` | 9 | 494 | Layered `DataGraph`, `DomainGraph`, `FeatureGraph`, `AppGraph` facade |
| `orchestration` | 5 | 345 | Decoupled coordinators implementing domain gateways |
| `platform` | 11 | 295 | Expect/actual platform boundaries + `MediaPathResolver` + `MediaTypeUtils` |
| `navigation` | 3 | 165 | Pure Nav3 routes (`MedQBRoutes`), transitions, and `AppNavigator` |
| **Total (9 layers)** | **210** | **23,407** | *(`+ 1` root file, 31 lines; `utils` dissolved)* |
| **Phase 0 baseline** | **155** | **21,886** | *(83 cross-layer edges; `utils`: 3 files / 459 lines)* |

## Phase completion summary

- **Phase 0**: Baseline metrics, import matrix, and `ArchitectureRulesTest` ratchet skeleton (`83` allowlisted edges).
- **Phase 1**: Cleaned `platform` and relocated `MediaType`/`MediaTypeUtils` (`83 → 79` edges).
- **Phase 2**: Extracted `model` shared kernel and `domain.repository.*` interfaces (`79 → 37` edges).
- **Phase 3**: Built `domain` use-case layer, relocated `SnackbarMessage` to `model`, moved `SnackbarDispatcher` DI (`37 → 30` edges).
- **Phase 4**: Split `QuizViewModel`/`FilterHubViewModel` into controllers, introduced domain gateways, moved `viewmodel/state` (`30 → 22` edges).
- **Phase 5**: Relocated `MedQBNavEntries` to `ui/entry`, decoupled `orchestration` from `data`/`di`, added `OrchestrationBindings` (`22 → 13` edges).
- **Phase 6a**: Decoupled all `ui/entry` screens from `di`/`orchestration` via composition root factory lambdas and split `QuizScreen` (`13 → 5` edges).
- **Phase 6b**: Dissolved `utils/HtmlUtils` into `model.HtmlSanitizer`, `platform.MediaPathResolver`, and `ui.richtext.parser.QuestionHtmlExtractor`; split oversized `ui/richtext` files (`5 → 0` edges).
- **Phase 6c**: Split `SelectionBottomSheet` into 3 focused files, polished desktop theme/player logging, expanded dialog UI tests (`0` edges).
- **Phase 7**: Split `AppGraph` into `DataGraph` / `DomainGraph` / `FeatureGraph`, removed unused ViewModel `@Inject` annotations, upgraded `ArchitectureRulesTest` to strict multi-source-set enforcement (5 tests), added `DesktopAppGraphTest`, and verified coverage + docs.

## Phase 0 state (initial baseline, historical)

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
