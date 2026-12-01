# MedQB Kotlin Multiplatform Forensic Audit & Refactor Plan

## 1. Stack, CI Workflows & Hard Invariants

### 1.1 Topology & Tooling
- **Multi-module KMP layout** (`settings.gradle.kts`, root project `MedQB`):
  - `:shared` (`shared/build.gradle.kts`): KMP library targeting `android` (`com.android.kotlin.multiplatform.library` with `withHostTest {}`) and `jvm("desktop")`.
    - Production source sets in `HEAD`: `commonMain` (212 `.kt` files, 23,803 lines), `androidMain` (13 `.kt` files, 572 lines), `desktopMain` (13 `.kt` files, 737 lines). No `iosMain`, `wasmJsMain`, or shared `jvmMain` source sets exist.
    - Test source sets in `HEAD`: `commonTest` (52 `.kt` files, 10,121 lines), `desktopTest` (28 `.kt` files, 5,171 lines).
  - `:androidApp` (`androidApp/build.gradle.kts`): Android launcher shell (`MainActivity.kt`, `MedQBApp.kt`; 2 files, 259 lines). ABI split `arm64-v8a` only; R8 release optimization enabled.
  - `:desktopApp` (`desktopApp/build.gradle.kts`): Desktop JVM launcher (`Main.kt`; 1 file, 35 lines). ProGuard `7.10.0` release shrinking/optimization (`obfuscate = false`, `optimize = true`).
  - Total tracked `.kt`/`.java`/`.swift` files in `HEAD`: **321 files, 40,698 lines**.
- **Toolchain & Core Libraries** (`gradle/libs.versions.toml`, `gradle.properties`):
  - Gradle daemon JDK 21 (`jvmToolchain(21)`), Kotlin JVM target `17`, `-Xexpect-actual-classes`, `org.gradle.configuration-cache=true`, parallel & build cache enabled.
  - Kotlin `2.4.21`, AGP `9.5.0`, Compose Multiplatform `1.13.0-beta01`.
  - **DI**: Metro `1.5.1` (`dev.zacsweers.metro`) via `@DependencyGraph`, `@ContributesTo`, `@BindingContainer`, `@Binds`, `@Provides`, `@SingleIn(AppScope::class)`.
  - **Persistence / ORM**: Room 3 (`3.0.3`, `androidx.room3` + KSP `2.3.13`), `androidx.sqlite:sqlite-bundled` (`2.7.1`) for external QBank SQLite databases, `androidx.datastore:datastore-preferences-core` (`1.3.0`).
  - **Serialization & HTML**: `kotlinx.serialization-json` (`1.12.0`), `kotlinx-datetime` (`0.8.0-0.6.x-compat`), Ksoup (`0.6.0`).
  - **Navigation**: Jetpack Navigation 3 (`1.2.0`, `org.jetbrains.androidx.navigation3:navigation3-ui`), `navigationevent-compose` (`1.1.0`), `lifecycle-viewmodel-navigation3` (`2.11.0`).
  - **Media & Images**: Coil 3 (`3.6.3`), Ktor (`3.6.1`, `okhttp`/`cio`), Media3 ExoPlayer (`1.11.1`), vlcj (`4.12.1`), Zoomable (`2.16.0`).
  - **Testing, Coverage & Lint**:
    - `kotlin.test`, `kotlinx-coroutines-test` (`1.11.0`), `compose-ui-test-junit4`, hand-written fakes (`Fakes.kt`).
    - Coverage in `HEAD`: JaCoCo (`jacocoDesktopTestReport` in `shared/build.gradle.kts`); uncommitted working tree already switches `:shared` to Kover `0.9.11` + Turbine `1.2.1` + updated `ArchitectureRulesTest.kt` (baseline recorded in `docs/baselines/phase-00-baseline.md`).
    - `ArchitectureRulesTest` (`shared/src/desktopTest/kotlin/com/medqb/app/shared/ArchitectureRulesTest.kt`): dependency-free pure-Kotlin file scanner (no Konsist/ArchUnit).
    - Android Lint (`./gradlew lint`); no Detekt or ktlint configured.

### 1.2 CI Workflows vs. Local Verification Gates
- **Exact `.github/workflows/` Tasks (Must Never Silently Break)**:
  - `ci.yml`:
    - `validate`: `gradle/actions/wrapper-validation@v6`
    - `android`: `./gradlew testDebugUnitTest --stacktrace` (and `./gradlew assembleRelease --stacktrace` on tags/`build_release`)
    - `lint`: `./gradlew lint --stacktrace`
    - `desktop`: `xvfb-run -a ./gradlew :shared:desktopTest --stacktrace` (and `xvfb-run -a ./gradlew :desktopApp:packageReleaseDistributionForCurrentOS --stacktrace` on tags/`build_release`)
  - `android-ci.yml`: `./gradlew assembleRelease --stacktrace`
  - `commit.yml`: `./gradlew assembleRelease --stacktrace` + `./gradlew :desktopApp:packageReleaseDistributionForCurrentOS --stacktrace`
  - `r8-analysis.yml`: `./gradlew :androidApp:analyzeReleaseR8Config --stacktrace` (fallback `assembleRelease`) + `.github/scripts/r8/*`
  - `release.yml`: `./gradlew assembleRelease --stacktrace` + Linux/Windows/macOS `:desktopApp:packageReleaseDistributionForCurrentOS --stacktrace`
- **Local Runnable Gates** (this Linux host has no Android SDK / `ANDROID_HOME`):
  - `./gradlew :shared:compileKotlinDesktop --stacktrace`
  - `./gradlew :desktopApp:compileKotlin --stacktrace`
  - `./gradlew :shared:desktopTest --stacktrace`
  - Coverage (when Kover is active as in working tree): `./gradlew :shared:koverXmlReportDesktop :shared:koverHtmlReportDesktop :shared:koverLogDesktop --stacktrace` (or `./gradlew :shared:jacocoDesktopTestReport --stacktrace` on `HEAD`). Neither JaCoCo nor Kover is invoked by CI workflows.
- **CI-Only Targets**:
  - `./gradlew testDebugUnitTest --stacktrace` (fails locally: *"SDK location not found"*)
  - `./gradlew lint --stacktrace`
  - `./gradlew assembleRelease --stacktrace`
  - `./gradlew :desktopApp:packageReleaseDistributionForCurrentOS --stacktrace` (can run locally, ~7m ProGuard release build — reserve for final release validation)
