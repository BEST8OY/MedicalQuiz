package com.medqb.app.shared.domain.filter

import com.medqb.app.shared.domain.repository.QuestionBankRepository

class NormalizeSystemSelectionUseCase(
    private val questionBankRepository: QuestionBankRepository,
) {

    suspend fun pruneSystemsForSubjects(
        newSubjectIds: Set<Long>,
        selectedSystems: Set<Long>,
        excludedSystems: Set<Long> = emptySet(),
    ): Pair<Set<Long>, Set<Long>> {
        if (newSubjectIds.isEmpty()) return selectedSystems to excludedSystems

        val validSystems = questionBankRepository.getSystems(newSubjectIds.toList())
            .map { it.id }
            .toSet()

        return selectedSystems.intersect(validSystems) to excludedSystems.intersect(validSystems)
    }

    suspend fun pruneSystemsForSubjects(
        newSubjectIds: Set<Long>,
        previouslySelectedSystems: Set<Long>,
    ): Set<Long> = pruneSystemsForSubjects(
        newSubjectIds = newSubjectIds,
        selectedSystems = previouslySelectedSystems,
        excludedSystems = emptySet(),
    ).first

    suspend fun normalizeSelectedSystems(
        selectedSubjectIds: Set<Long>,
        selectedSystems: Set<Long>,
        excludedSystems: Set<Long> = emptySet(),
    ): Pair<Set<Long>, Set<Long>> {
        val availableSystems = availableSystems(selectedSubjectIds)
        return if (availableSystems.isEmpty()) {
            emptySet<Long>() to emptySet<Long>()
        } else {
            selectedSystems.intersect(availableSystems) to excludedSystems.intersect(availableSystems)
        }
    }

    suspend fun normalizeSelectedSystems(
        selectedSubjectIds: Set<Long>,
        newSystemIds: Set<Long>,
    ): Set<Long> = normalizeSelectedSystems(
        selectedSubjectIds = selectedSubjectIds,
        selectedSystems = newSystemIds,
        excludedSystems = emptySet(),
    ).first

    private suspend fun availableSystems(selectedSubjectIds: Set<Long>): Set<Long> {
        val systems = questionBankRepository.getSystems(
            subjectIds = selectedSubjectIds.takeIf { it.isNotEmpty() }?.toList(),
        )
        return systems.map { it.id }.toSet()
    }
}
