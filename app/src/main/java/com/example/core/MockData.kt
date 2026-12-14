package com.example.core

/**
 * MOCK_DATA: Datos competitivos iniciales generados dinámicamente respecto a `nowMillis`
 * para validar en tiempo real la ordenación cronológica (EN VIVO -> HOY -> MAÑANA -> DÍAS -> 3 MESES -> FINALIZADO).
 */
object MockData {
    private const val HOUR_MS = 3_600_000L
    private const val DAY_MS = 86_400_000L

    fun createDefaultCompetitiveData(nowMillis: Long = System.currentTimeMillis()): CompetitiveData {
        val brRuleDuos = ScoringRule(
            pointsPerElimination = 4,
            placementPointsTop1To10 = mapOf(
                1 to 65, 2 to 56, 3 to 52, 4 to 48, 5 to 44,
                6 to 40, 7 to 36, 8 to 32, 9 to 28, 10 to 25
            ),
            extraTiers = listOf(
                PlacementTier(15, "Top 15", 18),
                PlacementTier(20, "Top 20", 12),
                PlacementTier(25, "Top 25", 6)
            ),
            description = "65 pts Top 1, desglose Top 1-10 + Top 15/20/25 y 4 pts por eliminación."
        )

        val soloCashRule = ScoringRule(
            pointsPerElimination = 2,
            placementPointsTop1To10 = mapOf(
                1 to 60, 2 to 50, 3 to 45, 4 to 41, 5 to 37,
                6 to 34, 7 to 31, 8 to 28, 9 to 25, 10 to 22
            ),
            extraTiers = listOf(
                PlacementTier(15, "Top 15", 16),
                PlacementTier(25, "Top 25", 10),
                PlacementTier(40, "Top 40", 4)
            ),
            description = "Solo Victory Cash Cup: consistencia Top 10 + 2 pts por eliminación."
        )

        val reloadRule = ScoringRule(
            pointsPerElimination = 3,
            placementPointsTop1To10 = mapOf(
                1 to 40, 2 to 34, 3 to 30, 4 to 26, 5 to 22,
                6 to 18, 7 to 15, 8 to 12, 9 to 9, 10 to 6
            ),
            extraTiers = listOf(
                PlacementTier(12, "Top 12", 4),
                PlacementTier(15, "Top 15", 2)
            ),
            description = "Modo Recarga: ritmo alto, 3 pts por eliminación y escalado directo Top 1-10."
        )

        // Listados intencionadamente desordenados para demostrar que TournamentSort ordena por inmediatez real
        val tournaments = listOf(
            // 1) Dentro de ~3 meses (+92 días)
            Tournament(
                id = "fncs-global-championship-3m",
                name = "FNCS Global Open · Clasificatorio Trimestral",
                region = Region.EU,
                mode = GameMode.DUOS,
                teamSizeLabel = "Dúos (2 jugadores)",
                status = TournamentStatus.UPCOMING,
                minRank = CompetitiveRank.ELITE,
                startTimeMillis = nowMillis + (92 * DAY_MS),
                endTimeMillis = nowMillis + (92 * DAY_MS) + (3 * HOUR_MS),
                sessionDurationMinutes = 180,
                maxMatchesPerSession = 10,
                targetPointsDefault = 275,
                mapName = "Isla Competitiva · Capítulo Activo",
                mapImageUrl = "drawable://img_map_battle_royale",
                defaultPoi = "Ciudadela Central (Cuadrante E5)",
                defaultPlanBPoi = "Aserradero Oeste (Cuadrante C5)",
                defaultRotationNote = "Rotar por puente norte al cerrar 1.ª zona; controlar deadside en 3.ª.",
                roundsSummary = "Ronda 1 Abierta -> Ronda 2 Top 1000 -> Finales Top 50",
                scoringRule = brRuleDuos,
                rewards = listOf(
                    RewardItem("rew-global-1", "Emblema Clasificatorio Global", RewardCriteriaType.PLACEMENT, "Top 50 región EU.", "drawable://img_reward_trophy")
                ),
                defaultWeapons = listOf(
                    WeaponItem("w-glob-1", "Escopeta Voltaic de Corredera", WeaponRarity.LEGENDARY, "drawable://img_weapon_showcase", "Meta de boxfight Tier 1.")
                ),
                defaultLoot = listOf(
                    LootDistribution("l-glob-1", "Ciudadela Central", 20, 5, 25, AmmoBreakdown(200, 260, 40, 70, 4), "Controlar torre norte primero.")
                )
            ),
            // 2) En 4 días
            Tournament(
                id = "zb-trios-4d",
                name = "Zero Build Trios Cup · Sesión Semanal",
                region = Region.NAW,
                mode = GameMode.ZERO_BUILD,
                teamSizeLabel = "Tríos (3 jugadores)",
                status = TournamentStatus.UPCOMING,
                minRank = CompetitiveRank.PLATINUM_1,
                startTimeMillis = nowMillis + (4 * DAY_MS) + (2 * HOUR_MS),
                endTimeMillis = nowMillis + (4 * DAY_MS) + (5 * HOUR_MS),
                sessionDurationMinutes = 180,
                maxMatchesPerSession = 10,
                targetPointsDefault = 205,
                mapName = "Isla Competitiva · Capítulo Activo",
                mapImageUrl = "drawable://img_map_battle_royale",
                defaultPoi = "Mirador Este (Cuadrante H3)",
                defaultPlanBPoi = "Faro Costero (Cuadrante I2)",
                defaultRotationNote = "Priorizar búnker portátil + vehículo blindado antes de 3.ª zona.",
                roundsSummary = "Sesión única de 10 partidas · 3 horas",
                scoringRule = brRuleDuos,
                rewards = listOf(
                    RewardItem("rew-zb-1", "Mochila Táctica Escudo", RewardCriteriaType.PERCENTILE_RANK, "Top 10 % en Cero Construcción.", "drawable://img_reward_trophy")
                ),
                defaultWeapons = listOf(
                    WeaponItem("w-zb-1", "Fusil Tirador Preciso", WeaponRarity.EPIC, "drawable://img_weapon_showcase", "Clave para romper sobrescudos.")
                ),
                defaultLoot = listOf(
                    LootDistribution("l-zb-1", "Mirador Este", 15, 3, 20, AmmoBreakdown(160, 210, 32, 44, 2), "2 búnkeres por jugador.")
                )
            ),
            // 3) Finalizado (-2 días)
            Tournament(
                id = "br-trios-finished",
                name = "Copa Tríos Battle Royale · Edición Pasada",
                region = Region.BR,
                mode = GameMode.TRIOS,
                teamSizeLabel = "Tríos (3 jugadores)",
                status = TournamentStatus.FINISHED,
                minRank = CompetitiveRank.GOLD_2,
                startTimeMillis = nowMillis - (2 * DAY_MS),
                endTimeMillis = nowMillis - (2 * DAY_MS) + (3 * HOUR_MS),
                sessionDurationMinutes = 180,
                maxMatchesPerSession = 10,
                targetPointsDefault = 220,
                mapName = "Isla Competitiva · Capítulo Activo",
                mapImageUrl = "drawable://img_map_battle_royale",
                defaultPoi = "Observatorio Sur (Cuadrante H8)",
                defaultPlanBPoi = "Gasolinera Valle (Cuadrante F8)",
                defaultRotationNote = "Tirolinas hacia el centro si cierra al oeste.",
                roundsSummary = "Evento completado",
                scoringRule = brRuleDuos,
                rewards = listOf(
                    RewardItem("rew-br-1", "Insignia Top 250 BR", RewardCriteriaType.PLACEMENT, "Top 250 clasificación final.", "drawable://img_reward_trophy")
                ),
                defaultWeapons = listOf(
                    WeaponItem("w-br-1", "Escopeta de Corredera Estándar", WeaponRarity.RARE, "drawable://img_weapon_showcase", "Consistente en early game.")
                ),
                defaultLoot = listOf(
                    LootDistribution("l-br-1", "Observatorio Sur", 16, 3, 19, AmmoBreakdown(140, 200, 28, 50, 2), "Rotar con vehículo rápido.")
                )
            ),
            // 4) HOY en unas horas (+4h)
            Tournament(
                id = "solo-victory-today",
                name = "Solo Victory Cash Cup · Hoy",
                region = Region.EU,
                mode = GameMode.SOLO,
                teamSizeLabel = "Solitario (1 jugador)",
                status = TournamentStatus.UPCOMING,
                minRank = CompetitiveRank.GOLD_1,
                startTimeMillis = nowMillis + (4 * HOUR_MS),
                endTimeMillis = nowMillis + (7 * HOUR_MS),
                sessionDurationMinutes = 180,
                maxMatchesPerSession = 10,
                targetPointsDefault = 190,
                mapName = "Isla Competitiva · Capítulo Activo",
                mapImageUrl = "drawable://img_map_battle_royale",
                defaultPoi = "Villa Costera (Cuadrante C7)",
                defaultPlanBPoi = "Muelles del Sur (Cuadrante D9)",
                defaultRotationNote = "Jugar borde de zona hasta Top 25; asegurar tags de rifle antes de 4.ª zona.",
                roundsSummary = "Ronda 1 Clasificatoria (Top 600) -> Final Victory Cup",
                scoringRule = soloCashRule,
                rewards = listOf(
                    RewardItem("rew-solo-1", "Insignia Solo Finals", RewardCriteriaType.PERCENTILE_RANK, "Top 1 % en la sesión clasificatoria.", "drawable://img_reward_trophy"),
                    RewardItem("rew-solo-2", "Premio Directo por Victoria", RewardCriteriaType.VICTORY_ROYALE, "Victoria Magistral en Ronda Final.", "drawable://img_reward_trophy")
                ),
                defaultWeapons = listOf(
                    WeaponItem("w-solo-1", "Escopeta Táctica de Corredera", WeaponRarity.EPIC, "drawable://img_weapon_showcase", "Máxima fiabilidad en boxfights."),
                    WeaponItem("w-solo-2", "Subfusil Táctico Compacto", WeaponRarity.RARE, "drawable://img_weapon_showcase", "Presión a construcciones en 5.ª zona.")
                ),
                defaultLoot = listOf(
                    LootDistribution("l-solo-1", "Villa Costera", 14, 3, 18, AmmoBreakdown(150, 180, 24, 48, 2), "Barco oeste da barriles de escudo.")
                )
            ),
            // 5) MAÑANA (+26h)
            Tournament(
                id = "reload-squads-tomorrow",
                name = "Reload Elite Series · Escuadrones",
                region = Region.NAC,
                mode = GameMode.RELOAD,
                teamSizeLabel = "Escuadrones (4 jugadores)",
                status = TournamentStatus.UPCOMING,
                minRank = CompetitiveRank.DIAMOND_1,
                startTimeMillis = nowMillis + (26 * HOUR_MS),
                endTimeMillis = nowMillis + (29 * HOUR_MS),
                sessionDurationMinutes = 150,
                maxMatchesPerSession = 8,
                targetPointsDefault = 210,
                mapName = "Arena Recarga Compacta",
                mapImageUrl = "drawable://img_map_reload",
                defaultPoi = "Núcleo Central (Sector B2)",
                defaultPlanBPoi = "Complejo Este (Sector D3)",
                defaultRotationNote = "Mantener siempre 1 jugador vivo en altura para reapariciones.",
                roundsSummary = "8 partidas · 2h 30m · Modo Recarga",
                scoringRule = reloadRule,
                rewards = listOf(
                    RewardItem("rew-rel-1", "Envoltorio Tormenta Neón", RewardCriteriaType.COSMETIC_THRESHOLD, "60 puntos o más en la copa.", "drawable://img_reward_trophy"),
                    RewardItem("rew-rel-2", "Pase Top 100 Escuadrones", RewardCriteriaType.PLACEMENT, "Top 100 región NAC.", "drawable://img_reward_trophy")
                ),
                defaultWeapons = listOf(
                    WeaponItem("w-rel-1", "Rifle Mítico de Arena", WeaponRarity.MYTHIC, "drawable://img_weapon_showcase", "Control absoluto desde azoteas."),
                    WeaponItem("w-rel-2", "Escopeta de Combate Rápida", WeaponRarity.LEGENDARY, "drawable://img_weapon_showcase", "Ideal para limpiar reapariciones.")
                ),
                defaultLoot = listOf(
                    LootDistribution("l-rel-1", "Núcleo Central Reload", 22, 6, 28, AmmoBreakdown(220, 260, 40, 80, 6), "Suministros cada 90s.")
                )
            ),
            // 6) EN VIVO ahora mismo (empezó hace 1h, acaba en +2h)
            Tournament(
                id = "fncs-eu-duos-live",
                name = "FNCS Major Clasificatorio · Ronda 2",
                region = Region.EU,
                mode = GameMode.DUOS,
                teamSizeLabel = "Dúos (2 jugadores)",
                status = TournamentStatus.LIVE,
                minRank = CompetitiveRank.PLATINUM_1,
                startTimeMillis = nowMillis - HOUR_MS,
                endTimeMillis = nowMillis + (2 * HOUR_MS),
                sessionDurationMinutes = 180,
                maxMatchesPerSession = 10,
                targetPointsDefault = 245,
                mapName = "Isla Competitiva · Capítulo Activo",
                mapImageUrl = "drawable://img_map_battle_royale",
                defaultPoi = "Santuario Boreal (Cuadrante D4)",
                defaultPlanBPoi = "Estación Norte (Cuadrante E2)",
                defaultRotationNote = "Rotar por puente norte al cerrar 1.ª zona; evitar cruce abierto en F4 si hay surge.",
                roundsSummary = "Ronda 2 en curso · Top 250 pasan a Semifinales",
                scoringRule = brRuleDuos,
                rewards = listOf(
                    RewardItem("rew-fncs-1", "Paraguas Cibernético FNCS", RewardCriteriaType.VICTORY_ROYALE, "1 Victoria Magistral en sesión clasificatoria.", "drawable://img_reward_trophy"),
                    RewardItem("rew-fncs-2", "Pase Semifinales Major", RewardCriteriaType.PLACEMENT, "Top 50 EU al término de las 10 partidas.", "drawable://img_reward_trophy"),
                    RewardItem("rew-fncs-3", "Grafiti Táctico Élite", RewardCriteriaType.COSMETIC_THRESHOLD, "150 puntos acumulados en la sesión.", "drawable://img_reward_trophy")
                ),
                defaultWeapons = listOf(
                    WeaponItem("w-fncs-1", "Escopeta Voltaic de Corredera", WeaponRarity.LEGENDARY, "drawable://img_weapon_showcase", "Principal para boxfight; mejorar en banco cercano."),
                    WeaponItem("w-fncs-2", "Fusil de Asalto Aether-X con Mira", WeaponRarity.EPIC, "drawable://img_weapon_showcase", "Clave para tags de Storm Surge en 3.ª-4.ª zona."),
                    WeaponItem("w-fncs-3", "Granadas de Choque x6", WeaponRarity.RARE, "drawable://img_weapon_showcase", "Rotación tardía sin gastar materiales.")
                ),
                defaultLoot = listOf(
                    LootDistribution("l-fncs-1", "Santuario Boreal (Plan A)", 18, 4, 24, AmmoBreakdown(180, 240, 36, 64, 4), "1 jugador torre oeste, 2.º almacén sur."),
                    LootDistribution("l-fncs-2", "Estación Norte (Plan B)", 9, 2, 14, AmmoBreakdown(110, 150, 18, 38, 0), "Split seguro si caen 2+ dúos en Santuario.")
                )
            )
        )

        val updates = listOf(
            CompetitiveUpdateItem(
                id = "upd-meta-1",
                category = UpdateCategory.META,
                title = "Ajuste de Storm Surge en Dúos y Tríos",
                summary = "El umbral de daño en 3.ª y 4.ª zona baja un 8 % en lobbies de clasificatoria; prioriza tags tempranos con fusil con mira.",
                publishedAtMillis = nowMillis - (2 * HOUR_MS)
            ),
            CompetitiveUpdateItem(
                id = "upd-weapons-2",
                category = UpdateCategory.WEAPONS,
                title = "Balanceo de Escopeta Voltaic y Choque x6",
                summary = "La Escopeta Voltaic legendaria mantiene 185 de daño máximo; las Granadas de Choque suben su spawn en cofres raros.",
                publishedAtMillis = nowMillis - (10 * HOUR_MS)
            ),
            CompetitiveUpdateItem(
                id = "upd-tourn-3",
                category = UpdateCategory.TOURNAMENTS,
                title = "Calendario Solo Victory Cash Cup y Reload Elite",
                summary = "Confirmadas las ventanas locales de hoy y mañana con límite de 10 y 8 partidas respectivamente.",
                publishedAtMillis = nowMillis - DAY_MS
            ),
            CompetitiveUpdateItem(
                id = "upd-sys-4",
                category = UpdateCategory.SYSTEM,
                title = "Coach IA Táctico y Nota de Debut activos",
                summary = "Ya puedes evaluar tu primer torneo oficial (S/A/B/C/D), comparar Mando vs KBM y consultar al Coach offline u online.",
                publishedAtMillis = nowMillis - (2 * DAY_MS)
            )
        )

        val activeSeason = SeasonInfo(
            id = "ch-comp-pro-mock",
            name = "Temporada Competitiva · Operación Tormenta (MOCK_DATA)",
            subtitle = "Circuito Major + Reload Elite Series",
            endTimeMillis = nowMillis + (18 * DAY_MS) + (7 * HOUR_MS),
            rankedSummary = "Multiplicador optimizado en Top 10, Storm Surge ajustado y protección de rango hasta Oro III.",
            activeMapPool = "Isla Competitiva Principal + Arena Recarga Compacta"
        )

        val history = listOf(
            SeasonHistoryEntry(
                id = "hist-1",
                seasonName = "Temporada Anterior · Asedio Orbital",
                periodLabel = "Septiembre - Noviembre",
                rankedChanges = "Reducción de puntos por eliminación temprana a 2 pts y refuerzo del Top 1-5.",
                mapRotationSummary = "Entrada de Santuario Boreal y rotación de 2 POIs costeros."
            ),
            SeasonHistoryEntry(
                id = "hist-2",
                seasonName = "Temporada Previa · Núcleo Cero",
                periodLabel = "Junio - Agosto",
                rankedChanges = "Estreno de Modo Recarga en copas semanales y separación de loot BR/Cero Construcción.",
                mapRotationSummary = "Lanzamiento de Arena Recarga Compacta."
            )
        )

        return CompetitiveData(
            isMockData = true,
            dataVersion = "2026.12-pro.2",
            lastUpdatedIso = Countdown.formatLocalDateTime(nowMillis),
            activeSeason = activeSeason,
            seasonHistory = history,
            tournaments = tournaments,
            updatesBoard = updates
        )
    }

