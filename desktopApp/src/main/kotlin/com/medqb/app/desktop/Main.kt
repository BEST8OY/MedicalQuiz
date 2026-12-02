package com.medqb.app.desktop

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.medqb.app.shared.App
import com.medqb.app.shared.di.DesktopAppGraph
import com.medqb.app.shared.di.LocalAppGraph
import com.medqb.app.shared.generated.resources.Res
import com.medqb.app.shared.generated.resources.app_icon
import dev.zacsweers.metro.createGraph
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.painterResource
import java.awt.Dimension
import java.util.concurrent.atomic.AtomicBoolean

fun main() = application {
    val windowState = rememberWindowState(width = 1100.dp, height = 780.dp)
    val graph = remember { createGraph<DesktopAppGraph>() }
    val shutdownCompleted = remember { AtomicBoolean(false) }
    val shutdownGraph: () -> Unit = remember(graph) {
        {
            if (shutdownCompleted.compareAndSet(false, true)) {
                runBlocking {
                    withTimeoutOrNull(3_000L) {
                        try {
                            graph.databaseLifecycleRepository.closeActiveDatabase()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                        }
                        try {
                            graph.userDataLifecycle.close()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                        }
                    }
                }
                graph.applicationScope.cancel()
            }
        }
    }
    DisposableEffect(graph) {
        onDispose {
            shutdownGraph()
        }
    }
    Window(
        onCloseRequest = {
            shutdownGraph()
            exitApplication()
        },
        state = windowState,
        title = "MedQB",
        icon = painterResource(Res.drawable.app_icon)
    ) {
        LaunchedEffect(window) {
            window.minimumSize = Dimension(420, 480)
        }
        CompositionLocalProvider(LocalAppGraph provides graph) {
            App()
        }
    }
}
