package com.example.core

enum class Region(val code: String, val label: String) {
    EU("EU", "Europa"),
    NAC("NAC", "NA Central"),
    NAW("NAW", "NA Oeste"),
    BR("BR", "Brasil"),
    ASIA("ASIA", "Asia"),
    ME("ME", "Oriente Medio"),
    OCE("OCE", "Oceanía");

    companion object {
        fun fromCode(code: String): Region? = entries.firstOrNull {
            it.code.equals(code.trim(), ignoreCase = true)
        }
    }
}

enum class GameMode(val label: String, val isTeamMode: Boolean) {
    SOLO("Solitario", false),
    DUOS("Dúos", true),
    TRIOS("Tríos", true),
    SQUADS("Escuadrones", true),
    BATTLE_ROYALE("Battle Royale", true),
    ZERO_BUILD("Cero Construcción", true),
    RELOAD("Modo Recarga", true);

    companion object {
        fun fromLabel(value: String): GameMode? = entries.firstOrNull {
            it.name.equals(value.trim(), ignoreCase = true) ||
                it.label.equals(value.trim(), ignoreCase = true)
        }
    }
}

enum class TournamentStatus(val label: String) {
    LIVE("En directo"),
    UPCOMING("Próximo"),
    FINISHED("Finalizado");

    companion object {
        fun fromValue(value: String): TournamentStatus? = entries.firstOrNull {
            it.name.equals(value.trim(), ignoreCase = true) ||
                it.label.equals(value.trim(), ignoreCase = true)
        }
    }
}

enum class WeaponRarity(val label: String, val sortOrder: Int) {
    COMMON("Común", 1),
    UNCOMMON("Poco común", 2),
    RARE("Rara", 3),
    EPIC("Épica", 4),
    LEGENDARY("Legendaria", 5),
    MYTHIC("Mítica", 6);

    companion object {
        fun fromValue(value: String): WeaponRarity? = entries.firstOrNull {
            it.name.equals(value.trim(), ignoreCase = true) ||
                it.label.equals(value.trim(), ignoreCase = true)
        }
    }
}

enum class RewardCriteriaType(val label: String) {
    PLACEMENT("Por Top / Puesto"),
    VICTORY_ROYALE("Victoria Magistral"),
    PERCENTILE_RANK("Porcentaje / Rango"),
    COSMETIC_THRESHOLD("Cosmético / Puntos");

    companion object {
        fun fromValue(value: String): RewardCriteriaType? = entries.firstOrNull {
            it.name.equals(value.trim(), ignoreCase = true) ||
                it.label.equals(value.trim(), ignoreCase = true)
        }
    }
}

enum class CompetitiveRank(
    val label: String,
    val tierOrder: Int,
    val expectedSessionAvgPoints: Double
) {
    BRONZE_1("Bronce I", 1, 28.0),
    BRONZE_2("Bronce II", 2, 34.0),
    BRONZE_3("Bronce III", 3, 40.0),
    SILVER_1("Plata I", 4, 48.0),
    SILVER_2("Plata II", 5, 55.0),
    SILVER_3("Plata III", 6, 62.0),
    GOLD_1("Oro I", 7, 72.0),
    GOLD_2("Oro II", 8, 82.0),
    GOLD_3("Oro III", 9, 92.0),
    PLATINUM_1("Platino I", 10, 105.0),
    PLATINUM_2("Platino II", 11, 118.0),
    PLATINUM_3("Platino III", 12, 132.0),
    DIAMOND_1("Diamante I", 13, 148.0),
    DIAMOND_2("Diamante II", 14, 165.0),
    DIAMOND_3("Diamante III", 15, 182.0),
    ELITE("Élite", 16, 205.0),
    CHAMPION("As", 17, 230.0),
    UNREAL("Unreal", 18, 260.0);

    companion object {
        fun fromLabel(value: String): CompetitiveRank? = entries.firstOrNull {
            it.name.equals(value.trim(), ignoreCase = true) ||
                it.label.equals(value.trim(), ignoreCase = true)
        }
    }
}

