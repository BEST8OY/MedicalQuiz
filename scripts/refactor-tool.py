#!/usr/bin/env python3
"""Reusable forensic audit dump & review-bundle CLI for the MedQB KMP refactor.

Subcommands:
    python3 scripts/refactor-tool.py --list
    python3 scripts/refactor-tool.py --check
    python3 scripts/refactor-tool.py dump <phase-id>
    python3 scripts/refactor-tool.py review <phase-id> [--cmd "<shell command>" ...]
"""

from __future__ import annotations

import argparse
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from collections import Counter, defaultdict
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
OUT_DIR = REPO_ROOT / "dumps" / "refactor"
PLAN_PATH = Path("docs/refactor-plan.md")
ARCH_TEST_PATH = "shared/src/desktopTest/kotlin/com/medqb/app/shared/ArchitectureRulesTest.kt"

PHASES: list[tuple[str, str, str]] = [
    ("00", "blueprint", "Guardrails (ArchitectureRulesTest) & Behavioral Baseline"),
    ("01", "platform-routes-safety", "Leaf Layer Safety, Platform Abstractions & Wire Formats"),
    ("02a", "data-lifecycle-daos", "Data Core Lifecycle, Coverage & Concurrency Hardening"),
    ("02b", "data-repositories", "Repository Concurrency, Compose-Resource Leak & Coverage"),
    ("03", "dissolve-orchestration", "Dissolve orchestration/, Fix Coordinators & Move rememberAppWorkflow"),
    ("04a", "viewmodel-hub-viewers", "ViewModels: DatabaseSelection, FilterHub, Settings, Viewers & Delete *Gateways"),
    ("04b", "viewmodel-quiz", "Quiz ViewModel Subsystem, @IoDispatcher & Dead Flow Cleanup"),
    ("04c", "flatten-di-and-cleanup", "Delete Pass-Through UseCases & Flatten DI Graph to AppGraph + AppBindings"),
    ("05", "ui-decoupling-media-perf", "UI-ViewModel Decoupling, Off-Main Parsing/I/O & Media Safety"),
]

PHASE_MAP: dict[str, tuple[str, str]] = {pid: (slug, goal) for pid, slug, goal in PHASES}

HEALTHY_EXCLUDED: list[tuple[str, str]] = [
    ("shared/.../ImageLoaderFactory.kt", "Coil 3 image loader configuration"),
    ("shared/.../data/local/**", "Room 3 UserDatabase, entities, Room DAOs + Room*Test.kt (schema-pinned)"),
    ("shared/.../data/dao/DifficultyIndex.kt (+Test)", "Pure difficulty percentile classifier"),
    ("shared/.../domain/{SnackbarDispatcher,filter/NormalizeSystemSelectionUseCase,marks/ToggleMarkUseCase,question/Load*,quiz/SubmitAnswerUseCase}.kt (+Tests)", "Genuine multi-store/domain-logic UseCases & SnackbarSink"),
    ("shared/.../model/** (except MediaDescription, SubmissionMode, TextHighlight)", "Pure Kotlin domain models + HtmlSanitizer/StatusFilter + tests"),
    ("shared/.../navigation/{AppNavigator,NavTransitions}.kt (+Test)", "Legitimate Navigation 3 stack & transition helpers"),
    ("shared/.../platform/{Logger,PlatformInfo,PlatformBackHandler,LifecycleUtils,ClipboardCompat*,MediaType,MediaTypeUtils}.kt", "Trivial Logger + legitimate Compose expect/actual UI helpers"),
    ("shared/.../ui/{adaptive,components,dialogs,state,theme}/**", "Stateless adaptive/dialog/component/theme UI + UI tests"),
    ("shared/.../ui/SharedTransitionLocals.kt", "Shared element & snackbar clearance CompositionLocals"),
    ("shared/.../ui/media/** (+Test)", "MediaHandler & MediaImageSurface"),
    ("shared/.../ui/screens/{DatabaseSelectionScreen,SettingsScreen}.kt (+UiTest)", "Stateless screens decoupled from ViewModels"),
    ("shared/.../ui/screens/filter/{FilterComponents,FilterLabels,FilterPaneScaffold,FilterScreen}.kt (+Tests)", "Stateless filter UI panes & components"),
    ("shared/.../ui/screens/history/**", "Stateless history list/pane + UI tests"),
    ("shared/.../ui/screens/quiz/{AnswerListItems,QuizBottomBar,QuizMetadataCard,QuizQuestionSections,QuizStudySection,QuizTopBar,labs/*}.kt (+Tests)", "Stateless quiz subcomponents & labs sheet"),
    ("shared/.../ui/screens/media/{AudioPlayer.kt,VideoPlayer.kt,HtmlViewerScreen,MediaContentItem,MediaFormatting,MediaInfoBottomSheet,MediaViewerControls,MediaViewerScreen,DesktopVlcComponents,PlayerLifecycle.android}.kt (+Tests)", "Expect declarations, stateless viewers, & VLC UI widgets"),
    ("shared/.../ui/richtext/** (except RichTextMedia.kt)", "Cohesive RichText host (90.4% covered), parsers, tables, styling, & toolbar"),
]

LOCAL_GATES: list[str] = [
    "./gradlew :shared:compileKotlinDesktop --stacktrace",
    "./gradlew :desktopApp:compileKotlin --stacktrace",
    "./gradlew :shared:desktopTest --stacktrace",
    "./gradlew :shared:koverXmlReportDesktop :shared:koverHtmlReportDesktop :shared:koverLogDesktop --stacktrace",
]

