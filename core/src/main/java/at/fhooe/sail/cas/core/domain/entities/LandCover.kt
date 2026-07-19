package at.fhooe.sail.cas.core.domain.entities

data class LandCover(
    val waterFraction: Float,
    val forestFraction: Float,
    val roadProximity: Float,
) {
    companion object {
        val NONE = LandCover(waterFraction = 0f, forestFraction = 0f, roadProximity = 0f)
    }
}
