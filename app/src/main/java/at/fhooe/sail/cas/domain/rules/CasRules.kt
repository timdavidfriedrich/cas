package at.fhooe.sail.cas.domain.rules

import kotlinx.serialization.Serializable

@Serializable
data class CasRules(
    val rules: List<Rule>,
)

@Serializable
data class Rule(
    val condition: String,
    val action: Action,
)

@Serializable
data class Action(
    val ruleMethod: RuleMethod,
)

@Serializable
class RuleMethod(
    val name: String,
    val parameter: List<RuleParameter>,
)

@Serializable
class RuleParameter(
    @kotlinx.serialization.SerialName("p_name") val pName: String,
    @kotlinx.serialization.SerialName("p_type") val pType: String,
    @kotlinx.serialization.SerialName("p_value") val pValue: String,
)
