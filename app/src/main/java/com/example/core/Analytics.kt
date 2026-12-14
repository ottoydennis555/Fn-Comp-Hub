package com.example.core

import kotlin.math.ceil
import kotlin.math.roundToInt

data class RankEvaluation(
    val statusLabel: String,
    val detailText: String,
    val deltaPoints: Double,
    val isAboveExpectation: Boolean
)

data class ModeProgressSummary(
    val mode: GameMode,
    val sessionCount: Int,
    val avgPoints: Double,
    val avgPlacement: Double,
    val improvementPercent: Int?,
    val isReliable: Boolean,
    val reliabilityNote: String
)

data class SoloVsTeamComparison(
    val soloCount: Int,
    val soloAvgPoints: Double,
    val soloAvgPlacement: Double,
    val teamCount: Int,
    val teamAvgPoints: Double,
    val teamAvgPlacement: Double,
    val summaryText: String
)

data class CutoffPlan(
    val targetPoints: Int,
    val currentPoints: Int,
    val remainingPoints: Int,
    val remainingMatches: Int,
    val requiredAvgPointsPerMatch: Double,
    val suggestedAvgElims: Int,
    val suggestedAvgPlacement: String,
    val headline: String
)

data class ProgressAnalytics(
    val totalSessions: Int,
    val avgPointsPerMatch: Double,
    val avgPlacement: Double,
    val avgEliminations: Double,
    val overallImprovementPercent: Int?,
    val overallHeadline: String,
    val metricExplanation: String,
    val isOverallReliable: Boolean,
    val byMode: List<ModeProgressSummary>,
    val soloVsTeam: SoloVsTeamComparison,
    val peripheralComparison: PeripheralComparison,
    val topNegativeTags: List<Pair<SelfCritiqueTag, Int>>,
    val recent10Sessions: List<MatchSessionRecord>
)

object Analytics {
    private const val MIN_RELIABLE_SESSIONS = 4

    fun evaluateSessionAgainstRank(
        session: MatchSessionRecord,
        currentRank: CompetitiveRank
    ): RankEvaluation {
        val expectedMatchPoints = (currentRank.expectedSessionAvgPoints / 4.2) *
            if (session.mode == GameMode.RELOAD) 0.85 else 1.0
        val delta = session.totalPoints - expectedMatchPoints

        return when {
            delta >= 12.0 -> RankEvaluation(
                statusLabel = "Por encima de ${currentRank.label}",
                detailText = "+${delta.roundToInt()} pts respecto al ritmo esperado de tu rango.",
                deltaPoints = delta,
                isAboveExpectation = true
            )
            delta >= -6.0 -> RankEvaluation(
                statusLabel = "Acorde a ${currentRank.label}",
                detailText = "Rendimiento sólido en línea con el promedio de ${currentRank.label}.",
                deltaPoints = delta,
                isAboveExpectation = true
            )
            else -> RankEvaluation(
                statusLabel = "Margen de mejora en ${currentRank.label}",
                detailText = "${delta.roundToInt()} pts bajo la referencia de ${currentRank.label}. Prioriza Top 10.",
                deltaPoints = delta,
                isAboveExpectation = false
            )
        }
    }

