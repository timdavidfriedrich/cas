import at.fhooe.sail.android.dsl_parser.MinCasGrammarParserWrapper
import at.fhooe.sail.android.dsl_parser.tree.context.ContextDaytime
import at.fhooe.sail.android.dsl_parser.tree.context.ContextObject
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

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
}
