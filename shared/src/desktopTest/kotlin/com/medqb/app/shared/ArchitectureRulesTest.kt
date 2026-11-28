package com.medqb.app.shared

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Enforces the layered dependency rules defined in `docs/refactor-plan.md`.
 *
 * Scans `shared/src/commonMain/kotlin/com/medqb/app/shared` and fails when a file
 * imports a layer that its own layer is not allowed to depend on.
 *
 * Ratchet workflow:
 *  - Every refactor phase removes the entries it resolves from [ALLOWLIST].
 *  - Adding an entry requires a comment naming the phase that removes it.
 *  - `allowlist has no stale entries` fails as soon as a fixed edge is left behind,
 *    so progress is locked in and the allowlist cannot silently rot.
 *
 * Imports are matched at column 0 only. Kotlin imports are never indented in this
 * codebase (verified), and KDoc code samples are prefixed with `*`, so this avoids
 * both false positives from documentation and the need for a comment/string lexer.
 */
class ArchitectureRulesTest {

    @Test
    fun `every top-level source package is registered`() {
        val root = locateSharedSourceRoot()
        val activePackages = root.listFiles()
            .orEmpty()
            .filter { dir -> dir.isDirectory && dir.walkTopDown().any { it.isFile && it.extension == "kt" } }
            .map { it.name }
            .toSet()

        val unregistered = (activePackages - ALLOWED_DEPENDENCIES.keys).sorted()
        if (unregistered.isNotEmpty()) {
            fail(
                "Unregistered top-level package(s) under ${root.path}: $unregistered.\n" +
                    "Add each one to ALLOWED_DEPENDENCIES so the layer rules cover it.",
            )
        }
    }

    @Test
    fun `no forbidden cross-layer imports`() {
        val actual = scanCrossLayerViolations()
        println("ArchitectureRulesTest: ${actual.size} cross-layer edge(s), ${ALLOWLIST.size} allowlisted")

        val unexpected = (actual - ALLOWLIST).sorted()
        if (unexpected.isNotEmpty()) {
            fail(
                buildString {
                    appendLine("Found ${unexpected.size} unexpected cross-layer import(s):")
                    unexpected.forEach { appendLine("  - $it") }
                    appendLine()
                    appendLine("If this is a deliberate, temporary edge, add it to ALLOWLIST")
                    appendLine("with a comment naming the phase that removes it. Otherwise fix the import.")
                    appendLine()
                    appendLine("Ready-to-paste entries:")
                    append(formatAllowlistSnippet(unexpected))
                },
            )
        }
    }

    @Test
    fun `allowlist has no stale entries`() {
        val actual = scanCrossLayerViolations()
        val stale = (ALLOWLIST - actual).sorted()
        if (stale.isNotEmpty()) {
            fail(
                buildString {
                    appendLine("Found ${stale.size} resolved edge(s) still listed in ALLOWLIST.")
                    appendLine("Remove them to lock in the refactor progress:")
                    stale.forEach { appendLine("  - $it") }
                },
            )
        }
    }

    private fun scanCrossLayerViolations(): Set<String> {
        val root = locateSharedSourceRoot()
        val kotlinFiles = root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .toList()

        assertTrue(kotlinFiles.isNotEmpty(), "No Kotlin files found under ${root.absolutePath}")

        val violations = linkedSetOf<String>()
        for (file in kotlinFiles) {
            val relPath = file.relativeTo(root).invariantSeparatorsPath
            // Root-level files (e.g. ImageLoaderFactory.kt) belong to no layer.
            if ('/' !in relPath) continue

            val sourceLayer = relPath.substringBefore('/')
            val allowedTargets = ALLOWED_DEPENDENCIES[sourceLayer] ?: continue
            if ("*" in allowedTargets) continue

            for (targetLayer in importedLayers(file)) {
                if (targetLayer != sourceLayer && targetLayer !in allowedTargets) {
                    violations += "$relPath: $sourceLayer -> $targetLayer"
                }
            }
        }
        return violations
    }

    private fun importedLayers(file: File): Set<String> {
        val layers = linkedSetOf<String>()
        file.forEachLine { line ->
            val match = IMPORT_REGEX.find(line) ?: return@forEachLine
            val target = match.groupValues[1]
            // Filters out `com.medqb.app.shared.generated.resources.*` and root symbols.
            if (target in ALLOWED_DEPENDENCIES) layers += target
        }
        return layers
    }

