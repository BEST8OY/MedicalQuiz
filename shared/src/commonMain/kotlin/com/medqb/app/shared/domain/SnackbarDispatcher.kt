package com.medqb.app.shared.domain

import com.medqb.app.shared.model.SnackbarEvent
import com.medqb.app.shared.model.SnackbarMessage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

interface SnackbarSink {
    suspend fun emitSnackbar(message: SnackbarMessage)
    fun tryDismiss() {}
}

class SnackbarDispatcher : SnackbarSink {
    private val eventFlow = MutableSharedFlow<SnackbarEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<SnackbarEvent> = eventFlow.asSharedFlow()

    override suspend fun emitSnackbar(message: SnackbarMessage) {
        eventFlow.emit(SnackbarEvent.Show(message))
    }

    suspend fun emitSnackbar(message: String) {
        eventFlow.emit(SnackbarEvent.Show(SnackbarMessage.Simple(message)))
    }

    override fun tryDismiss() {
        eventFlow.tryEmit(SnackbarEvent.Dismiss)
    }
}