- **CI Checkpoint Schedule**:
  Push the branch to trigger GitHub Actions (`testDebugUnitTest`, `lint`, `assembleRelease`) immediately after:
  0. **Phase 00** (updates `build.gradle.kts`, `gradle/libs.versions.toml`, and `shared/build.gradle.kts` — requires Android CI validation of Kover `0.9.11` + AGP `9.5.0`)
  1. **Phase 01** (touches `androidMain` platform actuals, `MedQBApp.kt`, and ProGuard rules)
  2. **Phase 02a** (narrows `DataGraph` and updates `MainActivity.kt`)
  3. **Phase 03** (dissolves `orchestration/` and moves `rememberAppWorkflow.kt` -> `ui/entry/`)
  4. **Phase 04c** (deletes pass-through `domain/` wrappers and flattens `DataGraph`/`DomainGraph`/`FeatureGraph`/`AppGraph` -> `AppGraph` + `AppBindings`)
  5. **Phase 05** (updates `androidMain` media players, `App.kt`, `ui/entry/*`, `Main.kt`, and `AndroidAppGraph` wiring)

### 1.3 High-Risk Invariants
1. **Room 3 Schema**: `UserDatabase` (`version = 1`, `exportSchema = true`, `shared/schemas/com.medqb.app.shared.data.local.UserDatabase/1.json`) entities (`TextHighlightEntity`, `LogEntity`, `QuizSessionEntity`, `SessionLogLinkEntity`, `QuizHistoryEntity`, `MarkedQuestionEntity`), columns, indices, and foreign keys must remain byte-compatible.
2. **External QBank SQLite Compatibility**: `QuestionDao`/`SubjectDao` dynamic `subId`/`sysId` `TEXT` vs. `INTEGER` detection (`DatabaseManager.checkSchema()`), optional `pplTaken`/`corrTaken` (`DifficultyIndex`), and `ActiveDatabaseHolder` snapshot ordering (`_activeDatabase` before `_activeDatabaseInfo`).
3. **Persisted / Navigation Wire Formats**:
   - `MedQBRoutes` (`NavigationRoutes.kt`) registered in `medQBSerializersModule` / `MedQBNavConfig` (`rememberNavBackStack`).
   - `SavedStateHandle` keys in `FilterSelectionController` (`database_name`, `selected_subject_ids`, `activePane`, etc.) and `QuizHistoryWriter` (`sessionId`, `databaseName`, `filterInitialized`, etc.).
   - DataStore file `settings.preferences_pb` keys (`show_metadata`, `font_scale`, `logging_enabled`, `submission_mode`).
   - `StatusFilter.serialize()`/`deserialize()` (`:ALL_ATTEMPTS`) and `media_descriptions.json` JSON fields (`image_name`, `title`, `description`).
4. **ProGuard / R8 Rules**:
   - `androidApp/proguard-rules.pro`: `@Serializable` under `com.medqb.app.shared.model.**`, Ksoup rules, `MainActivity`/`MedQBApp`.
   - `desktopApp/proguard-desktop.pro`: `MainKt`, `RoomDatabase`, `RoomDatabaseConstructor`, `data.local.**_Impl`, `data.local.entity.**`, `@Serializable` under `model.**`, Skiko/Skia, Ksoup, vlcj/JNA.
5. **iOS Exports**: None — no iOS target or Swift framework exists in this repository.

---

## 2. Evidence-Based Diagnosis (`HEAD`: `bd79c365`)

### 2.1 P0 — Correctness, Concurrency, Safety & CI Risks (Always Fix)
1. **Path traversal sibling-prefix bypass & duplicated `FileSystemHelper.kt` (`2` files, `79` lines each)**:
   - `shared/src/androidMain/kotlin/com/medqb/app/shared/platform/FileSystemHelper.kt:70-78` and `shared/src/desktopMain/kotlin/com/medqb/app/shared/platform/FileSystemHelper.kt:70-78`: `isSafePath(parentDir, childPath)` checks `childCanonical.startsWith(parentCanonical)` without a trailing `File.separator` (or equality check), so a sibling directory like `/path/media_secret/x` passes `startsWith("/path/media")`. Both platform files are 100% identical duplicates.
2. **Swallowed `CancellationException` & unguarded `launch` (`4` sites)**:
   - `shared/src/commonMain/kotlin/com/medqb/app/shared/data/UserDataManager.kt:130`: `runCatching { previous.await() }` inside `scope.async` swallows `CancellationException`.
   - `shared/src/desktopMain/kotlin/com/medqb/app/shared/ui/screens/media/AudioPlayer.desktop.kt:79`: `catch (e: Exception)` inside `LaunchedEffect` swallows `CancellationException`.
   - `shared/src/desktopMain/kotlin/com/medqb/app/shared/ui/screens/media/VideoPlayer.desktop.kt:72`: `catch (e: Exception)` inside `LaunchedEffect` swallows `CancellationException`.
   - `shared/src/commonMain/kotlin/com/medqb/app/shared/orchestration/MediaNavigationCoordinator.kt:80`: `applicationScope.launch` has no `try/catch` around `localContentRepository.saveMediaFile(fileName)` / `snackbarSink.emitSnackbar`.
3. **Uncancelled singleton `CoroutineScope`s (`4` sites), hardcoded `Dispatchers.*` (`32` hits across `15` prod files), & `SharingStarted.Eagerly` (`6` hits)**:
   - Uncancelled scopes: `QuizSessionRepositoryImpl.kt:40`, `SettingsRepositoryImpl.kt:37`, `UserDataManager.kt:43`, `OrchestrationBindings.kt:41`.
   - Hardcoded `Dispatchers.IO`/`Default` (`32` hits): `ActiveDatabaseHolder.kt:91`, `DatabaseManager.kt:60,122,209`, `LocalContentRepositoryImpl.kt:13`, `MediaDescriptionRepositoryImpl.kt:29`, `QuizSessionRepositoryImpl.kt:40,193,242,249,261,275,281`, `SettingsRepositoryImpl.kt:37`, `UserDataManager.kt:43,85,113,181,185`, `QuestionDao.kt:31,114,162,166,175`, `SubjectDao.kt:15,32`, `OrchestrationBindings.kt:41`, `AppHistoryCoordinator.kt:17`, `MediaNavigationCoordinator.kt:23`, `QuizScreen.kt:168`, `FilterHubViewModel.kt:50`, `QuizViewModel.kt:64`.
   - `SharingStarted.Eagerly` (`6` hits): `SettingsRepositoryImpl.kt:54,58,62,70` (4), `FilterResultsController.kt:85` (1), `QuizViewModel.kt:83` (1, dead `toolbarTitle` flow with 0 prod callers).