CI_ONLY_TARGETS: list[str] = [
    "./gradlew testDebugUnitTest --stacktrace (Android unit tests — no local Android SDK)",
    "./gradlew lint --stacktrace (Android Lint — CI only)",
    "./gradlew assembleRelease --stacktrace (Android release APK — CI only)",
    "./gradlew :desktopApp:packageReleaseDistributionForCurrentOS --stacktrace (slow ~7m ProGuard release package)",
]

SOURCE_ROOTS: tuple[str, ...] = (
    "androidApp/src/",
    "desktopApp/src/",
    "shared/src/",
)

SOURCE_EXTENSIONS: tuple[str, ...] = (".kt", ".java", ".swift")

TEST_PATH_MARKERS: tuple[str, ...] = (
    "/commonTest/",
    "/desktopTest/",
    "/jvmTest/",
    "/androidHostTest/",
    "/androidUnitTest/",
    "/iosTest/",
    "/test/",
)

KOVER_XML_CANDIDATES: tuple[Path, ...] = (
    REPO_ROOT / "shared" / "build" / "reports" / "kover" / "reportDesktop.xml",
    REPO_ROOT / "build" / "reports" / "kover" / "report.xml",
)

JACOCO_XML_CANDIDATES: tuple[Path, ...] = (
    REPO_ROOT / "shared" / "build" / "reports" / "jacoco" / "jacocoDesktopTestReport" / "jacocoDesktopTestReport.xml",
)

SMELL_PATTERNS: list[tuple[str, re.Pattern[str]]] = [
    ("Dispatchers.*", re.compile(r"\bDispatchers\.(?:IO|Default|Main|Unconfined)\b")),
    ("GlobalScope", re.compile(r"\bGlobalScope\b")),
    ("CoroutineScope(...)", re.compile(r"\bCoroutineScope\s*\(")),
    ("SharingStarted.Eagerly", re.compile(r"\bSharingStarted\.Eagerly\b")),
    ("catch(Exception/Throwable)", re.compile(r"\bcatch\s*\([^)]*(?:Exception|Throwable)\b")),
    ("runCatching", re.compile(r"\brunCatching\b")),
    ("expect object", re.compile(r"\bexpect\s+object\b")),
    ("open class", re.compile(r"\bopen\s+class\b")),
    ("Uri.parse(\"file://\")", re.compile(r"""Uri\.parse\s*\(\s*"file://""")),
    ("generated.resources", re.compile(r"generated\.resources\.")),
    ("ViewModel param/ref", re.compile(r"\b\w*ViewModel\b")),
    ("@Serializable", re.compile(r"@Serializable\b")),
    ("@SerialName", re.compile(r"@SerialName\b")),
    ("MutableStateFlow", re.compile(r"\bMutableStateFlow\b")),
]

SHARED_PKG_PREFIX = "kotlin/com/medqb/app/shared/"
PHASE_01_MODELS = {"MediaDescription.kt", "SubmissionMode.kt", "TextHighlight.kt"}
HEALTHY_PLATFORM_FILES = {
    "Logger.kt",
    "PlatformInfo.kt",
    "PlatformBackHandler.kt",
    "LifecycleUtils.kt",
    "ClipboardCompat.kt",
    "ClipboardCompat.android.kt",
    "ClipboardCompat.desktop.kt",
    "MediaType.kt",
    "MediaTypeUtils.kt",
}
HEALTHY_MEDIA_SCREEN_FILES = {
    "AudioPlayer.kt",
    "VideoPlayer.kt",
    "HtmlViewerScreen.kt",
    "HtmlViewerScreenUiTest.kt",
    "MediaContentItem.kt",
    "MediaFormatting.kt",
    "MediaInfoBottomSheet.kt",
    "MediaViewerControls.kt",
    "MediaViewerScreen.kt",
    "MediaSharedElementTransitionUiTest.kt",
    "DesktopVlcComponents.kt",
    "PlayerLifecycle.android.kt",
}
PHASE_02A_DATA_FILES = {
    "ActiveDatabaseHolder.kt",
    "DatabaseLifecycleRepositoryImpl.kt",
    "DatabaseManager.kt",
    "UserDataManager.kt",
    "database/DatabaseProvider.kt",
    "dao/LogDao.kt",
    "dao/QuestionDao.kt",
    "dao/QuestionDaoTest.kt",
    "dao/QuestionDaoMarkedFilterTest.kt",
    "dao/SubjectDao.kt",
    "UserDataManagerTest.kt",
}
PHASE_02A_DOMAIN_REPOS = {
    "repository/ActiveDatabaseState.kt",
    "repository/DatabaseLifecycleRepository.kt",
}
PHASE_02B_DOMAIN_REPOS = {
    "repository/FilterStateRepository.kt",
    "repository/LocalContentRepository.kt",
    "repository/MarkedQuestionsRepository.kt",
    "repository/MediaDescriptionRepository.kt",
    "repository/QuestionBankRepository.kt",
    "repository/QuizSessionRepository.kt",
    "repository/SettingsRepository.kt",
    "repository/TextHighlightsRepository.kt",
}
PHASE_04A_DOMAIN_GATEWAYS = {
    "repository/DatabaseCatalogGateway.kt",
    "repository/HistoryOperationsGateway.kt",
    "repository/MediaContentGateway.kt",
}
HEALTHY_DOMAIN_FILES = {
    "SnackbarDispatcher.kt",
    "filter/NormalizeSystemSelectionUseCase.kt",
    "filter/NormalizeSystemSelectionUseCaseTest.kt",
    "marks/ToggleMarkUseCase.kt",
    "marks/ToggleMarkUseCaseTest.kt",
    "question/LoadFilteredQuestionsUseCase.kt",
    "question/LoadFilteredQuestionsUseCaseTest.kt",
    "question/LoadQuestionUseCase.kt",
    "question/LoadQuestionUseCaseTest.kt",
    "quiz/SubmitAnswerUseCase.kt",
    "quiz/SubmitAnswerUseCaseTest.kt",
}
PHASE_04B_VIEWMODEL_FILES = {
    "QuizViewModel.kt",
    "QuizViewModelTest.kt",
    "Fakes.kt",
    "state/QuizLaunchArgs.kt",
    "state/QuizUiState.kt",
}


