package dev.notesmaker.feature.sessions

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.notesmaker.core.designsystem.theme.NotesMakerTheme
import dev.notesmaker.core.domain.model.SessionStatus
import dev.notesmaker.core.domain.model.SortOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
class SessionsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val rows = listOf(
        SessionRowUi("1", "Photosynthesis", "12 Dec 2026, 09:30", "48:12", null),
        SessionRowUi("2", "Algebra", "10 Dec 2026, 11:00", null, SessionStatus.Processing),
    )

    private val sorts = mutableListOf<SortOrder>()
    private val opened = mutableListOf<String>()
    private var newSessions = 0

    private fun show(state: SessionsUiState) {
        compose.setContent {
            NotesMakerTheme(dynamicColor = false) {
                SessionsScreen(
                    state = state,
                    onSortChanged = { sorts += it },
                    onOpenSession = { opened += it },
                    onNewSession = { newSessions++ },
                    onBack = {},
                )
            }
        }
    }

    @Test
    fun showsRowsWithDetailsAndStatus() {
        show(SessionsUiState(loading = false, items = rows))

        compose.onNodeWithText("Photosynthesis").assertIsDisplayed()
        compose.onNodeWithText("12 Dec 2026, 09:30 · 48:12").assertIsDisplayed()
        compose.onNodeWithText("Processing").assertIsDisplayed()
        compose.onNodeWithText("Sorted by Date, newest first").assertIsDisplayed()
    }

    @Test
    fun tappingARowOpensIt() {
        show(SessionsUiState(loading = false, items = rows))

        compose.onNodeWithText("Algebra").performClick()

        assertEquals(listOf("2"), opened)
    }

    @Test
    fun sortMenuOffersEveryOrder() {
        show(SessionsUiState(loading = false, items = rows))

        compose.onNodeWithContentDescription("Sort sessions").performClick()
        compose.onNodeWithText("Date, oldest first").assertIsDisplayed()
        compose.onNodeWithText("Title, Z to A").assertIsDisplayed()
        compose.onNodeWithText("Title, A to Z").performClick()

        assertEquals(listOf(SortOrder.TitleAscending), sorts)
    }

    @Test
    fun emptyLibraryOffersANewSession() {
        show(SessionsUiState(loading = false))

        compose.onNodeWithText("No sessions yet").assertIsDisplayed()
        compose.onNodeWithText("New session").performClick()

        assertEquals(1, newSessions)
    }
}