4. **Main-thread blocking I/O / HTML parsing during composition & background-thread Compose state mutation**:
   - `shared/src/commonMain/kotlin/com/medqb/app/shared/ui/richtext/RichTextMedia.kt:59-61,196`: `mediaModelForSource` runs synchronously inside `remember(...)` during composition and calls `MediaPathResolver.getMediaPath(filename)` -> `FileSystemHelper.getMediaFile` (`File.exists()` disk I/O on Main thread).
   - `shared/src/commonMain/kotlin/com/medqb/app/shared/ui/screens/quiz/QuizScreen.kt:168,188-208`: `LaunchedEffect` hardcodes `withContext(Dispatchers.IO)` for CPU-only `HtmlSanitizer.collectMediaFiles(question)`, while `QuestionHtmlExtractor.extractQuestionHtmlParts` and `HtmlSanitizer.sanitizeForRichText` run synchronously on the Main thread during composition.
   - `shared/src/desktopMain/kotlin/com/medqb/app/shared/ui/screens/media/AudioPlayer.desktop.kt:57-75` and `VideoPlayer.desktop.kt:48-68`: VLCJ `MediaPlayerEventAdapter` callbacks mutate Compose `mutableStateOf` (`isPlaying`, `duration`, `currentTime`) directly from native libVLC background threads, and `VlcDiscovery.kt:10-11` caches `cachedResult`/`lastError` in unsynchronized `var`s while `isAvailable()` runs on Main inside `LaunchedEffect`.
5. **Unsafe `Uri.parse("file://...")` & `AppContext` init-order hazard**:
   - `AudioPlayer.android.kt:60` and `VideoPlayer.android.kt:34`: `Uri.parse("file://$filePath")` instead of `Uri.fromFile(File(filePath))` breaks on filenames with spaces, `#`, `%`, or `?`.
   - `AppContext.kt:5-12` (`androidMain`): global mutable `_context` initialized in `MainActivity.onCreate` (`MainActivity.kt:75`) instead of `MedQBApp.onCreate` (or DI).
6. **Persisted/route `@Serializable` missing `@SerialName` (`12` declarations)**:
   - `NavigationRoutes.kt:17,20,23,26,37,40,46` (`MedQBRoutes` + 6 route types persisted by `rememberNavBackStack` via `MedQBNavConfig` have zero `@SerialName` annotations, and `androidApp/proguard-rules.pro` has no explicit keep rule for `navigation.**`).
   - `model/MediaDescription.kt:5`, `model/SubmissionMode.kt:5`, `model/TextHighlight.kt:10,41,56` lack `@SerialName`.
7. **Tests touching real `~/.medqb` disk & `Dispatchers.Default`**:
   - `shared/src/desktopTest/kotlin/com/medqb/app/shared/data/LocalContentRepositoryTest.kt:18-64`: resolves `StorageProvider.getMediaDirectory()` (`~/.medqb/media`) and writes/deletes real files on `~/.medqb/media/big___test_overlay_check.svg`.
   - `DefaultQuizSessionRepositoryTest.kt:299,363,402` and `UserDataManagerTest.kt:49,57,88,91,125` launch on real `Dispatchers.Default`.
8. **Zero/low-coverage risky production files** (from `shared/build/reports/kover/reportDesktop.xml`):
   - `DatabaseManager.kt` (`0.0%`, 0/114 lines), `SubjectDao.kt` (`0.0%`, 0/40 lines), `MediaDescriptionRepositoryImpl.kt` (`0.0%`, 0/25 lines), `LocalContentRepositoryImpl.kt` (`32.5%`, 13/40 lines), `HtmlViewerViewModel.kt` (`0.0%`, 0/15 lines), `QuizRoot.kt` (`0.0%`, 0/136 lines), `FilterHubScreen.kt` (`52.5%`, 84/160 lines, `13.7%` branches), `SettingsRepositoryImpl.kt` (`71.8%`, `25.0%` branches).

### 2.2 P1 — High-ROI Structural & Maintainability Fixes
1. **Compose / Compose Resources leaks into headless layers (`2` files)**:
   - `data/MediaDescriptionRepositoryImpl.kt:4,18,34`: imports `com.medqb.app.shared.generated.resources.Res` and `org.jetbrains.compose.resources.ExperimentalResourceApi` inside `data/`.
   - `orchestration/rememberAppWorkflow.kt:3-8,13`: `@Composable` UI helper living inside `orchestration/`.
2. **Over-layering bloat (`domain/` pass-throughs, `orchestration/`, `*Gateway`s, 4-tier DI graph)**:
   - `domain/` (`30` files, `1,029` lines, avg `34` lines/file): 10+ 1-to-1 pass-through wrappers (`AddHighlightUseCase`, `ChangeHighlightColorUseCase`, `RemoveHighlightUseCase`, `ResolveMediaDescriptionUseCase`, `UpdateSettingUseCase`, `ObserveSettingsUseCase`, `RestoreQuizSessionUseCase`, `RecordHistoryUseCase`, `ClearQuestionLogUseCase`, `ApplyFiltersUseCase`) plus 3 `*Gateway` interfaces (`DatabaseCatalogGateway`, `HistoryOperationsGateway`, `MediaContentGateway`) created solely to decouple `viewmodel/` from `orchestration/`. Only 5 domain classes carry real multi-store/domain logic (`LoadQuestionUseCase`, `LoadFilteredQuestionsUseCase`, `SubmitAnswerUseCase`, `ToggleMarkUseCase`, `NormalizeSystemSelectionUseCase`) alongside `SnackbarDispatcher`/`SnackbarSink`.
   - `di/` uses a 4-tier graph (`DataGraph` -> `DomainGraph` -> `FeatureGraph` -> `AppGraph`) with manual 16-arg `createQuizViewModel(...)` and 11-arg `createFilterHubViewModel(...)` factories in `FeatureGraph.kt:34-72`.
   - `DataGraph.kt:15` exposes concrete `UserDataManager` (`open class`) to `MainActivity.kt` instead of a narrow lifecycle interface.
   - `QuizAnswerController.kt:156` uses inline FQN `com.medqb.app.shared.model.ActiveDatabaseInfo`.
3. **Concrete `data/` visibility & `open class` test hacks**:
   - All `16` concrete repositories/DAOs/managers/holders in `data/` are `public` instead of `internal`.
   - `3` `open class` test hacks: `DatabaseLifecycleRepositoryImpl.kt:10`, `UserDataManager.kt:36`, `AppStartupCoordinator.kt:16`.
4. **Untestable static `expect object`s in `platform/`**:
   - `StorageProvider.kt:3` and `FileSystemHelper.kt:3` (and `TextIntentLauncher.kt:8`) force `data/` and tests onto real disk paths. *(Keep `Logger` as a static `expect object` — trivial logging does not break testing.)*