    private fun formatAllowlistSnippet(violations: Collection<String>): String = buildString {
        violations.groupBy { it.substringAfter(": ") }.toSortedMap().forEach { (edge, entries) ->
            appendLine("            // $edge (${entries.size})")
            entries.sorted().forEach { appendLine("""            "$it",""") }
        }
    }

    private fun locateSharedSourceRoot(): File {
        val candidates = listOfNotNull(
            System.getProperty("medqb.commonMainRoot")?.let(::File),
            File("src/commonMain/kotlin/com/medqb/app/shared"),
            File("shared/src/commonMain/kotlin/com/medqb/app/shared"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error(
                "Could not locate the shared commonMain source root from " +
                    "'${File("").absolutePath}'. Tried: ${candidates.map { it.path }}",
            )
    }

    private companion object {
        val IMPORT_REGEX = Regex("""^import\s+com\.medqb\.app\.shared\.(\w+)(?:\.|\s|$)""")

        /**
         * Final target dependency table.
         *
         * `utils` is intentionally a forbidden target: it is a legacy grab-bag that
         * must dissolve by phase 6b (`HtmlUtils` -> richtext parser, `Resource` ->
         * model, `MediaTypeUtils` -> platform).
         *
         * `navigation` may not import `ui`: `MedQBNavEntries.kt` (route -> composable
         * wiring) moves to `ui/entry` in phase 5, leaving `navigation` as pure routes.
         */
        val ALLOWED_DEPENDENCIES: Map<String, Set<String>> = mapOf(
            "ui" to setOf("viewmodel", "model", "navigation", "platform"),
            "viewmodel" to setOf("domain", "model", "platform"),
            "domain" to setOf("data", "model", "platform"), // `data` narrowed out in phase 3
            "data" to setOf("model", "platform"),
            "model" to emptySet(),
            "platform" to emptySet(),
            "utils" to setOf("model", "platform"),
            "orchestration" to setOf("domain", "model", "platform", "navigation"),
            "navigation" to setOf("model", "orchestration"),
            "di" to setOf("*"),
        )

        /**
         * Phase 0 baseline: 83 file-layer edges that predate the rules.
         *
         * Each group names the phase that removes it. Do not add entries without a
         * phase reference; the stale-entry test will force their removal.
         */
        val ALLOWLIST: Set<String> = setOf(
            // --- phase 2: move @SingleIn(AppScope) to the binding site in di/AppGraph ---
            "data/ActiveDatabaseHolder.kt: data -> di",
            "data/DataStoreSettingsRepository.kt: data -> di",
            "data/DefaultMarkedQuestionsRepository.kt: data -> di",
            "data/DefaultQuizSessionRepository.kt: data -> di",
            "data/DefaultTextHighlightsRepository.kt: data -> di",
            "data/FilterStateHolder.kt: data -> di",
            "data/LocalContentRepository.kt: data -> di",
            "data/MediaDescriptionRepository.kt: data -> di",
            "data/UserDataManager.kt: data -> di",
            "domain/SnackbarDispatcher.kt: domain -> di",

            // --- phase 2: model kernel (Resource, HtmlUtils call sites) ---
            "data/LocalContentRepository.kt: data -> utils",

            // --- phase 3: move SnackbarMessage to model; repository interfaces to domain ---
            "ui/richtext/RichText.kt: ui -> domain",
            "ui/richtext/RichTextHighlightHost.kt: ui -> domain",
            "ui/richtext/SelectableHighlightText.kt: ui -> domain",
            "ui/screens/filter/FilterHubScreen.kt: ui -> domain",
            "ui/screens/history/HistoryPane.kt: ui -> domain",
            "ui/screens/quiz/QuizScreen.kt: ui -> domain",

            // --- phase 5: pure routes; entries wiring moves to ui/entry ---
            "navigation/NavigationRoutes.kt: navigation -> data",
            "navigation/MedQBNavEntries.kt: navigation -> di",
            "navigation/MedQBNavEntries.kt: navigation -> ui",
            "orchestration/AppHistoryCoordinator.kt: orchestration -> data",
            "orchestration/AppStartupCoordinator.kt: orchestration -> data",
            "orchestration/AppWorkflowCoordinator.kt: orchestration -> data",
            "orchestration/MediaNavigationCoordinator.kt: orchestration -> data",
            "orchestration/rememberAppWorkflow.kt: orchestration -> data",
            "orchestration/AppStartupCoordinator.kt: orchestration -> di",
            "orchestration/AppWorkflowCoordinator.kt: orchestration -> di",
            "orchestration/MediaNavigationCoordinator.kt: orchestration -> di",
            "orchestration/MediaNavigationCoordinator.kt: orchestration -> ui",
            "orchestration/MediaNavigationCoordinator.kt: orchestration -> utils",

            // --- phase 4: split ViewModels, move ui/state to viewmodel/state ---
            "viewmodel/FilterHubViewModel.kt: viewmodel -> data",
            "viewmodel/HtmlViewerViewModel.kt: viewmodel -> data",
            "viewmodel/MediaViewerViewModel.kt: viewmodel -> data",
            "viewmodel/QuizViewModel.kt: viewmodel -> data",
            "viewmodel/SettingsViewModel.kt: viewmodel -> data",
            "viewmodel/QuizViewModel.kt: viewmodel -> navigation",
            "viewmodel/DatabaseSelectionViewModel.kt: viewmodel -> orchestration",
            "viewmodel/FilterHubViewModel.kt: viewmodel -> orchestration",
            "viewmodel/MediaViewerViewModel.kt: viewmodel -> orchestration",
            "viewmodel/FilterHubViewModel.kt: viewmodel -> ui",
            "viewmodel/QuizViewModel.kt: viewmodel -> ui",
            "viewmodel/FilterHubViewModel.kt: viewmodel -> utils",

            // --- phase 6a: screens/entries stop reading data, di, orchestration ---
            "ui/dialogs/DifficultyFilterBottomSheet.kt: ui -> data",
            "ui/dialogs/SelectionBottomSheet.kt: ui -> data",
            "ui/dialogs/StatusFilterBottomSheet.kt: ui -> data",
            "ui/entry/FilterEntry.kt: ui -> data",
            "ui/richtext/RichText.kt: ui -> data",
            "ui/richtext/RichTextBlockRenderer.kt: ui -> data",
            "ui/richtext/RichTextHighlightHost.kt: ui -> data",
            "ui/richtext/SelectableHighlightText.kt: ui -> data",
            "ui/richtext/interaction/SelectableHighlightInteraction.kt: ui -> data",
            "ui/richtext/styling/SelectableHighlightStyling.kt: ui -> data",
            "ui/richtext/toolbar/SelectableHighlightToolbar.kt: ui -> data",
            "ui/screens/SettingsScreen.kt: ui -> data",
            "ui/screens/filter/FilterHubScreen.kt: ui -> data",
            "ui/screens/filter/FilterLabels.kt: ui -> data",
            "ui/screens/filter/FilterScreen.kt: ui -> data",
            "ui/screens/history/HistoryListItem.kt: ui -> data",
            "ui/screens/history/HistoryPane.kt: ui -> data",
            "ui/screens/media/MediaInfoBottomSheet.kt: ui -> data",
            "ui/screens/media/MediaViewerScreen.kt: ui -> data",
            "ui/screens/quiz/AnswerListItems.kt: ui -> data",
            "ui/screens/quiz/QuizMetadataCard.kt: ui -> data",
            "ui/screens/quiz/QuizRoot.kt: ui -> data",
            "ui/screens/quiz/QuizScreen.kt: ui -> data",
            "ui/state/FilterUiState.kt: ui -> data",
            "ui/state/QuizUiState.kt: ui -> data",
            "ui/entry/DatabaseSelectionEntry.kt: ui -> di",
            "ui/entry/FilterEntry.kt: ui -> di",
            "ui/entry/HtmlViewerEntry.kt: ui -> di",
            "ui/entry/MediaViewerEntry.kt: ui -> di",
            "ui/entry/QuizEntry.kt: ui -> di",
            "ui/entry/SettingsEntry.kt: ui -> di",
            "ui/entry/DatabaseSelectionEntry.kt: ui -> orchestration",
            "ui/entry/FilterEntry.kt: ui -> orchestration",
            "ui/dialogs/SelectionBottomSheet.kt: ui -> utils",
            "ui/media/MediaHandler.kt: ui -> utils",
            "ui/media/MediaImageSurface.kt: ui -> utils",
            "ui/richtext/RichTextMedia.kt: ui -> utils",
            "ui/screens/media/MediaContentItem.kt: ui -> utils",
            "ui/screens/quiz/QuizScreen.kt: ui -> utils",
            "ui/state/FilterUiState.kt: ui -> utils",

            // --- phase 6b: dissolve utils (HtmlUtils -> parser, MediaTypeUtils -> platform) ---
            "utils/MediaTypeUtils.kt: utils -> ui",
        )
    }
}
