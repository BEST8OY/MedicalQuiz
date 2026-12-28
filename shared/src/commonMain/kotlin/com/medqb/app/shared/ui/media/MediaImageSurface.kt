package com.medqb.app.shared.ui.media

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.RectangleShape
import coil3.memory.MemoryCache
import com.medqb.app.shared.model.HtmlSanitizer

/**
 * Thread-safe bounded LRU cache used for frame-0 media geometry and Coil cache-key lookups.
 */
internal class BoundedLruCache<K, V>(private val maxEntries: Int) {
    private val map = object : LinkedHashMap<K, V>(maxEntries, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?): Boolean =
            size > maxEntries
    }

    fun get(key: K): V? = synchronized(map) { map[key] }

    fun put(key: K, value: V) {
        synchronized(map) {
            if (map[key] != value) {
                map[key] = value
            }
        }
    }

    fun clear() {
        synchronized(map) { map.clear() }
    }
}

/**
 * Bounded LRU cache mapping resolved media paths/URLs to their decoded aspect ratios (`width / height`).
 *
 * Pre-seeding known aspect ratios lets both inline rich-text slots and the full-screen media viewer
 * reserve matching proportions synchronously on frame 0 without post-decode layout jumps or
 * cross-composable snapshot invalidation storms.
 */
internal object MediaAspectRatioCache {
    private val ratios = BoundedLruCache<String, Float>(maxEntries = 256)

    fun get(mediaKey: String): Float? =
        if (mediaKey.isBlank()) null else ratios.get(mediaKey)

    fun record(mediaKey: String, intrinsicSize: Size) {
        if (mediaKey.isBlank()) return
        if (intrinsicSize.isSpecified && intrinsicSize.width > 0f && intrinsicSize.height > 0f) {
            ratios.put(mediaKey, intrinsicSize.width / intrinsicSize.height)
        }
    }

    fun clear() = ratios.clear()
}

/**
 * Bounded LRU cache tracking the most recent Coil [MemoryCache.Key] for each resolved media path.
 *
 * Supplying this key as `placeholderMemoryCacheKey` lets a re-entering destination (such as
 * `RichMedia` on pop from `MediaViewer`) render the already-decoded bitmap synchronously on frame 0
 * even if the two viewports resolved different Coil target sizes.
 */
internal object MediaMemoryCacheKeys {
    private val keys = BoundedLruCache<String, MemoryCache.Key>(maxEntries = 64)

    fun get(mediaKey: String): MemoryCache.Key? =
        if (mediaKey.isBlank()) null else keys.get(mediaKey)

    fun record(mediaKey: String, memoryCacheKey: MemoryCache.Key) {
        if (mediaKey.isBlank()) return
        keys.put(mediaKey, memoryCacheKey)
    }

    fun clear() = keys.clear()
}

@Immutable
internal data class MediaSharedElementKey(
    val mediaRef: String,
)

internal fun mediaSharedElementKey(mediaRef: String): MediaSharedElementKey {
    val normalized = HtmlSanitizer.normalizeFileName(mediaRef).lowercase()
    return MediaSharedElementKey(normalized.ifBlank { mediaRef.trim().lowercase() })
}

/**
 * Attaches the shared element modifier used by both inline media thumbnails and the full-screen
 * viewer so hero bounds transitions share one consistent spatial curve and clip shape.
 *
 * Expanding transitions use Material 3 expressive spatial motion, while shrinking return/pop
 * transitions use a critically damped spec to guarantee zero bounce or oscillation.
 */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun Modifier.mediaSharedElement(
    sharedElementKey: MediaSharedElementKey,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
): Modifier {
    val expandSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    val returnSpec = remember {
        spring<Rect>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
            visibilityThreshold = Rect.VisibilityThreshold,
        )
    }
    return with(sharedTransitionScope) {
        this@mediaSharedElement.sharedElement(
            sharedContentState = rememberSharedContentState(key = sharedElementKey),
            animatedVisibilityScope = animatedVisibilityScope,
            boundsTransform = { initialBounds, targetBounds ->
                val targetArea = targetBounds.width * targetBounds.height
                val initialArea = initialBounds.width * initialBounds.height
                if (targetArea < initialArea) returnSpec else expandSpec
            },
            clipInOverlayDuringTransition = OverlayClip(RectangleShape),
        )
    }
}
