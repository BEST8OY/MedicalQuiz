package com.medqb.app.shared.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import com.medqb.app.shared.model.SubmissionMode
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * Navigation routes for MedQB application using Navigation 3.
 *
 * All routes implement [NavKey] and are registered in SavedStateConfiguration
 * for state restoration across process recreation.
 */
@Serializable
@SerialName("com.medqb.app.shared.navigation.MedQBRoutes")
sealed interface MedQBRoutes : NavKey {

    @Serializable
    @SerialName("com.medqb.app.shared.navigation.MedQBRoutes.DatabaseSelection")
    data object DatabaseSelection : MedQBRoutes

    @Serializable
    @SerialName("com.medqb.app.shared.navigation.MedQBRoutes.Filter")
    data object Filter : MedQBRoutes

    @Serializable
    @SerialName("com.medqb.app.shared.navigation.MedQBRoutes.Quiz")
    data class Quiz(
        val sessionId: String = "",
        val databaseName: String = "",
        val entryName: String = "",
        val initialQuestionIndex: Int = 0,
        val initialQuestionId: Long? = null,
        val isLoggingEnabled: Boolean? = null,
        val submissionMode: SubmissionMode? = null,
    ) : MedQBRoutes

    @Serializable
    @SerialName("com.medqb.app.shared.navigation.MedQBRoutes.Settings")
    data object Settings : MedQBRoutes

    @Serializable
    @SerialName("com.medqb.app.shared.navigation.MedQBRoutes.MediaViewer")
    data class MediaViewer(
        val files: List<String>,
        val startIndex: Int = 0,
    ) : MedQBRoutes

    @Serializable
    @SerialName("com.medqb.app.shared.navigation.MedQBRoutes.HtmlViewer")
    data class HtmlViewer(
        val fileName: String,
    ) : MedQBRoutes
}

val medQBSerializersModule: SerializersModule = SerializersModule {
    polymorphic(baseClass = NavKey::class) {
        subclass(serializer = MedQBRoutes.DatabaseSelection.serializer())
        subclass(serializer = MedQBRoutes.Filter.serializer())
        subclass(serializer = MedQBRoutes.Quiz.serializer())
        subclass(serializer = MedQBRoutes.Settings.serializer())
        subclass(serializer = MedQBRoutes.MediaViewer.serializer())
        subclass(serializer = MedQBRoutes.HtmlViewer.serializer())
    }
}

val MedQBNavConfig: SavedStateConfiguration = SavedStateConfiguration {
    serializersModule = medQBSerializersModule
}
