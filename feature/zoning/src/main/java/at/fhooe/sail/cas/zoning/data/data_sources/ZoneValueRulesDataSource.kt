package at.fhooe.sail.cas.zoning.data.data_sources

import android.content.Context

private const val RULES_ASSET = "city_scoring_rules.dsl"


class ZoneValueRulesDataSource(
    private val context: Context,
) {
    fun load(): List<String> =
        context.assets.open(RULES_ASSET).bufferedReader().use { reader ->
            reader.readLines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("#") }
        }
}