def run_git(*args: str) -> tuple[int, str]:
    proc = subprocess.run(
        ["git", *args],
        cwd=REPO_ROOT,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
    )
    return proc.returncode, proc.stdout


def is_test_path(rel_path: str) -> bool:
    return any(marker in rel_path for marker in TEST_PATH_MARKERS)


def list_tracked_source_files(ref: str = "HEAD") -> list[str]:
    rc, out = run_git("ls-tree", "-r", "--name-only", ref)
    if rc != 0:
        raise RuntimeError(f"git ls-tree failed for {ref}: {out}")
    return sorted(
        p for p in (line.strip() for line in out.splitlines())
        if p and p.startswith(SOURCE_ROOTS) and p.endswith(SOURCE_EXTENSIONS)
    )


def read_from_head(rel_path: str) -> str:
    rc, out = run_git("show", f"HEAD:{rel_path}")
    if rc != 0:
        raise FileNotFoundError(f"File not found in HEAD: {rel_path}")
    return out


def read_head_or_working(rel_path: str) -> tuple[str, str]:
    rc, out = run_git("show", f"HEAD:{rel_path}")
    if rc == 0:
        return out, "HEAD"
    disk = REPO_ROOT / rel_path
    if disk.is_file():
        return disk.read_text(encoding="utf-8"), "working-tree (untracked in HEAD)"
    raise FileNotFoundError(f"File not found in HEAD or working tree: {rel_path}")


def parse_shared_subpath(rel_path: str) -> tuple[str, str, str] | None:
    """Returns (source_set, top_layer, sub_rel_path) for files under shared/src/<ss>/kotlin/..."""
    if not rel_path.startswith("shared/src/"):
        return None
    parts = rel_path.split("/")
    if len(parts) < 5 or parts[3] != "kotlin":
        return None
    source_set = parts[2]
    if SHARED_PKG_PREFIX in rel_path:
        sub = rel_path.split(SHARED_PKG_PREFIX, 1)[1]
        sub_parts = sub.split("/")
        top_layer = sub_parts[0] if len(sub_parts) > 1 else "<shared-root>"
        return source_set, top_layer, sub
    return source_set, "<kotlin-root>", "/".join(parts[4:])


