package dev.notesmaker.feature.capture

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.notesmaker.core.domain.port.CaptureKind
import dev.notesmaker.core.domain.port.CaptureProcessor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** What the Capture screen shows. Grows with recording permissions and import progress (LLD Section 8.1). */
@Immutable
internal data class CaptureUiState(
    val recordEnabled: Boolean,
    val importEnabled: Boolean,
    /** Non-null while a capture is being processed. */
    val processing: ProcessingUi? = null,
    /** Set once processing fails; cleared by the next action. */
    val failed: Boolean = false,
    /** One-off effect (HLD 7.1): the session to open, acknowledged by [CaptureViewModel.onSessionOpened]. */
    val openSession: String? = null,
)

@Immutable
internal data class ProcessingUi(val kind: CaptureKind, val progress: Float) {
    val step: ProcessingStep
        get() = when {
            progress < 0.4f -> ProcessingStep.Transcribing
            progress < 0.85f -> ProcessingStep.WritingNotes
            else -> ProcessingStep.Saving
        }
}

internal enum class ProcessingStep { Transcribing, WritingNotes, Saving }

/**
 * Runs a capture through [CaptureProcessor]. In the UI demo that is a simulated pipeline that
 * writes a sample session (ADR-36); the screen does not know the difference.
 */
@HiltViewModel
internal class CaptureViewModel @Inject constructor(private val processor: CaptureProcessor) : ViewModel() {

    private val state = MutableStateFlow(CaptureUiState(recordEnabled = true, importEnabled = true))
    val uiState: StateFlow<CaptureUiState> = state.asStateFlow()

    fun onRecord() = start(CaptureKind.Record)

    fun onImport() = start(CaptureKind.Import)

    fun onSessionOpened() = state.update { it.copy(openSession = null) }

    private fun start(kind: CaptureKind) {
        if (state.value.processing != null) return
        state.update { it.copy(recordEnabled = false, importEnabled = false, processing = ProcessingUi(kind, 0f), failed = false) }
        viewModelScope.launch {
            val opened = try {
                processor.process(kind) { progress ->
                    state.update { s -> s.copy(processing = s.processing?.copy(progress = progress.coerceIn(0f, 1f))) }
                }.value
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // The demo processor has no typed failures; ImportAudio will return an Outcome instead (ADR-20).
                null
            }
            state.update {
                it.copy(recordEnabled = true, importEnabled = true, processing = null, failed = opened == null, openSession = opened)
            }
        }
    }
}
