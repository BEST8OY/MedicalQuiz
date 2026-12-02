package com.medqb.app.shared.data.dao

import androidx.sqlite.SQLiteConnection
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal class SubjectDao(
    private val getConnection: () -> SQLiteConnection,
    private val mutex: Mutex,
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun getSubjects(): List<Subject> = withContext(ioDispatcher) {
        mutex.withLock {
            val sql = "SELECT id, name, count FROM Subjects ORDER BY name"
            val subjects = mutableListOf<Subject>()
            getConnection().prepare(sql).use { stmt ->
                while (stmt.step()) {
                    subjects.add(Subject(
                        id = stmt.getLong(0),
                        name = if (stmt.isNull(1)) "" else stmt.getText(1),
                        count = if (stmt.isNull(2)) 0 else stmt.getLong(2).toInt()
                    ))
                }
            }
            subjects
        }
    }

    suspend fun getSystems(subjectIds: List<Long>?): List<System> = withContext(ioDispatcher) {
        mutex.withLock {
            val systems = mutableListOf<System>()

            if (subjectIds.isNullOrEmpty()) {
                val sql = "SELECT id, name, count FROM Systems ORDER BY name"
                getConnection().prepare(sql).use { stmt ->
                    while (stmt.step()) {
                        systems.add(System(
                            id = stmt.getLong(0),
                            name = if (stmt.isNull(1)) "" else stmt.getText(1),
                            count = if (stmt.isNull(2)) 0 else stmt.getLong(2).toInt()
                        ))
                    }
                }
            } else {
                val placeholders = subjectIds.joinToString(",") { "?" }
                val sql = """
                    SELECT DISTINCT s.id, s.name, s.count 
                    FROM Systems s 
                    JOIN SubjectsSystems ss ON s.id = ss.sysId 
                    WHERE ss.subId IN ($placeholders) 
                    ORDER BY s.name
                """.trimIndent()

                getConnection().prepare(sql).use { stmt ->
                    subjectIds.forEachIndexed { index, id -> stmt.bindLong(index + 1, id) }
                    while (stmt.step()) {
                        systems.add(System(
                            id = stmt.getLong(0),
                            name = if (stmt.isNull(1)) "" else stmt.getText(1),
                            count = if (stmt.isNull(2)) 0 else stmt.getLong(2).toInt()
                        ))
                    }
                }
            }
            systems
        }
    }
}