def classify_file(rel_path: str) -> tuple[str, str] | None:
    """Explicit path-segment classifier returning ('phase', <id>) or ('healthy', <reason>).

    Never relies on bare substring checks like `'/platform/' in rel_path`.
    """
    if not rel_path.startswith(SOURCE_ROOTS) or not rel_path.endswith(SOURCE_EXTENSIONS):
        return None

    if rel_path == ARCH_TEST_PATH:
        return ("phase", "00")

    if rel_path == "androidApp/src/main/java/com/medqb/app/MedQBApp.kt":
        return ("phase", "01")
    if rel_path == "androidApp/src/main/java/com/medqb/app/MainActivity.kt":
        return ("phase", "02a")
    if rel_path == "desktopApp/src/main/kotlin/com/medqb/app/desktop/Main.kt":
        return ("phase", "05")

    parsed = parse_shared_subpath(rel_path)
    if parsed is None:
        return None

    _source_set, top_layer, sub = parsed
    file_name = sub.rsplit("/", 1)[-1]

    if top_layer == "<kotlin-root>" and file_name == "App.kt":
        return ("phase", "05")
    if top_layer == "<shared-root>" and file_name == "ImageLoaderFactory.kt":
        return ("healthy", "shared/ImageLoaderFactory")

    if top_layer == "model":
        if file_name in PHASE_01_MODELS and not is_test_path(rel_path):
            return ("phase", "01")
        return ("healthy", "shared/model")

    if top_layer == "navigation":
        if sub == "navigation/NavigationRoutes.kt":
            return ("phase", "01")
        return ("healthy", "shared/navigation")

    if top_layer == "platform":
        if file_name in HEALTHY_PLATFORM_FILES:
            return ("healthy", "shared/platform")
        return ("phase", "01")

    if top_layer == "data":
        rel_in_data = sub[len("data/"):]
        if rel_in_data.startswith("local/"):
            return ("healthy", "shared/data/local")
        if rel_in_data in {"dao/DifficultyIndex.kt", "dao/DifficultyIndexTest.kt"}:
            return ("healthy", "shared/data/dao/DifficultyIndex")
        if rel_in_data in PHASE_02A_DATA_FILES:
            return ("phase", "02a")
        return ("phase", "02b")

    if top_layer == "domain":
        rel_in_domain = sub[len("domain/"):]
        if rel_in_domain in PHASE_02A_DOMAIN_REPOS:
            return ("phase", "02a")
        if rel_in_domain in PHASE_02B_DOMAIN_REPOS:
            return ("phase", "02b")
        if rel_in_domain in PHASE_04A_DOMAIN_GATEWAYS:
            return ("phase", "04a")
        if rel_in_domain in HEALTHY_DOMAIN_FILES:
            return ("healthy", "shared/domain")
        return ("phase", "04c")

    if top_layer == "orchestration":
        return ("phase", "03")

    if top_layer == "di":
        if file_name == "OrchestrationBindings.kt":
            return ("phase", "03")
        return ("phase", "04c")

    if top_layer == "viewmodel":
        rel_in_vm = sub[len("viewmodel/"):]
        if rel_in_vm.startswith("quiz/") or rel_in_vm in PHASE_04B_VIEWMODEL_FILES:
            return ("phase", "04b")
        return ("phase", "04a")

    if top_layer == "ui":
        rel_in_ui = sub[len("ui/"):]
        segs = rel_in_ui.split("/")
        first_seg = segs[0]

        if first_seg in {"adaptive", "components", "dialogs", "state", "theme", "media"}:
            return ("healthy", f"shared/ui/{first_seg}")
        if rel_in_ui == "SharedTransitionLocals.kt":
            return ("healthy", "shared/ui/SharedTransitionLocals")
        if first_seg == "entry":
            return ("phase", "05")
        if first_seg == "richtext":
            if rel_in_ui == "richtext/RichTextMedia.kt":
                return ("phase", "05")
            return ("healthy", "shared/ui/richtext")
        if first_seg == "screens":
            second = segs[1] if len(segs) > 1 else ""
            if second in {"DatabaseSelectionScreen.kt", "DatabaseSelectionScreenUiTest.kt", "SettingsScreen.kt", "SettingsScreenUiTest.kt"}:
                return ("healthy", "shared/ui/screens/{DatabaseSelection,Settings}")
            if second == "history":
                return ("healthy", "shared/ui/screens/history")
            if second == "filter":
                if file_name == "FilterHubScreen.kt":
                    return ("phase", "05")
                return ("healthy", "shared/ui/screens/filter")
            if second == "quiz":
                if file_name in {"QuizRoot.kt", "QuizScreen.kt"}:
                    return ("phase", "05")
                return ("healthy", "shared/ui/screens/quiz")
            if second == "media":
                if file_name in HEALTHY_MEDIA_SCREEN_FILES:
                    return ("healthy", "shared/ui/screens/media")
                return ("phase", "05")

    return None


def get_phase_files(phase_id: str, tracked_files: list[str]) -> list[str]:
    result = []
    for f in tracked_files:
        c = classify_file(f)
        if c == ("phase", phase_id):
            result.append(f)
    return sorted(result)


def git_status_info() -> tuple[str, str, list[str]]:
    _, sha = run_git("rev-parse", "HEAD")
    _, branch = run_git("rev-parse", "--abbrev-ref", "HEAD")
    _, status_out = run_git("status", "--short")
    dirty_tracked: list[str] = []
    for line in status_out.splitlines():
        if not line.strip():
            continue
        code = line[:2]
        if code != "??":
            dirty_tracked.append(line)
    return sha.strip(), branch.strip(), dirty_tracked


def extract_plan_section(plan_text: str, phase_id: str) -> str:
    heading_rx = re.compile(rf"^###\s+Phase\s+{re.escape(phase_id)}\b.*$", re.MULTILINE)
    m = heading_rx.search(plan_text)
    if not m:
        return f"[Phase {phase_id} section not found in {PLAN_PATH}]"
    start = m.start()
    next_m = re.search(r"^###\s+Phase\s+\w+", plan_text[m.end():], re.MULTILINE)
    end = m.end() + next_m.start() if next_m else len(plan_text)
    return plan_text[start:end].strip()


def parse_coverage_xml() -> tuple[str | None, dict[str, tuple[int, int, int, int]]]:
    """Parses Kover or JaCoCo XML if present on disk.

    Returns (report_path_str, { 'pkg/FileName.kt': (line_cov, line_miss, branch_cov, branch_miss) }).
    """
    report_path: Path | None = None
    for cand in (*KOVER_XML_CANDIDATES, *JACOCO_XML_CANDIDATES):
        if cand.is_file():
            report_path = cand
            break
    if report_path is None:
        return None, {}

    stats: dict[str, list[int]] = defaultdict(lambda: [0, 0, 0, 0])
    tree = ET.parse(report_path)
    root = tree.getroot()
    for pkg in root.findall("package"):
        pname = pkg.attrib.get("name", "")
        sourcefiles = pkg.findall("sourcefile")
        if sourcefiles:
            for sf in sourcefiles:
                fname = sf.attrib.get("name", "")
                key = f"{pname}/{fname}" if pname else fname
                for c in sf.findall("counter"):
                    ctype = c.attrib.get("type")
                    cov = int(c.attrib.get("covered", "0"))
                    miss = int(c.attrib.get("missed", "0"))
                    if ctype == "LINE":
                        stats[key][0] += cov
                        stats[key][1] += miss
                    elif ctype == "BRANCH":
                        stats[key][2] += cov
                        stats[key][3] += miss
        else:
            for cls in pkg.findall("class"):
                fname = cls.attrib.get("sourcefilename", "")
                if not fname:
                    continue
                key = f"{pname}/{fname}" if pname else fname
                for c in cls.findall("counter"):
                    ctype = c.attrib.get("type")
                    cov = int(c.attrib.get("covered", "0"))
                    miss = int(c.attrib.get("missed", "0"))
                    if ctype == "LINE":
                        stats[key][0] += cov
                        stats[key][1] += miss
                    elif ctype == "BRANCH":
                        stats[key][2] += cov
                        stats[key][3] += miss

    return str(report_path.relative_to(REPO_ROOT)), {k: tuple(v) for k, v in stats.items()}  # type: ignore[misc]


