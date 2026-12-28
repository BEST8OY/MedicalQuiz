# Agent Instructions — MedQB

## Project

Kotlin Multiplatform (Android + Desktop) medical quiz app using Compose Multiplatform.

- **Root project name**: `MedQB`
- **Modules**:
  - `:androidApp` (Android application launcher shell)
  - `:desktopApp` (Desktop JVM application launcher and packaging)
  - `:shared` (shared KMP library module — where all UI, business logic, Room DB, and tests live)
- **Entrypoints**:
  - Android: `androidApp/src/main/java/com/medqb/app/MainActivity.kt`
  - Desktop: `desktopApp/src/main/kotlin/com/medqb/app/desktop/Main.kt`
- **Java 21** required for Gradle daemon (`jvmToolchain(21)` in `:shared`); **JVM target 17** for `:androidApp`, `:shared` Android, and `:desktopApp`
- **Kotlin 2.5.0**, **AGP 9.5.3**, **Compose Multiplatform 1.13.0**

## Build & Test Commands

```bash
# Desktop tests & compilation check (primary verification command)
./gradlew :shared:desktopTest --stacktrace

# Generate code coverage report via Kover (XML + HTML + log)
./gradlew :shared:koverXmlReportDesktop :shared:koverHtmlReportDesktop :shared:koverLogDesktop --stacktrace

# Quick desktop compilation check without running tests
./gradlew :shared:compileKotlinDesktop --stacktrace

# Quick desktop launcher module compilation check
./gradlew :desktopApp:compileKotlin --stacktrace

# Lint (Android)
./gradlew lint --stacktrace

# Full Android release build (CI only)
./gradlew assembleRelease --stacktrace

# Desktop release package (slow, several minutes: performs whole-program ProGuard release optimization)
./gradlew :desktopApp:packageReleaseDistributionForCurrentOS --stacktrace
```

No separate typecheck or formatter commands — compilation is the typecheck. No ktlint/detekt configured.

**Important**: In this environment there is no Android SDK, so Android builds cannot be run locally and Android APKs are built via GitHub Actions CI. Only desktop targets can be run locally: use `:shared:desktopTest` for verification and test passes; `packageReleaseDistributionForCurrentOS` runs whole-program ProGuard optimization (several minutes) and should only be used when validating final distribution packaging.

## Architecture

- **Shared module**: `shared/src/commonMain/kotlin/com/medqb/app/shared/` (enforced with 9 invariants in pure-Kotlin [`ArchitectureRulesTest`](shared/src/desktopTest/kotlin/com/medqb/app/shared/ArchitectureRulesTest.kt): registered top-level packages, acyclic layer DAG with inline-FQN checks, headless Compose/Resources isolation, Metro DI, Persistence [Room 3 / SQLite / DataStore], Ksoup, Coil 3, `ui/` platform-I/O boundaries, and no legacy `androidx.compose.material.icons.*`)
  - `ui/` — Compose screens, Navigation 3 entries & app workflow (`ui/entry`), media helpers (`ui/media`), components, dialogs, rich text subsystem, icons (`ui/icons`), theme (`-> viewmodel, model, navigation, platform`; `ui/entry/` may also reference `domain.repository.*`)
  - `viewmodel/` — ViewModels, state types (`viewmodel/state`), and feature controllers (`viewmodel/quiz`, `viewmodel/filter`) (`-> domain, model, platform`; zero Compose/Metro)
  - `domain/` — use cases, `SnackbarDispatcher`/`SnackbarSink`, and repository/gateway interfaces (`-> model, platform`; zero Compose/Metro)
  - `data/` — repository implementations, Room 3 database/DAOs, DataStore settings, active DB/filter state holders (`-> model, platform, domain.repository.*`)
  - `model/` — pure Kotlin domain models, `SnackbarMessage`, and `HtmlSanitizer` (leaf layer: zero internal or Compose/Ksoup/Metro/Room deps)
  - `platform/` — expect/actual platform boundaries and I/O helpers (`Logger`, `StorageProvider`, `StoragePaths`, `FileSystemHelper`, `FileSystemClient`, `MediaPathResolver`, `MediaTypeUtils`, `PlatformBackHandler`) (leaf layer: zero internal deps)
  - `navigation/` — `@Serializable` Navigation 3 routes (`MedQBRoutes`), transitions, `AppNavigator`, and Compose `MedQBNavDisplay` wrapper (`-> model`)
  - `di/` — Metro DI common graph interface (`AppGraph`), binding container (`AppBindings`), `IoDispatcher`, `LocalAppGraph`, and platform `@DependencyGraph(AppScope::class)` implementations (`AndroidAppGraph`, `DesktopAppGraph`)
- **Launcher modules**:
  - `androidApp/` — Android application launcher shell with runtime storage permissions
  - `desktopApp/` — Desktop application launcher with Compose Desktop windowing and native distribution packaging
- **Metro DI** (`dev.zacsweers.metro`) — compile-time dependency injection via `@DependencyGraph`
- **Navigation 3** (`androidx.navigation3`) — not traditional Navigation Compose
- **SQLite bundled** (`androidx.sqlite:sqlite-bundled`) and **Room 3** (`androidx.room3`) for local databases
- **Coil 3** for image loading, **Ksoup** for HTML parsing

