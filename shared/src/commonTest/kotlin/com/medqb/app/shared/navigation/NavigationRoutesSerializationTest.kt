package com.medqb.app.shared.navigation

import androidx.navigation3.runtime.NavKey
import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.MediaDescription
import com.medqb.app.shared.model.SessionMode
import com.medqb.app.shared.model.TextHighlight
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NavigationRoutesSerializationTest {

    private val json = Json { serializersModule = medQBSerializersModule }
    private val navKeySerializer = PolymorphicSerializer(NavKey::class)

    @Test
    fun serialNamesMatchPinnedFqnWireFormat() {
        assertEquals(
            "com.medqb.app.shared.navigation.MedQBRoutes.DatabaseSelection",
            MedQBRoutes.DatabaseSelection.serializer().descriptor.serialName,
        )
        assertEquals(
            "com.medqb.app.shared.navigation.MedQBRoutes.Filter",
            MedQBRoutes.Filter.serializer().descriptor.serialName,
        )
        assertEquals(
            "com.medqb.app.shared.navigation.MedQBRoutes.Quiz",
            MedQBRoutes.Quiz.serializer().descriptor.serialName,
        )
        assertEquals(
            "com.medqb.app.shared.navigation.MedQBRoutes.Settings",
            MedQBRoutes.Settings.serializer().descriptor.serialName,
        )
        assertEquals(
            "com.medqb.app.shared.navigation.MedQBRoutes.MediaViewer",
            MedQBRoutes.MediaViewer.serializer().descriptor.serialName,
        )
        assertEquals(
            "com.medqb.app.shared.navigation.MedQBRoutes.HtmlViewer",
            MedQBRoutes.HtmlViewer.serializer().descriptor.serialName,
        )

        assertEquals(
            "com.medqb.app.shared.model.SessionMode",
            SessionMode.serializer().descriptor.serialName,
        )
        assertEquals("INSTANT", SessionMode.serializer().descriptor.getElementName(0))
        assertEquals("MANUAL", SessionMode.serializer().descriptor.getElementName(1))
        assertEquals("STUDY", SessionMode.serializer().descriptor.getElementName(2))

        assertEquals(
            "com.medqb.app.shared.model.MediaDescription",
            MediaDescription.serializer().descriptor.serialName,
        )

        assertEquals(
            "com.medqb.app.shared.model.TextHighlight",
            TextHighlight.serializer().descriptor.serialName,
        )
        assertEquals(
            "com.medqb.app.shared.model.HighlightSection",
            HighlightSection.serializer().descriptor.serialName,
        )
        assertEquals("QUESTION", HighlightSection.serializer().descriptor.getElementName(0))
        assertEquals("EXPLANATION", HighlightSection.serializer().descriptor.getElementName(1))

        assertEquals(
            "com.medqb.app.shared.model.HighlightColor",
            HighlightColor.serializer().descriptor.serialName,
        )
        assertEquals("YELLOW", HighlightColor.serializer().descriptor.getElementName(0))
        assertEquals("GREEN", HighlightColor.serializer().descriptor.getElementName(1))
        assertEquals("BLUE", HighlightColor.serializer().descriptor.getElementName(2))
        assertEquals("PINK", HighlightColor.serializer().descriptor.getElementName(3))
        assertEquals("ORANGE", HighlightColor.serializer().descriptor.getElementName(4))
    }

    @Test
    fun allRoutesRoundTripPolymorphicallyAsNavKey() {
        val routes: List<MedQBRoutes> = listOf(
            MedQBRoutes.DatabaseSelection,
            MedQBRoutes.Filter,
            MedQBRoutes.Quiz(
                sessionId = "sess-42",
                databaseName = "step1.db",
                entryName = "Cardiology Block",
                initialQuestionIndex = 3,
                initialQuestionId = 9001L,
                isLoggingEnabled = true,
                sessionMode = SessionMode.MANUAL,
            ),
            MedQBRoutes.Settings,
            MedQBRoutes.MediaViewer(
                files = listOf("ecg.png", "murmur.mp4"),
                startIndex = 1,
            ),
            MedQBRoutes.HtmlViewer(fileName = "guide.html"),
        )

        for (route in routes) {
            val encoded = json.encodeToString(navKeySerializer, route)
            assertTrue(encoded.contains(route::class.qualifiedName!!), "Expected FQN type discriminator in $encoded")
            val decoded = json.decodeFromString(navKeySerializer, encoded)
            assertEquals(route, decoded)
        }
    }
}