    fun createInitialSampleSessions(nowMillis: Long = System.currentTimeMillis()): List<MatchSessionRecord> {
        return listOf(
            MatchSessionRecord(
                id = "sess-mock-1",
                tournamentId = "fncs-eu-duos-live",
                tournamentName = "FNCS Major Clasificatorio · Ronda 2",
                mode = GameMode.DUOS,
                teammateOrTeam = "Duo: KairoFN",
                placement = 14,
                eliminations = 3,
                placementPoints = 18,
                eliminationPoints = 12,
                totalPoints = 30,
                mapName = "Isla Competitiva · Capítulo Activo",
                notes = "Faltó ángulo de altura en 5.ª zona.",
                timestampMillis = nowMillis - (4 * DAY_MS),
                playerRankAtMatch = CompetitiveRank.PLATINUM_3,
                peripheralAtMatch = PeripheralType.CONTROLLER,
                isDebutMatch = true,
                critiqueTags = listOf(SelfCritiqueTag.GOOD_EARLY, SelfCritiqueTag.BAD_ROTATION),
                debutScore10 = 7.4,
                debutGrade = "B"
            ),
            MatchSessionRecord(
                id = "sess-mock-2",
                tournamentId = "fncs-eu-duos-live",
                tournamentName = "FNCS Major Clasificatorio · Ronda 2",
                mode = GameMode.DUOS,
                teammateOrTeam = "Duo: KairoFN",
                placement = 7,
                eliminations = 5,
                placementPoints = 36,
                eliminationPoints = 20,
                totalPoints = 56,
                mapName = "Isla Competitiva · Capítulo Activo",
                notes = "Gran rotación con choque en zona móvil.",
                timestampMillis = nowMillis - (3 * DAY_MS),
                playerRankAtMatch = CompetitiveRank.DIAMOND_1,
                peripheralAtMatch = PeripheralType.CONTROLLER,
                isDebutMatch = true,
                critiqueTags = listOf(SelfCritiqueTag.SOLID_ENDGAME),
                debutScore10 = 8.7,
                debutGrade = "A"
            ),
            MatchSessionRecord(
                id = "sess-mock-3",
                tournamentId = "fncs-eu-duos-live",
                tournamentName = "FNCS Major Clasificatorio · Ronda 2",
                mode = GameMode.DUOS,
                teammateOrTeam = "Duo: KairoFN",
                placement = 4,
                eliminations = 6,
                placementPoints = 48,
                eliminationPoints = 24,
                totalPoints = 72,
                mapName = "Isla Competitiva · Capítulo Activo",
                notes = "Top 4 sólido, buenos tags de Surge desde colina norte.",
                timestampMillis = nowMillis - (2 * DAY_MS),
                playerRankAtMatch = CompetitiveRank.DIAMOND_1,
                peripheralAtMatch = PeripheralType.CONTROLLER,
                critiqueTags = listOf(SelfCritiqueTag.GOOD_EARLY, SelfCritiqueTag.SOLID_ENDGAME)
            ),
            MatchSessionRecord(
                id = "sess-mock-4",
                tournamentId = "fncs-eu-duos-live",
                tournamentName = "FNCS Major Clasificatorio · Ronda 2",
                mode = GameMode.DUOS,
                teammateOrTeam = "Duo: KairoFN",
                placement = 2,
                eliminations = 7,
                placementPoints = 56,
                eliminationPoints = 28,
                totalPoints = 84,
                mapName = "Isla Competitiva · Capítulo Activo",
                notes = "Top 2 ajustado en tarping final.",
                timestampMillis = nowMillis - DAY_MS,
                playerRankAtMatch = CompetitiveRank.DIAMOND_1,
                peripheralAtMatch = PeripheralType.CONTROLLER,
                critiqueTags = listOf(SelfCritiqueTag.SOLID_ENDGAME)
            ),
            MatchSessionRecord(
                id = "sess-mock-5",
                tournamentId = "solo-victory-today",
                tournamentName = "Solo Victory Cash Cup · Hoy",
                mode = GameMode.SOLO,
                teammateOrTeam = "",
                placement = 12,
                eliminations = 2,
                placementPoints = 16,
                eliminationPoints = 4,
                totalPoints = 20,
                mapName = "Isla Competitiva · Capítulo Activo",
                notes = "Buen posicionamiento sin riesgo hasta Top 15.",
                timestampMillis = nowMillis - (3 * DAY_MS),
                playerRankAtMatch = CompetitiveRank.DIAMOND_1,
                peripheralAtMatch = PeripheralType.KBM,
                critiqueTags = listOf(SelfCritiqueTag.NO_MATS)
            ),
            MatchSessionRecord(
                id = "sess-mock-6",
                tournamentId = "solo-victory-today",
                tournamentName = "Solo Victory Cash Cup · Hoy",
                mode = GameMode.SOLO,
                teammateOrTeam = "",
                placement = 5,
                eliminations = 4,
                placementPoints = 37,
                eliminationPoints = 8,
                totalPoints = 45,
                mapName = "Isla Competitiva · Capítulo Activo",
                notes = "Top 5 en solo aprovechando refresh en 6.ª tormenta.",
                timestampMillis = nowMillis - (12 * HOUR_MS),
                playerRankAtMatch = CompetitiveRank.DIAMOND_1,
                peripheralAtMatch = PeripheralType.KBM,
                critiqueTags = listOf(SelfCritiqueTag.SOLID_ENDGAME)
            )
        )
    }

    fun createInitialTrainingAgenda(): List<TrainingScheduleItem> = listOf(
        TrainingScheduleItem("tr-1", "Lunes", "18:00", TrainingFocus.AIM, "Tracking en mapa KovaaK/Creative + Aim Duel 20 min", true),
        TrainingScheduleItem("tr-2", "Miércoles", "19:00", TrainingFocus.PIECE_CONTROL, "Túneles y edits diagonales en Boxfight 1v1", false),
        TrainingScheduleItem("tr-3", "Viernes", "20:00", TrainingFocus.SCRIMS, "3 partidas de Scrims simulando 4.ª-8.ª tormenta", false)
    )
}
