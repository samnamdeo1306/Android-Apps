package dev.notesmaker.core.domain.usecase

import dev.notesmaker.core.domain.model.SortOrder
import dev.notesmaker.core.domain.testing.FakePersistence
import dev.notesmaker.core.domain.testing.TestData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveSessionsTest {

    private val db = FakePersistence()
    private val observe = ObserveSessions(db.sessions) { Locale.ENGLISH }

    private suspend fun seed(vararg titles: String) {
        titles.forEachIndexed { i, title -> db.sessions.create(TestData.newSession(n = i + 1, title = title)) }
    }

    private suspend fun titles(order: SortOrder) = observe(order).first().map { it.title }

    @Test
    fun dateOrdersUseCreationTime() = runTest {
        seed("First", "Second", "Third")

        assertEquals(listOf("Third", "Second", "First"), titles(SortOrder.NewestFirst))
        assertEquals(listOf("First", "Second", "Third"), titles(SortOrder.OldestFirst))
    }

    @Test
    fun titleOrdersIgnoreCase() = runTest {
        seed("biology", "Algebra", "chemistry")

        assertEquals(listOf("Algebra", "biology", "chemistry"), titles(SortOrder.TitleAscending))
        assertEquals(listOf("chemistry", "biology", "Algebra"), titles(SortOrder.TitleDescending))
    }

    @Test
    fun equalTitlesAreNewestFirst() = runTest {
        seed("Algebra", "Algebra", "Biology")

        val ids = observe(SortOrder.TitleAscending).first().map { it.id }
        assertEquals(listOf(TestData.sessionId(2), TestData.sessionId(1), TestData.sessionId(3)), ids)
    }

    @Test
    fun followsRepositoryChanges() = runTest {
        seed("Algebra")
        db.sessions.create(TestData.newSession(n = 9, title = "Zoology"))

        assertEquals(listOf("Algebra", "Zoology"), titles(SortOrder.TitleAscending))
    }
}
