package com.medqb.app.shared.data.dao

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SubjectDaoTest {

    private fun openInMemorySchema(): SQLiteConnection {
        val conn = BundledSQLiteDriver().open(":memory:")
        conn.execSQL("CREATE TABLE Subjects (id INTEGER PRIMARY KEY, name TEXT, count INTEGER)")
        conn.execSQL("CREATE TABLE Systems (id INTEGER PRIMARY KEY, name TEXT, count INTEGER)")
        conn.execSQL("CREATE TABLE SubjectsSystems (subId INTEGER, sysId INTEGER)")
        return conn
    }

    @Test
    fun getSubjectsReturnsSortedAndDefaultsNulls() = runTest {
        val conn = openInMemorySchema()
        try {
            conn.execSQL("INSERT INTO Subjects (id, name, count) VALUES (1, 'Surgery', 15)")
            conn.execSQL("INSERT INTO Subjects (id, name, count) VALUES (2, 'Anatomy', 10)")
            conn.execSQL("INSERT INTO Subjects (id, name, count) VALUES (3, NULL, NULL)")

            val dao = SubjectDao(getConnection = { conn }, mutex = Mutex(), ioDispatcher = StandardTestDispatcher(testScheduler))
            val subjects = dao.getSubjects()

            assertEquals(
                listOf(
                    Subject(id = 3L, name = "", count = 0),
                    Subject(id = 2L, name = "Anatomy", count = 10),
                    Subject(id = 1L, name = "Surgery", count = 15),
                ),
                subjects,
            )
        } finally {
            conn.close()
        }
    }

    @Test
    fun getSystemsNullAndEmptyReturnAllSorted() = runTest {
        val conn = openInMemorySchema()
        try {
            conn.execSQL("INSERT INTO Systems (id, name, count) VALUES (10, 'Renal', 8)")
            conn.execSQL("INSERT INTO Systems (id, name, count) VALUES (20, 'Cardio', 12)")
            conn.execSQL("INSERT INTO Systems (id, name, count) VALUES (30, NULL, NULL)")

            val dao = SubjectDao(getConnection = { conn }, mutex = Mutex(), ioDispatcher = StandardTestDispatcher(testScheduler))
            val expected = listOf(
                System(id = 30L, name = "", count = 0),
                System(id = 20L, name = "Cardio", count = 12),
                System(id = 10L, name = "Renal", count = 8),
            )

            assertEquals(expected, dao.getSystems(null))
            assertEquals(expected, dao.getSystems(emptyList()))
        } finally {
            conn.close()
        }
    }

    @Test
    fun getSystemsWithSubjectIdsJoinsDeduplicatesAndSorts() = runTest {
        val conn = openInMemorySchema()
        try {
            conn.execSQL("INSERT INTO Systems (id, name, count) VALUES (10, 'Renal', 8)")
            conn.execSQL("INSERT INTO Systems (id, name, count) VALUES (20, 'Cardio', 12)")
            conn.execSQL("INSERT INTO Systems (id, name, count) VALUES (30, 'Neuro', 5)")
            // Subject 1 -> Renal, Cardio; Subject 2 -> Cardio (shared!), Neuro
            conn.execSQL("INSERT INTO SubjectsSystems (subId, sysId) VALUES (1, 10), (1, 20), (2, 20), (2, 30)")

            val dao = SubjectDao(getConnection = { conn }, mutex = Mutex(), ioDispatcher = StandardTestDispatcher(testScheduler))

            assertEquals(
                listOf(
                    System(id = 20L, name = "Cardio", count = 12),
                    System(id = 10L, name = "Renal", count = 8),
                ),
                dao.getSystems(listOf(1L)),
            )

            assertEquals(
                listOf(
                    System(id = 20L, name = "Cardio", count = 12),
                    System(id = 30L, name = "Neuro", count = 5),
                    System(id = 10L, name = "Renal", count = 8),
                ),
                dao.getSystems(listOf(1L, 2L)),
            )
        } finally {
            conn.close()
        }
    }
}