5. **ViewModel-coupled screens, fragmented `StateFlow`s & dead flow**:
   - `FilterHubScreen.kt:48` accepts `FilterHubViewModel` directly (despite stateless `FilterHubContent` right below at line 87).
   - `QuizRoot.kt:50` accepts `QuizViewModel` directly instead of `(state, onIntent)` (`0.0%` coverage).
   - `DatabaseSelectionViewModel.kt:22-29` exposes 3 fragmented `MutableStateFlow`s (`_availableDatabases`, `_isLoading`, `_errorMessage`) instead of a single `StateFlow<DatabaseSelectionUiState>`.
   - `FilterStateHolder.kt:17-36` maintains 6 redundant per-field `MutableStateFlow`s alongside `_filter` with **0 production callers** (only read in 2 test files).
   - `QuizViewModel.kt:80-83`: `toolbarTitle` (`SharingStarted.Eagerly`) has **0 production callers** (`QuizRoot.kt:57` reads `state.toolbarTitle`).

### 2.3 Healthy / Out of Scope — Do Not Touch (`179` files, `23,445` lines)
These modules/packages are already clean, well-tested, and free of P0/P1 defects; do **not** invent phases for them:
- `shared/ImageLoaderFactory.kt` (Coil 3 image loader configuration).
- `shared/data/local/` (Room 3 `UserDatabase`, entities, Room DAOs + `Room*Test.kt`) and `shared/data/dao/DifficultyIndex.kt` (+ `DifficultyIndexTest.kt`).
- `shared/domain/{SnackbarDispatcher,filter/NormalizeSystemSelectionUseCase,marks/ToggleMarkUseCase,question/Load*,quiz/SubmitAnswerUseCase}.kt` (+ their 5 unit tests — genuine multi-store/domain logic & `SnackbarSink`).
- `shared/model/` (all 18 non-`@Serializable` models + `HtmlSanitizer.kt`, `StatusFilter.kt`, `HtmlSanitizerTest.kt`, `StatusFilterTest.kt`).
- `shared/navigation/AppNavigator.kt`, `shared/navigation/NavTransitions.kt`, `AppNavigatorTest.kt` (legitimate Navigation 3 transitions/helpers).
- `shared/platform/Logger.kt`, `PlatformInfo.kt`, `PlatformBackHandler.kt`, `LifecycleUtils.kt`, `ClipboardCompat*.kt`, `MediaType.kt`, `MediaTypeUtils.kt` (trivial `Logger` + legitimate Compose `expect`/`actual` UI helpers).
- `shared/ui/adaptive/`, `shared/ui/components/`, `shared/ui/dialogs/`, `shared/ui/state/`, `shared/ui/theme/`, `shared/ui/SharedTransitionLocals.kt`.
- `shared/ui/screens/DatabaseSelectionScreen.kt`, `SettingsScreen.kt` (stateless, covered by UI tests).
- `shared/ui/screens/filter/` except `FilterHubScreen.kt` (`FilterComponents.kt`, `FilterLabels.kt`, `FilterPaneScaffold.kt`, `FilterScreen.kt` + tests).
- `shared/ui/screens/history/` (`HistoryListItem.kt`, `HistoryPane.kt` + tests).
- `shared/ui/screens/quiz/` except `QuizRoot.kt` & `QuizScreen.kt` (`AnswerListItems.kt`, `QuizBottomBar.kt`, `QuizMetadataCard.kt`, `QuizQuestionSections.kt`, `QuizStudySection.kt`, `QuizTopBar.kt`, `labs/*` + tests).
- `shared/ui/screens/media/` except Android/Desktop player impls (`AudioPlayer.kt`, `VideoPlayer.kt`, `HtmlViewerScreen.kt`, `MediaContentItem.kt`, `MediaFormatting.kt`, `MediaInfoBottomSheet.kt`, `MediaViewerControls.kt`, `MediaViewerScreen.kt`, `DesktopVlcComponents.kt`, `PlayerLifecycle.android.kt` + tests) and `shared/ui/media/` (`MediaHandler.kt`, `MediaImageSurface.kt` + `MediaHandlerTest.kt`).
- `shared/ui/richtext/` except `RichTextMedia.kt` (`RichTextHighlightHost.kt` is 494 lines but cohesive and 90.4% covered by `HighlightToolbarUiTest.kt`; all parsers, table, styling, interaction, toolbar, and magnifier actuals are clean and well-tested).

---

## 3. Pragmatic Refactor Plan (`00` .. `05`)

### Guiding Rules
1. **Idiomatic 2-Layer KMP Target**: Presentation (`ui`, `viewmodel`, `navigation`) -> Data (`data`) + Shared Leaf (`model`, `platform`) + Thin DI Root (`di`). Keep `domain/` *only* for genuine multi-store / cross-repository logic (`LoadQuestionUseCase`, `LoadFilteredQuestionsUseCase`, `SubmitAnswerUseCase`, `ToggleMarkUseCase`, `NormalizeSystemSelectionUseCase`, `SnackbarDispatcher`/`SnackbarSink`). Move UI/navigation helpers (`rememberAppWorkflow.kt`, `MediaNavigationCoordinator` route builder) to `ui/` rather than dumping UI/nav code into `data/`.
2. **Always-Green Strangler Rule**: Every phase compiles on all targets (`commonMain`, `desktopMain`, `desktopApp`, `androidMain`, `androidApp`) and passes all tests. Dissolve `orchestration/` in Phase `03` while keeping the 3 `*Gateway` interfaces bound to their new homes until ViewModels migrate in `04a`, migrate `QuizViewModel` in `04b`, and then delete all 10 unused pass-through `UseCase`s and flatten `di/` in `04c`. Never introduce a new intermediate source set (e.g. `jvmCommonMain`) because Android is CI-only; extract pure shared logic to `commonMain` instead.
3. **Single-Module `:shared` Guardrail (`Phase 00`)**: Because `:shared` houses all layers in one Gradle module (`internal` does not isolate packages inside `:shared`), retain the dependency-free pure-Kotlin `ArchitectureRulesTest` (<100ms cached single-pass scan of `commonMain`, `androidMain`, `desktopMain`, comment/string-stripped imports + inline FQNs, contract-prefix allowlist, strict monotonic ratchet with allowlist entries *only* for real leaks).

### Phase Overview Table

