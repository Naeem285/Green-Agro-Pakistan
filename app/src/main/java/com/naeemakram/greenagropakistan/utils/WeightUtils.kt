package com.naeemakram.greenagropakistan.utils

import kotlin.math.floor
import kotlin.math.roundToLong

object WeightUtils {

    // Format KG value into Maund/KG/Gram string
    fun formatWeight(rawKg: Double, lang: String): String {
        val totalGrams = (rawKg * 1000).roundToLong()
        val maunds = (totalGrams / 40000).toInt()
        val remainder = totalGrams % 40000
        val kg = (remainder / 1000).toInt()
        val grams = (remainder % 1000).toInt()
        val maundWord = if (lang == "ur") "من" else "Maund"
        val kgWord = "kg"
        val gWord = "g"
        val parts = mutableListOf<String>()
        if (maunds > 0) parts.add("$maunds $maundWord")
        if (kg > 0 || maunds == 0) parts.add("$kg $kgWord")
        if (grams > 0) parts.add("$grams $gWord")
        return parts.joinToString(" ")
    }

    // Calculate deduction
    data class CutResult(val total: Double, val onMaunds: Double, val onRem: Double)

    fun calcCut(
        rawKg: Double,
        rule: String,
        applyOnRem: Boolean,
        customX: Double,
        customY: Double
    ): CutResult {
        if (rule == "none") return CutResult(0.0, 0.0, 0.0)
        val maunds = floor(rawKg / 40.0).toInt()
        val remKg = rawKg % 40.0
        val (x, y) = when (rule) {
            "1_50"   -> Pair(1.0,   50.0)
            "1.5_50" -> Pair(1.5,   50.0)
            "2_50"   -> Pair(2.0,   50.0)
            "1_40"   -> Pair(1.0,   40.0)
            "custom" -> Pair(customX, if (customY == 0.0) 1.0 else customY)
            else     -> return CutResult(0.0, 0.0, 0.0)
        }
        val cutPerMaund = (40.0 / y) * x
        val onMaunds = maunds * cutPerMaund
        val onRem = if (applyOnRem && remKg > 0.0) (remKg / y) * x else 0.0
        return CutResult(total = onMaunds + onRem, onMaunds = onMaunds, onRem = onRem)
    }

    // Get raw KG from mode
    fun getRawKg(
        mode: String,
        kgInput: String,
        maundsInput: String,
        remKgInput: String,
        items: List<Double>
    ): Double {
        return when (mode) {
            "kg"    -> kgInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            "mon"   -> {
                val m = maundsInput.toDoubleOrNull() ?: 0.0
                val r = (remKgInput.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 39.999)
                (m * 40.0) + r
            }
            "multi" -> items.sumOf { it }
            else    -> 0.0
        }
    }
}
