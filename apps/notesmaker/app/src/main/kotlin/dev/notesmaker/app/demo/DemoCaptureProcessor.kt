package dev.notesmaker.app.demo

import dev.notesmaker.core.domain.model.SessionId
import dev.notesmaker.core.domain.port.CaptureKind
import dev.notesmaker.core.domain.port.CaptureProcessor
import dev.notesmaker.core.domain.port.Clock
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DEMO ONLY (ADR-36). Simulates recording or import plus processing: about two seconds of progress,
 * then a finished session built from the next of [DemoLessons.processed]. Imports get a file name
 * so the details screen shows both origins. Replaced by `StartRecording` and `ImportAudio`.
 */
@Singleton
internal class DemoCaptureProcessor @Inject constructor(
    private val writer: DemoSessionWriter,
    private val clock: Clock,
) : CaptureProcessor {
    private val next = AtomicInteger()

    override suspend fun process(kind: CaptureKind, onProgress: (Float) -> Unit): SessionId {
        for (step in 1..STEPS) {
            delay(TOTAL_MS / STEPS)
            onProgress(step.toFloat() / STEPS)
        }
        val template = DemoLessons.processed[next.getAndIncrement() % DemoLessons.processed.size]
        val lesson = when (kind) {
            CaptureKind.Record -> template.copy(importedFrom = null)
            CaptureKind.Import -> template.copy(importedFrom = "${template.title.lowercase().replace(' ', '-')}.m4a")
        }
        return writer.write(lesson, createdAtEpochMs = clock.nowEpochMs())
    }

    private companion object {
        const val STEPS = 20
        const val TOTAL_MS = 2_000L
    }
}