| Phase | Slug | Scope Summary | Files | Lines | Est. Tokens | CI Checkpoint? |
| --- | --- | --- | ---: | ---: | ---: | --- |
| `00` | `blueprint` | Guardrails (`ArchitectureRulesTest`) & Kover/Turbine baseline | 1 | 226 | ~1.7k | **Yes (CP0)** |
| `01` | `platform-routes-safety` | `platform/` path-safety & abstractions, `MedQBApp`, `@SerialName` | 17 | 635 | ~4.8k | **Yes (CP1)** |
| `02a` | `data-lifecycle-daos` | `UserDataManager`/`DatabaseManager`/DAOs, `Dispatchers`, `DataGraph` + `MainActivity` | 14 | 2,039 | ~15.3k | **Yes (CP2)** |
| `02b` | `data-repositories` | Repos, `Res` leak fix, `SettingsRepo` `Eagerly`, `FilterStateHolder`, temp-dir test fix | 21 | 2,384 | ~17.9k | No |
| `03` | `dissolve-orchestration` | Dissolve `orchestration/`, fix coordinators, move `rememberAppWorkflow` -> `ui/entry/` | 11 | 1,226 | ~9.2k | **Yes (CP3)** |
| `04a` | `viewmodel-hub-viewers` | Migrate 5 non-Quiz VMs + delete 3 `*Gateway`s + `HtmlViewerVM` tests | 18 | 2,279 | ~17.1k | No |
| `04b` | `viewmodel-quiz` | Migrate `QuizViewModel` subsystem, remove dead `toolbarTitle` & inline FQN | 14 | 4,331 | ~32.5k | No |
| `04c` | `flatten-di-and-cleanup` | Delete 10 pass-through `UseCase`s + tests, flatten DI -> `AppGraph` + `AppBindings` | 29 | 1,565 | ~11.7k | **Yes (CP4)** |
| `05` | `ui-decoupling-media-perf` | `QuizRoot`/`FilterHubScreen` decoupling, off-Main parsing/I/O, media players, `App.kt` & `Main.kt` | 17 | 2,568 | ~19.3k | **Yes (CP5)** |
| **Excluded** | `HEALTHY_EXCLUDED` | Clean models, Room schema/DAOs, genuine `domain/`, dialogs, components, rich-text, stateless screens | 179 | 23,445 | ~175.8k | — |

---

### Phase 00: Guardrails & Behavioral Baseline (`00-blueprint`)
- **File Scope**: `shared/src/desktopTest/kotlin/com/medqb/app/shared/ArchitectureRulesTest.kt` (226 lines), plus `docs/baselines/phase-00-baseline.md` and coverage/test-library setup (`build.gradle.kts`, `gradle/libs.versions.toml`, `shared/build.gradle.kts`, `AGENTS.md`, `.gitignore` — staged in working tree). **Zero production code changes.**
- **Work**:
  1. Finalize the dependency-free pure-Kotlin `ArchitectureRulesTest` (single cached pass across `commonMain`/`androidMain`/`desktopMain`, comment/string-stripped imports + inline FQNs, strict monotonic ratchet with `HEADLESS_COMPOSE_ALLOWLIST` containing only the 2 real `MediaDescriptionRepositoryImpl` Compose-Resource leaks).
  2. Record baseline test counts and Kover coverage in `docs/baselines/phase-00-baseline.md`.
- **Invariants**: Zero behavioral or production code changes; CI tasks (`testDebugUnitTest`, `lint`, `assembleRelease`, `:shared:desktopTest`, `:desktopApp:packageReleaseDistributionForCurrentOS`) unaffected.
- **Verification**: `./gradlew :shared:desktopTest --stacktrace`, `./gradlew :shared:koverXmlReportDesktop :shared:koverLogDesktop --stacktrace` + **CI Checkpoint 0** (validates Kover `0.9.11` + AGP `9.5.0` on Android CI).
- **Done When**: All 5 `ArchitectureRulesTest` checks pass, `HEADLESS_COMPOSE_ALLOWLIST` contains only real leaks, `medqb.commonMainRoot` resolves cleanly, baseline report is recorded, and Android CI passes.

---

### Phase 01: Leaf Layer Safety, Platform Abstractions & Wire Formats (`01-platform-routes-safety`)
- **File Scope (17 files, 635 lines)**:
  - `shared/src/{commonMain,androidMain,desktopMain}/.../platform/{StorageProvider,FileSystemHelper,TextIntentLauncher}.kt`
  - `shared/src/androidMain/.../platform/AppContext.kt`, `androidApp/src/main/java/com/medqb/app/MedQBApp.kt`
  - `shared/src/desktopMain/.../platform/VlcDiscovery.kt`, `shared/src/commonMain/.../platform/MediaPathResolver.kt`
  - `shared/src/commonMain/.../navigation/NavigationRoutes.kt`
  - `shared/src/commonMain/.../model/{MediaDescription,SubmissionMode,TextHighlight}.kt`
- **P0 / P1 Fixes**:
  1. Fix `isSafePath` sibling-prefix traversal bug (`childCanonical == parentCanonical || childCanonical.startsWith("$parentCanonical${File.separator}")`); keep `java.io.File` in `androidMain`/`desktopMain` while extracting pure string containment/path-normalization logic to `commonMain`, preserving `expect object` compatibility for Phase 02 callers.
  2. Verify `model` and `TextIntentLauncher` usage before adding wrappers; introduce injectable `StoragePaths` / `FileSystemClient` (and `ExternalTextOpener` only if verified needed) with default delegates to existing platform actuals so Phase 02 repositories & tests can inject fakes without touching `~/.medqb`.
  3. Synchronize `VlcDiscovery.kt` (`@Synchronized` / lock around `cachedResult` and `lastError`).
  4. Initialize `AppContext.init(this)` in `MedQBApp.onCreate()` (keeping `MainActivity` fallback harmless).
  5. Add explicit `@SerialName` to all 6 `MedQBRoutes` types (`NavigationRoutes.kt`) and `@Serializable` model types (`MediaDescription`, `SubmissionMode`, `TextHighlight`, `HighlightSection`, `HighlightColor`) preserving exact existing wire names (e.g. FQNs/simple names currently emitted by `medQBSerializersModule` and JSON payloads); verify ProGuard keep coverage in `androidApp/proguard-rules.pro`.
- **Same-Commit Updates**: Update `MedQBApp.kt` and any ProGuard `@Serializable` route rules in the same commit.
- **Invariants**: `MedQBRoutes` exact serialized names, `SavedStateConfiguration` compatibility, and `StorageProvider` directory paths on Android/Desktop unchanged.
- **Verification**: `./gradlew :shared:desktopTest :desktopApp:compileKotlin --stacktrace` + **CI Checkpoint 1** (`testDebugUnitTest`, `lint`, `assembleRelease`).
- **Done When**: `isSafePath` rejects sibling-prefix traversal in unit tests, all `@Serializable` routes/models carry `@SerialName`, `VlcDiscovery` is thread-safe, and Android CI passes.

---

