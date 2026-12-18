package dev.notesmaker.feature.session

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlin.reflect.KClass

/** Where the Session details screen can go. Implemented by `:app` with the back stack (ADR-29). */
interface SessionDetailsNavigator {
    fun back()
}

/**
 * Registers the Session details screen for route keys of [keyClass], which `:app` owns;
 * [sessionId] reads the session ID out of a key (API design Section 9). This and
 * [SessionDetailsNavigator] are the module's only public declarations.
 */
fun <K : NavKey> EntryProviderScope<NavKey>.sessionDetailsEntry(
    keyClass: KClass<K>,
    sessionId: (K) -> String,
    navigator: SessionDetailsNavigator,
) {
    addEntryProvider(keyClass) { key ->
        val id = sessionId(key)
        SessionDetailsRoute(
            viewModel = hiltViewModel<SessionDetailsViewModel, SessionDetailsViewModel.Factory>(
                creationCallback = { factory -> factory.create(id) },
            ),
            navigator = navigator,
        )
    }
}
