package at.fhooe.sail.cas.core.domain.repositories

interface LandGeometryOracle {

    fun prepare()

    fun isWater(x: Float, y: Float): Boolean

    fun isForest(x: Float, y: Float): Boolean

    fun roadProximity(x: Float, y: Float): Float
}
