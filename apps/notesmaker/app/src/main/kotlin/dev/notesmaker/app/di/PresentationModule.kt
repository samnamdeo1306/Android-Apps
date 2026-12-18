package dev.notesmaker.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.notesmaker.app.demo.DemoCaptureProcessor
import dev.notesmaker.core.domain.port.CaptureProcessor
import dev.notesmaker.core.ui.DisplayFormats

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PresentationModule {

    /** DEMO ONLY (ADR-36): the simulated capture. Swapping this binding is the only change the real pipeline needs here. */
    @Binds
    abstract fun captureProcessor(impl: DemoCaptureProcessor): CaptureProcessor

    companion object {
        /** Not a singleton: each ViewModel reads the current zone and locale when it is created. */
        @Provides
        fun displayFormats(): DisplayFormats = DisplayFormats.system()
    }
}
