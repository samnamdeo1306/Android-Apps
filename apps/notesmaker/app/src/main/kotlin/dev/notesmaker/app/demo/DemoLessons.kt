package dev.notesmaker.app.demo

import dev.notesmaker.core.domain.model.HighlightKind

/*
 * DEMO ONLY (ADR-36). Hand-written sample lessons for the UI preview build. They stand in for
 * transcription and note generation until the real pipeline lands (LLD Section 12, step 5), and
 * are deleted with the rest of this package then.
 */

internal data class DemoLesson(
    val title: String,
    val durationMs: Long,
    val summary: List<String>,
    val sections: List<DemoSection>,
    val highlights: List<DemoHighlight>,
    /** File name shown for an import; null means the lesson was recorded. */
    val importedFrom: String? = null,
)

internal data class DemoSection(val heading: String, val startMin: Int, val endMin: Int, val points: List<String>)

internal data class DemoHighlight(val kind: HighlightKind, val text: String, val atMin: Int)

internal object DemoLessons {

    /** Written to an empty database on the first debug launch. */
    val seeded: List<DemoLesson> = listOf(
        DemoLesson(
            title = "Photosynthesis and the light reactions",
            durationMs = 48 * 60_000L + 12_000,
            summary = listOf(
                "Photosynthesis turns light energy into chemical energy stored in glucose.",
                "The light reactions in the thylakoids make ATP and NADPH and release oxygen.",
                "The Calvin cycle in the stroma uses ATP and NADPH to fix carbon dioxide.",
            ),
            sections = listOf(
                DemoSection("Why plants need light", 0, 9, listOf("Autotrophs make their own food", "Overall equation: 6CO2 + 6H2O → C6H12O6 + 6O2")),
                DemoSection("Light-dependent reactions", 9, 27, listOf("Chlorophyll absorbs red and blue light", "Water is split, releasing oxygen", "Electron transport chain builds ATP")),
                DemoSection("The Calvin cycle", 27, 44, listOf("RuBisCO fixes CO2 to RuBP", "G3P leaves the cycle to build glucose")),
                DemoSection("Review and homework", 44, 48, listOf("Label the chloroplast diagram", "Read pages 112 to 118")),
            ),
            highlights = listOf(
                DemoHighlight(HighlightKind.Formula, "6CO2 + 6H2O + light → C6H12O6 + 6O2", 5),
                DemoHighlight(HighlightKind.Definition, "Photolysis: splitting water molecules using light energy", 14),
                DemoHighlight(HighlightKind.KeyPoint, "The oxygen we breathe comes from water, not from CO2", 16),
                DemoHighlight(HighlightKind.Instruction, "Chloroplast diagram due next Monday", 46),
            ),
        ),
        DemoLesson(
            title = "Linear equations in one variable",
            durationMs = 41 * 60_000L + 5_000,
            summary = listOf(
                "A linear equation keeps its balance when the same operation is applied to both sides.",
                "Isolate the variable by undoing addition first, then multiplication.",
                "Always check a solution by substituting it back.",
            ),
            sections = listOf(
                DemoSection("Balancing both sides", 0, 12, listOf("The equals sign is a balance", "Inverse operations undo each other")),
                DemoSection("Two-step equations", 12, 28, listOf("Example: 3x + 5 = 20 gives x = 5", "Undo + and − before × and ÷")),
                DemoSection("Variables on both sides", 28, 41, listOf("Collect x terms on one side", "Example: 5x − 3 = 2x + 9 gives x = 4")),
            ),
            highlights = listOf(
                DemoHighlight(HighlightKind.KeyPoint, "Whatever you do to one side, do to the other", 3),
                DemoHighlight(HighlightKind.Formula, "ax + b = c  ⇒  x = (c − b) / a", 20),
                DemoHighlight(HighlightKind.Instruction, "Worksheet 4, questions 1 to 12", 39),
            ),
            importedFrom = "algebra-period-3.m4a",
        ),
        DemoLesson(
            title = "Causes of the First World War",
            durationMs = 52 * 60_000L + 40_000,
            summary = listOf(
                "Historians group the long-term causes as militarism, alliances, imperialism and nationalism.",
                "The assassination of Archduke Franz Ferdinand in June 1914 was the short-term trigger.",
                "The alliance system turned a regional crisis into a European war within weeks.",
            ),
            sections = listOf(
                DemoSection("Long-term tensions", 0, 20, listOf("Arms race between Britain and Germany", "Competition for colonies")),
                DemoSection("The alliance system", 20, 34, listOf("Triple Alliance and Triple Entente", "Mobilisation timetables left little room for diplomacy")),
                DemoSection("The July Crisis", 34, 50, listOf("Austria-Hungary's ultimatum to Serbia", "Declarations of war in early August")),
            ),
            highlights = listOf(
                DemoHighlight(HighlightKind.Date, "28 June 1914: assassination in Sarajevo", 35),
                DemoHighlight(HighlightKind.Definition, "Militarism: the belief that a country should keep a strong military ready to use", 6),
                DemoHighlight(HighlightKind.KeyPoint, "No single cause; the causes reinforced each other", 49),
            ),
        ),
        DemoLesson(
            title = "Introduction to Newton's laws of motion",
            durationMs = 37 * 60_000L + 20_000,
            summary = listOf(
                "An object keeps its state of motion unless a net force acts on it.",
                "Net force equals mass times acceleration.",
                "Forces come in equal and opposite pairs acting on different objects.",
            ),
            sections = listOf(
                DemoSection("First law: inertia", 0, 11, listOf("Seat belts and sudden stops", "Mass measures inertia")),
                DemoSection("Second law: F = ma", 11, 26, listOf("Units: newtons, kilograms, metres per second squared", "Worked example with a trolley")),
                DemoSection("Third law: action and reaction", 26, 37, listOf("Rocket propulsion", "Pairs act on different bodies, so they do not cancel")),
            ),
            highlights = listOf(
                DemoHighlight(HighlightKind.Formula, "F = m × a", 13),
                DemoHighlight(HighlightKind.Definition, "Inertia: resistance of an object to a change in its motion", 4),
                DemoHighlight(HighlightKind.Instruction, "Lab report on the trolley experiment due Friday", 35),
            ),
            importedFrom = "physics-y10-newton.mp3",
        ),
    )

