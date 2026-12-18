package dev.notesmaker.app.demo

import dev.notesmaker.core.domain.model.EngineId
import dev.notesmaker.core.domain.model.Highlight
import dev.notesmaker.core.domain.model.LanguageTag
import dev.notesmaker.core.domain.model.NewSession
import dev.notesmaker.core.domain.model.NoteSection
import dev.notesmaker.core.domain.model.Notes
import dev.notesmaker.core.domain.model.NotesProvenance
import dev.notesmaker.core.domain.model.SessionId
import dev.notesmaker.core.domain.model.SessionOrigin
import dev.notesmaker.core.domain.model.SessionStatus
import dev.notesmaker.core.domain.model.TitleSource
import dev.notesmaker.core.domain.pipeline.PipelineTrigger
import dev.notesmaker.core.domain.port.IdGenerator
import dev.notesmaker.core.domain.port.NotesRepository
import dev.notesmaker.core.domain.port.SessionRepository
import dev.notesmaker.core.domain.port.StatusChange
import javax.inject.Inject

/**
 * DEMO ONLY (ADR-36). Writes a [DemoLesson] into the real database as a finished session, walking
 * the same status transitions the processing worker will use (ADR-22): Waiting, Processing, Ready.
 * The session has no audio file, which the details screen already handles.
 */
internal class DemoSessionWriter @Inject constructor(
    private val sessions: SessionRepository,
    private val notes: NotesRepository,
    private val ids: IdGenerator,
) {
    suspend fun write(lesson: DemoLesson, createdAtEpochMs: Long): SessionId {
        val id = ids.newSessionId()
        sessions.create(
            NewSession(
                id = id,
                title = lesson.title,
                titleSource = TitleSource.Generated,
                createdAtEpochMs = createdAtEpochMs,
                origin = lesson.importedFrom?.let { SessionOrigin.Imported(it) } ?: SessionOrigin.Recorded,
                language = ENGLISH,
                status = SessionStatus.Waiting,
                durationMs = lesson.durationMs,
                queuedAtEpochMs = createdAtEpochMs,
                trigger = PipelineTrigger.Initial,
            ),
        )
        check(sessions.transition(id, setOf(SessionStatus.Waiting), StatusChange.Start)) { "Demo session $id did not start" }
        notes.replace(lesson.toNotes(id, createdAtEpochMs))
        check(sessions.transition(id, setOf(SessionStatus.Processing), StatusChange.Complete)) { "Demo session $id did not complete" }
        return id
    }

    private fun DemoLesson.toNotes(id: SessionId, generatedAt: Long) = Notes(
        sessionId = id,
        title = title,
        summary = summary,
        sections = sections.map { NoteSection(it.heading, it.startMin * MINUTE, it.endMin * MINUTE, it.points) },
        highlights = highlights.map { Highlight(it.kind, it.text, it.atMin * MINUTE) },
        provenance = NotesProvenance(
            generatorId = DEMO_GENERATOR,
            modelId = null,
            promptVersion = null,
            transcriptRevision = 0,
            generatedAtEpochMs = generatedAt,
        ),
    )

    private companion object {
        const val MINUTE = 60_000L
        val ENGLISH = LanguageTag("en")

        /** Shown as "Notes by demo.sample" so sample notes are never mistaken for generated ones. */
        val DEMO_GENERATOR = EngineId("demo.sample")
    }
}
