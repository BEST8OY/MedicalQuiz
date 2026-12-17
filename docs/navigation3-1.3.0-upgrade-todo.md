# Navigation 3 1.3.0 Upgrade TODO

Once **JetBrains Compose Multiplatform** publishes **`org.jetbrains.androidx.navigation3:navigation3-ui:1.3.0`** (with matching **Compose Multiplatform `1.14.x`**), replace the local [`MedQBNavDisplay`](../shared/src/commonMain/kotlin/com/medqb/app/shared/navigation/MedQBNavDisplay.kt) workaround with upstream `NavDisplay`.

## Context

`org.jetbrains.androidx.navigation3:navigation3-ui:1.2.0` had three issues worked around locally in `MedQBNavDisplay` and fixed upstream in Navigation 3 `1.3.0-alpha01..alpha05` (`b/430807423`, `b/582354988`):

1. **Mid-entrance predictive-back z-index inversion**: `NavDisplay 1.2.0` guarded `zIndices.containsKey(targetKey)` with `!inPredictiveBack && transition.targetState != scene` and cleaned up `zIndices` on `!transition.isRunning`. Starting predictive back mid-entrance caused `zIndices[source]` to drift to `-2f`, making subsequent opened screens (`MediaViewer`) enter behind `Source` until transition completion.
2. **Stale `transitionSpec` on `AnimatedContent`**: `MedQBNavDisplay` read the latest `transitionSpec` via `rememberUpdatedState` so `AnimatedContent`'s internal `contentMap` cache would not run a stale `ENTER` spec if predictive back started while both scenes were already composed. Upstream `1.3.0` evaluates `contentTransform` inside `DeferredAnimatedContent`'s `transitionSpec` / `mutableTransformSpec`.
3. **`SeekableTransitionState` child-state stickiness & `DeferredAnimatedContent` requirement**: Cancelled predictive back could leave `LocalNavAnimatedContentScope.current.transition` at `PostExit -> Visible`. Upstream `1.3.0` migrates `NavDisplay` to `DeferredTransitionState` (`defer` / `animateTo`) + `DeferredAnimatedContent` + `MutableContentTransform.sharedElementProgress` (which requires Compose Animation `1.14`), eliminating `MedQBNavDisplay`'s manual `tween(durationMillis = remainingDuration)` completion loop.

## Checklist

- [ ] **Check Maven Central availability** of `org.jetbrains.androidx.navigation3:navigation3-ui:1.3.0` and matching Compose Multiplatform `1.14.x` (`org.jetbrains.compose.*`), Android Jetpack Compose BOM (`androidx-compose-bom` aligned with Compose `1.14+`), and `org.jetbrains.androidx.navigationevent:navigationevent-compose:1.2.x`.
- [ ] **Bump versions in [`gradle/libs.versions.toml`](../gradle/libs.versions.toml)**:
  - `compose-plugin` -> `1.14.x`
  - `androidx-compose-bom` -> matching `androidx.compose:compose-bom` for Android (`DeferredAnimatedContent` / `MutableContentTransform` require Compose Animation `1.14+`)
  - `navigation3` -> `1.3.0`
  - `navigationevent` -> matching `1.2.x` version (if not pulled transitively)
- [ ] **Replace `MedQBNavDisplay` call sites with `androidx.navigation3.ui.NavDisplay`**:
  - [`shared/src/commonMain/kotlin/App.kt`](../shared/src/commonMain/kotlin/App.kt) (1 call site)
  - [`shared/src/desktopTest/kotlin/com/medqb/app/shared/ui/screens/media/MediaSharedElementTransitionUiTest.kt`](../shared/src/desktopTest/kotlin/com/medqb/app/shared/ui/screens/media/MediaSharedElementTransitionUiTest.kt) (4 call sites)
- [ ] **Delete [`shared/src/commonMain/kotlin/com/medqb/app/shared/navigation/MedQBNavDisplay.kt`](../shared/src/commonMain/kotlin/com/medqb/app/shared/navigation/MedQBNavDisplay.kt)** (also removes the `1.2.0` `SeekableTransitionState` cancellation `tween(remainingDuration)` loop).
- [ ] **Remove or simplify `tween` specs in [`NavTransitions.kt`](../shared/src/commonMain/kotlin/com/medqb/app/shared/navigation/NavTransitions.kt)**:
  - `PredictivePopFloatSpec` and `PredictivePopIntOffsetSpec` (`tween(durationMillis = 300, easing = LinearEasing)`) only existed because `1.2.0`'s `SeekableTransitionState` scrubbed across `totalDurationNanos` and finished with `tween(remainingDuration)` on `predictivePopTransitionSpec`.
  - In `1.3.0`, `NavDisplay` routes `predictivePopTransitionSpec` through `PredictivePopGesture.kt`'s `toMutableTransform(progressState)`, which ignores durations and extracts `(animationSpec as? TweenSpec)?.easing ?: LinearEasing` while scrubbing, then completes pops via `popTransitionSpec` (`motionScheme` springs).
  - Unless you intentionally want custom non-linear scrub easing, delete `PredictivePopFloatSpec` and `PredictivePopIntOffsetSpec` and update their call sites in [`App.kt`](../shared/src/commonMain/kotlin/App.kt), [`MedQBNavEntries.kt`](../shared/src/commonMain/kotlin/com/medqb/app/shared/ui/entry/MedQBNavEntries.kt), and [`MediaSharedElementTransitionUiTest.kt`](../shared/src/desktopTest/kotlin/com/medqb/app/shared/ui/screens/media/MediaSharedElementTransitionUiTest.kt) to `motionScheme` / default specs.
- [ ] **Review [`MediaContentItem.kt`](../shared/src/commonMain/kotlin/com/medqb/app/shared/ui/screens/media/MediaContentItem.kt)**:
  - `isOverlayTransitionActive` currently uses `sharedTransitionScope?.isTransitionActive == true` alongside `PreEnter` / `targetState != Visible` specifically because `1.2.0`'s `SeekableTransitionState` could leave `transition.currentState` stuck at `PostExit` after cancelled predictive back. Under `1.3.0` `DeferredTransitionState`, check whether `isOverlayTransitionActive` can be simplified or kept as-is alongside the `isOverlayLoaded` decode-readiness gate.
  - Verify `showOverlay` / annotated view JPG fade-in and `PlatformBackHandler` zoom reset behave smoothly across cancelled predictive back under Compose `1.14`.
- [ ] **Run full verification**:
  - `./gradlew :shared:desktopTest --stacktrace`
  - `./gradlew :desktopApp:compileKotlin --console=plain`
  - Ensure all 11 tests in `MediaSharedElementTransitionUiTest` (especially `midEntranceCancelThenReopenAnotherImageRendersViewerAboveSourceAndRestoresOverlay`, `cancelledPredictiveBackRestoresOverlayOnMediaViewer`, `cancelledPredictiveBackMidEntranceRestoresOverlayOnMediaViewer`, `lateOverlayDecodeFadesInSmoothlyAfterEntranceSettles`, and `overlayRendersWithOwnAspectRatio`) pass on Desktop and Android CI.