## Conventions

- Version catalog at `gradle/libs.versions.toml` — all dependencies versioned there
- Material 3 dynamic colors on Android 12+; fallback `expressiveLightColorScheme()` / `darkColorScheme()` on older/desktop, using `MotionScheme.expressive()`
- Desktop release uses ProGuard (`desktopApp/proguard-desktop.pro`) with `com.guardsquare:proguard-gradle:7.10.0` in root `buildscript` and `version.set("7.10.0")` in `desktopApp/build.gradle.kts`; release builds disable obfuscation (`obfuscate.set(false)`) to keep readable stack traces. (Version 7.10.0 is required to support Kotlin 2.4+ metadata).
- ABI splits enabled for Android release — only `arm64-v8a` by default
- KMP Android target uses `com.android.kotlin.multiplatform.library` with `withHostTest {}` enabled
- **Navigation 3 Transitions**:
  - `MedQBNavDisplay` manages scene z-ordering internally (+1f on forward push, -1f on pop) and overwrites `targetContentZIndex` with its own value, so manual `targetContentZIndex` overrides on `ContentTransform` are ignored and should not be set.
- **`AnimatedVisibility` Enter/Exit Pairing**:
  - **In-place state toggles** (checkboxes, accordions, settings cards): Always match dimensions—if using `expandVertically()`, pair with `shrinkVertically()`.
  - **Spatial Exit Non-Bouncing Convention**: While entering spatial animations (`slideIn`, `scaleIn`, `expandVertically`, `expandHorizontally`) use `MaterialTheme.motionScheme` spatial springs for tactile overshoot, spatial dismissals (`slideOut`, `scaleOut`, `shrinkVertically`, `shrinkHorizontally`) should be non-bouncing (monotonic) to prevent disappearing elements from rebounding back into view before unmounting. Use `MaterialTheme.motionScheme.defaultEffectsSpec()` (critically damped, `1600f`) for standard/small exits, `slowEffectsSpec()` (`800f`) for full-screen or pane forward exits, fade-only collapse, or `ExitTransition.None` — avoid underdamped springs on exit. Use an inline critically damped `spring(dampingRatio = Spring.DampingRatioNoBouncy, ...)` only when a custom stiffness or explicit `visibilityThreshold` (e.g., `IntOffset.VisibilityThreshold`) is needed. Alpha/effects fades (`fadeIn`, `fadeOut`) stay on `motionScheme` (`fastEffectsSpec`/`defaultEffectsSpec`).
  - **Context-swapping / Entity navigation** (switching questions in Quiz): Use `exit = ExitTransition.None` on revealed answer/explanation cards to prevent previous question data from lingering, causing layout height jitter or scroll jumping.
  - **Conditional unmounts** (Popups/Dialogs): Do not define exit transitions on inner visibility if the parent conditional unmounts instantly.
- **Hero & Shared Elements**:
  - Hero container transforms are bidirectional. With `MotionScheme.expressive()`, expanding transitions may use `MaterialTheme.motionScheme.defaultSpatialSpec()`, while return/pop shrinking must use a critically damped spec (inline `spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow, visibilityThreshold = Rect.VisibilityThreshold)` in `MediaImageSurface.kt`) for zero bounce or oscillation.
- **Annotated Media Views (No SVG)**:
  - Annotated image overlays are flattened JPGs resolved from `<mediaDir>/overlays/<stem>.jpg` (never `.svg`). `coil-svg` decoding is intentionally removed; UI icons and doctor avatars are self-contained Kotlin `ImageVector` objects (`AppIcons`, `DoctorAvatarVectors` in `ui/icons/`), and the desktop window icon stays a Compose Vector XML (`app_icon.xml`) loaded via `painterResource`.
- **Material 3 Expressive Button Semantics**:
  - Use connected `ButtonGroup` (`toggleableItem`) only for related persistent or in-place toggles (e.g., `Key info` + `Attending tip`). Keep one-shot modal sheet launchers (e.g., `Labs`) as standalone `FilledTonalButton` or `OutlinedButton` actions.
- **Compact Table Readability**:
  - Rich text tables use content-aware column weights (when explicit HTML widths aren't provided on every column) paired with `Hyphens.Auto` and `LineBreak.Paragraph` to minimize mid-word breaks on compact phones.

## Gotchas

- **Tests exist in `commonTest` and `desktopTest` inside `:shared`** — run `./gradlew :shared:desktopTest --stacktrace` to execute KMP unit, Room SQLite, and Desktop Compose UI tests
- **Do not run Android tests** — `testDebugUnitTest` is excluded from agent workflows
- CI runs Android tests, lint, and desktop tests in parallel — all must pass
- `org.gradle.configuration-cache=true` is enabled — build scripts must be configuration-cache compatible
- `-Xexpect-actual-classes` compiler arg is required (set top-level in `kotlin.compilerOptions` in `shared/build.gradle.kts`)
- Desktop main class: `com.medqb.app.desktop.MainKt`
- Both `:androidApp` and `:desktopApp` depend on `:shared` (`implementation(project(":shared"))`)
