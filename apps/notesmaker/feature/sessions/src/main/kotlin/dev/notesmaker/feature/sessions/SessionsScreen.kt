package dev.notesmaker.feature.sessions

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.notesmaker.core.designsystem.theme.NotesMakerTheme
import dev.notesmaker.core.domain.model.SessionStatus
import dev.notesmaker.core.domain.model.SortOrder

@Composable
internal fun SessionsRoute(viewModel: SessionsViewModel, navigator: SessionsNavigator) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SessionsScreen(
        state = state,
        onSortChanged = viewModel::onSortChanged,
        onOpenSession = navigator::openSession,
        onNewSession = navigator::openCapture,
        onBack = navigator::back,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SessionsScreen(
    state: SessionsUiState,
    onSortChanged: (SortOrder) -> Unit,
    onOpenSession: (String) -> Unit,
    onNewSession: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.sessions_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.sessions_back))
                    }
                },
                actions = { SortMenu(selected = state.sort, onSortChanged = onSortChanged) },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            when {
                state.loading -> CircularProgressIndicator(Modifier.padding(32.dp))
                state.empty -> EmptySessions(onNewSession)
                else -> SessionList(state, onOpenSession)
            }
        }
    }
}

@Composable
private fun SortMenu(selected: SortOrder, onSortChanged: (SortOrder) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(ImageVector.vectorResource(R.drawable.ic_sort), contentDescription = stringResource(R.string.sessions_sort))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            SortOrder.entries.forEach { order ->
                DropdownMenuItem(
                    text = { Text(stringResource(order.label)) },
                    onClick = {
                        open = false
                        onSortChanged(order)
                    },
                    trailingIcon = if (order == selected) {
                        { Icon(Icons.Filled.Check, contentDescription = stringResource(R.string.sessions_sort_selected)) }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

@Composable
private fun SessionList(state: SessionsUiState, onOpenSession: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "sort-label") {
            Text(
                stringResource(R.string.sessions_sorted_by, stringResource(state.sort.label)),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(state.items, key = { it.id }) { row -> SessionRow(row, onClick = { onOpenSession(row.id) }) }
    }
}

@Composable
private fun SessionRow(row: SessionRowUi, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(row.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    listOfNotNull(row.date, row.duration).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                row.status?.let { SuggestionChip(onClick = onClick, label = { Text(stringResource(it.label)) }) }
            }
        }
    }
}

@Composable
private fun EmptySessions(onNewSession: () -> Unit) {
    Column(
        modifier = Modifier.widthIn(max = 480.dp).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.sessions_empty_title), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(stringResource(R.string.sessions_empty_body), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Button(onClick = onNewSession) { Text(stringResource(R.string.sessions_empty_action)) }
    }
}

@get:StringRes
private val SortOrder.label: Int
    get() = when (this) {
        SortOrder.NewestFirst -> R.string.sessions_sort_newest
        SortOrder.OldestFirst -> R.string.sessions_sort_oldest
        SortOrder.TitleAscending -> R.string.sessions_sort_title_az
        SortOrder.TitleDescending -> R.string.sessions_sort_title_za
    }

@get:StringRes
private val SessionStatus.label: Int
    get() = when (this) {
        SessionStatus.Recording -> R.string.sessions_status_recording
        SessionStatus.Waiting -> R.string.sessions_status_waiting
        SessionStatus.Processing -> R.string.sessions_status_processing
        SessionStatus.Ready -> R.string.sessions_status_ready
        SessionStatus.Failed -> R.string.sessions_status_failed
        SessionStatus.Cancelled -> R.string.sessions_status_cancelled
    }

@Preview(showBackground = true)
@Composable
private fun SessionsScreenPreview() {
    NotesMakerTheme(dynamicColor = false) {
        SessionsScreen(
            state = SessionsUiState(
                loading = false,
                items = listOf(
                    SessionRowUi("1", "Photosynthesis and light reactions", "12 Dec 2026, 09:30", "48:12", null),
                    SessionRowUi("2", "Algebra: solving linear equations", "10 Dec 2026, 11:00", "41:05", SessionStatus.Processing),
                ),
            ),
            onSortChanged = {},
            onOpenSession = {},
            onNewSession = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptySessionsPreview() {
    NotesMakerTheme(dynamicColor = false) {
        SessionsScreen(SessionsUiState(loading = false), onSortChanged = {}, onOpenSession = {}, onNewSession = {}, onBack = {})
    }
}