enum class PeripheralType(val label: String, val shortLabel: String) {
    CONTROLLER("Mando (Controller)", "Mando"),
    KBM("Teclado y Ratón (KBM)", "KBM"),
    HYBRID("Híbrido (Mando + KBM)", "Híbrido");

    companion object {
        fun fromValue(value: String): PeripheralType? = entries.firstOrNull {
            it.name.equals(value.trim(), ignoreCase = true) ||
                it.label.equals(value.trim(), ignoreCase = true) ||
                it.shortLabel.equals(value.trim(), ignoreCase = true)
        }
    }
}

enum class ExperienceTier(val label: String, val handicapBonus: Double) {
    UNDER_3M("< 3 meses", 1.8),
    M3_TO_6M("3-6 meses", 1.2),
    M6_TO_12M("6-12 meses", 0.7),
    Y1_TO_2Y("1-2 años", 0.25),
    OVER_2Y("+2 años", 0.0);

    companion object {
        fun fromValue(value: String): ExperienceTier? = entries.firstOrNull {
            it.name.equals(value.trim(), ignoreCase = true) ||
                it.label.equals(value.trim(), ignoreCase = true)
        }
    }
}

enum class UpdateCategory(val label: String) {
    META("META"),
    TOURNAMENTS("TORNEOS"),
    WEAPONS("ARMAS"),
    SYSTEM("SISTEMA");

    companion object {
        fun fromValue(value: String): UpdateCategory? = entries.firstOrNull {
            it.name.equals(value.trim(), ignoreCase = true) ||
                it.label.equals(value.trim(), ignoreCase = true)
        }
    }
}

enum class SelfCritiqueTag(val label: String, val isPositive: Boolean) {
    GOOD_EARLY("Buen early", true),
    SOLID_ENDGAME("Endgame sólido", true),
    BAD_ROTATION("Mala rotación", false),
    MECHANIC_ERROR("Fallo mecánico", false),
    NO_MATS("Sin materiales", false);

    companion object {
        fun fromValue(value: String): SelfCritiqueTag? = entries.firstOrNull {
            it.name.equals(value.trim(), ignoreCase = true) ||
                it.label.equals(value.trim(), ignoreCase = true)
        }
    }
}

enum class TrainingFocus(val label: String) {
    AIM("Aim"),
    PIECE_CONTROL("Piece Control"),
    BOXFIGHTS("Boxfights"),
    SCRIMS("Scrims"),
    VOD_REVIEW("VOD Review");

    companion object {
        fun fromValue(value: String): TrainingFocus? = entries.firstOrNull {
            it.name.equals(value.trim(), ignoreCase = true) ||
                it.label.equals(value.trim(), ignoreCase = true)
        }
    }
}

data class CompetitiveUpdateItem(
    val id: String,
    val category: UpdateCategory,
    val title: String,
    val summary: String,
    val publishedAtMillis: Long
)

data class TrainingScheduleItem(
    val id: String,
    val dayLabel: String,
    val timeLabel: String,
    val focus: TrainingFocus,
    val notes: String,
    val completed: Boolean = false
)

data class PlacementTier(
    val maxRank: Int,
    val label: String,
    val totalPointsAtRank: Int
)

data class ScoringRule(
    val pointsPerElimination: Int,
    val placementPointsTop1To10: Map<Int, Int>,
    val extraTiers: List<PlacementTier> = emptyList(),
    val description: String = ""
)

data class RewardItem(
    val id: String,
    val title: String,
    val criteriaType: RewardCriteriaType,
    val requirementText: String,
    val imageUrl: String
)

data class WeaponItem(
    val id: String,
    val name: String,
    val rarity: WeaponRarity,
    val imageUrl: String,
    val tacticalNote: String
)

data class AmmoBreakdown(
    val light: Int,
    val medium: Int,
    val heavy: Int,
    val shells: Int,
    val rockets: Int
)

