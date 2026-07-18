import at.fhooe.sail.android.dsl_parser.MinCasGrammarParserWrapper
import at.fhooe.sail.android.dsl_parser.tree.command.ZoneCommand
import at.fhooe.sail.android.dsl_parser.tree.context.ContextDaytime
import at.fhooe.sail.android.dsl_parser.tree.context.ContextNearbyCategories
import at.fhooe.sail.android.dsl_parser.tree.context.ContextAdjacency
import at.fhooe.sail.android.dsl_parser.tree.context.ContextContainedCategories
import at.fhooe.sail.android.dsl_parser.tree.context.ContextObject
import at.fhooe.sail.android.dsl_parser.tree.context.ContextZoneType
import at.fhooe.sail.android.dsl_parser.tree.value.ScoreContribution
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MinCasParserWrapperTest {

    private fun evalWithDaytime(condition: String, daytime: String): Any? {
        val tree = MinCasGrammarParserWrapper.evaluateExpression(condition)
        assertNotNull(tree, "expected \"$condition\" to parse into an AST")
        tree.clear()
        tree.setVariableParameters(arrayOf<ContextObject>(ContextDaytime(daytime)))
        return tree.calculate()
    }

    @TestFactory
    fun variableComparison_evaluatesAgainstContext(): List<DynamicTest> {
        data class Case(val condition: String, val daytime: String, val expected: Boolean)
        val cases = listOf(
            Case("c_daytime EQUALS Day", "Day", true),
            Case("c_daytime EQUALS Day", "Night", false),
            Case("Night EQUALS c_daytime", "Night", true),
            Case("Night EQUALS c_daytime", "Day", false),
        )
        return cases.map { c ->
            DynamicTest.dynamicTest("${c.condition} with c_daytime=${c.daytime} -> ${c.expected}") {
                assertEquals(c.expected, evalWithDaytime(c.condition, c.daytime))
            }
        }
    }

    @Test
    fun constantComparison_needsNoContext() {
        val equal = MinCasGrammarParserWrapper.evaluateExpression("Day EQUALS Day")
        assertNotNull(equal)
        assertEquals(true, equal.calculate())

        val notEqual = MinCasGrammarParserWrapper.evaluateExpression("Day EQUALS Night")
        assertNotNull(notEqual)
        assertEquals(false, notEqual.calculate())
    }

    @TestFactory
    fun invalidExpression_returnsNull(): List<DynamicTest> {
        val invalid = listOf(
            "TAg",
            "c_daytime EQUALS day",
            "daytime EQUALS Day",
            "c_daytime EQUALS Highnoon",
        )
        return invalid.map { line ->
            DynamicTest.dynamicTest("parsing invalid: $line") {
                assertNull(MinCasGrammarParserWrapper.evaluateExpression(line))
            }
        }
    }

    @Test
    fun zoneCommand_parsesCellsAndZoneType() {
        val tree = MinCasGrammarParserWrapper.evaluateExpression(
            "zone 8b1e2340d2d1fff , 8b1e2340d2d0fff as Residential"
        )
        assertNotNull(tree, "expected zone command to parse")
        val result = tree.calculate()
        assertTrue(result is ZoneCommand, "expected a ZoneCommand, got $result")
        assertEquals("Residential", result.zoneType)
        assertEquals(listOf("8b1e2340d2d1fff", "8b1e2340d2d0fff"), result.cells)
    }

    @Test
    fun zoneCommand_singleCell() {
        val tree = MinCasGrammarParserWrapper.evaluateExpression("zone 8b1e2340d2d1fff as Educational")
        assertNotNull(tree)
        val cmd = tree.calculate() as ZoneCommand
        assertEquals("Educational", cmd.zoneType)
        assertEquals(listOf("8b1e2340d2d1fff"), cmd.cells)
    }

    private fun evalValueRule(rule: String, zone: String, nearby: Set<String>): Any? {
        val tree = MinCasGrammarParserWrapper.evaluateExpression(rule)
        assertNotNull(tree, "expected \"$rule\" to parse")
        tree.clear()
        tree.setVariableParameters(
            arrayOf(ContextZoneType(zone), ContextNearbyCategories(nearby))
        )
        return tree.calculate()
    }

    @TestFactory
    fun valueRule_evaluatesAgainstContext(): List<DynamicTest> {
        data class Case(
            val rule: String,
            val zone: String,
            val nearby: Set<String>,
            val expected: Int,
        )
        val cases = listOf(
            Case("Residential near Park gives 10", "Residential", setOf("Park"), 10),
            Case("Residential near Park gives 10", "Residential", setOf("Bakery"), 0),
            Case("Residential near Park gives 10", "Corporate", setOf("Park"), 0),
            Case("Educational near Bakery gives -8", "Educational", setOf("Bakery", "School"), -8),
            Case("Educational near Bakery gives -8", "Educational", emptySet(), 0),
        )
        return cases.map { c ->
            DynamicTest.dynamicTest("'${c.rule}' zone=${c.zone} near=${c.nearby} -> ${c.expected}") {
                assertEquals(c.expected, evalValueRule(c.rule, c.zone, c.nearby))
            }
        }
    }

    private fun evalContribution(rule: String, context: Array<ContextObject>): ScoreContribution {
        val tree = MinCasGrammarParserWrapper.evaluateExpression(rule)
        assertNotNull(tree, "expected \"$rule\" to parse")
        tree.clear()
        tree.setVariableParameters(context)
        val result = tree.calculate()
        assertTrue(result is ScoreContribution, "expected a ScoreContribution, got $result")
        return result as ScoreContribution
    }

    @Test
    fun baseRule_awardsForMatchingZone() {
        val match = evalContribution(
            "Residential base gives 10",
            arrayOf(ContextZoneType("Residential")),
        )
        assertEquals(ScoreContribution.KIND_BASE, match.kind)
        assertEquals(10, match.points)

        val noMatch = evalContribution(
            "Residential base gives 10",
            arrayOf(ContextZoneType("Corporate")),
        )
        assertEquals(0, noMatch.points)
    }

    @Test
    fun containsRule_awardsWhenCategoryContained() {
        val hit = evalContribution(
            "Corporate contains Company gives 30",
            arrayOf(ContextZoneType("Corporate"), ContextContainedCategories(setOf("Company"))),
        )
        assertEquals(ScoreContribution.KIND_ANCHOR, hit.kind)
        assertEquals(30, hit.points)

        val miss = evalContribution(
            "Corporate contains Company gives 30",
            arrayOf(ContextZoneType("Corporate"), ContextContainedCategories(setOf("Park"))),
        )
        assertEquals(0, miss.points)
    }

    @Test
    fun diversityRule_scalesByDifferentNeighbours() {
        val contribution = evalContribution(
            "Corporate per different gives 10",
            arrayOf(ContextZoneType("Corporate"), ContextAdjacency(1, 2)),
        )
        assertEquals(ScoreContribution.KIND_DIVERSITY, contribution.kind)
        assertEquals(20, contribution.points)
    }

    @Test
    fun sprawlRule_penalisesBeyondThreshold() {
        val penalised = evalContribution(
            "Corporate per same beyond 1 gives -10",
            arrayOf(ContextZoneType("Corporate"), ContextAdjacency(3, 0)),
        )
        assertEquals(ScoreContribution.KIND_SPRAWL, penalised.kind)
        assertEquals(-20, penalised.points)

        val withinThreshold = evalContribution(
            "Corporate per same beyond 1 gives -10",
            arrayOf(ContextZoneType("Corporate"), ContextAdjacency(1, 0)),
        )
        assertEquals(0, withinThreshold.points)
    }
}
