package dev.notesmaker.feature.sessions

import app.cash.turbine.test
import dev.notesmaker.core.domain.model.SessionListItem
import dev.notesmaker.core.domain.model.SessionStatus
import dev.notesmaker.core.domain.model.SortOrder
import dev.notesmaker.core.domain.testing.FakePersistence
import dev.notesmaker.core.domain.testing.TestData
import dev.notesmaker.core.domain.usecase.ObserveSessions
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
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SessionsViewModelTest {

    private val db = FakePersistence()

    private fun viewModel() = SessionsViewModel(
        ObserveSessions(db.sessions) { Locale.ENGLISH },
        DisplayFormats(ZoneOffset.UTC, Locale.ENGLISH),
    )

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun emptyLibraryIsReportedAsEmpty() = runTest {
        viewModel().uiState.test {
            val state = expectMostRecentItem()
            assertFalse(state.loading)
            assertTrue(state.empty)
        }
    }

    @Test
    fun listsNewestFirstByDefault() = runTest {
        db.sessions.create(TestData.newSession(n = 1, title = "Older"))
        db.sessions.create(TestData.newSession(n = 2, title = "Newer"))

        viewModel().uiState.test {
            val state = expectMostRecentItem()
            assertEquals(SortOrder.NewestFirst, state.sort)
            assertEquals(listOf("Newer", "Older"), state.items.map { it.title })
        }
    }

    @Test
    fun changingTheSortReordersTheList() = runTest {
        db.sessions.create(TestData.newSession(n = 1, title = "Biology"))
        db.sessions.create(TestData.newSession(n = 2, title = "algebra"))
        db.sessions.create(TestData.newSession(n = 3, title = "Chemistry"))
        val vm = viewModel()

        vm.uiState.test {
            expectMostRecentItem()
            vm.onSortChanged(SortOrder.TitleAscending)
            assertEquals(listOf("algebra", "Biology", "Chemistry"), expectMostRecentItem().items.map { it.title })

            vm.onSortChanged(SortOrder.TitleDescending)
            assertEquals(listOf("Chemistry", "Biology", "algebra"), expectMostRecentItem().items.map { it.title })

            vm.onSortChanged(SortOrder.OldestFirst)
            val state = expectMostRecentItem()
            assertEquals(SortOrder.OldestFirst, state.sort)
            assertEquals(listOf("Biology", "algebra", "Chemistry"), state.items.map { it.title })
        }
    }

    @Test
    fun rowsArePreformatted() = runTest {
        db.sessions.create(TestData.newSession(n = 1, durationMs = 3_725_000))

        viewModel().uiState.test {
            val row = expectMostRecentItem().items.single()
            assertEquals(TestData.sessionId(1).value, row.id)
            assertEquals("1:02:05", row.duration)
            assertTrue(row.date.contains("2026"), row.date)
            assertEquals(SessionStatus.Waiting, row.status)
        }
    }

    @Test
    fun readySessionsShowNoStatus() {
        val row = SessionListItem(
            id = TestData.sessionId(1),
            title = "Done",
            createdAtEpochMs = TestData.T0,
            durationMs = 59_000,
            status = SessionStatus.Ready,
            stage = null,
            progress = null,
        ).toRow(DisplayFormats(ZoneOffset.UTC, Locale.ENGLISH))
        assertNull(row.status)
        assertEquals("0:59", row.duration)
    }
}
