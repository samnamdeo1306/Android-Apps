package dev.notesmaker.app.demo

import dev.notesmaker.core.domain.port.Clock
import dev.notesmaker.core.domain.port.SessionRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * DEMO ONLY (ADR-36). Fills an empty database with [DemoLessons.seeded] so the Sessions list has
 * something to sort on the first launch. Runs on debug builds only (see `NotesMakerApplication`),
 * and does nothing once any session exists, so it never touches real data.
 */
internal class DemoSeeder @Inject constructor(
    private val sessions: SessionRepository,
    private val writer: DemoSessionWriter,
    private val clock: Clock,
) {
    /** Returns how many sessions were written. */
    suspend fun seedIfEmpty(): Int {
        if (sessions.observeAll().first().isNotEmpty()) return 0
        val now = clock.nowEpochMs()
        DemoLessons.seeded.forEachIndexed { i, lesson ->
            // One lesson a day, ending yesterday, at irregular times so date and title orders differ.
            writer.write(lesson, createdAtEpochMs = now - (i + 1) * DAY - i * 37 * MINUTE)
        }
        return DemoLessons.seeded.size
    }

    private companion object {
        const val MINUTE = 60_000L
        const val DAY = 24 * 60 * MINUTE
    }
}
