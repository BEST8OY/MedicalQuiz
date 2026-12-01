package com.medqb.app.shared

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Enforces the layered dependency rules and purity invariants defined in `docs/refactor-plan.md`.
 *
 * Scans all shared production source sets (`commonMain`, `androidMain`, `desktopMain`) under
 * `shared/src/<sourceSet>/kotlin/com/medqb/app/shared` with strict zero-tolerance enforcement
 * (`ALLOWLIST` removed in Phase 7).
 *
 * Imports are matched at column 0 only. Kotlin imports are never indented in this codebase,
 * and KDoc code samples are prefixed with `*`, avoiding false positives from documentation.
 */
class ArchitectureRulesTest {

    @Test
    fun `every top-level source package is registered`() {
        val roots = locateSharedSourceRoots()
        val unregistered = mutableListOf<String>()

        for ((sourceSet, root) in roots) {
            val activePackages = root.listFiles()
                .orEmpty()
                .filter { dir -> dir.isDirectory && dir.walkTopDown().any { it.isFile && it.extension == "kt" } }
                .map { it.name }
                .toSet()

            (activePackages - ALLOWED_DEPENDENCIES.keys).sorted().forEach { pkg ->
                unregistered += "[$sourceSet] $pkg (under ${root.path})"
            }
        }

        if (unregistered.isNotEmpty()) {
            fail(
                buildString {
                    appendLine("Found ${unregistered.size} unregistered top-level package(s):")
                    unregistered.forEach { appendLine("  - $it") }
                    append("Add each one to ALLOWED_DEPENDENCIES so the layer rules cover it.")
                },
            )
        }
    }

    @Test
    fun `no forbidden cross-layer imports`() {
        val violations = mutableListOf<String>()

        for ((sourceSet, root) in locateSharedSourceRoots()) {
            for (file in kotlinFilesUnder(root)) {
                val relPath = file.relativeTo(root).invariantSeparatorsPath
                // Root-level files (e.g. App.kt) are composition roots and belong to no layer.
                if ('/' !in relPath) continue

                val sourceLayer = relPath.substringBefore('/')
                val allowedTargets = ALLOWED_DEPENDENCIES[sourceLayer] ?: continue
                if ("*" in allowedTargets) continue

                for (target in importedInternalTargets(file)) {
                    val targetLayer = target.substringBefore('.')
                    val allowed = targetLayer == sourceLayer ||
                        targetLayer in allowedTargets ||
                        (sourceLayer == "data" && target.startsWith(DATA_DOMAIN_ALLOWED_PREFIX))
                    if (!allowed) {
                        violations += "[$sourceSet] $relPath: $sourceLayer -> $targetLayer ($target)"
                    }
                }
            }
        }

        println("ArchitectureRulesTest: ${violations.size} cross-layer edge(s), 0 allowlisted")
        if (violations.isNotEmpty()) {
            fail(
                buildString {
                    appendLine("Found ${violations.size} forbidden cross-layer import(s):")
                    violations.sorted().forEach { appendLine("  - $it") }
                },
            )
        }
    }

    @Test
    fun `pure layers do not import Compose`() {
        val violations = scanForbiddenImportPrefix(
            regex = COMPOSE_IMPORT_REGEX,
            includeFile = { sourceLayer -> sourceLayer in PURE_LAYERS },
        )

        if (violations.isNotEmpty()) {
            fail(
                buildString {
                    appendLine("Pure layers (${PURE_LAYERS.sorted().joinToString()}) must not import Compose:")
                    violations.sorted().forEach { appendLine("  - $it") }
                },
            )
        }
    }

    @Test
    fun `Metro DI imports are confined to di layer`() {
        val violations = scanForbiddenImportPrefix(
            regex = METRO_IMPORT_REGEX,
            includeFile = { sourceLayer -> sourceLayer != "di" },
        )

        if (violations.isNotEmpty()) {
            fail(
                buildString {
                    appendLine("Metro DI imports (`dev.zacsweers.metro.*`) are only allowed under `di/`:")
                    violations.sorted().forEach { appendLine("  - $it") }
                },
            )
        }
    }

    @Test
    fun `Room and SQLite imports are confined to data layer`() {
        val violations = scanForbiddenImportPrefix(
            regex = ROOM_SQLITE_IMPORT_REGEX,
            includeFile = { sourceLayer -> sourceLayer != "data" },
        )

        if (violations.isNotEmpty()) {
            fail(
                buildString {
                    appendLine("Room 3 / SQLite imports (`androidx.room3.*`, `androidx.sqlite.*`) are only allowed under `data/`:")
                    violations.sorted().forEach { appendLine("  - $it") }
                },
            )
        }
    }

