package at.fhooe.sail.cas.domain.use_cases

import android.util.Log
import at.fhooe.sail.cas.context.domain.repositories.ContextRepository
import at.fhooe.sail.cas.context.domain.use_cases.CompiledCondition
import at.fhooe.sail.cas.context.domain.use_cases.ContextConditionEvaluator
import at.fhooe.sail.cas.domain.rules.CasRules
import at.fhooe.sail.cas.domain.rules.DynamicExecutor
import at.fhooe.sail.cas.domain.rules.Rule

private const val TAG = "ApplyContextRulesUseCase"

class ApplyContextRulesUseCase(
    private val contextRepository: ContextRepository,
    private val conditionEvaluator: ContextConditionEvaluator,
    private val ruleSet: CasRules,
) {

    suspend operator fun invoke(target: Any) {
        val compiled: List<Pair<Rule, CompiledCondition?>> =
            ruleSet.rules.map { it to conditionEvaluator.compile(it.condition) }

        contextRepository.observeSituations().collect { situation ->
            compiled.forEach { (rule, condition) ->
                if (condition == null) return@forEach
                if (condition.evaluate(situation)) {
                    val params = rule.action.ruleMethod.parameter.map { it.pValue }.toTypedArray()
                    try {
                        DynamicExecutor.execute(target, rule.action.ruleMethod.name, *params)
                    } catch (e: Exception) {
                        Log.e(TAG, "failed to apply rule '${rule.condition}'", e)
                    }
                }
            }
        }
    }
}
