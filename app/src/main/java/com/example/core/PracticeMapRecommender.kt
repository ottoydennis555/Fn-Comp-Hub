package com.example.core

data class PracticeMapRecommendation(
    val id: String,
    val name: String,
    val islandCode: String,
    val creator: String,
    val focus: TrainingFocus,
    val recommendedMinutes: Int,
    val reason: String,
    val priorityTag: String
)

data class ModeDetectionResult(
    val detectedMode: GameMode,
    val explanation: String
)

data class PracticeRecommendationPlan(
    val selectedMode: GameMode,
    val detection: ModeDetectionResult,
    val maps: List<PracticeMapRecommendation>
)

object PracticeMapRecommender {

    fun detectPrimaryMode(
        profile: PlayerProfile,
        activeTournament: Tournament
    ): ModeDetectionResult {
        val sessions = profile.sessionRecords
        if (sessions.isEmpty()) {
            return ModeDetectionResult(
                detectedMode = activeTournament.mode,
                explanation = "Detectado por tu torneo activo (${activeTournament.mode.label})"
            )
        }

        val counts = sessions.groupingBy { it.mode }.eachCount()
        val topMode = counts.entries
            .sortedWith(
                compareByDescending<Map.Entry<GameMode, Int>> { it.value }
                    .thenByDescending { it.key == activeTournament.mode }
            )
            .first()

        return ModeDetectionResult(
            detectedMode = topMode.key,
            explanation = "Detectado por tus ${topMode.value} partida(s) en ${topMode.key.label}"
        )
    }

