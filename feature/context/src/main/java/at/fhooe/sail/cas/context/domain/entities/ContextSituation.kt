package at.fhooe.sail.cas.context.domain.entities

data class ContextSituation(
    val metadata: ContextMetaData,
    val contextElements: List<ContextFeature>
)
