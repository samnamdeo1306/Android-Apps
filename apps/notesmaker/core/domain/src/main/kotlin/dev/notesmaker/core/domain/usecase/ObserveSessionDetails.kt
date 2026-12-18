package dev.notesmaker.core.domain.usecase

import dev.notesmaker.core.domain.model.SessionDetails
import dev.notesmaker.core.domain.model.SessionId
import dev.notesmaker.core.domain.port.NotesRepository
import dev.notesmaker.core.domain.port.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

/**
 * A session and its notes, updated as either changes (API design Section 8). Emits null when the
 * session does not exist, for example after it was deleted. The transcript joins this flow when
 * the Transcript tab lands.
 */
public class ObserveSessionDetails @Inject constructor(
    private val sessions: SessionRepository,
    private val notes: NotesRepository,
) {
    public operator fun invoke(id: SessionId): Flow<SessionDetails?> =
        combine(sessions.observe(id), notes.observe(id)) { session, notes ->
            session?.let { SessionDetails(it, notes) }
        }.distinctUntilChanged()
}
