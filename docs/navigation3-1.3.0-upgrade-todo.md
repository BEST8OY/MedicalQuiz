# Navigation 3 1.3.0 Upgrade TODO

Once **JetBrains Compose Multiplatform** publishes **`org.jetbrains.androidx.navigation3:navigation3-ui:1.3.0`** (with matching **Compose Multiplatform `1.14.x`**), replace the local [`MedQBNavDisplay`](../shared/src/commonMain/kotlin/com/medqb/app/shared/navigation/MedQBNavDisplay.kt) workaround with upstream `NavDisplay`.

## Context

`org.jetbrains.androidx.navigation3:navigation3-ui:1.2.0` had two bugs fixed upstream in Navigation 3 `1.3.0-alpha01..alpha05` (`b/430807423`, `b/582354988`):

1. **Mid-entrance predictive-back z-index inversion**: `NavDisplay 1.2.0` guarded `zIndices.containsKey(targetKey)` with `!inPredictiveBack && transition.targetState != scene` and cleaned up `zIndices` on `!transition.isRunning`. Starting predictive back mid-entrance caused `zIndices[source]` to drift to `-2f`, making subsequent opened screens (`MediaViewer`) enter behind `Source` until transition completion.
2. **`SeekableTransitionState` child-state stickiness & `DeferredAnimatedContent` requirement**: Cancelled predictive back could leave `LocalNavAnimatedContentScope.current.transition` at `PostExit -> Visible`. Upstream `1.3.0` migrates `NavDisplay` to `DeferredTransitionState` + `DeferredAnimatedContent` + `MutableContentTransform.sharedElementProgress` (which requires Compose Animation `1.14`).

## Checklist

- [ ] **Check Maven Central availability** of `org.jetbrains.androidx.navigation3:navigation3-ui:1.3.0` and matching Compose Multiplatform `1.14.x` (`org.jetbrains.compose.*`) + `org.jetbrains.androidx.navigationevent:navigationevent-compose:1.2.x`.
- [ ] **Bump versions in [`gradle/libs.versions.toml`](../gradle/libs.versions.toml)**:
  - `compose-plugin` -> `1.14.x`
  - `navigation3` -> `1.3.0`
  - `navigationevent` -> matching `1.2.x` version (if not pulled transitively)
- [ ] **Replace `MedQBNavDisplay` call sites with `androidx.navigation3.ui.NavDisplay`**:
  - [`shared/src/commonMain/kotlin/App.kt`](../shared/src/commonMain/kotlin/App.kt)
  - [`shared/src/desktopTest/kotlin/com/medqb/app/shared/ui/screens/media/MediaSharedElementTransitionUiTest.kt`](../shared/src/desktopTest/kotlin/com/medqb/app/shared/ui/screens/media/MediaSharedElementTransitionUiTest.kt)
- [ ] **Delete [`shared/src/commonMain/kotlin/com/medqb/app/shared/navigation/MedQBNavDisplay.kt`](../shared/src/commonMain/kotlin/com/medqb/app/shared/navigation/MedQBNavDisplay.kt)**.
- [ ] **Review [`MediaContentItem.kt`](../shared/src/commonMain/kotlin/com/medqb/app/shared/ui/screens/media/MediaContentItem.kt)**:
  - `isSharedTransitionActive` (`sharedTransitionScope?.isTransitionActive == true`) and `isOverlayTransitionActive` (`PreEnter` / exiting `targetState != Visible` guards) remain compatible with `DeferredAnimatedContent`.
  - Verify `showOverlay` / SVG fade-in and `PlatformBackHandler` zoom reset behave smoothly across cancelled predictive back under Compose `1.14`.
- [ ] **Review [`NavTransitions.kt`](../shared/src/commonMain/kotlin/com/medqb/app/shared/navigation/NavTransitions.kt)**:
  - Confirm `PredictivePopFloatSpec` and `PredictivePopIntOffsetSpec` (`LinearEasing` `TweenSpec`) scrub smoothly through `1.3.0`'s `toMutableTransform` / `sharedElementProgress`.
- [ ] **Run full verification**:
  - `./gradlew :shared:desktopTest --stacktrace`
  - `./gradlew :desktopApp:compileKotlin --console=plain`
  - Ensure all tests in `MediaSharedElementTransitionUiTest` (especially `midEntranceCancelThenReopenAnotherImageRendersViewerAboveSourceAndRestoresOverlay`, `cancelledPredictiveBackRestoresSvgOverlayOnMediaViewer`, and `cancelledPredictiveBackMidEntranceRestoresSvgOverlayOnMediaViewer`) pass on Android CI and Desktop.
