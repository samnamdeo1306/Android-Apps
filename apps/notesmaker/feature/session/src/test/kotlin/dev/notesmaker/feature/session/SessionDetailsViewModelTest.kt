package dev.notesmaker.feature.session

import app.cash.turbine.test
import dev.notesmaker.core.domain.model.SessionOrigin
import dev.notesmaker.core.domain.model.SessionStatus
import dev.notesmaker.core.domain.testing.FakePersistence
import dev.notesmaker.core.domain.testing.TestData
import dev.notesmaker.core.domain.usecase.ObserveSessionDetails
import dev.notesmaker.core.ui.DisplayFormats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import java.time.ZoneOffset
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SessionDetailsViewModelTest {

    private val db = FakePersistence()
    private val id = TestData.sessionId(1)

    private fun viewModel() = SessionDetailsViewModel(
        sessionId = id.value,
        observeDetails = ObserveSessionDetails(db.sessions, db.notes),
        formats = DisplayFormats(ZoneOffset.UTC, Locale.ENGLISH),
    )

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun missingSessionIsNotFound() = runTest {
        viewModel().uiState.test {
            assertEquals(SessionDetailsUiState.NotFound, expectMostRecentItem())
        }
    }

    @Test
    fun sessionWithoutNotesShowsItsStatus() = runTest {
        db.sessions.create(TestData.newSession(1, title = "Algebra", origin = SessionOrigin.Imported("algebra.m4a")))

        viewModel().uiState.test {
            val state = assertIs<SessionDetailsUiState.Loaded>(expectMostRecentItem())
            assertEquals("Algebra", state.title)
            assertEquals("algebra.m4a", state.importedFrom)
            assertEquals(SessionStatus.Waiting, state.status)
            assertNull(state.notes)
        }
    }

    @Test
    fun notesAreMappedWithTimestamps() = runTest {
        db.sessions.create(TestData.newSession(1, origin = SessionOrigin.Recorded, durationMs = 180_000))
        db.notes.replace(TestData.notes(id, sectionCount = 2, highlightCount = 2))

        viewModel().uiState.test {
            val state = assertIs<SessionDetailsUiState.Loaded>(expectMostRecentItem())
            val notes = state.notes!!
            assertEquals("3:00", state.duration)
            assertEquals(true, state.recorded)
            assertEquals(3, notes.summary.size)
            assertEquals(listOf("Part 1", "Part 2"), notes.sections.map { it.heading })
            assertEquals("1:00", notes.sections[0].end)
            assertEquals("0:30", notes.highlights[1].at)
            assertEquals(TestData.NOTES_ENGINE.value, notes.generatedBy)
        }
    }
}
