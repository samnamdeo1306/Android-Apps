package dev.notesmaker.feature.sessions

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/** Where the Sessions screen can go. Implemented by `:app` with the back stack (ADR-29). */
interface SessionsNavigator {
    fun openSession(id: String)

    fun openCapture()

    fun back()
}

/**
 * Registers the Sessions screen for [key], the route object `:app` owns (API design Section 9).
 * This and [SessionsNavigator] are the module's only public declarations.
 */
fun EntryProviderScope<NavKey>.sessionsEntry(key: NavKey, navigator: SessionsNavigator) {
    addEntryProvider(key) {
        SessionsRoute(viewModel = hiltViewModel(), navigator = navigator)
    }
}
