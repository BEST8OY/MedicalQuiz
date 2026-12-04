package com.medqb.app.shared.ui.entry

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.scene.Scene
import com.medqb.app.shared.navigation.MedQBRoutes
import com.medqb.app.shared.navigation.PredictivePopFloatSpec
import com.medqb.app.shared.navigation.PredictivePopIntOffsetSpec
import com.medqb.app.shared.navigation.modalNavMetadata
import com.medqb.app.shared.ui.theme.exitSpatialSpec

/**
 * Builds the Navigation 3 [entryProvider] mapping [MedQBRoutes] to their composable entry slots.
 *
 * Extracting this helper keeps the root `App` composable clean and modular.
 */
@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun rememberMedQBNavEntries(
    databaseSelectionContent: @Composable () -> Unit,
    filterContent: @Composable () -> Unit,
    quizContent: @Composable (MedQBRoutes.Quiz) -> Unit,
    settingsContent: @Composable () -> Unit,
    mediaViewerContent: @Composable (MedQBRoutes.MediaViewer) -> Unit,
    htmlViewerContent: @Composable (MedQBRoutes.HtmlViewer) -> Unit,
): (NavKey) -> NavEntry<NavKey> {
    val motionScheme = MaterialTheme.motionScheme
    val currentDatabaseSelection by rememberUpdatedState(databaseSelectionContent)
    val currentFilter by rememberUpdatedState(filterContent)
    val currentQuiz by rememberUpdatedState(quizContent)
    val currentSettings by rememberUpdatedState(settingsContent)
    val currentMediaViewer by rememberUpdatedState(mediaViewerContent)
    val currentHtmlViewer by rememberUpdatedState(htmlViewerContent)

    return remember(motionScheme) {
        val modalEnterTransition: AnimatedContentTransitionScope<Scene<*>>.() -> ContentTransform = {
            (slideInVertically(
                animationSpec = motionScheme.defaultSpatialSpec(),
                initialOffsetY = { (it * 0.12f).toInt() }
            ) + scaleIn(
                animationSpec = motionScheme.defaultSpatialSpec(),
                initialScale = 0.94f
            ) + fadeIn(animationSpec = motionScheme.defaultEffectsSpec())) togetherWith
                (scaleOut(
                    animationSpec = exitSpatialSpec(),
                    targetScale = 0.96f
                ) + fadeOut(animationSpec = motionScheme.fastEffectsSpec()))
        }

        val modalPopTransition: AnimatedContentTransitionScope<Scene<*>>.() -> ContentTransform = {
            (scaleIn(
                animationSpec = motionScheme.fastSpatialSpec(),
                initialScale = 0.96f
            ) + fadeIn(animationSpec = motionScheme.defaultEffectsSpec())) togetherWith
                (slideOutVertically(
                    animationSpec = exitSpatialSpec(stiffness = Spring.StiffnessMedium),
                    targetOffsetY = { (it * 0.12f).toInt() }
                ) + scaleOut(
                    animationSpec = exitSpatialSpec(stiffness = Spring.StiffnessMedium),
                    targetScale = 0.94f
                ) + fadeOut(animationSpec = motionScheme.fastEffectsSpec()))
        }

        val modalPredictivePopTransition: AnimatedContentTransitionScope<Scene<*>>.(Int) -> ContentTransform = {
            (scaleIn(animationSpec = PredictivePopFloatSpec, initialScale = 0.96f) +
                fadeIn(animationSpec = PredictivePopFloatSpec)) togetherWith
                (slideOutVertically(
                    animationSpec = PredictivePopIntOffsetSpec,
                    targetOffsetY = { (it * 0.12f).toInt() }
                ) + scaleOut(animationSpec = PredictivePopFloatSpec, targetScale = 0.94f) +
                    fadeOut(animationSpec = PredictivePopFloatSpec))
        }

        val mediaViewerEnterTransition: AnimatedContentTransitionScope<Scene<*>>.() -> ContentTransform = {
            fadeIn(animationSpec = motionScheme.defaultEffectsSpec()) togetherWith
                ExitTransition.None
        }

        val mediaViewerPopTransition: AnimatedContentTransitionScope<Scene<*>>.() -> ContentTransform = {
            EnterTransition.None togetherWith
                fadeOut(animationSpec = motionScheme.defaultEffectsSpec())
        }

        val mediaViewerPredictivePopTransition: AnimatedContentTransitionScope<Scene<*>>.(Int) -> ContentTransform = {
            EnterTransition.None togetherWith
                fadeOut(animationSpec = PredictivePopFloatSpec)
        }

        val modalMetadata = modalNavMetadata(
            enterTransition = modalEnterTransition,
            popTransition = modalPopTransition,
            predictivePopTransition = modalPredictivePopTransition,
        )
        val mediaViewerMetadata = modalNavMetadata(
            enterTransition = mediaViewerEnterTransition,
            popTransition = mediaViewerPopTransition,
            predictivePopTransition = mediaViewerPredictivePopTransition,
        )

        entryProvider<NavKey> {
            entry<MedQBRoutes.DatabaseSelection> {
                currentDatabaseSelection()
            }

            entry<MedQBRoutes.Filter> {
                currentFilter()
            }

            entry<MedQBRoutes.Quiz> { route ->
                currentQuiz(route)
            }

            entry<MedQBRoutes.Settings>(metadata = modalMetadata) {
                currentSettings()
            }

            entry<MedQBRoutes.MediaViewer>(metadata = mediaViewerMetadata) { key ->
                currentMediaViewer(key)
            }

            entry<MedQBRoutes.HtmlViewer>(metadata = modalMetadata) { key ->
                currentHtmlViewer(key)
            }
        }
    }
}
