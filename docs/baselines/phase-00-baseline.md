# Phase 00 Baseline — MedQB KMP Refactor (Pragmatic Mode)

- **HEAD Commit**: `bd79c365` (`fix(ui): keep highlighted links clickable and delete overlapped highlights via selection`; parent `60512119`) + Phase 00 Pragmatic Mode foundation (uncommitted)
- **Production Code Modified**: `0` files (`commonMain`, `androidMain`, `desktopMain`, `androidApp`, `desktopApp` untouched)

## Environment & Tooling Versions

| Component | Version / Configuration |
| --- | --- |
| Host JDK | OpenJDK `27.0.1.1` (Gradle Kotlin `jvmToolchain(21)`, JVM target `17`) |
| Gradle Wrapper | `9.7.1` (`org.gradle.configuration-cache=true`, parallel + build cache) |
| Kotlin | `2.4.21` |
| AGP | `9.5.0` (`com.android.kotlin.multiplatform.library` + `com.android.application`) |
| Compose Multiplatform | `1.13.0-beta01` |
| Kover | `0.9.11` (`org.jetbrains.kotlinx.kover`, Desktop report excludes: `di.*`, `generated.*`, `*_Impl*`, `*_Factory*`, `*_MembersInjector*`, `*$Companion*`, `*ComposableSingletons*`) |
| Turbine | `1.2.1` (`app.cash.turbine:turbine` in `commonTest`) |
| Architecture Guardrails | Pure-Kotlin `ArchitectureRulesTest.kt` (221 lines, zero third-party AST dependencies) |

## Desktop Test Totals (`./gradlew :shared:desktopTest --stacktrace`)

Parsed directly from `shared/build/test-results/desktopTest/TEST-*.xml`:

- **Suites**: `79`
- **Tests**: `397`
- **Failures**: `0`
- **Errors**: `0`
- **Skipped**: `0`
- **Sum of suite durations**: `74.830s`
- **`ArchitectureRulesTest[desktop]` suite runtime**: `2.486s` (first test initializes `by lazy` file scan + JVM regex warmup in `2.195s`; remaining 4 tests complete in `0.004s`, `0.069s`, `0.031s`, `0.161s`)

## `ArchitectureRulesTest` Baseline

- **5 pragmatic structural rules passing** (`every top-level source package is registered`, `no forbidden cross-layer imports or inline FQN references`, `headless layers do not import or reference Compose or Compose Resources`, `Metro DI imports and references are confined to di layer`, `Room and SQLite imports and references are confined to data layer`).
- **`HEADLESS_COMPOSE_ALLOWLIST`** (`2` entries, both in `MediaDescriptionRepositoryImpl.kt`, targeted for removal in Phase 02b):
  1. `[commonMain] data/MediaDescriptionRepositoryImpl.kt imports org.jetbrains.compose.resources.ExperimentalResourceApi`
  2. `[commonMain] data/MediaDescriptionRepositoryImpl.kt imports com.medqb.app.shared.generated.resources.Res`
- **All other allowlists**: `0` entries (`emptySet()`).

## Kover Coverage Baseline (`:shared` Desktop)

Parsed directly from `shared/build/reports/kover/reportDesktop.xml` and `./gradlew :shared:koverLogDesktop`:

| Counter | Covered | Missed | Total | Coverage % |
| --- | ---: | ---: | ---: | ---: |
| **Instruction** | 82,358 | 29,457 | 111,815 | **73.6556%** |
| **Branch** | 3,545 | 3,481 | 7,026 | **50.4555%** |
| **Line** | 9,260 | 2,614 | 11,874 | **77.9855%** |
| **Method** | 1,255 | 438 | 1,693 | **74.1288%** |
| **Class** | 408 | 117 | 525 | **77.7143%** |

- **`koverLogDesktop` output**: `application line coverage: 77.9855%`
- **Report paths**: `shared/build/reports/kover/reportDesktop.xml`, `shared/build/reports/kover/htmlDesktop/index.html`
