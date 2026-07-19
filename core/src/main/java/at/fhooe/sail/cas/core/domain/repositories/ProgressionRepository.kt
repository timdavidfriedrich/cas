package at.fhooe.sail.cas.core.domain.repositories

interface ProgressionRepository {

    fun getTier(): Int

    fun setTier(tier: Int)
}
