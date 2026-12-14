package com.example.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class RankedTournamentItem(
    val tournament: Tournament,
    val liveStatus: TournamentStatus,
    val temporalTag: String,
    val isUrgentUnder24h: Boolean
)

object TournamentSort {

    fun effectiveStatus(tournament: Tournament, nowMillis: Long): TournamentStatus {
        return when {
            nowMillis >= tournament.startTimeMillis && nowMillis < tournament.endTimeMillis -> TournamentStatus.LIVE
            nowMillis < tournament.startTimeMillis -> TournamentStatus.UPCOMING
            else -> TournamentStatus.FINISHED
        }
    }

    fun sortByImmediacy(
        tournaments: List<Tournament>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<RankedTournamentItem> {
        val enriched = tournaments.map { t ->
            val status = effectiveStatus(t, nowMillis)
            val tag = buildTemporalTag(t, status, nowMillis)
            val targetMs = if (status == TournamentStatus.LIVE) t.endTimeMillis else t.startTimeMillis
            val diff = targetMs - nowMillis
            val urgent = status != TournamentStatus.FINISHED && diff in 1L..86_400_000L
            RankedTournamentItem(
                tournament = t.copy(status = status),
                liveStatus = status,
                temporalTag = tag,
                isUrgentUnder24h = urgent
            )
        }

        val live = enriched
            .filter { it.liveStatus == TournamentStatus.LIVE }
            .sortedBy { it.tournament.endTimeMillis }

        val upcoming = enriched
            .filter { it.liveStatus == TournamentStatus.UPCOMING }
            .sortedBy { it.tournament.startTimeMillis }

        val finished = enriched
            .filter { it.liveStatus == TournamentStatus.FINISHED }
            .sortedByDescending { it.tournament.endTimeMillis }

        return live + upcoming + finished
    }

    fun buildTemporalTag(
        tournament: Tournament,
        status: TournamentStatus,
        nowMillis: Long
    ): String {
        if (status == TournamentStatus.LIVE) return "EN VIVO"
        if (status == TournamentStatus.FINISHED) return "FINALIZADO"

        val startCal = Calendar.getInstance(TimeZone.getDefault()).apply { timeInMillis = tournament.startTimeMillis }
        val nowCal = Calendar.getInstance(TimeZone.getDefault()).apply { timeInMillis = nowMillis }
        val timeFormat = SimpleDateFormat("HH:mm", Locale("es", "ES")).apply {
            timeZone = TimeZone.getDefault()
        }
        val hourStr = timeFormat.format(Date(tournament.startTimeMillis))

        val dayDiff = calendarDayDiff(nowCal, startCal)
        return when {
            dayDiff <= 0 -> "HOY • $hourStr"
            dayDiff == 1 -> "MAÑANA • $hourStr"
            dayDiff in 2..29 -> "EN $dayDiff DÍAS"
            else -> {
                val months = (dayDiff / 30).coerceAtLeast(1)
                if (months == 1) "EN 1 MES" else "EN $months MESES"
            }
        }
    }

    private fun calendarDayDiff(from: Calendar, to: Calendar): Int {
        val c1 = (from.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val c2 = (to.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return ((c2.timeInMillis - c1.timeInMillis) / 86_400_000L).toInt()
    }
}