### Phase 02a: Data Core Lifecycle, Coverage & Concurrency Hardening (`02a-data-lifecycle-daos`)
- **File Scope (14 files, 2,039 lines)**:
  - `shared/src/commonMain/.../data/{ActiveDatabaseHolder,DatabaseLifecycleRepositoryImpl,DatabaseManager,UserDataManager}.kt`, `data/database/DatabaseProvider.kt`, `data/dao/{LogDao,QuestionDao,SubjectDao}.kt`
  - `shared/src/commonMain/.../domain/repository/{ActiveDatabaseState,DatabaseLifecycleRepository}.kt`
  - `androidApp/src/main/java/com/medqb/app/MainActivity.kt`
  - Tests: `UserDataManagerTest.kt`, `QuestionDaoTest.kt`, `QuestionDaoMarkedFilterTest.kt` + **new characterization tests** for `DatabaseManager` (`0.0%`), `SubjectDao` (`0.0%`), and `ActiveDatabaseHolder`/`DatabaseLifecycleRepositoryImpl`.
- **P0 / P1 Fixes**:
  1. Write characterization tests for `DatabaseManager` and `SubjectDao` *before* refactoring internals (closing the `0.0%` coverage gap on 154 lines).
  2. Replace 10 hardcoded `Dispatchers.IO` references (`ActiveDatabaseHolder`, `DatabaseManager`, `UserDataManager`, `QuestionDao`, `SubjectDao`) with injected `CoroutineDispatcher`.
  3. Fix `UserDataManager.kt:130` swallowed `CancellationException` (`runCatching { previous.await() }`) and replace `UserDataManager`'s uncancelled private `CoroutineScope` with an injected/closable `applicationScope` moved from `OrchestrationBindings.kt` -> `DataBindings.kt`.
  4. Remove `open class` test hacks on `UserDataManager` and `DatabaseLifecycleRepositoryImpl` by injecting a `UserDatabaseFactory` / `DatabaseManagerFactory` lambda/interface.
  5. Mark concrete `data/` classes (`DatabaseManager`, `ActiveDatabaseHolder`, `DatabaseLifecycleRepositoryImpl`, DAOs) `internal`, and narrow `DataGraph.userDataManager` exposure to a `UserDataLifecycle` interface scoped strictly to `MainActivity`'s actual contract (`isReinitializingOrClosed`, `reinitialize`, `awaitOpen`).
- **Same-Commit Updates**: Update `DataBindings.kt`, `OrchestrationBindings.kt` (move `provideApplicationScope()` -> `DataBindings.kt`), `DataGraph.kt`, `DesktopAppGraphTest.kt`, and `MainActivity.kt` (calling `UserDataLifecycle`) in the same commit; update `UserDataManagerTest.kt` off `Dispatchers.Default`.
- **Invariants**: `ActiveDatabaseHolder` update ordering (`_activeDatabase` before `_activeDatabaseInfo`), dynamic `subId`/`sysId` type sniffing, `UserDatabase` `TRUNCATE` journal mode & Room schema unchanged.
- **Verification**: `./gradlew :shared:desktopTest :desktopApp:compileKotlin --stacktrace` + **CI Checkpoint 2** (`MainActivity.kt` + `DataGraph` contract).
- **Done When**: Zero `Dispatchers.IO` / `open class` hacks in Phase 02a files, `UserDataManager.kt:130` no longer swallows cancellation, `DatabaseManager` & `SubjectDao` have unit tests, and Android CI passes.

---

### Phase 02b: Repository Concurrency, Compose-Resource Leak & Coverage (`02b-data-repositories`)
- **File Scope (21 files, 2,384 lines)**:
  - `shared/src/commonMain/.../data/{FilterStateHolder,LocalContentRepositoryImpl,MarkedQuestionsRepositoryImpl,MediaDescriptionRepositoryImpl,QuestionBankRepositoryImpl,QuizSessionRepositoryImpl,SettingsRepositoryImpl,TextHighlightsRepositoryImpl}.kt`
  - `shared/src/commonMain/.../domain/repository/{FilterStateRepository,LocalContentRepository,MarkedQuestionsRepository,MediaDescriptionRepository,QuestionBankRepository,QuizSessionRepository,SettingsRepository,TextHighlightsRepository}.kt`
  - Tests: `DefaultMarkedQuestionsRepositoryTest.kt`, `DefaultQuizSessionRepositoryTest.kt`, `DefaultTextHighlightsRepositoryTest.kt`, `QuestionBankRepositoryImplTest.kt`, `LocalContentRepositoryTest.kt` + **new characterization tests** for `MediaDescriptionRepositoryImpl` (`0.0%`) and `SettingsRepositoryImpl` (`71.8%`, `25.0%` branch, using Turbine).
- **P0 / P1 Fixes**:
  1. Remove Compose Resources (`Res.readBytes` / `ExperimentalResourceApi`) from `MediaDescriptionRepositoryImpl.kt:4,18,34` by injecting `readDescriptionsBytes: suspend () -> ByteArray` (wired in `DataBindings` / `App`). Drops `HEADLESS_COMPOSE_ALLOWLIST` in `ArchitectureRulesTest` to **0**.
  2. Inject `ioDispatcher`, `StoragePaths`/`FileSystemClient`, and `applicationScope` into `LocalContentRepositoryImpl`, `MediaDescriptionRepositoryImpl`, `QuizSessionRepositoryImpl`, and `SettingsRepositoryImpl` (removing 2 uncancelled singleton scopes and remaining `Dispatchers.IO` references).
  3. For `SettingsRepositoryImpl.kt:54,58,62,70`, replace `SharingStarted.Eagerly` with `SharingStarted.WhileSubscribed(5_000)` **only after verifying zero synchronous `.value` callers** depend on cold-start eager updates (and verify preload/snapshot behavior with Turbine tests).
  4. Remove the 6 unused per-field `StateFlow`s from `FilterStateRepository` / `FilterStateHolder` (keep single atomic `filter: StateFlow<QuestionFilter>`) and update the 2 test files (`FilterHubViewModelTest`, `AppWorkflowCoordinatorTest`) in the same commit.
  5. Migrate `LocalContentRepositoryTest.kt` to a temp directory (`Files.createTempDirectory`) so tests never touch `~/.medqb`, and migrate `DefaultQuizSessionRepositoryTest.kt` off `Dispatchers.Default`.
  6. Mark concrete repository `*Impl`s and `FilterStateHolder` `internal`.
- **Same-Commit Updates**: `DataBindings.kt`, `FilterHubViewModelTest.kt`, `AppWorkflowCoordinatorTest.kt`.
- **Invariants**: `settings.preferences_pb` keys, `QuizSessionRepository` coalescing actor semantics, `TextHighlightsRepositoryImpl` merge logic, and `media_descriptions.json` schema preserved.
- **Verification**: `./gradlew :shared:desktopTest :shared:koverXmlReportDesktop --stacktrace`.
- **Done When**: `HEADLESS_COMPOSE_ALLOWLIST` is empty (`0` entries), `LocalContentRepositoryTest` never touches `~/.medqb`, `MediaDescriptionRepositoryImpl` & `SettingsRepositoryImpl` have Turbine/unit coverage, and all tests pass.

