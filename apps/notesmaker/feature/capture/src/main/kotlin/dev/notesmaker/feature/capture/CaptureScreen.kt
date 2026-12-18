package dev.notesmaker.feature.capture

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.notesmaker.core.designsystem.component.ActionCard
import dev.notesmaker.core.designsystem.theme.NotesMakerTheme
import dev.notesmaker.core.domain.port.CaptureKind

@Composable
internal fun CaptureRoute(viewModel: CaptureViewModel, navigator: CaptureNavigator) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.openSession) {
        state.openSession?.let { id ->
            viewModel.onSessionOpened()
            navigator.openSession(id)
        }
    }
    CaptureScreen(
        state = state,
        onRecord = viewModel::onRecord,
        onImport = viewModel::onImport,
        onOpenSessions = navigator::openSessions,
        onOpenSettings = navigator::openSettings,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CaptureScreen(
    state: CaptureUiState,
    onRecord: () -> Unit,
    onImport: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSessions: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.capture_title)) },
                actions = {
                    IconButton(onClick = onOpenSessions) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = stringResource(R.string.capture_open_sessions))
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.capture_open_settings))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(modifier = Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.capture_intro), style = MaterialTheme.typography.bodyLarge)
                ActionCard(
                    title = stringResource(R.string.capture_record_title),
                    description = stringResource(R.string.capture_record_description),
                    icon = ImageVector.vectorResource(R.drawable.ic_capture_mic),
                    onClick = onRecord,
                    enabled = state.recordEnabled,
                )
                ActionCard(
                    title = stringResource(R.string.capture_import_title),
                    description = stringResource(R.string.capture_import_description),
                    icon = ImageVector.vectorResource(R.drawable.ic_capture_audio_file),
                    onClick = onImport,
                    enabled = state.importEnabled,
                )
                state.processing?.let { ProcessingCard(it) }
                if (state.failed) {
                    Text(
                        stringResource(R.string.capture_failed),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                Text(
                    stringResource(R.string.capture_demo_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ProcessingCard(processing: ProcessingUi) {
    val source = when (processing.kind) {
        CaptureKind.Record -> R.string.capture_processing_record
        CaptureKind.Import -> R.string.capture_processing_import
    }
    val step = when (processing.step) {
        ProcessingStep.Transcribing -> R.string.capture_step_transcribing
        ProcessingStep.WritingNotes -> R.string.capture_step_writing_notes
        ProcessingStep.Saving -> R.string.capture_step_saving
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(source), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(step), style = MaterialTheme.typography.bodyMedium)
            LinearProgressIndicator(progress = { processing.progress }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CaptureScreenPreview() {
    NotesMakerTheme(dynamicColor = false) {
        CaptureScreen(CaptureUiState(recordEnabled = true, importEnabled = true), onRecord = {}, onImport = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun CaptureProcessingPreview() {
    NotesMakerTheme(dynamicColor = false) {
        CaptureScreen(
            CaptureUiState(recordEnabled = false, importEnabled = false, processing = ProcessingUi(CaptureKind.Import, 0.55f)),
            onRecord = {},
            onImport = {},
        )
    }
}
