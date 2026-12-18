package dev.notesmaker.core.domain.usecase

import app.cash.turbine.test
import dev.notesmaker.core.domain.testing.FakePersistence
import dev.notesmaker.core.domain.testing.TestData
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ObserveSessionDetailsTest {

    private val db = FakePersistence()
    private val observe = ObserveSessionDetails(db.sessions, db.notes)
    private val id = TestData.sessionId(1)

    @Test
    fun emitsNullForAMissingSession() = runTest {
        observe(id).test {
            assertNull(awaitItem())
        }
    }

    @Test
    fun emitsTheSessionThenItsNotes() = runTest {
        db.sessions.create(TestData.newSession(1))

        observe(id).test {
            val first = awaitItem()!!
            assertEquals(id, first.session.id)
            assertNull(first.notes)

            db.notes.replace(TestData.notes(id))
            assertEquals(TestData.notes(id), awaitItem()!!.notes)
        }
    }

    @Test
    fun emitsNullAfterDelete() = runTest {
        db.sessions.create(TestData.newSession(1))

        observe(id).test {
            awaitItem()
            db.sessions.delete(id)
            assertNull(awaitItem())
        }
    }
}
