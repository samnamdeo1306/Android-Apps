package dev.notesmaker.core.domain.usecase

import dev.notesmaker.core.domain.model.SessionListItem
import dev.notesmaker.core.domain.model.SortOrder
import dev.notesmaker.core.domain.port.SessionRepository
import dev.notesmaker.core.domain.session.TitleCollator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale
import javax.inject.Inject

/**
 * The sessions list in the requested order (FR-50 to FR-52, ADR-18). Date orders use the creation
 * time; title orders use [TitleCollator] for the current locale, with ties broken newest first.
 *
 * The sort order is a parameter for now: until DataStore lands, the Sessions screen keeps it, and
 * `SetSortOrder` will persist it through `PreferencesRepository` later (ADR-36).
 */
public class ObserveSessions(
    private val sessions: SessionRepository,
    private val locale: () -> Locale,
) {
    @Inject
    public constructor(sessions: SessionRepository) : this(sessions, Locale::getDefault)

    public operator fun invoke(order: SortOrder): Flow<List<SessionListItem>> =
        sessions.observeAll().map { items -> items.sortedWith(comparator(order)) }

    private fun comparator(order: SortOrder): Comparator<SessionListItem> {
        val newestFirst = compareByDescending<SessionListItem> { it.createdAtEpochMs }
        return when (order) {
            SortOrder.NewestFirst -> newestFirst
            SortOrder.OldestFirst -> compareBy { it.createdAtEpochMs }
            SortOrder.TitleAscending -> byTitle(TitleCollator(locale())).then(newestFirst)
            SortOrder.TitleDescending -> byTitle(TitleCollator(locale()).reversed()).then(newestFirst)
        }
    }

    private fun byTitle(collator: Comparator<String>): Comparator<SessionListItem> =
        Comparator { a, b -> collator.compare(a.title, b.title) }
}
