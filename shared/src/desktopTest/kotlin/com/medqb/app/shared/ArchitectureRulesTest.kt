package com.medqb.app.shared

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Pure-Kotlin structural boundary guardrails across `commonMain`, `androidMain`, and `desktopMain`
 * (`App.kt` lives at `shared/src/commonMain/kotlin/App.kt` as the composition root).
 *
 * Enforces 9 pragmatic invariants in ~50ms with zero third-party AST dependencies:
 * 1. Every top-level package under `com.medqb.app.shared` is registered in [ALLOWED_DEPENDENCIES].
 * 2. Cross-layer imports and inline FQNs obey the acyclic layer DAG.
 * 3. Headless layers (`model`, `data`, `viewmodel`, `domain`) never reference Compose / Resources.
 * 4. Metro DI (`dev.zacsweers.metro.*`) is confined to `di/`.
 * 5. Persistence (`androidx.room3.*`, `androidx.sqlite.*`, `androidx.datastore.*`) is confined to `data/`.
 * 6. HTML parsing (`com.mohamedrejeb.ksoup.*`) is confined to `ui/richtext/parser/`.
 * 7. Image loading (`coil3.*`) is confined to `ui/` and `ImageLoaderFactory.kt`.
 * 8. Filesystem / storage platform helpers are forbidden in `ui/`.
 * 9. Legacy Material Icons (`androidx.compose.material.icons.*`) are forbidden in favor of Material Symbols.
 */
class ArchitectureRulesTest {

    @Test
    fun `every top-level source package is registered`() {
        val unregistered = locateSharedSourceRoots().flatMap { (sourceSet, root) ->
            root.listFiles().orEmpty()
                .filter { dir -> dir.isDirectory && dir.walkTopDown().any { it.isFile && it.extension == "kt" } }
                .map { it.name }
                .filter { it !in ALLOWED_DEPENDENCIES }
                .sorted()
                .map { "[$sourceSet] $it (under ${root.path})" }
        }
        if (unregistered.isNotEmpty()) {
            fail("Unregistered top-level package(s) — add to ALLOWED_DEPENDENCIES:\n  - ${unregistered.joinToString("\n  - ")}")
        }
    }

    @Test
    fun `no forbidden cross-layer imports or inline FQN references`() {
        val violations = sortedSetOf<String>()
        for (file in parsedSourceFiles) {
            val sourceLayer = file.layer ?: continue
            val allowedTargets = ALLOWED_DEPENDENCIES[sourceLayer] ?: continue
            if ("*" in allowedTargets) continue

            val targets = linkedSetOf<String>()
            file.imports.mapNotNullTo(targets) { INTERNAL_IMPORT_REGEX.find(it)?.groupValues?.get(1)?.takeIf(::isInternalTarget) }
            file.codeLines.forEach { line ->
                INLINE_INTERNAL_FQN_REGEX.findAll(line)
                    .mapNotNullTo(targets) { it.groupValues[1].takeIf(::isInternalTarget) }
            }
            val isUiEntryFile = sourceLayer == "ui" && file.relPath.startsWith(UI_ENTRY_PREFIX)
            for (target in targets) {
                val targetLayer = target.substringBefore('.')
                val allowed = targetLayer == sourceLayer || targetLayer in allowedTargets ||
                    (sourceLayer == "data" && target.startsWith(DATA_DOMAIN_ALLOWED_PREFIX)) ||
                    (isUiEntryFile && target.startsWith(DATA_DOMAIN_ALLOWED_PREFIX))
                if (!allowed) violations += "[${file.sourceSet}] ${file.relPath}: $sourceLayer -> $targetLayer ($target)"
            }
        }
        assertStrictRatchet(violations, emptySet(), "no forbidden cross-layer imports or inline FQN references")
    }

    @Test
    fun `headless layers do not import or reference Compose or Compose Resources`() {
        assertStrictRatchet(
            actual = collectPrefixViolations(COMPOSE_PREFIXES) { it.layer in HEADLESS_LAYERS },
            allowlist = HEADLESS_COMPOSE_ALLOWLIST,
            ruleName = "headless layers (${HEADLESS_LAYERS.sorted().joinToString()}) must not reference Compose or Resources",
        )
    }

    @Test
    fun `Metro DI imports and references are confined to di layer`() {
        assertStrictRatchet(
            actual = collectPrefixViolations(listOf("dev.zacsweers.metro.")) { it.layer != "di" },
            allowlist = emptySet(),
            ruleName = "Metro DI (`dev.zacsweers.metro.*`) is confined to `di/`",
        )
    }

