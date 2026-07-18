package at.fhooe.sail.cas.zoning.domain.entities


enum class ZoneType(val dslToken: String) {
    RESIDENTIAL("Residential"),
    COMMERCIAL("Commercial"),
    INDUSTRIAL("Industrial");

    companion object {
        fun fromDslToken(token: String): ZoneType? =
            entries.firstOrNull { it.dslToken == token }
    }
}
