package at.fhooe.sail.cas.core.data.repositories

import android.content.Context
import androidx.core.content.edit
import at.fhooe.sail.cas.core.domain.repositories.HighScoreRepository

private const val PREFERENCES_NAME = "cas_high_score"
private const val KEY_HIGHEST_SCORE = "highest_score"

class HighScoreRepositoryImpl(
    context: Context,
) : HighScoreRepository {

    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun getHighestScore(): Int = preferences.getInt(KEY_HIGHEST_SCORE, 0)

    override fun updateHighestScore(score: Int) {
        preferences.edit { putInt(KEY_HIGHEST_SCORE, score) }
    }
}
