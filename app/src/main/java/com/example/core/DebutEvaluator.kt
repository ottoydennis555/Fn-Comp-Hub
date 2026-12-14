package com.example.core

import kotlin.math.roundToInt

data class DebutEvaluation(
    val score10: Double,
    val grade: String,
    val verdict: String
)

data class PeripheralComparison(
    val controllerCount: Int,
    val controllerAvgPoints: Double,
    val controllerAvgPlacement: Double,
    val kbmCount: Int,
    val kbmAvgPoints: Double,
    val kbmAvgPlacement: Double,
    val summaryText: String
)

object DebutEvaluator {

    fun evaluateMatch(
        placement: Int,
        eliminations: Int,
        rank: CompetitiveRank,
        peripheral: PeripheralType,
        experience: ExperienceTier,
        isFirstTournament: Boolean
    ): DebutEvaluation {
        val safePlacement = placement.coerceIn(1, 100)
        val safeElims = eliminations.coerceIn(0, 99)

        val placementBase = when {
            safePlacement == 1 -> 8.8
            safePlacement <= 5 -> 7.8
            safePlacement <= 10 -> 7.0
            safePlacement <= 25 -> 5.7
            safePlacement <= 50 -> 4.3
            else -> 2.8
        }

        val elimBonus = (safeElims * 0.35).coerceAtMost(2.2)
        val rankFactor = (rank.tierOrder / 18.0) * 0.65
        val expBonus = if (isFirstTournament) experience.handicapBonus else experience.handicapBonus * 0.45
        val peripheralFactor = if (peripheral == PeripheralType.CONTROLLER) 0.25 else 0.15

        val rawScore = (placementBase + elimBonus + rankFactor + expBonus + peripheralFactor)
            .coerceIn(1.0, 10.0)
        val roundedScore = (rawScore * 10.0).roundToInt() / 10.0

        val grade = when {
            roundedScore >= 9.0 -> "S"
            roundedScore >= 7.8 -> "A"
            roundedScore >= 6.4 -> "B"
            roundedScore >= 4.8 -> "C"
            else -> "D"
        }

        val contextTag = if (isFirstTournament) "en tu primer torneo" else "con ${experience.label}"
        val highlight = when {
            safePlacement == 1 -> "Victoria Magistral histórica"
            safePlacement <= 10 -> "entrar en Top 10 demuestra muy buena lectura de zona"
            safePlacement <= 25 -> "alcanzar Top 25 muestra gran control de rotación"
            safePlacement <= 50 -> "asegurar Top 50 da una base sólida para competir"
            else -> "prioriza sobrevivir el early game y asegurar rotación limpia"
        }

        val verdict = "Nota: $roundedScore/10 (Rango $grade) — ${
            if (roundedScore >= 7.5) "Gran debut" else if (roundedScore >= 5.5) "Debut sólido" else "Buen punto de partida"
        } con ${peripheral.shortLabel} llevando ${experience.label}; $highlight $contextTag."

        return DebutEvaluation(
            score10 = roundedScore,
            grade = grade,
            verdict = verdict
        )
    }

    fun comparePeripherals(sessions: List<MatchSessionRecord>): PeripheralComparison {
        val controller = sessions.filter { it.peripheralAtMatch == PeripheralType.CONTROLLER }
        val kbm = sessions.filter { it.peripheralAtMatch == PeripheralType.KBM }

        val cAvgPts = if (controller.isNotEmpty()) controller.map { it.totalPoints }.average() else 0.0
        val cAvgPlace = if (controller.isNotEmpty()) controller.map { it.placement }.average() else 0.0
        val kAvgPts = if (kbm.isNotEmpty()) kbm.map { it.totalPoints }.average() else 0.0
        val kAvgPlace = if (kbm.isNotEmpty()) kbm.map { it.placement }.average() else 0.0

        val summary = when {
            controller.isEmpty() && kbm.isEmpty() -> "Sin partidas registradas aún para comparar Mando vs KBM."
            controller.isEmpty() -> "Solo tienes partidas con Teclado y Ratón (${kbm.size})."
            kbm.isEmpty() -> "Solo tienes partidas con Mando (${controller.size})."
            cAvgPts >= kAvgPts -> "Con Mando promedias ${(cAvgPts - kAvgPts).roundToInt()} pts más (${cAvgPts.roundToInt()} vs ${kAvgPts.roundToInt()} pts en KBM)."
            else -> "Con KBM promedias ${(kAvgPts - cAvgPts).roundToInt()} pts más (${kAvgPts.roundToInt()} vs ${cAvgPts.roundToInt()} pts con Mando)."
        }

        return PeripheralComparison(
            controllerCount = controller.size,
            controllerAvgPoints = cAvgPts,
            controllerAvgPlacement = cAvgPlace,
            kbmCount = kbm.size,
            kbmAvgPoints = kAvgPts,
            kbmAvgPlacement = kAvgPlace,
            summaryText = summary
        )
    }
}
