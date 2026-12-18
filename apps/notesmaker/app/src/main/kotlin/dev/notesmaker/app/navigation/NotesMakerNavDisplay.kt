package dev.notesmaker.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dev.notesmaker.feature.capture.captureEntry
import dev.notesmaker.feature.session.sessionDetailsEntry
import dev.notesmaker.feature.sessions.sessionsEntry
import dev.notesmaker.feature.settings.settingsEntry

/**
 * The app's navigation (ADR-17, LLD Section 8.4): one back stack starting at Capture, and one entry
 * per route, each contributed by its feature module. Every entry gets its own saveable state and
 * ViewModelStore, so a screen's ViewModel is cleared when its entry leaves the stack.
 *
 * The adaptive list-detail layout for wide windows arrives with the tablet work; on compact windows
 * the same keys stack as they do now.
 */
@Composable
internal fun NotesMakerNavDisplay(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(Capture)
    val navigator = remember(backStack) { AppNavigator(backStack) }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = navigator::back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            captureEntry(Capture, navigator)
            sessionsEntry(Sessions, navigator)
            sessionDetailsEntry(SessionDetails::class, sessionId = { it.id }, navigator = navigator)
            settingsEntry(Settings, navigator)
        },
    )
}
