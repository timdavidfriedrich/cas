package at.fhooe.sail.cas.core.data.repositories

import android.content.Context
import androidx.core.content.edit
import at.fhooe.sail.cas.core.domain.repositories.ProgressionRepository

private const val PREFERENCES_NAME = "cas_progression"
private const val KEY_TIER = "tier"

class ProgressionRepositoryImpl(
    context: Context,
) : ProgressionRepository {

    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun getTier(): Int = preferences.getInt(KEY_TIER, 0)

    override fun setTier(tier: Int) {
        preferences.edit { putInt(KEY_TIER, tier) }
    }
}