    /** Handed out in turn by the simulated capture, one per Record or Import tap. */
    val processed: List<DemoLesson> = listOf(
        DemoLesson(
            title = "The water cycle",
            durationMs = 33 * 60_000L + 48_000,
            summary = listOf(
                "Water moves between oceans, air and land in a continuous cycle driven by the sun.",
                "Evaporation, condensation, precipitation and collection are the four main stages.",
                "Plants add water vapour to the air through transpiration.",
            ),
            sections = listOf(
                DemoSection("Evaporation and transpiration", 0, 10, listOf("The sun heats surface water", "Leaves release water vapour")),
                DemoSection("Condensation and clouds", 10, 20, listOf("Rising air cools", "Vapour condenses on dust particles")),
                DemoSection("Precipitation and collection", 20, 33, listOf("Rain, snow, sleet and hail", "Runoff and groundwater")),
            ),
            highlights = listOf(
                DemoHighlight(HighlightKind.Definition, "Transpiration: water vapour released by plant leaves", 7),
                DemoHighlight(HighlightKind.KeyPoint, "The total amount of water on Earth stays about the same", 30),
            ),
        ),
        DemoLesson(
            title = "Persuasive writing techniques",
            durationMs = 44 * 60_000L + 2_000,
            summary = listOf(
                "Persuasive writing combines a clear position with evidence and emotional appeal.",
                "Rhetorical questions, the rule of three and direct address engage the reader.",
                "A strong conclusion restates the argument and calls the reader to act.",
            ),
            sections = listOf(
                DemoSection("Ethos, pathos and logos", 0, 15, listOf("Credibility, emotion and logic", "Balance all three")),
                DemoSection("Techniques at sentence level", 15, 32, listOf("Rhetorical questions", "Rule of three", "Direct address with 'you'")),
                DemoSection("Planning the essay", 32, 44, listOf("Thesis, three arguments, counter-argument", "Conclusion with a call to action")),
            ),
            highlights = listOf(
                DemoHighlight(HighlightKind.Definition, "Pathos: an appeal to the reader's emotions", 6),
                DemoHighlight(HighlightKind.Instruction, "Draft a 500-word letter to the council by Thursday", 42),
            ),
        ),
        DemoLesson(
            title = "Fractions, decimals and percentages",
            durationMs = 39 * 60_000L + 30_000,
            summary = listOf(
                "Fractions, decimals and percentages are three ways to write the same value.",
                "To turn a fraction into a percentage, divide and multiply by 100.",
                "Percentages make comparisons easy because they share the base 100.",
            ),
            sections = listOf(
                DemoSection("Converting between forms", 0, 18, listOf("3/4 = 0.75 = 75%", "Recurring decimals such as 1/3")),
                DemoSection("Percentage of an amount", 18, 30, listOf("Find 1% first, then scale", "Multipliers: 1.2 for a 20% increase")),
                DemoSection("Real-world problems", 30, 39, listOf("Discounts and VAT", "Comparing test scores")),
            ),
            highlights = listOf(
                DemoHighlight(HighlightKind.Formula, "Percentage = (part ÷ whole) × 100", 12),
                DemoHighlight(HighlightKind.KeyPoint, "A 20% increase then a 20% decrease does not return to the start", 27),
            ),
        ),
    )
}
