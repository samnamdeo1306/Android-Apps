package dev.notesmaker.feature.capture

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/** Where the Capture screen can go. Implemented by `:app` with the back stack (ADR-29). */
interface CaptureNavigator {
    fun openSession(id: String)

    fun openSessions()

    fun openSettings()
}

/**
 * Registers the Capture screen, the app's start destination (ADR-09), for [key], the route object
 * `:app` owns. This and [CaptureNavigator] are the module's only public declarations.
 */
fun EntryProviderScope<NavKey>.captureEntry(key: NavKey, navigator: CaptureNavigator) {
    addEntryProvider(key) {
        CaptureRoute(viewModel = hiltViewModel(), navigator = navigator)
    }
}
