package at.fhooe.sail.cas.map.data.models

data class LayerDefinition(
    val type: Int,
    val table: String,
    val filter: String?,
)
