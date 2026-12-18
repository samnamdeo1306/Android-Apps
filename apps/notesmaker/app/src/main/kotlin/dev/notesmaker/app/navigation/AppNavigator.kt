package dev.notesmaker.app.navigation

import androidx.navigation3.runtime.NavKey
import dev.notesmaker.feature.capture.CaptureNavigator
import dev.notesmaker.feature.session.SessionDetailsNavigator
import dev.notesmaker.feature.sessions.SessionsNavigator
import dev.notesmaker.feature.settings.SettingsNavigator

/**
 * Implements every feature's navigator interface on one back stack (ADR-29), so features ask for
 * a destination without knowing which module or route provides it.
 */
internal class AppNavigator(private val backStack: MutableList<NavKey>) :
    CaptureNavigator,
    SessionsNavigator,
    SessionDetailsNavigator,
    SettingsNavigator {

    override fun openSession(id: String) {
        backStack.add(SessionDetails(id))
    }

    override fun openSessions() = navigateTo(Sessions)

    override fun openSettings() = navigateTo(Settings)

    /** Capture is the root, so "new session" from the list goes back to it instead of stacking a second one. */
    override fun openCapture() {
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        if (backStack.lastOrNull() != Capture) backStack.add(Capture)
    }

    override fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    /** Opens a top-level screen once: tapping it again while it is on the stack returns to it. */
    private fun navigateTo(key: NavKey) {
        val existing = backStack.indexOf(key)
        if (existing >= 0) {
            while (backStack.size > existing + 1) backStack.removeAt(backStack.lastIndex)
        } else {
            backStack.add(key)
        }
    }
}