    fun recommendForMode(
        mode: GameMode,
        profile: PlayerProfile,
        analytics: ProgressAnalytics,
        activeTournament: Tournament
    ): PracticeRecommendationPlan {
        val detection = detectPrimaryMode(profile, activeTournament)
        val topWeakness = analytics.topNegativeTags.firstOrNull()?.first
        val peripheral = profile.peripheral

        val baseMaps = when (mode) {
            GameMode.SOLO -> listOf(
                PracticeMapRecommendation(
                    id = "solo-realistics",
                    name = "Finest's 1v1 Speed Realistics",
                    islandCode = "7950-6306-4857",
                    creator = "Finestyt",
                    focus = TrainingFocus.PIECE_CONTROL,
                    recommendedMinutes = 20,
                    reason = "Simula duelos 1v1 con inventario real de copa para resolver early y mid-game sin depender de compañero.",
                    priorityTag = "ESENCIAL SOLITARIO"
                ),
                PracticeMapRecommendation(
                    id = "solo-mech-v5",
                    name = "Raider's Mechanics Training V5",
                    islandCode = "2424-4344-7824",
                    creator = "Raider464",
                    focus = TrainingFocus.AIM,
                    recommendedMinutes = 15,
                    reason = "Combina aim tracking, peeks limpios y túneles rápidos antes de entrar a cola en Solitario.",
                    priorityTag = if (peripheral == PeripheralType.KBM) "IDEAL KBM" else "CALENTAMIENTO PRO"
                ),
                PracticeMapRecommendation(
                    id = "solo-turtle",
                    name = "Martoz Turtle Fights FFA",
                    islandCode = "1513-6690-9481",
                    creator = "Martoz",
                    focus = TrainingFocus.SCRIMS,
                    recommendedMinutes = 15,
                    reason = "Entrena presión de terceros, cambios de capa y refreshes rápidos para sobrevivir a zonas móviles.",
                    priorityTag = "ENDGAME & REFRESH"
                )
            )

            GameMode.DUOS -> listOf(
                PracticeMapRecommendation(
                    id = "duos-realistics",
                    name = "Finest's Realistic (1v1 a 4v4)",
                    islandCode = "6078-7811-0032",
                    creator = "Finestyt",
                    focus = TrainingFocus.SCRIMS,
                    recommendedMinutes = 20,
                    reason = "Configura 2v2 con tu dúo para coordinar enfoque de tiro, trades rápidos y splits de materiales.",
                    priorityTag = "SINERGIA 2V2"
                ),
                PracticeMapRecommendation(
                    id = "duos-boxfights",
                    name = "Clix Box Fights",
                    islandCode = "7620-0771-9529",
                    creator = "Pandvil / Clix",
                    focus = TrainingFocus.BOXFIGHTS,
                    recommendedMinutes = 15,
                    reason = "Pulido de ángulos de derecha, retakes de pared y coberturas en pareja dentro de 2 cajas.",
                    priorityTag = if (peripheral == PeripheralType.CONTROLLER) "VENTAJA MANDO" else "BOXFIGHTS DÚO"
                ),
                PracticeMapRecommendation(
                    id = "duos-piece-v3",
                    name = "Piece Control Practice V3",
                    islandCode = "6818-9760-6633",
                    creator = "Raider464",
                    focus = TrainingFocus.PIECE_CONTROL,
                    recommendedMinutes = 15,
                    reason = "Asegura conos y paredes anticipadas para cerrar eliminaciones rápidas antes de que llegue el dúo rival.",
                    priorityTag = "CONTROL DE PIEZAS"
                )
            )

            GameMode.TRIOS -> listOf(
                PracticeMapRecommendation(
                    id = "trios-realistics-3v3",
                    name = "Finest's Realistic (1v1 a 4v4)",
                    islandCode = "6078-7811-0032",
                    creator = "Finestyt",
                    focus = TrainingFocus.SCRIMS,
                    recommendedMinutes = 25,
                    reason = "Modo 3v3 para practicar roles de IGL, Fragger y Support en rotaciones y peleas de mid-game.",
                    priorityTag = "PRÁCTICA 3V3"
                ),
                PracticeMapRecommendation(
                    id = "trios-turtle",
                    name = "Martoz Turtle Fights FFA",
                    islandCode = "1513-6690-9481",
                    creator = "Martoz",
                    focus = TrainingFocus.BOXFIGHTS,
                    recommendedMinutes = 20,
                    reason = "Simula lobbies densos con múltiples equipos rodeando tu tarp y exige comms limpias bajo presión.",
                    priorityTag = "TARP & COMMS"
                ),
                PracticeMapRecommendation(
                    id = "trios-mech-v5",
                    name = "Raider's Mechanics Training V5",
                    islandCode = "2424-4344-7824",
                    creator = "Raider464",
                    focus = TrainingFocus.AIM,
                    recommendedMinutes = 15,
                    reason = "Rutina individual de Storm Surge tags y edición rápida antes de juntarte con el trío.",
                    priorityTag = "SURGE & EDITS"
                )
            )

            GameMode.SQUADS, GameMode.BATTLE_ROYALE -> listOf(
                PracticeMapRecommendation(
                    id = "squads-4v4",
                    name = "Finest's Realistic (1v1 a 4v4)",
                    islandCode = "6078-7811-0032",
                    creator = "Finestyt",
                    focus = TrainingFocus.SCRIMS,
                    recommendedMinutes = 25,
                    reason = "Enfrentamientos 4v4 completos para sincronizar focus de fusil, curaciones y presión coordinada.",
                    priorityTag = if (mode == GameMode.SQUADS) "EQUIPO 4V4" else "ROTACIÓN BR"
                ),
                PracticeMapRecommendation(
                    id = "squads-turtle",
                    name = "Martoz Turtle Fights FFA",
                    islandCode = "1513-6690-9481",
                    creator = "Martoz",
                    focus = TrainingFocus.BOXFIGHTS,
                    recommendedMinutes = 20,
                    reason = "Prepara reflejos cuando múltiples escuadras empujan a la vez en zonas finales cerradas.",
                    priorityTag = "CAOS ENDGAME"
                ),
                PracticeMapRecommendation(
                    id = "squads-aim-range",
                    name = "Teadoh's Shooting Range",
                    islandCode = "2524-6026-4229",
                    creator = "Teadoh",
                    focus = TrainingFocus.AIM,
                    recommendedMinutes = 15,
                    reason = "Ajusta el tracking a media y larga distancia para beammeos en equipo y apertura de peleas.",
                    priorityTag = "TRACKING & BEAMS"
                )
            )

            GameMode.ZERO_BUILD -> listOf(
                PracticeMapRecommendation(
                    id = "zb-shinobi",
                    name = "Shinobi Zero Build Aim Training",
                    islandCode = "4472-5388-8581",
                    creator = "TobyWanShinobi",
                    focus = TrainingFocus.AIM,
                    recommendedMinutes = 20,
                    reason = "Diseñado específicamente para Cero Construcción: tracking de objetivos en movimiento, flicks y cobertura natural.",
                    priorityTag = "TOP CERO CONSTR."
                ),
                PracticeMapRecommendation(
                    id = "zb-teadoh",
                    name = "Teadoh's Shooting Range",
                    islandCode = "2524-6026-4229",
                    creator = "Teadoh",
                    focus = TrainingFocus.AIM,
                    recommendedMinutes = 15,
                    reason = "Escenarios balísticos personalizables para afinar sensibilidad de mira con fusil y escopeta sin construir.",
                    priorityTag = "PRECISIÓN PURA"
                ),
                PracticeMapRecommendation(
                    id = "zb-reload-duels",
                    name = "Every Weapon 1v1v1v1 Reload",
                    islandCode = "2009-6502-5104",
                    creator = "Creative Hub",
                    focus = TrainingFocus.SCRIMS,
                    recommendedMinutes = 15,
                    reason = "Combates constantes a corta/media distancia para practicar cambios de arma, peeks en relieve y reposicionamiento.",
                    priorityTag = "PEEK & MOVIMIENTO"
                )
            )

            GameMode.RELOAD -> listOf(
                PracticeMapRecommendation(
                    id = "reload-weapons",
                    name = "Every Weapon 1v1v1v1 Reload",
                    islandCode = "2009-6502-5104",
                    creator = "Creative Hub",
                    focus = TrainingFocus.BOXFIGHTS,
                    recommendedMinutes = 20,
                    reason = "Usa el loot pool OG/clásico de Recarga para entrenar duelos frenéticos, re-peeks y cambio rápido de objetivo.",
                    priorityTag = "ESENCIAL RECARGA"
                ),
                PracticeMapRecommendation(
                    id = "reload-boxfights",
                    name = "Clix Box Fights",
                    islandCode = "7620-0771-9529",
                    creator = "Pandvil / Clix",
                    focus = TrainingFocus.BOXFIGHTS,
                    recommendedMinutes = 15,
                    reason = "En Recarga hay poco margen de curación; domina boxfights rápidos para rematar bajas antes de que reaparezcan.",
                    priorityTag = "PELEAS RÁPIDAS"
                ),
                PracticeMapRecommendation(
                    id = "reload-turtle",
                    name = "Martoz Turtle Fights FFA",
                    islandCode = "1513-6690-9481",
                    creator = "Martoz",
                    focus = TrainingFocus.SCRIMS,
                    recommendedMinutes = 15,
                    reason = "Prepara las últimas zonas con reapariciones desactivadas y múltiples rivales cayendo desde el aire.",
                    priorityTag = "ÚLTIMA ZONA"
                )
            )
        }

        val adjustedMaps = prioritizeByWeakness(baseMaps, topWeakness)
        return PracticeRecommendationPlan(
            selectedMode = mode,
            detection = detection,
            maps = adjustedMaps
        )
    }

