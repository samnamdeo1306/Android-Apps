package dev.notesmaker.app

import android.app.Application
import android.util.Log
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import dev.notesmaker.app.demo.DemoSeeder
import dev.notesmaker.core.domain.engine.EngineRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class NotesMakerApplication : Application() {

    @Inject
    lateinit var engines: EngineRegistry

    @Inject
    internal lateinit var demoSeeder: Lazy<DemoSeeder>

    /** Work that outlives any screen (HLD 6.2). */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            // Engine IDs are persisted, so a duplicate is a bug to catch on the first debug run (API design Section 5.7).
            engines.verifyUniqueIds()
            // DEMO ONLY (ADR-36): sample sessions for the UI preview. Never runs in release builds.
            appScope.launch {
                val written = demoSeeder.get().seedIfEmpty()
                if (written > 0) Log.i(TAG, "Seeded $written demo sessions")
            }
        }
    }

    private companion object {
        const val TAG = "NotesMaker"
    }
}
