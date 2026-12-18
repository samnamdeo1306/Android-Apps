package dev.notesmaker.feature.session

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.notesmaker.core.domain.model.HighlightKind
import dev.notesmaker.core.domain.model.Notes
import dev.notesmaker.core.domain.model.SessionDetails
import dev.notesmaker.core.domain.model.SessionId
import dev.notesmaker.core.domain.model.SessionOrigin
import dev.notesmaker.core.domain.model.SessionStatus
import dev.notesmaker.core.domain.usecase.ObserveSessionDetails
import dev.notesmaker.core.ui.DisplayFormats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal sealed interface SessionDetailsUiState {
    data object Loading : SessionDetailsUiState

    /** The session was deleted, or the ID in the route is stale. */
    data object NotFound : SessionDetailsUiState

    @Immutable
    data class Loaded(
        val title: String,
        val date: String,
        val duration: String?,
        /** File name for an import, null for a recording. */
        val importedFrom: String?,
        val recorded: Boolean,
        val status: SessionStatus,
        /** Null until processing has produced notes. */
        val notes: NotesUi?,
    ) : SessionDetailsUiState
}

@Immutable
internal data class NotesUi(
    val summary: List<String>,
    val sections: List<SectionUi>,
    val highlights: List<HighlightUi>,
    /** The generator's engine ID, shown as "Notes by ..." (FR-44). */
    val generatedBy: String,
)

@Immutable
internal data class SectionUi(val heading: String, val start: String, val end: String, val points: List<String>)

@Immutable
internal data class HighlightUi(val kind: HighlightKind, val text: String, val at: String)

@HiltViewModel(assistedFactory = SessionDetailsViewModel.Factory::class)
internal class SessionDetailsViewModel @AssistedInject constructor(
    @Assisted sessionId: String,
    observeDetails: ObserveSessionDetails,
    formats: DisplayFormats,
) : ViewModel() {

    val uiState: StateFlow<SessionDetailsUiState> = observeDetails(SessionId(sessionId))
        .map { details -> details?.toUi(formats) ?: SessionDetailsUiState.NotFound }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionDetailsUiState.Loading)

    @AssistedFactory
    interface Factory {
        fun create(sessionId: String): SessionDetailsViewModel
    }
}

internal fun SessionDetails.toUi(formats: DisplayFormats): SessionDetailsUiState.Loaded = SessionDetailsUiState.Loaded(
    title = session.title,
    date = formats.dateTime(session.createdAtEpochMs),
    duration = session.durationMs?.let(DisplayFormats::duration),
    importedFrom = (session.origin as? SessionOrigin.Imported)?.displayName,
    recorded = session.origin == SessionOrigin.Recorded,
    status = session.status,
    notes = notes?.toUi(),
)

private fun Notes.toUi() = NotesUi(
    summary = summary,
    sections = sections.map { SectionUi(it.heading, DisplayFormats.duration(it.startMs), DisplayFormats.duration(it.endMs), it.points) },
    highlights = highlights.map { HighlightUi(it.kind, it.text, DisplayFormats.duration(it.atMs)) },
    generatedBy = provenance.generatorId.value,
)
