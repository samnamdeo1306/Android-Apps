package dev.notesmaker.feature.session

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.notesmaker.core.designsystem.theme.NotesMakerTheme
import dev.notesmaker.core.domain.model.HighlightKind
import dev.notesmaker.core.domain.model.SessionStatus
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionDetailsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private fun loaded(notes: NotesUi?, status: SessionStatus = SessionStatus.Ready) = SessionDetailsUiState.Loaded(
        title = "Photosynthesis",
        date = "12 Dec 2026, 09:30",
        duration = "48:12",
        importedFrom = "biology.m4a",
        recorded = false,
        status = status,
        notes = notes,
    )

    private val notes = NotesUi(
        summary = listOf("Plants turn light into chemical energy."),
        sections = listOf(SectionUi("Light reactions", "0:00", "14:30", listOf("Produce ATP and NADPH"))),
        highlights = listOf(HighlightUi(HighlightKind.Definition, "Photolysis splits water", "6:10")),
        generatedBy = "demo.sample",
    )

    private fun show(state: SessionDetailsUiState) {
        compose.setContent { NotesMakerTheme(dynamicColor = false) { SessionDetailsScreen(state, onBack = {}) } }
    }

    private fun scrollTo(text: String) {
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(text))
    }

    @Test
    fun showsTitleSummarySectionsAndHighlights() {
        show(loaded(notes))

        compose.onNodeWithText("Photosynthesis").assertIsDisplayed()
        compose.onNodeWithText("Imported from biology.m4a").assertIsDisplayed()
        compose.onNodeWithText("Plants turn light into chemical energy.").assertIsDisplayed()
        scrollTo("Light reactions")
        compose.onNodeWithText("0:00 – 14:30").assertIsDisplayed()
        scrollTo("Photolysis splits water")
        compose.onNodeWithText("Definition").assertIsDisplayed()
        scrollTo("Notes by demo.sample")
    }

    @Test
    fun playbackIsAPlaceholder() {
        show(loaded(notes))

        compose.onNodeWithText("Play voice note").assertIsNotEnabled()
    }

    @Test
    fun sessionWithoutNotesExplainsWhy() {
        show(loaded(notes = null, status = SessionStatus.Processing))

        compose.onNodeWithText("Notes will appear here when processing finishes.").assertIsDisplayed()
    }

    @Test
    fun missingSessionSaysSo() {
        show(SessionDetailsUiState.NotFound)

        compose.onNodeWithText("This session no longer exists.").assertIsDisplayed()
    }
}