def lookup_file_coverage(rel_path: str, cov_map: dict[str, tuple[int, int, int, int]]) -> tuple[str, str]:
    if not cov_map:
        return "n/a", "n/a"
    parsed = parse_shared_subpath(rel_path)
    if parsed is None:
        return "n/a", "n/a"
    _ss, _top, sub = parsed
    if _top == "<kotlin-root>" and sub == "App.kt":
        key = "com/medqb/app/shared/App.kt"
    else:
        key = f"com/medqb/app/shared/{sub}" if _top != "<kotlin-root>" else sub
    entry = cov_map.get(key)
    if entry is None:
        return "n/a", "n/a"
    lc, lm, bc, bm = entry
    lt = lc + lm
    bt = bc + bm
    line_str = f"{(100.0 * lc / lt):.1f}% ({lc}/{lt})" if lt > 0 else "n/a"
    branch_str = f"{(100.0 * bc / bt):.1f}% ({bc}/{bt})" if bt > 0 else "n/a"
    return line_str, branch_str


def build_import_matrix(tracked_files: list[str]) -> list[str]:
    imp_rx = re.compile(r"^import\s+com\.medqb\.app\.shared\.([\w.]+)")
    fqn_rx = re.compile(r"\bcom\.medqb\.app\.shared\.([\w.]+)")
    matrix: Counter[tuple[str, str]] = Counter()
    fqn_hits: list[str] = []

    for f in tracked_files:
        if is_test_path(f):
            continue
        parsed = parse_shared_subpath(f)
        if f.startswith("androidApp/"):
            src_layer = "androidApp"
        elif f.startswith("desktopApp/"):
            src_layer = "desktopApp"
        elif parsed is not None:
            src_layer = parsed[1]
        else:
            src_layer = "<other>"

        txt = read_from_head(f)
        for lineno, line in enumerate(txt.splitlines(), 1):
            stripped = line.strip()
            if stripped.startswith(("package ", "//", "*")):
                continue
            m = imp_rx.match(line)
            if m:
                tgt = m.group(1)
                tgt_layer = tgt.split(".")[0]
                if tgt_layer != "generated" and tgt_layer != src_layer:
                    matrix[(src_layer, tgt_layer)] += 1
            else:
                for fm in fqn_rx.finditer(line):
                    tgt = fm.group(1)
                    tgt_layer = tgt.split(".")[0]
                    if tgt_layer != "generated":
                        fqn_hits.append(f"  {f}:{lineno}: {stripped}")

    out_lines = ["Cross-Package Import Matrix (HEAD production sources):"]
    for (src, dst), count in sorted(matrix.items()):
        out_lines.append(f"  {src:16s} -> {dst:16s} : {count}")
    out_lines.append("")
    out_lines.append(f"Inline FQN References ({len(fqn_hits)}):")
    out_lines.extend(fqn_hits if fqn_hits else ["  (none)"])
    return out_lines


def extract_declared_symbols(prod_files: list[str]) -> list[str]:
    decl_rx = re.compile(
        r"^(?:@\w+(?:\([^)]*\))?\s+)*(?:public\s+|internal\s+|private\s+|open\s+|abstract\s+|sealed\s+|data\s+|enum\s+|expect\s+|actual\s+|fun\s+)*(?:class|interface|object|typealias)\s+([A-Z]\w+)"
    )
    symbols: list[str] = []
    seen: set[str] = set()
    for f in prod_files:
        txt = read_from_head(f)
        for line in txt.splitlines():
            if not line or line[0].isspace():
                continue
            m = decl_rx.match(line)
            if m:
                sym = m.group(1)
                if sym not in seen and len(sym) >= 4:
                    seen.add(sym)
                    symbols.append(sym)
    return symbols


def caller_group(rel_path: str) -> tuple[int, str]:
    if rel_path.startswith("androidApp/"):
        return (0, "CI-ONLY: androidApp")
    if "/androidMain/" in rel_path:
        return (1, "CI-ONLY: androidMain")
    if "/iosMain/" in rel_path or rel_path.startswith("iosApp/"):
        return (2, "CI-ONLY: ios")
    if "/shared/di/" in rel_path or SHARED_PKG_PREFIX + "di/" in rel_path:
        return (3, "DI: shared/di")
    if is_test_path(rel_path):
        return (5, "Tests")
    return (4, "Other Production Callers")


