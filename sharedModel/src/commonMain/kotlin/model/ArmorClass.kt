package model

import kotlinx.serialization.Serializable

@Serializable
data class ArmorClass(
    val base : Int,
    val dexMax: Int,
    val wisMax: Int,
    val conMax: Int
) {
    fun calculate(
        dex: Int,
        con: Int,
        wis: Int
    ) : Int {
        var result = base
        result += calcBonus(dexMax, dex)
        result += calcBonus(conMax, con)
        result += calcBonus(wisMax, wis)
        return result
    }

    private fun calcBonus(max: Int, stat: Int): Int {
        return  maxOf(minOf(max, stat), 0)
    }
}
