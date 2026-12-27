package mods.eln.mechanical

/** What turns a shaft by burning something. The machine and the guide book both ask here. */
interface ShaftEngine {
    val fluids: Array<String>
    /** Seconds until a change of the fuel takes effect. */
    val delay: Float
    /** Most fuel in a second, mB, for a fluid with this much heat in each mB. */
    fun fluidConsumption(heat: Double): Float
    /** The share of the heat that becomes motion at this speed. At 0 the fuel does not burn. */
    fun efficiency(rads: Double): Double
    /** The slowest speed at which it burns its fuel. */
    val ignitionRads: Double
}