    private fun prioritizeByWeakness(
        maps: List<PracticeMapRecommendation>,
        topWeakness: SelfCritiqueTag?
    ): List<PracticeMapRecommendation> {
        if (topWeakness == null) return maps
        val targetFocus = when (topWeakness) {
            SelfCritiqueTag.MECHANIC_ERROR -> listOf(TrainingFocus.PIECE_CONTROL, TrainingFocus.BOXFIGHTS)
            SelfCritiqueTag.BAD_ROTATION, SelfCritiqueTag.NO_MATS -> listOf(TrainingFocus.SCRIMS)
            else -> emptyList()
        }
        if (targetFocus.isEmpty()) return maps

        val boostedTag = when (topWeakness) {
            SelfCritiqueTag.MECHANIC_ERROR -> "PRIORIDAD: FALLO MECÁNICO"
            SelfCritiqueTag.BAD_ROTATION -> "PRIORIDAD: ROTACIONES"
            SelfCritiqueTag.NO_MATS -> "PRIORIDAD: AHORRO DE MATS"
            else -> ""
        }

        val matching = maps.filter { it.focus in targetFocus }.mapIndexed { idx, item ->
            if (idx == 0 && boostedTag.isNotEmpty()) item.copy(priorityTag = boostedTag) else item
        }
        val others = maps.filterNot { it.focus in targetFocus }
        return matching + others
    }
}