data class LootDistribution(
    val id: String,
    val zoneName: String,
    val normalChests: Int,
    val rareChests: Int,
    val ammoBoxes: Int,
    val ammo: AmmoBreakdown,
    val notes: String
)

data class Tournament(
    val id: String,
    val name: String,
    val region: Region,
    val mode: GameMode,
    val teamSizeLabel: String,
    val status: TournamentStatus,
    val minRank: CompetitiveRank,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val sessionDurationMinutes: Int,
    val maxMatchesPerSession: Int,
    val targetPointsDefault: Int,
    val mapName: String,
    val mapImageUrl: String,
    val defaultPoi: String,
    val defaultPlanBPoi: String,
    val defaultRotationNote: String,
    val roundsSummary: String = "Ronda Abierta · Clasificatoria única",
    val scoringRule: ScoringRule,
    val rewards: List<RewardItem>,
    val defaultWeapons: List<WeaponItem>,
    val defaultLoot: List<LootDistribution>
)

data class SeasonHistoryEntry(
    val id: String,
    val seasonName: String,
    val periodLabel: String,
    val rankedChanges: String,
    val mapRotationSummary: String
)

data class SeasonInfo(
    val id: String,
    val name: String,
    val subtitle: String,
    val endTimeMillis: Long,
    val rankedSummary: String,
    val activeMapPool: String
)

data class CompetitiveData(
    val isMockData: Boolean = true,
    val dataVersion: String,
    val lastUpdatedIso: String,
    val activeSeason: SeasonInfo,
    val seasonHistory: List<SeasonHistoryEntry>,
    val tournaments: List<Tournament>,
    val updatesBoard: List<CompetitiveUpdateItem> = emptyList()
)

data class TournamentUserOverride(
    val customMapImageUrl: String = "",
    val poiDropZone: String = "",
    val planBPoiDropZone: String = "",
    val rotationNote: String = "",
    val hudMatchesPlayed: Int = 0,
    val hudManualPointsOffset: Int = 0,
    val hudTargetPoints: Int = 0
)

data class MatchSessionRecord(
    val id: String,
    val tournamentId: String,
    val tournamentName: String,
    val mode: GameMode,
    val teammateOrTeam: String,
    val placement: Int,
    val eliminations: Int,
    val placementPoints: Int,
    val eliminationPoints: Int,
    val totalPoints: Int,
    val mapName: String,
    val notes: String,
    val timestampMillis: Long,
    val playerRankAtMatch: CompetitiveRank,
    val peripheralAtMatch: PeripheralType = PeripheralType.CONTROLLER,
    val isDebutMatch: Boolean = false,
    val critiqueTags: List<SelfCritiqueTag> = emptyList(),
    val debutScore10: Double? = null,
    val debutGrade: String? = null
)

data class PlayerProfile(
    val schemaVersion: Int = 2,
    val playerNick: String = "JugadorPro",
    val peripheral: PeripheralType = PeripheralType.CONTROLLER,
    val sensitivityNotes: String = "Sensibilidad lineal 42%/42%, Deadzone 8%, Editar con L3",
    val experienceTier: ExperienceTier = ExperienceTier.M3_TO_6M,
    val isFirstOfficialTournament: Boolean = true,
    val selectedRank: CompetitiveRank = CompetitiveRank.DIAMOND_1,
    val favoriteTournamentIds: Set<String> = emptySet(),
    val activeTournamentId: String = "fncs-eu-duos-live",
    val tournamentOverrides: Map<String, TournamentUserOverride> = emptyMap(),
    val customWeaponsByTournament: Map<String, List<WeaponItem>> = emptyMap(),
    val customLootByTournament: Map<String, List<LootDistribution>> = emptyMap(),
    val sessionRecords: List<MatchSessionRecord> = emptyList(),
    val trainingAgenda: List<TrainingScheduleItem> = emptyList(),
    val readUpdateIds: Set<String> = emptySet(),
    val feedUrl: String = "",
    val lastProfileUpdateMillis: Long = System.currentTimeMillis()
)
