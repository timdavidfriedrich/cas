package at.fhooe.sail.cas.core.domain.entities

enum class ZoneType(val dslToken: String) {
    RESIDENTIAL("Residential"),
    CORPORATE("Corporate"),
    EDUCATIONAL("Educational");

    companion object {
        fun fromDslToken(token: String): ZoneType? =
            entries.firstOrNull { it.dslToken == token }
    }
}
