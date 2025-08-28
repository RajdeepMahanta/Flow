package com.rajdeep.flow.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * A utility object for date and time related operations.
 */
object DateUtils {

    /**
     * Formats a Date object into a human-readable time string (e.g., "3:45 PM").
     *
     * @param date The Date object to format.
     * @return A formatted time string.
     */
    fun formatTime(date: Date): String {
        val format = SimpleDateFormat("h:mm a", Locale.getDefault())
        return format.format(date)
    }

    /**
     * Formats a Date object into a full date string (e.g., "July 20, 2024").
     *
     * @param date The Date object to format.
     * @return A formatted date string.
     */
    fun formatDate(date: Date): String {
        val format = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
        return format.format(date)
    }
}