    fun calculateCutoffPlan(
        targetPoints: Int,
        currentPoints: Int,
        remainingMatches: Int,
        scoringRule: ScoringRule
    ): CutoffPlan {
        val safeTarget = targetPoints.coerceAtLeast(1)
        val safeCurrent = currentPoints.coerceAtLeast(0)
        val remainingPts = (safeTarget - safeCurrent).coerceAtLeast(0)
        val safeMatches = remainingMatches.coerceAtLeast(0)

        if (remainingPts == 0) {
            return CutoffPlan(
                targetPoints = safeTarget,
                currentPoints = safeCurrent,
                remainingPoints = 0,
                remainingMatches = safeMatches,
                requiredAvgPointsPerMatch = 0.0,
                suggestedAvgElims = 0,
                suggestedAvgPlacement = "Objetivo cumplido",
                headline = "¡Corte alcanzado! Tienes +${safeCurrent - safeTarget} pts sobre el objetivo."
            )
        }

        if (safeMatches == 0) {
            return CutoffPlan(
                targetPoints = safeTarget,
                currentPoints = safeCurrent,
                remainingPoints = remainingPts,
                remainingMatches = 0,
                requiredAvgPointsPerMatch = remainingPts.toDouble(),
                suggestedAvgElims = 0,
                suggestedAvgPlacement = "Sin partidas restantes",
                headline = "Faltan $remainingPts pts y no quedan partidas en el límite."
            )
        }

        val ptsPerMatch = remainingPts.toDouble() / safeMatches
        val ptsPerElim = scoringRule.pointsPerElimination.coerceAtLeast(1)
        // Estima reparto realista: ~65% puntos por puesto, ~35% por bajas
        val targetPlacementPts = (ptsPerMatch * 0.65).roundToInt()
        val matchedRow = Scoring.buildTransparentTable(scoringRule)
            .sortedBy { it.points }
            .firstOrNull { it.points >= targetPlacementPts }
        val suggestedLabel = matchedRow?.label ?: "Top 1 obligatorio"
        val placementAchievedPts = matchedRow?.points ?: (scoringRule.placementPointsTop1To10[1] ?: 50)
        val remainingForElims = (ptsPerMatch - placementAchievedPts).coerceAtLeast(0.0)
        val suggestedElims = ceil(remainingForElims / ptsPerElim).toInt().coerceAtLeast(1)

        return CutoffPlan(
            targetPoints = safeTarget,
            currentPoints = safeCurrent,
            remainingPoints = remainingPts,
            remainingMatches = safeMatches,
            requiredAvgPointsPerMatch = ptsPerMatch,
            suggestedAvgElims = suggestedElims,
            suggestedAvgPlacement = suggestedLabel,
            headline = "Necesitas ${ptsPerMatch.roundToInt()} pts/partida en $safeMatches part. (~$suggestedLabel + $suggestedElims bajas)."
        )
    }

