package at.fhooe.sail.cas.context.domain.use_cases

import android.util.Log
import at.fhooe.sail.android.dsl_parser.MinCasGrammarParserWrapper
import at.fhooe.sail.android.dsl_parser.tree.TreeNode
import at.fhooe.sail.cas.context.domain.entities.ContextSituation
import at.fhooe.sail.cas.context.domain.extensions.toContextObject

private const val TAG = "ContextConditionEvaluator"

class ContextConditionEvaluator {

    fun compile(condition: String): CompiledCondition? {
        val tree = MinCasGrammarParserWrapper.evaluateExpression(condition) ?: return null
        return CompiledCondition(tree)
    }
}

class CompiledCondition internal constructor(private val tree: TreeNode) {

    fun evaluate(situation: ContextSituation): Boolean {
        val contextObjects = situation.contextElements
            .mapNotNull { it.toContextObject() }
            .toTypedArray()
        return try {
            tree.clear()
            tree.setVariableParameters(contextObjects)
            tree.calculate() as? Boolean ?: false
        } catch (e: Exception) {
            Log.e(TAG, "evaluate() failed", e)
            false
        }
    }
}
