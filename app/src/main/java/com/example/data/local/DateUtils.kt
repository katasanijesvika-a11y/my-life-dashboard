package com.example.data.local

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private fun formatter(pattern: String): SimpleDateFormat =
        SimpleDateFormat(pattern, Locale.US)

    fun todayKey(): String = formatter("yyyy-MM-dd").format(Date())

    fun daysAgoKey(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return formatter("yyyy-MM-dd").format(cal.time)
    }

    fun last7DaysKeys(): List<String> = (6 downTo 0).map { daysAgoKey(it) }

    fun shortDayLabel(dateKey: String): String {
        return try {
            val parsed = formatter("yyyy-MM-dd").parse(dateKey) ?: return dateKey
            formatter("EEE").format(parsed)
        } catch (_: Exception) {
            dateKey
        }
    }

    fun dayOfWeekIndex(dateKey: String): Int {
        val cal = Calendar.getInstance()
        try {
            val parsed = formatter("yyyy-MM-dd").parse(dateKey)
            if (parsed != null) cal.time = parsed
        } catch (_: Exception) {
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
    }

    fun endOfDayMillis(dateKey: String): Long {
        return try {
            val parsed = formatter("yyyy-MM-dd").parse(dateKey) ?: return Long.MAX_VALUE
            val cal = Calendar.getInstance().apply {
                time = parsed
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            cal.timeInMillis
        } catch (_: Exception) {
            Long.MAX_VALUE
        }
    }

    /**
     * Returns chronological yyyy-MM-dd date keys strictly after [fromDateKey]
     * and strictly before [toDateKey], capped to the most recent [maxDays] days.
     */
    fun datesBetweenExclusiveStart(
        fromDateKey: String,
        toDateKey: String,
        maxDays: Int = 7
    ): List<String> {
        if (fromDateKey.isBlank() || toDateKey.isBlank() || fromDateKey >= toDateKey) {
            return emptyList()
        }
        return try {
            val fmt = formatter("yyyy-MM-dd")
            val fromDate = fmt.parse(fromDateKey) ?: return emptyList()
            val toDate = fmt.parse(toDateKey) ?: return emptyList()
            val cal = Calendar.getInstance().apply {
                time = fromDate
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val result = mutableListOf<String>()
            while (cal.time.before(toDate)) {
                val key = fmt.format(cal.time)
                if (key < toDateKey) {
                    result.add(key)
                }
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            if (result.size > maxDays) result.takeLast(maxDays) else result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun friendlyTodayLabel(): String = formatter("EEEE, MMM d").format(Date())

    fun greetingForCurrentHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Good Evening"
            else -> "Late Night Focus"
        }
    }
}
