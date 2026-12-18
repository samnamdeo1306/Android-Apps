plugins {
    alias(libs.plugins.notesmaker.android.library)
    alias(libs.plugins.notesmaker.android.compose)
}

// Theme and shared composables. Depends on Compose only (HLD Section 4.1).
dependencies {
    api(libs.compose.material3)
    // api: feature screens use the core icon set (back, list, settings) through the design system.
    api(libs.compose.material.icons)
}
