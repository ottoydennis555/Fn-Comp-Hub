package com.example.core

data class ScoreBreakdown(
    val placement: Int,
    val eliminations: Int,
    val placementPoints: Int,
    val eliminationPoints: Int,
    val totalPoints: Int,
    val matchedRuleLabel: String
)

data class TransparentPlacementRow(
    val label: String,
    val points: Int,
    val isTop10Highlight: Boolean
)

object Scoring {
    fun calculateScore(placement: Int, eliminations: Int, rule: ScoringRule): ScoreBreakdown {
        val safePlacement = placement.coerceIn(1, 100)
        val safeElims = eliminations.coerceIn(0, 99)

        val (placementPts, ruleLabel) = if (safePlacement in 1..10) {
            val pts = rule.placementPointsTop1To10[safePlacement] ?: 0
            val label = if (safePlacement == 1) "Top 1 · Victoria Magistral" else "Top $safePlacement"
            pts to label
        } else {
            val matchedTier = rule.extraTiers
                .sortedBy { it.maxRank }
                .firstOrNull { safePlacement <= it.maxRank }
            if (matchedTier != null) {
                matchedTier.totalPointsAtRank to matchedTier.label
            } else {
                0 to "Fuera de puntos de puesto (#$safePlacement)"
            }
        }

        val elimPts = safeElims * rule.pointsPerElimination
        return ScoreBreakdown(
            placement = safePlacement,
            eliminations = safeElims,
            placementPoints = placementPts,
            eliminationPoints = elimPts,
            totalPoints = placementPts + elimPts,
            matchedRuleLabel = ruleLabel
        )
    }

    fun buildTransparentTable(rule: ScoringRule): List<TransparentPlacementRow> {
        val rows = mutableListOf<TransparentPlacementRow>()
        for (rank in 1..10) {
            val pts = rule.placementPointsTop1To10[rank] ?: 0
            val label = if (rank == 1) "Top 1 (Victoria Magistral)" else "Top $rank"
            rows += TransparentPlacementRow(
                label = label,
                points = pts,
                isTop10Highlight = true
            )
        }
        rule.extraTiers.sortedBy { it.maxRank }.forEach { tier ->
            rows += TransparentPlacementRow(
                label = tier.label,
                points = tier.totalPointsAtRank,
                isTop10Highlight = false
            )
        }
        return rows
    }
}