    @Test
    fun `Room SQLite and DataStore imports and references are confined to data layer`() {
        assertStrictRatchet(
            actual = collectPrefixViolations(listOf("androidx.room3.", "androidx.sqlite.", "androidx.datastore.")) { it.layer != "data" },
            allowlist = emptySet(),
            ruleName = "Persistence (`androidx.room3.*`, `androidx.sqlite.*`, `androidx.datastore.*`) is confined to `data/`",
        )
    }

    @Test
    fun `Ksoup HTML parser imports and references are confined to richtext parser`() {
        assertStrictRatchet(
            actual = collectPrefixViolations(listOf("com.mohamedrejeb.ksoup.")) { !it.relPath.startsWith(RICHTEXT_PARSER_PREFIX) },
            allowlist = emptySet(),
            ruleName = "Ksoup (`com.mohamedrejeb.ksoup.*`) is confined to `$RICHTEXT_PARSER_PREFIX`",
        )
    }

    @Test
    fun `Coil imports and references are confined to ui layer and ImageLoaderFactory`() {
        assertStrictRatchet(
            actual = collectPrefixViolations(listOf("coil3.")) { it.layer != "ui" && it.relPath != IMAGE_LOADER_FACTORY_FILE },
            allowlist = emptySet(),
            ruleName = "Coil 3 (`coil3.*`) is confined to `ui/` and `$IMAGE_LOADER_FACTORY_FILE`",
        )
    }

    @Test
    fun `ui layer does not access filesystem or storage platform helpers directly`() {
        val prefixes = UI_FORBIDDEN_PLATFORM_IO.map { "com.medqb.app.shared.platform.$it" }
        assertStrictRatchet(
            actual = collectPrefixViolations(prefixes) { it.layer == "ui" },
            allowlist = emptySet(),
            ruleName = "ui/ must not reference platform filesystem/storage helpers (${UI_FORBIDDEN_PLATFORM_IO.joinToString()})",
        )
    }

    @Test
    fun `legacy Material Icons are forbidden in favor of Material Symbols`() {
        assertStrictRatchet(
            actual = collectPrefixViolations(listOf("androidx.compose.material.icons.")) { true },
            allowlist = emptySet(),
            ruleName = "Legacy Material Icons (`androidx.compose.material.icons.*`) are forbidden — use `AppIcons.*`",
        )
    }

    private fun collectPrefixViolations(prefixes: List<String>, includeFile: (ParsedSourceFile) -> Boolean): Set<String> {
        val fqnPattern = prefixes.joinToString("|") { prefix ->
            if (prefix.endsWith('.')) "${Regex.escape(prefix)}[\\w.]+" else "${Regex.escape(prefix)}(?:\\.[\\w.]+)?\\b"
        }
        val fqnRegex = Regex("""\b(?:$fqnPattern)""")
        fun matchesPrefix(imp: String) = prefixes.any { prefix ->
            if (prefix.endsWith('.')) imp.startsWith(prefix) else imp == prefix || imp.startsWith("$prefix.")
        }
        return sortedSetOf<String>().apply {
            for (file in parsedSourceFiles) {
                if (!includeFile(file)) continue
                file.imports.filter(::matchesPrefix).forEach { add("[${file.sourceSet}] ${file.relPath} imports $it") }
                file.codeLines.forEach { line -> fqnRegex.findAll(line).forEach { add("[${file.sourceSet}] ${file.relPath} references ${it.value}") } }
            }
        }
    }

    private fun assertStrictRatchet(actual: Set<String>, allowlist: Set<String>, ruleName: String) {
        val added = (actual - allowlist).sorted()
        val stale = (allowlist - actual).sorted()
        if (added.isNotEmpty() || stale.isNotEmpty()) {
            fail(
                buildString {
                    appendLine("Architecture rule ratchet failed for: $ruleName")
                    if (added.isNotEmpty()) appendLine("  New violation(s) (${added.size}):\n    + ${added.joinToString("\n    + ")}")
                    if (stale.isNotEmpty()) appendLine("  Stale allowlist entry/entries (${stale.size}) — remove fixed entries:\n    - ${stale.joinToString("\n    - ")}")
                },
            )
        }
    }

    private data class ParsedSourceFile(
        val sourceSet: String,
        val relPath: String,
        val layer: String?,
        val imports: List<String>,
        val codeLines: List<String>,
    )