def build_caller_preview(phase_files: list[str], tracked_files: list[str]) -> list[str]:
    phase_set = set(phase_files)
    prod_files = [f for f in phase_files if not is_test_path(f)]
    symbols = extract_declared_symbols(prod_files)
    if not symbols:
        return ["  (no top-level type declarations found in phase production files)"]

    sym_rx = re.compile(r"\b(" + "|".join(re.escape(s) for s in symbols) + r")\b")
    grouped: dict[tuple[int, str], list[str]] = defaultdict(list)

    for f in tracked_files:
        if f in phase_set:
            continue
        txt = read_from_head(f)
        for lineno, line in enumerate(txt.splitlines(), 1):
            stripped = line.strip()
            if stripped.startswith(("//", "*")):
                continue
            matches = sym_rx.findall(line)
            if matches:
                uniq = ", ".join(dict.fromkeys(matches))
                grouped[caller_group(f)].append(f"{f}:{lineno} [{uniq}]: {stripped[:110]}")

    lines: list[str] = [f"Tracked symbols ({len(symbols)}): {', '.join(symbols[:30])}" + (" ..." if len(symbols) > 30 else "")]
    if not grouped:
        lines.append("  (no outside-phase references found)")
        return lines

    for (_rank, label), hits in sorted(grouped.items()):
        lines.append(f"\n[{label}] ({len(hits)} hits):")
        for h in hits[:60]:
            lines.append(f"  {h}")
        if len(hits) > 60:
            lines.append(f"  ... ({len(hits) - 60} more hits omitted)")
    return lines


def extract_matching_allowlists(phase_files: list[str]) -> list[str]:
    arch_txt, src_label = read_head_or_working(ARCH_TEST_PATH)
    allow_rx = re.compile(r"val\s+(\w*ALLOWLIST\w*)[^=]*=\s*setOf\((.*?)\)", re.DOTALL)
    file_tokens = {Path(f).name for f in phase_files}
    matches: list[str] = [f"Source: {ARCH_TEST_PATH} ({src_label})"]
    found_any = False
    for m in allow_rx.finditer(arch_txt):
        name, body = m.group(1), m.group(2)
        for raw_line in body.splitlines():
            s = raw_line.strip().rstrip(",")
            if s.startswith('"') and any(tok in s for tok in file_tokens):
                matches.append(f"  {name}: {s}")
                found_any = True
    if not found_any:
        matches.append("  (0 matching allowlist entries)")
    return matches


def format_numbered(text: str) -> str:
    return "\n".join(f"{i:4d}: {line}" for i, line in enumerate(text.splitlines(), 1))


def build_header(
    phase_id: str,
    goal: str,
    sha: str,
    branch: str,
    dirty_tracked: list[str],
    file_count: int,
    line_count: int,
    body_text: str,
) -> str:
    est_tokens = len(body_text) // 4
    lines = [
        "=" * 80,
        f"MEDQB REFACTOR PHASE DUMP — PHASE {phase_id}: {goal}",
        "=" * 80,
        f"HEAD SHA        : {sha}",
        f"Branch          : {branch}",
        f"Source Files    : {file_count} files, {line_count} lines",
        f"Est. Dump Tokens: ~{est_tokens} (chars // 4)",
        "",
    ]
    if dirty_tracked:
        lines.append("WARNING: DIRTY WORKING TREE (dump reads tracked sources from HEAD!):")
        for d in dirty_tracked:
            lines.append(f"  {d}")
    else:
        lines.append("Working Tree    : clean (all tracked files match HEAD)")
    lines.append("")
    lines.append("Local Runnable Gates:")
    for g in LOCAL_GATES:
        lines.append(f"  - {g}")
    lines.append("CI-Only Targets:")
    for c in CI_ONLY_TARGETS:
        lines.append(f"  - {c}")
    lines.append("=" * 80)
    lines.append("")
    return "\n".join(lines)


def dump_phase_00(tracked_all: list[str], tracked_src: list[str]) -> tuple[str, int, int]:
    sections: list[str] = []

    plan_text, plan_src = read_head_or_working(str(PLAN_PATH))
    sections.append(f"--- {PLAN_PATH} ({plan_src}) ---\n{format_numbered(plan_text)}")

    config_files = [
        "settings.gradle.kts",
        "gradle/libs.versions.toml",
        "build.gradle.kts",
        "shared/build.gradle.kts",
        "androidApp/build.gradle.kts",
        "desktopApp/build.gradle.kts",
        "gradle.properties",
        "androidApp/proguard-rules.pro",
        "desktopApp/proguard-desktop.pro",
    ]
    workflow_files = sorted(f for f in tracked_all if f.startswith(".github/workflows/"))
    entrypoint_files = [
        "androidApp/src/main/java/com/medqb/app/MainActivity.kt",
        "androidApp/src/main/java/com/medqb/app/MedQBApp.kt",
        "desktopApp/src/main/kotlin/com/medqb/app/desktop/Main.kt",
        "shared/src/commonMain/kotlin/App.kt",
    ]
    di_files = sorted(f for f in tracked_src if "/shared/di/" in f or SHARED_PKG_PREFIX + "di/" in f)

    bundle_files = config_files + workflow_files + entrypoint_files + di_files + [ARCH_TEST_PATH]
    total_lines = 0
    included_count = 0
    for f in bundle_files:
        try:
            txt = read_from_head(f)
        except FileNotFoundError:
            sections.append(f"--- {f} (MISSING IN HEAD) ---")
            continue
        included_count += 1
        total_lines += len(txt.splitlines())
        sections.append(f"===== {f} (HEAD, {len(txt.splitlines())} lines) =====\n{format_numbered(txt)}")

    sections.append("===== iOS Export Configs =====\n  (none — no iOS target exists in this repository)")
    sections.append("===== Raw Cross-Package Import Matrix (HEAD) =====\n" + "\n".join(build_import_matrix(tracked_src)))

    body = "\n\n".join(sections) + "\n"
    return body, included_count, total_lines