---

### Phase 03: Dissolve `orchestration/` & Move `rememberAppWorkflow` (`03-dissolve-orchestration`)
- **File Scope (11 files, 1,226 lines)**:
  - `shared/src/commonMain/.../orchestration/{AppHistoryCoordinator,AppStartupCoordinator,AppWorkflowCoordinator,MediaNavigationCoordinator,rememberAppWorkflow}.kt`
  - `shared/src/commonMain/.../di/OrchestrationBindings.kt`
  - Tests: `orchestration/{AppHistoryCoordinatorTest,AppStartupCoordinatorTest,AppWorkflowCoordinatorTest,MediaNavigationCoordinatorTest}.kt`, `AppWorkflowLifecycleUiTest.kt`
- **P0 / P1 Fixes**:
  1. Fix `MediaNavigationCoordinator.kt:80` unguarded `applicationScope.launch` (`try/catch` + `CancellationException` rethrow) and remove `open class` on `AppStartupCoordinator.kt:16`.
  2. Move `rememberAppWorkflow.kt` (`@Composable`) out of `orchestration/` into `ui/entry/` (removing the Compose-in-orchestration leak).
  3. Dissolve `orchestration/` without breaking ViewModel callers:
     - `AppStartupCoordinator` + `AppWorkflowCoordinator` -> fold serialized DB open/close mutex & catalog refresh into `DatabaseLifecycleRepository` / `AppWorkflowState` (without putting navigation into `data/`).
     - `AppHistoryCoordinator` -> fold into `QuizSessionRepository` / clean history helper.
     - `MediaNavigationCoordinator.resolveMediaViewerRoute` -> `ui/media/` route resolver; `saveMediaFileAsync` -> repository/media handler helper.
  4. Keep the 3 `*Gateway` interfaces (`DatabaseCatalogGateway`, `HistoryOperationsGateway`, `MediaContentGateway`) bound to their new homes in `DataBindings` / `AppBindings` until ViewModels migrate in Phase `04a`.
- **Same-Commit Updates**: `App.kt` (for `rememberAppWorkflow` import), `DataBindings.kt` / `FeatureGraph.kt`, `DesktopAppGraphTest.kt`, `ArchitectureRulesTest.kt` (remove `orchestration` from `ALLOWED_DEPENDENCIES` once package is deleted).
- **Verification**: `./gradlew :shared:desktopTest :desktopApp:compileKotlin --stacktrace` + **CI Checkpoint 3**.
- **Done When**: `orchestration/` package is deleted, `rememberAppWorkflow.kt` lives in `ui/entry/`, `*Gateway` bindings stay green, and Android CI passes.

---

### Phase 04a: ViewModels — Selection, Settings, Viewers & FilterHub (`04a-viewmodel-hub-viewers`)
- **File Scope (18 files, 2,279 lines)**:
  - `domain/repository/{DatabaseCatalogGateway,HistoryOperationsGateway,MediaContentGateway}.kt`, `DatabaseSelectionViewModel.kt`, `SettingsViewModel.kt`, `MediaViewerViewModel.kt`, `HtmlViewerViewModel.kt`, `FilterHubViewModel.kt`, `viewmodel/filter/{FilterResultsController,FilterSelectionController}.kt`, `viewmodel/state/{FilterPane,FilterUiState}.kt`
  - Tests: `DatabaseSelectionViewModelTest.kt`, `SettingsViewModelTest.kt`, `MediaViewerViewModelTest.kt`, `FilterHubViewModelTest.kt`, `FilterResultsControllerTest.kt`, `FilterSelectionControllerTest.kt` + **new tests** for `HtmlViewerViewModel` (`0.0%`).
- **P0 / P1 Fixes**:
  1. Add unit tests for `HtmlViewerViewModel` (`0.0%` covered).
  2. Consolidate `DatabaseSelectionViewModel`'s 3 fragmented `MutableStateFlow`s into a single `StateFlow<DatabaseSelectionUiState>` (update `DatabaseSelectionEntry.kt` in the same commit).
  3. Inject `@IoDispatcher` into `FilterHubViewModel` (removing `Dispatchers.IO` default) and replace `SharingStarted.Eagerly` in `FilterResultsController.kt:85` with `SharingStarted.WhileSubscribed(5_000)`.
  4. Migrate all 5 non-Quiz ViewModels (`DatabaseSelectionViewModel`, `SettingsViewModel`, `MediaViewerViewModel`, `HtmlViewerViewModel`, `FilterHubViewModel`) directly onto repository interfaces (`DatabaseLifecycleRepository`, `SettingsRepository`, `MediaDescriptionRepository`, `LocalContentRepository`, `QuestionBankRepository`, `QuizSessionRepository`) + `NormalizeSystemSelectionUseCase`, and **delete the 3 `*Gateway` interfaces** (`DatabaseCatalogGateway`, `HistoryOperationsGateway`, `MediaContentGateway`).
- **Same-Commit Updates**: `FeatureGraph` / `DomainBindings` (remove deleted `*Gateway` bindings), `DatabaseSelectionEntry.kt`, `DesktopAppGraphTest.kt`.
- **Verification**: `./gradlew :shared:desktopTest --stacktrace`.
- **Done When**: All 5 non-Quiz ViewModels have single-state/clean flows, all 3 `*Gateway` interfaces are deleted, `0.0%` `HtmlViewerViewModel` gap is closed, and all tests pass.

---

### Phase 04b: Quiz ViewModel Subsystem (`04b-viewmodel-quiz`)
- **File Scope (14 files, 4,331 lines)**:
  - `QuizViewModel.kt`, `viewmodel/quiz/{QuizAnswerController,QuizHighlightsController,QuizHistoryWriter,QuizMarksController,QuizSessionController}.kt`, `viewmodel/state/{QuizLaunchArgs,QuizUiState}.kt`
  - Tests: `QuizViewModelTest.kt` (1,561 lines), `QuizAnswerControllerTest.kt`, `QuizHighlightsControllerTest.kt`, `QuizHistoryWriterTest.kt`, `QuizMarksControllerTest.kt`, `Fakes.kt` (891 lines).
