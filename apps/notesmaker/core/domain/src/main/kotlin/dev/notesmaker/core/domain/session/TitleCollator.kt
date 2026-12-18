package dev.notesmaker.core.domain.session

import java.text.Collator
import java.util.Locale

/**
 * Compares session titles the way a reader of [locale] expects (ADR-18, FR-51): case is ignored,
 * accents still count ("cote" < "côte"), and letters follow the locale's alphabet. A wrapper over
 * `java.text.Collator`, which is plain JVM, so the sort is tested without a device.
 *
 * A `Collator` is not thread-safe, so comparisons are synchronized. Create a new instance when the
 * locale changes; `ObserveSessions` does that for every sort.
 */
public class TitleCollator(locale: Locale) : Comparator<String> {
    private val collator: Collator = Collator.getInstance(locale).apply { strength = Collator.SECONDARY }

    override fun compare(a: String, b: String): Int = synchronized(collator) { collator.compare(a, b) }
}
