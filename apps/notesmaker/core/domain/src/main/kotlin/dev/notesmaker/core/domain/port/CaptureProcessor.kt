package dev.notesmaker.core.domain.port

import dev.notesmaker.core.domain.model.SessionId

/**
 * Turns a capture action on the Capture screen into a processed session. **Port**, temporary (ADR-36).
 *
 * For the UI demo, `:app` binds a demo implementation that waits briefly and writes a sample
 * session with notes. When recording and import land (LLD Section 12, steps 5 and 6), the Capture
 * screen moves to `StartRecording` and `ImportAudio` and this port is removed.
 */
public interface CaptureProcessor {
    /**
     * Runs the whole capture-to-notes flow for [kind] and returns the new session's ID.
     * [onProgress] receives values in 0..1 as the work advances.
     */
    public suspend fun process(kind: CaptureKind, onProgress: (Float) -> Unit): SessionId
}

public enum class CaptureKind { Record, Import }