    private companion object {
        val SOURCE_SETS = listOf("commonMain", "androidMain", "desktopMain")
        val HEADLESS_LAYERS = setOf("model", "data", "viewmodel", "domain")
        val COMPOSE_PREFIXES = listOf("androidx.compose.", "org.jetbrains.compose.resources.", "com.medqb.app.shared.generated.resources.")
        val IMPORT_LINE_REGEX = Regex("""^import\s+([^\s;]+)""")
        val INTERNAL_IMPORT_REGEX = Regex("""^com\.medqb\.app\.shared\.([\w.*]+)""")
        val INLINE_INTERNAL_FQN_REGEX = Regex("""\bcom\.medqb\.app\.shared\.([\w.]+)""")
        const val DATA_DOMAIN_ALLOWED_PREFIX = "domain.repository."
        const val UI_ENTRY_PREFIX = "ui/entry/"
        const val RICHTEXT_PARSER_PREFIX = "ui/richtext/parser/"
        const val IMAGE_LOADER_FACTORY_FILE = "ImageLoaderFactory.kt"
        val UI_FORBIDDEN_PLATFORM_IO = listOf("FileSystemClient", "FileSystemHelper", "StoragePaths", "StorageProvider")

        val ALLOWED_DEPENDENCIES: Map<String, Set<String>> = mapOf(
            "ui" to setOf("viewmodel", "model", "navigation", "platform"),
            "viewmodel" to setOf("domain", "model", "platform"),
            "data" to setOf("model", "platform"),
            "navigation" to setOf("model"),
            "model" to emptySet(),
            "platform" to emptySet(),
            "domain" to setOf("model", "platform"),
            "di" to setOf("*"),
        )

        val HEADLESS_COMPOSE_ALLOWLIST: Set<String> = emptySet()

        fun isInternalTarget(target: String) = target.substringBefore('.') in ALLOWED_DEPENDENCIES

        val parsedSourceFiles: List<ParsedSourceFile> by lazy {
            locateSharedSourceRoots().flatMap { (sourceSet, root) ->
                root.walkTopDown().filter { it.isFile && it.extension == "kt" }.sortedBy { it.path }.map { file ->
                    val relPath = file.relativeTo(root).invariantSeparatorsPath
                    val layer = relPath.substringBefore('/', "").ifEmpty { null }
                    val imports = mutableListOf<String>()
                    val codeLines = mutableListOf<String>()
                    for (line in stripCommentsAndStrings(file.readText()).lines()) {
                        val trimmed = line.trimStart()
                        val imp = IMPORT_LINE_REGEX.find(trimmed)?.groupValues?.get(1)
                        when {
                            imp != null -> imports += imp
                            trimmed.startsWith("package ") || trimmed.isEmpty() -> Unit
                            else -> codeLines += line
                        }
                    }
                    ParsedSourceFile(sourceSet, relPath, layer, imports, codeLines)
                }.toList()
            }
        }

        fun locateSharedSourceRoots(): List<Pair<String, File>> {
            val commonProp = System.getProperty("medqb.commonMainRoot")?.let(::File)
            val srcDir = when {
                commonProp != null && commonProp.isDirectory ->
                    commonProp.parentFile?.parentFile?.parentFile?.parentFile?.parentFile?.parentFile
                File("src/commonMain/kotlin/com/medqb/app/shared").isDirectory -> File("src")
                File("shared/src/commonMain/kotlin/com/medqb/app/shared").isDirectory -> File("shared/src")
                else -> null
            }?.canonicalFile ?: error("Could not locate shared `src` directory from '${File("").absolutePath}'.")

            val roots = SOURCE_SETS.mapNotNull { s -> File(srcDir, "$s/kotlin/com/medqb/app/shared").takeIf { it.isDirectory }?.let { s to it } }
            val commonRoot = roots.firstOrNull { it.first == "commonMain" }?.second ?: error("Missing `commonMain` under '${srcDir.absolutePath}'.")
            assertTrue(commonRoot.walkTopDown().any { it.isFile && it.extension == "kt" }, "No Kotlin files under ${commonRoot.absolutePath}")
            return roots
        }

        fun stripCommentsAndStrings(source: String): String {
            val out = StringBuilder(source.length)
            var i = 0
            val n = source.length
            while (i < n) {
                when {
                    source.startsWith("/*", i) -> {
                        var depth = 1; i += 2
                        while (i < n && depth > 0) {
                            when {
                                source.startsWith("/*", i) -> { depth++; i += 2 }
                                source.startsWith("*/", i) -> { depth--; i += 2 }
                                else -> { if (source[i] == '\n') out.append('\n'); i++ }
                            }
                        }
                    }
                    source.startsWith("//", i) -> while (i < n && source[i] != '\n') i++
                    source.startsWith("\"\"\"", i) -> {
                        i += 3
                        while (i < n && !source.startsWith("\"\"\"", i)) { if (source[i] == '\n') out.append('\n'); i++ }
                        if (i < n) {
                            i += 3
                            while (i < n && source[i] == '"') i++
                        }
                    }
                    source[i] == '"' || source[i] == '\'' -> {
                        val q = source[i++]
                        while (i < n && source[i] != q) { if (source[i] == '\\' && i + 1 < n) i += 2 else i++ }
                        if (i < n) i++
                    }
                    else -> { out.append(source[i]); i++ }
                }
            }
            return out.toString()
        }
    }
}
