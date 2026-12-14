package com.example.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class CountdownState(
    val isFinished: Boolean,
    val isUnder24Hours: Boolean,
    val formattedRemaining: String,
    val localTargetDateTime: String,
    val timeZoneName: String
)

object Countdown {
    fun compute(targetMillis: Long, nowMillis: Long = System.currentTimeMillis()): CountdownState {
        val diff = targetMillis - nowMillis
        val tz = TimeZone.getDefault()
        val localDate = formatLocalDateTime(targetMillis)

        if (diff <= 0L) {
            return CountdownState(
                isFinished = true,
                isUnder24Hours = false,
                formattedRemaining = "Finalizado",
                localTargetDateTime = localDate,
                timeZoneName = tz.displayName
            )
        }

        val totalSeconds = diff / 1000L
        val days = totalSeconds / 86_400L
        val hours = (totalSeconds % 86_400L) / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L

        val formatted = if (days > 0) {
            String.format(Locale.getDefault(), "%dd %02dh %02dm %02ds", days, hours, minutes, seconds)
        } else {
            String.format(Locale.getDefault(), "%02dh %02dm %02ds", hours, minutes, seconds)
        }

        return CountdownState(
            isFinished = false,
            isUnder24Hours = diff < 86_400_000L,
            formattedRemaining = formatted,
            localTargetDateTime = localDate,
            timeZoneName = tz.id
        )
    }

    fun formatLocalDateTime(epochMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("es", "ES"))
        sdf.timeZone = TimeZone.getDefault()
        return sdf.format(Date(epochMillis))
    }
}
