package at.fhooe.sail.cas.data.data_sources

import android.content.Context
import at.fhooe.sail.cas.domain.rules.CasRules
import kotlinx.serialization.json.Json

private const val RULES_ASSET = "cas_map_rules.json"

class RuleSetDataSource(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    fun load(): CasRules {
        val content = context.assets.open(RULES_ASSET).bufferedReader().use { it.readText() }
        return json.decodeFromString(content)
    }
}
