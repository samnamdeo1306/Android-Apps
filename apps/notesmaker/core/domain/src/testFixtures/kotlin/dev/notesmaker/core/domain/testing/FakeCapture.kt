package dev.notesmaker.core.domain.testing

import dev.notesmaker.core.domain.model.SessionId
import dev.notesmaker.core.domain.port.CaptureKind
import dev.notesmaker.core.domain.port.CaptureProcessor
import kotlinx.coroutines.CompletableDeferred
import java.util.concurrent.CopyOnWriteArrayList

/**
 * A [CaptureProcessor] the test drives: each call reports its progress values, then suspends until
 * the test calls [complete] (or returns at once when [autoComplete] is set).
 */
public class FakeCaptureProcessor(
    private val progress: List<Float> = listOf(0.5f),
    private val autoComplete: SessionId? = null,
) : CaptureProcessor {
    public val calls: MutableList<CaptureKind> = CopyOnWriteArrayList()
    private var pending = CompletableDeferred<SessionId>()

    override suspend fun process(kind: CaptureKind, onProgress: (Float) -> Unit): SessionId {
        calls += kind
        progress.forEach(onProgress)
        if (autoComplete != null) return autoComplete
        try {
            return pending.await()
        } finally {
            pending = CompletableDeferred()
        }
    }

    /** Finishes the call in progress with [id]. */
    public fun complete(id: SessionId) {
        pending.complete(id)
    }

    /** Fails the call in progress with [error]. */
    public fun fail(error: Throwable) {
        pending.completeExceptionally(error)
    }
}