def dump_phase_n(phase_id: str, tracked_src: list[str]) -> tuple[str, int, int]:
    phase_files = get_phase_files(phase_id, tracked_src)
    prod_files = [f for f in phase_files if not is_test_path(f)]
    sections: list[str] = []

    plan_text, plan_src = read_head_or_working(str(PLAN_PATH))
    sections.append(f"===== Phase {phase_id} Plan ({PLAN_PATH} via {plan_src}) =====\n{extract_plan_section(plan_text, phase_id)}")

    sections.append("===== Matching ArchitectureRulesTest Allowlist Entries =====\n" + "\n".join(extract_matching_allowlists(phase_files)))

    cov_path, cov_map = parse_coverage_xml()
    cov_header = f"Coverage source: {cov_path}" if cov_path else "Coverage source: (no XML report found on disk; showing n/a)"
    table_lines = [cov_header, f"{'Kind':6s} {'Lines':>6s} {'LineCov':>16s} {'BranchCov':>16s}  File"]
    total_lines = 0
    file_contents: dict[str, str] = {}
    for f in phase_files:
        txt = read_from_head(f)
        file_contents[f] = txt
        nlines = len(txt.splitlines())
        total_lines += nlines
        kind = "TEST" if is_test_path(f) else "PROD"
        lcov, bcov = ("—", "—") if kind == "TEST" else lookup_file_coverage(f, cov_map)
        table_lines.append(f"{kind:6s} {nlines:6d} {lcov:>16s} {bcov:>16s}  {f}")
    sections.append("===== Phase File Table & Per-File Coverage =====\n" + "\n".join(table_lines))

    smell_lines = [f"Scanned {len(prod_files)} production files (test source sets excluded by path):"]
    for label, rx in SMELL_PATTERNS:
        hits: list[str] = []
        for f in prod_files:
            for lineno, line in enumerate(file_contents[f].splitlines(), 1):
                if rx.search(line):
                    hits.append(f"  {f}:{lineno}: {line.strip()[:100]}")
        if hits:
            smell_lines.append(f"\n[{label}] ({len(hits)} hits):")
            smell_lines.extend(hits[:50])
            if len(hits) > 50:
                smell_lines.append(f"  ... ({len(hits) - 50} more)")
    sections.append("===== Targeted Smell Scan (Production Only) =====\n" + "\n".join(smell_lines))

    sections.append(
        "===== Outside-Phase Caller & DI Impact Preview (HEAD) =====\n"
        + "\n".join(build_caller_preview(phase_files, tracked_src))
    )

    for f in phase_files:
        txt = file_contents[f]
        sections.append(f"===== {f} (HEAD, {len(txt.splitlines())} lines) =====\n{format_numbered(txt)}")

    body = "\n\n".join(sections) + "\n"
    return body, len(phase_files), total_lines


def cmd_list() -> int:
    print("Refactor Phases:")
    for pid, slug, goal in PHASES:
        print(f"  {pid:4s}  {slug:25s}  {goal}")
    print("\nHEALTHY_EXCLUDED (Do Not Touch):")
    for pat, reason in HEALTHY_EXCLUDED:
        print(f"  - {pat}: {reason}")
    return 0


def cmd_check() -> int:
    tracked_src = list_tracked_source_files("HEAD")
    unmapped: list[str] = []
    phase_counts: Counter[str] = Counter()
    healthy_counts: Counter[str] = Counter()

    for f in tracked_src:
        c = classify_file(f)
        if c is None:
            unmapped.append(f)
        elif c[0] == "phase":
            phase_counts[c[1]] += 1
        else:
            healthy_counts[c[1]] += 1

    print(f"Checked {len(tracked_src)} tracked source files under {SOURCE_ROOTS}:")
    for pid, slug, _ in PHASES:
        print(f"  Phase {pid:4s} ({slug:24s}): {phase_counts[pid]:3d} files")
    print(f"  HEALTHY_EXCLUDED                  : {sum(healthy_counts.values()):3d} files across {len(healthy_counts)} buckets")

    if unmapped:
        print(f"\nERROR: {len(unmapped)} uncategorized file(s) map to neither a phase nor HEALTHY_EXCLUDED:", file=sys.stderr)
        for u in unmapped:
            print(f"  - {u}", file=sys.stderr)
        return 1

    print("\nOK: 0 uncategorized source files (100% audit coverage).")
    return 0


