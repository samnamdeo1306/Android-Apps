package dev.notesmaker.feature.capture

import dev.notesmaker.core.domain.port.CaptureKind
import dev.notesmaker.core.domain.testing.FakeCaptureProcessor
import dev.notesmaker.core.domain.testing.TestData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CaptureViewModelTest {

    private val processor = FakeCaptureProcessor(progress = listOf(0.2f, 0.6f))
    private val vm by lazy { CaptureViewModel(processor) }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun bothActionsStartEnabled() {
        val state = vm.uiState.value
        assertTrue(state.recordEnabled)
        assertTrue(state.importEnabled)
        assertNull(state.processing)
    }

    @Test
    fun processingDisablesActionsAndReportsProgress() {
        vm.onImport()

        val state = vm.uiState.value
        assertFalse(state.recordEnabled)
        assertFalse(state.importEnabled)
        assertEquals(ProcessingUi(CaptureKind.Import, 0.6f), state.processing)
        assertEquals(ProcessingStep.WritingNotes, state.processing!!.step)
        assertEquals(listOf(CaptureKind.Import), processor.calls)
    }

    @Test
    fun aSecondTapWhileProcessingIsIgnored() {
        vm.onRecord()
        vm.onImport()

        assertEquals(listOf(CaptureKind.Record), processor.calls)
    }

    @Test
    fun completionOpensTheNewSessionOnce() {
        vm.onRecord()
        processor.complete(TestData.sessionId(7))

        val state = vm.uiState.value
        assertNull(state.processing)
        assertTrue(state.recordEnabled)
        assertEquals(TestData.sessionId(7).value, state.openSession)

        vm.onSessionOpened()
        assertNull(vm.uiState.value.openSession)
    }

    @Test
    fun failureReEnablesActionsAndShowsAnError() {
        vm.onRecord()
        processor.fail(IllegalStateException("disk full"))

        val state = vm.uiState.value
        assertTrue(state.failed)
        assertTrue(state.importEnabled)
        assertNull(state.openSession)

        vm.onImport()
        assertFalse(vm.uiState.value.failed)
    }
}