- **P0 / P1 Fixes**:
  1. Remove dead `QuizViewModel.toolbarTitle` (`SharingStarted.Eagerly`, 0 prod callers; update `QuizViewModelTest.kt:466-474` to assert `state.value.toolbarTitle`).
  2. Replace inline FQN `com.medqb.app.shared.model.ActiveDatabaseInfo` in `QuizAnswerController.kt:156` with a standard import.
  3. Inject `@IoDispatcher` instead of `Dispatchers.IO` default parameter.
  4. Migrate `QuizViewModel` and controllers directly onto `TextHighlightsRepository`, `QuizSessionRepository`, `QuestionBankRepository`, and `SettingsRepository` for 1-to-1 CRUD/reads while keeping the genuine domain use cases (`LoadQuestionUseCase`, `LoadFilteredQuestionsUseCase`, `SubmitAnswerUseCase`, `ToggleMarkUseCase`) — shrinking `QuizViewModel`'s constructor from 16 parameters to ~8.
- **Same-Commit Updates**: `FeatureGraph.createQuizViewModel(...)` and `DesktopAppGraphTest.kt`.
- **Verification**: `./gradlew :shared:desktopTest --stacktrace`.
- **Done When**: `QuizViewModel` uses injected dispatcher & lean dependencies, `toolbarTitle` & inline FQN are gone, and all tests pass.

---

### Phase 04c: Delete Pass-Through `UseCase`s & Flatten DI Graph (`04c-flatten-di-and-cleanup`)
- **File Scope (29 files, 1,565 lines)**:
  - `shared/src/commonMain/.../domain/{filter/ApplyFiltersUseCase,highlight/{AddHighlightUseCase,ChangeHighlightColorUseCase,RemoveHighlightUseCase,SectionedHighlights},media/ResolveMediaDescriptionUseCase,quiz/{ClearQuestionLogUseCase,RecordHistoryUseCase,RestoreQuizSessionUseCase},settings/{ObserveSettingsUseCase,UpdateSettingUseCase}}.kt` + their 6 test files in `commonTest/domain/`
  - `shared/src/{commonMain,androidMain,desktopMain}/.../di/{AppGraph,AppScope,DataBindings,DataGraph,DomainBindings,DomainGraph,FeatureGraph,LocalAppGraph,AndroidAppGraph,DesktopAppGraph}.kt` + `DesktopAppGraphTest.kt`
- **P0 / P1 Fixes**:
  1. Delete all 10 now-unused pass-through `UseCase`s (inspect `SectionedHighlights` — keep if used by `LoadQuestionUseCase`) and their obsolete pass-through unit tests in one pass.
  2. Flatten `DataGraph` / `DomainGraph` / `FeatureGraph` / `AppGraph` + `DataBindings` / `DomainBindings` into a single lean `AppGraph` + `AppBindings` (with `@IoDispatcher` qualifier and `applicationScope` lifecycle ownership).
- **Same-Commit Updates**: `MainActivity.kt`, `App.kt`, `DesktopAppGraphTest.kt`, and `ArchitectureRulesTest.kt` (if `DomainGraph`/`FeatureGraph` references exist).
- **Verification**: `./gradlew :shared:desktopTest :desktopApp:compileKotlin --stacktrace` + **CI Checkpoint 4**.
- **Done When**: Zero pass-through `UseCase`s remain, DI graph is flat (`AppGraph` + `AppBindings`), `DesktopAppGraphTest` passes, and Android CI passes.

---

### Phase 05: UI-ViewModel Decoupling, Off-Main Parsing/I/O & Media Safety (`05-ui-decoupling-media-perf`)
- **File Scope (17 files, 2,568 lines)**:
  - `ui/screens/filter/FilterHubScreen.kt`, `ui/screens/quiz/{QuizRoot,QuizScreen}.kt`, `ui/richtext/RichTextMedia.kt`
  - `androidMain/.../ui/screens/media/{AudioPlayer,VideoPlayer}.android.kt`
  - `desktopMain/.../ui/screens/media/{AudioPlayer,VideoPlayer}.desktop.kt`
  - `ui/entry/{DatabaseSelectionEntry,FilterEntry,HtmlViewerEntry,MedQBNavEntries,MediaViewerEntry,QuizEntry,SettingsEntry}.kt`
  - `shared/src/commonMain/kotlin/App.kt`, `desktopApp/src/main/kotlin/com/medqb/app/desktop/Main.kt`
  - **New UI characterization tests** scoped to `QuizRoot` (`0.0%`) and `FilterHubScreen` (`52.5%`) (skipping untouched healthy `MediaViewerScreen`).
- **P0 / P1 Fixes**:
  1. Decouple `FilterHubScreen` (`FilterHubScreen.kt:48`) and `QuizRoot` (`QuizRoot.kt:50`) from `FilterHubViewModel` / `QuizViewModel` to pure `(state, onIntent / callbacks)` signatures so `ui/entry/*` owns `viewModel` collection.
  2. Move synchronous HTML sanitization/extraction (`QuestionHtmlExtractor`, `HtmlSanitizer.sanitizeForRichText`, `HtmlSanitizer.collectMediaFiles`) in `QuizScreen.kt:168,188-208` off the Main composition thread onto an injected/default background dispatcher (`produceState` / prepared UI model); remove hardcoded `Dispatchers.IO`.
  3. Move `RichTextMedia.kt:59-61,196` `MediaPathResolver.getMediaPath(...)` disk lookup off synchronous Compose composition (`produceState` on I/O dispatcher or pre-resolved media path map).
  4. Replace `Uri.parse("file://$filePath")` in `AudioPlayer.android.kt:60` and `VideoPlayer.android.kt:34` with `Uri.fromFile(File(filePath))`.
  5. Fix `AudioPlayer.desktop.kt:79` & `VideoPlayer.desktop.kt:72`: rethrow `CancellationException`, run `VlcDiscovery.isAvailable()` off Main (`withContext(Dispatchers.IO)` / injected), and marshal VLCJ `MediaPlayerEventAdapter` state updates safely onto the Main/Swing UI dispatcher instead of mutating Compose `mutableStateOf` from native libVLC threads.
  6. Add desktop `graph` scope shutdown hook (`applicationScope.cancel()` / `userDataLifecycle.close()`) in `desktopApp/.../Main.kt` on window exit.
- **Verification**: `./gradlew :shared:desktopTest :desktopApp:compileKotlin :shared:koverXmlReportDesktop :shared:koverLogDesktop --stacktrace` + **CI Checkpoint 5** (`testDebugUnitTest`, `lint`, `assembleRelease`, and optional `:desktopApp:packageReleaseDistributionForCurrentOS`).
- **Done When**: Zero UI screens accept a `ViewModel`, zero synchronous disk I/O or Ksoup parsing runs during composition, Android/Desktop media players pass all safety checks, `Main.kt` shuts down the graph scope cleanly, and final CI + Kover coverage improvements are verified.
