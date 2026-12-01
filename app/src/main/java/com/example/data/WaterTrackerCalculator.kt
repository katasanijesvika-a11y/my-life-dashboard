package com.example.data

object WaterTrackerCalculator {
    const val DEFAULT_GLASS_ML = 250
    const val MIN_WATER_ML = 0
    const val MAX_WATER_ML = 10000
    val GLASS_SIZES_ML = listOf(200, 250, 330, 500)

    fun glassesConsumed(waterMl: Int, glassSizeMl: Int = DEFAULT_GLASS_ML): Int {
        val safeGlass = glassSizeMl.coerceAtLeast(50)
        return waterMl.coerceAtLeast(0) / safeGlass
    }

    fun goalGlasses(goalMl: Int, glassSizeMl: Int = DEFAULT_GLASS_ML): Int {
        val safeGlass = glassSizeMl.coerceAtLeast(50)
        val safeGoal = goalMl.coerceAtLeast(safeGlass)
        return ((safeGoal + safeGlass - 1) / safeGlass).coerceAtLeast(1)
    }

    fun progressRatio(waterMl: Int, goalMl: Int): Float {
        return (waterMl.coerceAtLeast(0).toFloat() / goalMl.coerceAtLeast(1)).coerceIn(0f, 1f)
    }

    fun progressPercent(waterMl: Int, goalMl: Int): Int {
        return (progressRatio(waterMl, goalMl) * 100f).toInt().coerceIn(0, 100)
    }

    fun remainingMl(waterMl: Int, goalMl: Int): Int {
        return (goalMl - waterMl.coerceAtLeast(0)).coerceAtLeast(0)
    }

    fun remainingGlasses(waterMl: Int, goalMl: Int, glassSizeMl: Int = DEFAULT_GLASS_ML): Int {
        val rem = remainingMl(waterMl, goalMl)
        if (rem == 0) return 0
        val safeGlass = glassSizeMl.coerceAtLeast(50)
        return (rem + safeGlass - 1) / safeGlass
    }

    /**
     * Computes the ml adjustment when the user taps a specific glass cup at [tappedIndexZeroBased].
     * Tapping an unfilled glass fills up through that glass; tapping the currently last filled glass
     * decrements by one glass so users can easily undo a tap.
     */
    fun deltaForGlassTap(
        tappedIndexZeroBased: Int,
        currentWaterMl: Int,
        glassSizeMl: Int = DEFAULT_GLASS_ML
    ): Int {
        val safeIndex = tappedIndexZeroBased.coerceAtLeast(0)
        val safeGlass = glassSizeMl.coerceAtLeast(50)
        val currentFull = glassesConsumed(currentWaterMl, safeGlass)
        val targetGlasses = if (safeIndex + 1 == currentFull) safeIndex else safeIndex + 1
        val targetMl = (targetGlasses * safeGlass).coerceIn(MIN_WATER_ML, MAX_WATER_ML)
        return targetMl - currentWaterMl.coerceIn(MIN_WATER_ML, MAX_WATER_ML)
    }
}
