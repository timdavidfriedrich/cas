package at.fhooe.sail.cas.core.domain.repositories

interface HighScoreRepository {
    fun getHighestScore(): Int
    fun updateHighestScore(score: Int)
}
