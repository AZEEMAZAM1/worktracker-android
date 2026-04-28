package com.azeem.worktracker.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utility functions for formatting time values used across the app.
 */
object TimeUtils {

    private val timeFormat   = SimpleDateFormat("hh:mm a", Locale.getDefault())
    private val dateFormat   = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("MMM d, yyyy  hh:mm a", Locale.getDefault())

    /**
     * Format elapsed seconds as HH:MM:SS (e.g. "01:23:45").
     */
    fun formatElapsed(totalSeconds: Long): String {
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return "%02d:%02d:%02d".format(h, m, s)
    }

    /**
     * Format a duration in seconds as a human-readable string like "2h 34m" or "45m".
     */
    fun formatDuration(totalSeconds: Long): String {
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0           -> "${h}h"
            else            -> "${m}m"
        }
    }

    /**
     * Format a Date as a short time string (e.g. "09:30 AM").
     */
    fun formatTime(date: Date): String = timeFormat.format(date)

    /**
     * Format a Date as a short date string (e.g. "Jun 5, 2025").
     */
    fun formatDate(date: Date): String = dateFormat.format(date)

    /**
     * Format a Date as date + time (e.g. "Jun 5, 2025  09:30 AM").
     */
    fun formatDateTime(date: Date): String = dateTimeFormat.format(date)

    /**
     * Format an earnings amount as a currency string (e.g. "$12.50").
     */
    fun formatEarnings(amount: Double): String = "$%.2f".format(amount)

    /**
     * Format total hours from seconds as decimal hours string (e.g. "3.5 hrs").
     */
    fun formatTotalHours(totalSeconds: Long): String {
        val hours = totalSeconds / 3600.0
        return if (hours < 0.1) "0 hrs" else "%.1f hrs".format(hours)
    }

    /**
     * Returns the start-of-day epoch millis for a given timestamp in millis.
     */
    fun startOfDay(timestampMs: Long): Long {
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = timestampMs
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * Returns the start-of-week (Monday) epoch millis for a given timestamp.
     */
    fun startOfWeek(timestampMs: Long): Long {
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = timestampMs
        cal.set(java.util.Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