def cmd_dump(phase_id: str) -> int:
    if phase_id not in PHASE_MAP:
        print(f"Unknown phase id '{phase_id}'. Valid IDs: {', '.join(PHASE_MAP)}", file=sys.stderr)
        return 2

    slug, goal = PHASE_MAP[phase_id]
    sha, branch, dirty_tracked = git_status_info()
    _, head_all_out = run_git("ls-tree", "-r", "--name-only", "HEAD")
    tracked_all = [l.strip() for l in head_all_out.splitlines() if l.strip()]
    tracked_src = [f for f in tracked_all if f.startswith(SOURCE_ROOTS) and f.endswith(SOURCE_EXTENSIONS)]

    if phase_id == "00":
        body, file_count, line_count = dump_phase_00(tracked_all, tracked_src)
    else:
        body, file_count, line_count = dump_phase_n(phase_id, tracked_src)

    header = build_header(phase_id, goal, sha, branch, dirty_tracked, file_count, line_count, body)
    full_text = header + body

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    out_file = OUT_DIR / f"phase-{phase_id}-{slug}.txt"
    out_file.write_text(full_text, encoding="utf-8")
    rel_out = out_file.relative_to(REPO_ROOT)
    print(f"Wrote {rel_out} ({len(full_text):,} chars, ~{len(full_text)//4:,} tokens, {file_count} files, {line_count} lines)")
    return 0


def cmd_review(phase_id: str, cmds: list[str]) -> int:
    if phase_id not in PHASE_MAP:
        print(f"Unknown phase id '{phase_id}'. Valid IDs: {', '.join(PHASE_MAP)}", file=sys.stderr)
        return 2

    _, short_sha = run_git("rev-parse", "--short", "HEAD")
    _, status_short = run_git("status", "--short")
    _, diff_stat = run_git("diff", "--stat", "HEAD")
    _, full_diff = run_git("diff", "HEAD")

    def _is_ignored_untracked(path_rel: str) -> bool:
        norm = path_rel.replace("\\", "/")
        parts = norm.split("/")
        return (
            norm == "dumps"
            or norm.startswith("dumps/")
            or "__pycache__" in parts
            or norm.endswith((".pyc", ".pyo", ".pyd"))
        )

    untracked_files: list[str] = []
    for line in status_short.splitlines():
        if line.startswith("?? "):
            path_str = line[3:].strip().strip('"')
            if _is_ignored_untracked(path_str):
                continue
            p = REPO_ROOT / path_str
            if p.is_dir():
                for child in sorted(p.rglob("*")):
                    if child.is_file():
                        rel = str(child.relative_to(REPO_ROOT))
                        if not _is_ignored_untracked(rel):
                            untracked_files.append(rel)
            elif p.is_file():
                untracked_files.append(path_str)

    parts: list[str] = [
        "=" * 80,
        f"MEDQB REVIEW BUNDLE — PHASE {phase_id} ({PHASE_MAP[phase_id][0]})",
        "=" * 80,
        f"git rev-parse --short HEAD: {short_sha.strip()}",
        "",
        "--- git status --short ---",
        status_short.strip() or "(clean)",
        "",
        "--- git diff --stat ---",
        diff_stat.strip() or "(no tracked modifications)",
        "",
    ]

    parts.append("--- Verification Commands ---")
    if not cmds:
        parts.append("(no --cmd supplied)")
    for cmd in cmds:
        proc = subprocess.run(
            cmd,
            cwd=REPO_ROOT,
            shell=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True,
        )
        parts.append(f"$ {cmd}")
        parts.append(f"exit_code: {proc.returncode}")
        parts.append("stdout:")
        parts.append(proc.stdout.rstrip() or "(empty)")
        parts.append("stderr:")
        parts.append(proc.stderr.rstrip() or "(empty)")
        parts.append("-" * 40)

    parts.append("\n--- Complete Untruncated git diff ---")
    parts.append(full_diff.rstrip() or "(no tracked diff)")

    parts.append("\n--- Newly Created Untracked Files (excluding dumps/) ---")
    if not untracked_files:
        parts.append("(none)")
    else:
        for uf in untracked_files:
            p = REPO_ROOT / uf
            try:
                content = p.read_text(encoding="utf-8")
            except UnicodeDecodeError:
                content = f"<binary file: {p.stat().st_size} bytes>"
            parts.append(f"\n===== NEW FILE: {uf} ({len(content.splitlines())} lines) =====")
            parts.append(format_numbered(content))

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    out_file = OUT_DIR / f"phase-{phase_id}-review.txt"
    text = "\n".join(parts) + "\n"
    out_file.write_text(text, encoding="utf-8")
    print(f"Wrote {out_file.relative_to(REPO_ROOT)} ({len(text):,} chars)")
    return 0


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description="MedQB KMP refactor audit, dump & review CLI")
    parser.add_argument("--list", action="store_true", help="List all phases and HEALTHY_EXCLUDED packages")
    parser.add_argument("--check", action="store_true", help="Verify 100% source file coverage across phases + HEALTHY_EXCLUDED")
    subparsers = parser.add_subparsers(dest="subcommand")

    p_dump = subparsers.add_parser("dump", help="Generate phase dump from HEAD under dumps/refactor/")
    p_dump.add_argument("phase_id", help="Phase ID (00, 01, 02a, 02b, 03, 04a, 04b, 04c, 05)")

    p_review = subparsers.add_parser("review", help="Generate tamper-proof review bundle under dumps/refactor/")
    p_review.add_argument("phase_id", help="Phase ID")
    p_review.add_argument("--cmd", action="append", default=[], help="Shell command to execute and capture verbatim")
    return parser


def main(argv: list[str]) -> int:
    parser = build_parser()
    args = parser.parse_args(argv)
    if args.list:
        return cmd_list()
    if args.check:
        return cmd_check()
    if args.subcommand == "dump":
        return cmd_dump(args.phase_id)
    if args.subcommand == "review":
        return cmd_review(args.phase_id, args.cmd)
    parser.print_help()
    return 2


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
