package dev.notesmaker.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals

class AppNavigatorTest {

    private val backStack = mutableListOf<NavKey>(Capture)
    private val navigator = AppNavigator(backStack)

    @Test
    fun openingASessionPushesItsDetails() {
        navigator.openSessions()
        navigator.openSession("abc")

        assertEquals(listOf(Capture, Sessions, SessionDetails("abc")), backStack)
    }

    @Test
    fun backStopsAtTheStartDestination() {
        navigator.openSettings()
        navigator.back()
        navigator.back()

        assertEquals(listOf<NavKey>(Capture), backStack)
    }

    @Test
    fun aTopLevelScreenIsNeverStackedTwice() {
        navigator.openSessions()
        navigator.openSession("abc")
        navigator.openSessions()

        assertEquals(listOf(Capture, Sessions), backStack)
    }

    @Test
    fun newSessionReturnsToCapture() {
        navigator.openSessions()
        navigator.openSession("abc")
        navigator.openCapture()

        assertEquals(listOf<NavKey>(Capture), backStack)
    }
}
