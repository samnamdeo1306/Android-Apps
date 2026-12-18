package dev.notesmaker.feature.settings

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/** Where the Settings screen can go. Implemented by `:app` with the back stack (ADR-29). */
interface SettingsNavigator {
    fun back()
}

/**
 * Registers the Settings screen for [key], the route object `:app` owns. A placeholder until
 * engine, model and preference settings land (LLD Section 12, step 7).
 */
fun EntryProviderScope<NavKey>.settingsEntry(key: NavKey, navigator: SettingsNavigator) {
    addEntryProvider(key) {
        SettingsScreen(onBack = navigator::back)
    }
}
