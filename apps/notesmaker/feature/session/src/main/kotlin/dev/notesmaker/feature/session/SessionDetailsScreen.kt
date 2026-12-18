package dev.notesmaker.feature.session

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.notesmaker.core.designsystem.theme.NotesMakerTheme
import dev.notesmaker.core.domain.model.HighlightKind
import dev.notesmaker.core.domain.model.SessionStatus

@Composable
internal fun SessionDetailsRoute(viewModel: SessionDetailsViewModel, navigator: SessionDetailsNavigator) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SessionDetailsScreen(state = state, onBack = navigator::back)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SessionDetailsScreen(state: SessionDetailsUiState, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.session_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.session_back))
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            when (state) {
                SessionDetailsUiState.Loading -> CircularProgressIndicator(Modifier.padding(32.dp))
                SessionDetailsUiState.NotFound -> Text(
                    stringResource(R.string.session_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(32.dp),
                )
                is SessionDetailsUiState.Loaded -> SessionContent(state)
            }
        }
    }
}

@Composable
private fun SessionContent(state: SessionDetailsUiState.Loaded) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") { Header(state) }
        item(key = "player") { VoiceNotePlaceholder() }
        val notes = state.notes
        if (notes == null) {
            item(key = "pending") { NotesPending(state.status) }
        } else {
            item(key = "summary") { Summary(notes.summary) }
            sections(notes.sections)
            highlights(notes.highlights)
            item(key = "provenance") {
                Text(
                    stringResource(R.string.session_notes_by, notes.generatedBy),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun Header(state: SessionDetailsUiState.Loaded) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(state.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        Text(
            listOfNotNull(state.date, state.duration).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val source = when {
            state.recorded -> stringResource(R.string.session_origin_recorded)
            state.importedFrom != null -> stringResource(R.string.session_origin_imported, state.importedFrom)
            else -> stringResource(R.string.session_origin_imported_unnamed)
        }
        Text(source, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Playback arrives with Media3 (LLD Section 12, step 7); until then the control is shown disabled. */
@Composable
private fun VoiceNotePlaceholder() {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalButton(onClick = {}, enabled = false) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Text(stringResource(R.string.session_play), modifier = Modifier.padding(start = 8.dp))
            }
            Text(
                stringResource(R.string.session_play_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NotesPending(status: SessionStatus) {
    val text = when (status) {
        SessionStatus.Failed, SessionStatus.Cancelled -> R.string.session_notes_failed
        else -> R.string.session_notes_pending
    }
    Card(Modifier.fillMaxWidth()) {
        Text(stringResource(text), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp))
    }
}

@Composable
private fun Summary(summary: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(R.string.session_summary)
            summary.forEach { Bullet(it) }
        }
    }
}

private fun LazyListScope.sections(sections: List<SectionUi>) {
    if (sections.isEmpty()) return
    item(key = "sections-title") { SectionTitle(R.string.session_sections, Modifier.padding(top = 8.dp)) }
    itemsIndexed(sections, key = { i, _ -> "section-$i" }) { _, section ->
        ElevatedSection(section)
    }
}

@Composable
private fun ElevatedSection(section: SectionUi) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(section.heading, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            Text(
                stringResource(R.string.session_section_range, section.start, section.end),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            section.points.forEach { Bullet(it) }
        }
    }
}

private fun LazyListScope.highlights(highlights: List<HighlightUi>) {
    if (highlights.isEmpty()) return
    item(key = "highlights-title") { SectionTitle(R.string.session_highlights, Modifier.padding(top = 8.dp)) }
    itemsIndexed(highlights, key = { i, _ -> "highlight-$i" }) { _, highlight ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            SuggestionChip(onClick = {}, enabled = false, label = { Text(stringResource(highlight.kind.label)) })
            Column(Modifier.weight(1f)) {
                Text(highlight.text, style = MaterialTheme.typography.bodyLarge)
                Text(highlight.at, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SectionTitle(@StringRes text: Int, modifier: Modifier = Modifier) {
    Text(stringResource(text), style = MaterialTheme.typography.titleLarge, modifier = modifier.semantics { heading() })
}

@Composable
private fun Bullet(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("•", style = MaterialTheme.typography.bodyLarge)
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@get:StringRes
private val HighlightKind.label: Int
    get() = when (this) {
        HighlightKind.KeyPoint -> R.string.session_highlight_key_point
        HighlightKind.Definition -> R.string.session_highlight_definition
        HighlightKind.Formula -> R.string.session_highlight_formula
        HighlightKind.Date -> R.string.session_highlight_date
        HighlightKind.Instruction -> R.string.session_highlight_instruction
    }

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun SessionDetailsPreview() {
    NotesMakerTheme(dynamicColor = false) {
        SessionDetailsScreen(
            state = SessionDetailsUiState.Loaded(
                title = "Photosynthesis and light reactions",
                date = "12 Dec 2026, 09:30",
                duration = "48:12",
                importedFrom = null,
                recorded = true,
                status = SessionStatus.Ready,
                notes = NotesUi(
                    summary = listOf("Plants turn light into chemical energy.", "Chlorophyll absorbs red and blue light."),
                    sections = listOf(SectionUi("Light reactions", "0:00", "14:30", listOf("Happen in the thylakoids", "Produce ATP and NADPH"))),
                    highlights = listOf(HighlightUi(HighlightKind.Definition, "Photolysis: splitting water with light", "6:10")),
                    generatedBy = "demo.notes",
                ),
            ),
            onBack = {},
        )
    }
}
