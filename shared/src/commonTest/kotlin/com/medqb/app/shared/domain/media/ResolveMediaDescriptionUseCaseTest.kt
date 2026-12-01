package com.medqb.app.shared.domain.media

import com.medqb.app.shared.model.MediaDescription
import com.medqb.app.shared.viewmodel.FakeMediaDescriptionRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class ResolveMediaDescriptionUseCaseTest {

    private val ecgDescription = MediaDescription(
        imageName = "ecg_01.png",
        title = "Sinus Rhythm",
        description = "Normal P waves preceding every QRS.",
    )

    @Test
    fun loadAllReturnsAllDescriptionsFromRepository() = runTest {
        val expected = mapOf("ecg_01.png" to ecgDescription)
        val useCase = ResolveMediaDescriptionUseCase(FakeMediaDescriptionRepository(descriptions = expected))

        assertEquals(expected, useCase.loadAll())
    }

    @Test
    fun invokeReturnsDescriptionForMatchingFileAndNullForMissingFile() = runTest {
        val useCase = ResolveMediaDescriptionUseCase(
            FakeMediaDescriptionRepository(descriptions = mapOf("ecg_01.png" to ecgDescription)),
        )

        assertEquals(ecgDescription, useCase("ecg_01.png"))
        assertNull(useCase("missing.png"))
    }

    @Test
    fun resolveLooksUpInProvidedMapWithoutCallingRepository() {
        val repo = FakeMediaDescriptionRepository(failLoad = true)
        val useCase = ResolveMediaDescriptionUseCase(repo)
        val map = mapOf("ecg_01.png" to ecgDescription)

        assertEquals(ecgDescription, useCase.resolve(map, "ecg_01.png"))
        assertNull(useCase.resolve(map, "missing.png"))
        assertEquals(0, repo.loadCalls)
    }

    @Test
    fun repositoryExceptionPropagatesFromLoadAllAndInvoke() = runTest {
        val useCase = ResolveMediaDescriptionUseCase(FakeMediaDescriptionRepository(failLoad = true))

        assertFailsWith<RuntimeException> {
            useCase.loadAll()
        }
        assertFailsWith<RuntimeException> {
            useCase("ecg_01.png")
        }
    }
}
