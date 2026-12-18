package dev.notesmaker.app.demo

import dev.notesmaker.core.domain.model.SessionOrigin
import dev.notesmaker.core.domain.model.SessionStatus
import dev.notesmaker.core.domain.port.CaptureKind
import dev.notesmaker.core.domain.testing.FakeClock
import dev.notesmaker.core.domain.testing.FakeIdGenerator
import dev.notesmaker.core.domain.testing.FakePersistence
import dev.notesmaker.core.domain.testing.TestData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DemoDataTest {

    private val db = FakePersistence()
    private val clock = FakeClock()
    private val writer = DemoSessionWriter(db.sessions, db.notes, FakeIdGenerator())

    @Test
    fun seedingFillsAnEmptyLibraryWithReadySessionsAndNotes() = runTest {
        val written = DemoSeeder(db.sessions, writer, clock).seedIfEmpty()

        val items = db.sessions.observeAll().first()
        assertEquals(DemoLessons.seeded.size, written)
        assertEquals(DemoLessons.seeded.size, items.size)
        assertTrue(items.all { it.status == SessionStatus.Ready })
        assertTrue(items.all { it.createdAtEpochMs < clock.nowEpochMs() })
        items.forEach { assertNotNull(db.notes.get(it.id), "notes for ${it.title}") }
    }

    @Test
    fun seedingNeverTouchesALibraryThatHasSessions() = runTest {
        db.sessions.create(TestData.newSession(1))

        assertEquals(0, DemoSeeder(db.sessions, writer, clock).seedIfEmpty())
        assertEquals(1, db.sessions.observeAll().first().size)
    }

    @Test
    fun simulatedCaptureReportsProgressAndWritesASession() = runTest {
        val processor = DemoCaptureProcessor(writer, clock)
        val progress = mutableListOf<Float>()

        val id = processor.process(CaptureKind.Import) { progress += it }

        assertEquals(1f, progress.last())
        assertTrue(progress.zipWithNext().all { (a, b) -> a < b })
        val session = db.sessions.get(id)!!
        assertEquals(SessionStatus.Ready, session.status)
        assertEquals(DemoLessons.processed.first().title, session.title)
        assertIs<SessionOrigin.Imported>(session.origin)
        assertEquals("demo.sample", db.notes.get(id)!!.provenance.generatorId.value)
    }

    @Test
    fun simulatedRecordingsHaveNoFileName() = runTest {
        val id = DemoCaptureProcessor(writer, clock).process(CaptureKind.Record) {}

        assertEquals(SessionOrigin.Recorded, db.sessions.get(id)!!.origin)
    }
}
