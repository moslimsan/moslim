package com.example.core.util

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * API 24-safe date helpers (avoids java.time dependency since minSdk = 24).
 */
object RescueDateUtils {

    private const val MILLIS_PER_DAY = 86_400_000L

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        val offset = TimeZone.getDefault().getOffset(cal.timeInMillis)
        return (cal.timeInMillis + offset) / MILLIS_PER_DAY
    }

    fun formatShortDate(epochDay: Long): String {
        val cal = calendarForEpochDay(epochDay)
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        return "%02d/%02d".format(Locale.US, day, month)
    }

    fun formatTimeOfDay(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val h = cal.get(Calendar.HOUR_OF_DAY)
        val m = cal.get(Calendar.MINUTE)
        return "%02d:%02d".format(Locale.US, h, m)
    }

    fun formatClock(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600L
        val minutes = (safe % 3600L) / 60L
        val seconds = safe % 60L
        return if (hours > 0L) {
            "%d:%02d:%02d".format(Locale.US, hours, minutes, seconds)
        } else {
            "%02d:%02d".format(Locale.US, minutes, seconds)
        }
    }

    fun formatHoursDecimal(totalSeconds: Long): String {
        val hours = totalSeconds.coerceAtLeast(0L) / 3600.0
        return "%.1f".format(Locale.US, hours)
    }

    fun formatScore(value: Double): String {
        return "%.2f".format(Locale.US, value)
    }

    private fun calendarForEpochDay(epochDay: Long): Calendar {
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = epochDay * MILLIS_PER_DAY
        }
    }
}
