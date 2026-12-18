package dev.notesmaker.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/*
 * Route keys (API design Section 9, rule 4). They live in :app so feature modules never see each
 * other's routes; each feature receives its key through its entry builder. Keys are @Serializable,
 * so the back stack survives configuration changes and process death.
 */

@Serializable
data object Capture : NavKey

@Serializable
data object Sessions : NavKey

@Serializable
data class SessionDetails(val id: String) : NavKey

@Serializable
data object Settings : NavKey
