package dev.notesmaker.feature.sessions

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.notesmaker.core.domain.model.SessionListItem
import dev.notesmaker.core.domain.model.SessionStatus
import dev.notesmaker.core.domain.model.SortOrder
import dev.notesmaker.core.domain.usecase.ObserveSessions
import dev.notesmaker.core.ui.DisplayFormats
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** One row of the list, preformatted so scrolling does no formatting (LLD Section 8.2, NFR-15). */
@Immutable
internal data class SessionRowUi(
    val id: String,
    val title: String,
    val date: String,
    val duration: String?,
    /** Null for a session whose notes are ready; otherwise shown as a status label. */
    val status: SessionStatus?,
)

@Immutable
internal data class SessionsUiState(
    val loading: Boolean = true,
    val items: List<SessionRowUi> = emptyList(),
    val sort: SortOrder = SortOrder.NewestFirst,
) {
    /** FR-54: an empty library shows a hint instead of a blank list. */
    val empty: Boolean get() = !loading && items.isEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class SessionsViewModel @Inject constructor(
    observeSessions: ObserveSessions,
    private val formats: DisplayFormats,
) : ViewModel() {

    // Kept in memory until DataStore lands and SetSortOrder persists it (ADR-36).
    private val sort = MutableStateFlow(SortOrder.NewestFirst)

    val uiState: StateFlow<SessionsUiState> = sort
        .flatMapLatest { order ->
            observeSessions(order).map { items -> SessionsUiState(loading = false, items = items.map { it.toRow(formats) }, sort = order) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionsUiState())

    fun onSortChanged(order: SortOrder) {
        sort.value = order
    }
}

internal fun SessionListItem.toRow(formats: DisplayFormats): SessionRowUi = SessionRowUi(
    id = id.value,
    title = title,
    date = formats.dateTime(createdAtEpochMs),
    duration = durationMs?.let(DisplayFormats::duration),
    status = status.takeUnless { it == SessionStatus.Ready },
)