    private fun scanForbiddenImportPrefix(
        regex: Regex,
        includeFile: (sourceLayer: String?) -> Boolean,
    ): List<String> {
        val violations = mutableListOf<String>()
        for ((sourceSet, root) in locateSharedSourceRoots()) {
            for (file in kotlinFilesUnder(root)) {
                val relPath = file.relativeTo(root).invariantSeparatorsPath
                val sourceLayer = if ('/' in relPath) relPath.substringBefore('/') else null
                if (!includeFile(sourceLayer)) continue

                file.forEachLine { line ->
                    val match = regex.find(line) ?: return@forEachLine
                    violations += "[$sourceSet] $relPath imports ${match.groupValues[1]}"
                }
            }
        }
        return violations
    }

    private fun kotlinFilesUnder(root: File): List<File> =
        root.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .toList()

    private fun importedInternalTargets(file: File): Set<String> {
        val targets = linkedSetOf<String>()
        file.forEachLine { line ->
            val match = INTERNAL_IMPORT_REGEX.find(line) ?: return@forEachLine
            val target = match.groupValues[1]
            // Filters out `com.medqb.app.shared.generated.resources.*` and root symbols.
            if (target.substringBefore('.') in ALLOWED_DEPENDENCIES) targets += target
        }
        return targets
    }

    private fun locateSharedSourceRoots(): List<Pair<String, File>> {
        val commonMainProp = System.getProperty("medqb.commonMainRoot")?.let(::File)
        val srcDir = when {
            commonMainProp != null && commonMainProp.isDirectory ->
                commonMainProp.parentFile?.parentFile?.parentFile?.parentFile?.parentFile?.parentFile
            File("src/commonMain/kotlin/com/medqb/app/shared").isDirectory -> File("src")
            File("shared/src/commonMain/kotlin/com/medqb/app/shared").isDirectory -> File("shared/src")
            else -> null
        } ?: error(
            "Could not locate shared `src` directory from '${File("").absolutePath}'.",
        )

        val roots = SOURCE_SETS.mapNotNull { sourceSet ->
            val dir = File(srcDir, "$sourceSet/kotlin/com/medqb/app/shared")
            if (dir.isDirectory) sourceSet to dir else null
        }

        val commonRoot = roots.firstOrNull { it.first == "commonMain" }?.second
            ?: error("Missing required `commonMain` source root under '${srcDir.absolutePath}'.")
        assertTrue(kotlinFilesUnder(commonRoot).isNotEmpty(), "No Kotlin files found under ${commonRoot.absolutePath}")
        return roots
    }

    private companion object {
        val SOURCE_SETS = listOf("commonMain", "androidMain", "desktopMain")
        val PURE_LAYERS = setOf("model", "domain", "data", "viewmodel")

        val INTERNAL_IMPORT_REGEX = Regex("""^import\s+com\.medqb\.app\.shared\.([\w.]+)""")
        val COMPOSE_IMPORT_REGEX = Regex("""^import\s+(androidx\.compose\.[\w.*]+)""")
        val METRO_IMPORT_REGEX = Regex("""^import\s+(dev\.zacsweers\.metro\.[\w.*]+)""")
        val ROOM_SQLITE_IMPORT_REGEX = Regex("""^import\s+(androidx\.(?:room3|sqlite)\.[\w.*]+)""")

        /** `data` may depend on repository interfaces, but not on domain use cases. */
        const val DATA_DOMAIN_ALLOWED_PREFIX = "domain.repository."

        /**
         * Strict 9-layer DAG dependency table (`utils` was dissolved in phase 6b).
         *
         * - `data` is restricted to `domain.repository.*` only (may not import use cases).
         * - `navigation` is pure routes and may only import `model`.
         * - `model` and `platform` are leaf layers with no internal dependencies.
         */
        val ALLOWED_DEPENDENCIES: Map<String, Set<String>> = mapOf(
            "ui" to setOf("viewmodel", "model", "navigation", "platform"),
            "viewmodel" to setOf("domain", "model", "platform"),
            "domain" to setOf("model", "platform"),
            "data" to setOf("model", "platform"), // `domain.repository` allowed via prefix
            "model" to emptySet(),
            "platform" to emptySet(),
            "orchestration" to setOf("domain", "model", "platform", "navigation"),
            "navigation" to setOf("model"),
            "di" to setOf("*"),
        )
    }
}
