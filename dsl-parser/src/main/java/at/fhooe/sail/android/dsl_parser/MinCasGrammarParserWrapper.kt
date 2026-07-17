package at.fhooe.sail.android.dsl_parser

import at.fhooe.sail.android.dsl_parser.generated.MinCasGrammarParser
import at.fhooe.sail.android.dsl_parser.generated.ParseException
import at.fhooe.sail.android.dsl_parser.generated.TokenMgrError
import at.fhooe.sail.android.dsl_parser.tree.TreeNode
import java.io.StringReader

object MinCasGrammarParserWrapper {

    fun evaluateExpression(
        input: String
    ): TreeNode? {
        return try {
            val parser = MinCasGrammarParser(StringReader(input))
            return parser.expression()

        } catch (e: ParseException) {
            println(e)
            return null;

        } catch (e: TokenMgrError) {
            println(e)
            return null;

        }
    }
}
