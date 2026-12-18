package dev.notesmaker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import dev.notesmaker.app.navigation.NotesMakerNavDisplay
import dev.notesmaker.core.designsystem.theme.NotesMakerTheme

/** The single activity (ADR-09). Every screen is a Navigation 3 entry inside it (ADR-17). */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            NotesMakerTheme {
                NotesMakerNavDisplay()
            }
        }
    }
}