    fun computeProgressAnalytics(sessions: List<MatchSessionRecord>): ProgressAnalytics {
        if (sessions.isEmpty()) {
            return ProgressAnalytics(
                totalSessions = 0,
                avgPointsPerMatch = 0.0,
                avgPlacement = 0.0,
                avgEliminations = 0.0,
                overallImprovementPercent = null,
                overallHeadline = "Sin partidas registradas todavía",
                metricExplanation = "Registra al menos 4 partidas para comparar tus primeros resultados frente a los más recientes.",
                isOverallReliable = false,
                byMode = emptyList(),
                soloVsTeam = SoloVsTeamComparison(
                    soloCount = 0,
                    soloAvgPoints = 0.0,
                    soloAvgPlacement = 0.0,
                    teamCount = 0,
                    teamAvgPoints = 0.0,
                    teamAvgPlacement = 0.0,
                    summaryText = "Registra partidas en Solitario y en Equipo para ver la comparativa."
                ),
                peripheralComparison = DebutEvaluator.comparePeripherals(emptyList()),
                topNegativeTags = emptyList(),
                recent10Sessions = emptyList()
            )
        }

        val sorted = sessions.sortedBy { it.timestampMillis }
        val avgPts = sorted.map { it.totalPoints }.average()
        val avgPlace = sorted.map { it.placement }.average()
        val avgElims = sorted.map { it.eliminations }.average()

        val overallImprovement = calculateImprovementPercent(sorted)
        val isReliable = sorted.size >= MIN_RELIABLE_SESSIONS
        val headline = when {
            overallImprovement == null -> "Faltan partidas para calcular tu % de mejora (mínimo 4)"
            overallImprovement >= 0 -> "Has mejorado un $overallImprovement %"
            else -> "Variación reciente de $overallImprovement % respecto a tu inicio"
        }

        val modeSummaries = GameMode.entries.mapNotNull { mode ->
            val list = sorted.filter { it.mode == mode }
            if (list.isEmpty()) return@mapNotNull null
            val mAvgPts = list.map { it.totalPoints }.average()
            val mAvgPlace = list.map { it.placement }.average()
            val modeImp = calculateImprovementPercent(list)
            val modeReliable = list.size >= MIN_RELIABLE_SESSIONS
            val note = if (modeReliable) {
                if ((modeImp ?: 0) >= 0) {
                    "Mejora del ${modeImp ?: 0}% en ${mode.label} (${list.size} partidas)."
                } else {
                    "Descenso del ${kotlin.math.abs(modeImp ?: 0)}% en ${mode.label} (${list.size} partidas)."
                }
            } else {
                "Faltan partidas en ${mode.label} (${list.size}/$MIN_RELIABLE_SESSIONS) para cálculo fiable."
            }
            ModeProgressSummary(
                mode = mode,
                sessionCount = list.size,
                avgPoints = mAvgPts,
                avgPlacement = mAvgPlace,
                improvementPercent = modeImp,
                isReliable = modeReliable,
                reliabilityNote = note
            )
        }

        val soloList = sorted.filter { !it.mode.isTeamMode }
        val teamList = sorted.filter { it.mode.isTeamMode }
        val soloAvgPts = if (soloList.isNotEmpty()) soloList.map { it.totalPoints }.average() else 0.0
        val soloAvgPlace = if (soloList.isNotEmpty()) soloList.map { it.placement }.average() else 0.0
        val teamAvgPts = if (teamList.isNotEmpty()) teamList.map { it.totalPoints }.average() else 0.0
        val teamAvgPlace = if (teamList.isNotEmpty()) teamList.map { it.placement }.average() else 0.0

        val comparisonSummary = when {
            soloList.isEmpty() && teamList.isEmpty() -> "Sin datos suficientes."
            soloList.isEmpty() -> "Solo has registrado partidas en Equipo (${teamList.size})."
            teamList.isEmpty() -> "Solo has registrado partidas en Solitario (${soloList.size})."
            teamAvgPts >= soloAvgPts -> {
                val diff = (teamAvgPts - soloAvgPts).roundToInt()
                "Rindes +$diff pts de media en Equipo (${teamAvgPts.roundToInt()} vs ${soloAvgPts.roundToInt()} pts en Solitario)."
            }
            else -> {
                val diff = (soloAvgPts - teamAvgPts).roundToInt()
                "Rindes +$diff pts de media en Solitario (${soloAvgPts.roundToInt()} vs ${teamAvgPts.roundToInt()} pts en Equipo)."
            }
        }

        val negativeTagCounts = sorted
            .flatMap { it.critiqueTags }
            .filter { !it.isPositive }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        return ProgressAnalytics(
            totalSessions = sorted.size,
            avgPointsPerMatch = avgPts,
            avgPlacement = avgPlace,
            avgEliminations = avgElims,
            overallImprovementPercent = overallImprovement,
            overallHeadline = headline,
            metricExplanation = "Métrica: compara la mitad reciente de tus partidas frente a la inicial ponderando puntos medios (70%) y puesto medio (30%).",
            isOverallReliable = isReliable,
            byMode = modeSummaries,
            soloVsTeam = SoloVsTeamComparison(
                soloCount = soloList.size,
                soloAvgPoints = soloAvgPts,
                soloAvgPlacement = soloAvgPlace,
                teamCount = teamList.size,
                teamAvgPoints = teamAvgPts,
                teamAvgPlacement = teamAvgPlace,
                summaryText = comparisonSummary
            ),
            peripheralComparison = DebutEvaluator.comparePeripherals(sorted),
            topNegativeTags = negativeTagCounts,
            recent10Sessions = sorted.takeLast(10)
        )
    }

    private fun calculateImprovementPercent(sortedSessions: List<MatchSessionRecord>): Int? {
        if (sortedSessions.size < MIN_RELIABLE_SESSIONS) return null
        val mid = sortedSessions.size / 2
        val earlier = sortedSessions.subList(0, mid)
        val recent = sortedSessions.subList(mid, sortedSessions.size)

        val earlierPts = earlier.map { it.totalPoints }.average().coerceAtLeast(1.0)
        val recentPts = recent.map { it.totalPoints }.average()
        val ptsRatio = (recentPts - earlierPts) / earlierPts

        val earlierPlace = earlier.map { it.placement }.average().coerceAtLeast(1.0)
        val recentPlace = recent.map { it.placement }.average()
        val placeRatio = (earlierPlace - recentPlace) / earlierPlace

        val combined = (ptsRatio * 0.70 + placeRatio * 0.30) * 100.0
        return combined.roundToInt().coerceIn(-99, 300)
    }
}
