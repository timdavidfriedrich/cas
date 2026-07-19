package at.fhooe.sail.cas.zoning.domain.vitality

import at.fhooe.sail.cas.core.domain.entities.ZoneType

object ActivityProfiles {

    private val residential = floatArrayOf(
        0.75f, 0.75f, 0.75f, 0.75f, 0.70f, 0.60f, 0.50f, 0.40f,
        0.35f, 0.30f, 0.25f, 0.25f, 0.30f, 0.30f, 0.30f, 0.35f,
        0.45f, 0.60f, 0.75f, 0.85f, 0.95f, 1.00f, 0.95f, 0.85f,
    )

    private val corporate = floatArrayOf(
        0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0.10f, 0.30f,
        0.60f, 1.00f, 1.00f, 1.00f, 0.80f, 0.85f, 1.00f, 1.00f,
        0.95f, 0.70f, 0.40f, 0.20f, 0.10f, 0.05f, 0.00f, 0.00f,
    )

    private val educational = floatArrayOf(
        0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0.00f, 0.05f, 0.30f,
        0.80f, 1.00f, 1.00f, 1.00f, 0.90f, 0.85f, 0.70f, 0.50f,
        0.30f, 0.20f, 0.25f, 0.25f, 0.15f, 0.05f, 0.00f, 0.00f,
    )

    fun activity(zoneType: ZoneType, hour: Int): Float = when (zoneType) {
        ZoneType.RESIDENTIAL -> residential[hour]
        ZoneType.CORPORATE -> corporate[hour]
        ZoneType.EDUCATIONAL -> educational[hour]
    }
}
