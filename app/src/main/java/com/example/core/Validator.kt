package com.example.core

import org.json.JSONObject

sealed class ValidationResult<out T> {
    data class Valid<T>(val data: T, val warnings: List<String> = emptyList()) : ValidationResult<T>()
    data class Invalid(val errorMessage: String) : ValidationResult<Nothing>()
}

object Validator {
    private val ALLOWED_RELATIVE_PREFIXES = listOf("/maps/", "/weapons/", "/rewards/", "/icons/")
    private val ALLOWED_DRAWABLES = setOf(
        "drawable://img_map_battle_royale",
        "drawable://img_map_reload",
        "drawable://img_reward_trophy",
        "drawable://img_weapon_showcase"
    )
    private val DATA_IMAGE_REGEX = Regex("^data:image/(png|jpeg|jpg|webp|gif);base64,[A-Za-z0-9+/=]+$")

    fun isValidImageUrl(rawUrl: String): Boolean {
        val url = rawUrl.trim()
        if (url.isEmpty() || url.length > 200_000) return false
        val lower = url.lowercase()
        if (lower.startsWith("javascript:") || lower.startsWith("vbscript:") ||
            lower.startsWith("file:") || lower.startsWith("http:") ||
            lower.contains("..") || url.any { it.isWhitespace() || it.code < 32 }
        ) {
            return false
        }
        if (url in ALLOWED_DRAWABLES) return true
        if (ALLOWED_RELATIVE_PREFIXES.any { url.startsWith(it) && url.length > it.length }) {
            return true
        }
        if (lower.startsWith("https://")) {
            val afterScheme = url.substring(8)
            val host = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
            return host.contains('.') && host.length >= 3
        }
        if (lower.startsWith("data:image/")) {
            return DATA_IMAGE_REGEX.matches(url)
        }
        return false
    }

    fun sanitizeImageUrl(rawUrl: String, fallback: String): String {
        val trimmed = rawUrl.trim()
        return if (isValidImageUrl(trimmed)) trimmed else fallback
    }

    fun isValidHttpsFeedUrl(rawUrl: String): Boolean {
        val url = rawUrl.trim()
        if (!url.lowercase().startsWith("https://")) return false
        if (url.any { it.isWhitespace() || it.code < 32 }) return false
        val host = url.substring(8).substringBefore('/').substringBefore('?').substringBefore('#')
        return host.contains('.') && host.length >= 3
    }

    fun parseAndValidateProfileJson(rawJson: String): ValidationResult<PlayerProfile> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult.Invalid("El archivo JSON del perfil está vacío. Se mantienen los datos actuales.")
        }
        return try {
            val root = JSONObject(trimmed)
            if (!root.has("schemaVersion") || !root.has("selectedRank")) {
                return ValidationResult.Invalid("Esquema de perfil inválido: faltan campos obligatorios.")
            }
            val schemaVersion = root.optInt("schemaVersion", -1)
            if (schemaVersion !in 1..10) {
                return ValidationResult.Invalid("Versión de esquema de perfil no compatible ($schemaVersion).")
            }
            val rankStr = root.optString("selectedRank", "")
            val rank = CompetitiveRank.fromLabel(rankStr)
                ?: return ValidationResult.Invalid("Rango competitivo no reconocido: '$rankStr'.")

            val warnings = mutableListOf<String>()
            val nick = root.optString("playerNick", "JugadorPro").ifBlank { "JugadorPro" }.take(30)
            val peripheral = PeripheralType.fromValue(root.optString("peripheral", "Mando")) ?: PeripheralType.CONTROLLER
            val sensNotes = root.optString("sensitivityNotes", "").take(240)
            val expTier = ExperienceTier.fromValue(root.optString("experienceTier", "3-6 meses")) ?: ExperienceTier.M3_TO_6M
            val isFirstOfficial = root.optBoolean("isFirstOfficialTournament", true)

            val activeTournamentId = root.optString("activeTournamentId", "fncs-eu-duos-live")
                .ifBlank { "fncs-eu-duos-live" }
                .take(100)

            val feedUrlRaw = root.optString("feedUrl", "").trim()
            val feedUrl = if (feedUrlRaw.isEmpty() || isValidHttpsFeedUrl(feedUrlRaw)) {
                feedUrlRaw
            } else {
                warnings += "Se descartó la URL de feed por no usar HTTPS válido."
                ""
            }

            val favorites = mutableSetOf<String>()
            val favArray = root.optJSONArray("favoriteTournamentIds")
            if (favArray != null) {
                for (i in 0 until favArray.length()) {
                    val id = favArray.optString(i, "").trim()
                    if (id.isNotEmpty() && id.length <= 100) favorites += id
                }
            }

            val readUpdates = mutableSetOf<String>()
            val readArr = root.optJSONArray("readUpdateIds")
            if (readArr != null) {
                for (i in 0 until readArr.length()) {
                    val id = readArr.optString(i, "").trim()
                    if (id.isNotEmpty() && id.length <= 100) readUpdates += id
                }
            }

            val overrides = mutableMapOf<String, TournamentUserOverride>()
            val overridesObj = root.optJSONObject("tournamentOverrides")
            if (overridesObj != null) {
                val keys = overridesObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next().take(100)
                    val item = overridesObj.optJSONObject(key) ?: continue
                    val rawImg = item.optString("customMapImageUrl", "").trim()
                    val safeImg = if (rawImg.isEmpty()) "" else if (isValidImageUrl(rawImg)) rawImg else {
                        warnings += "Se bloqueó una URL de mapa no segura en $key."
                        ""
                    }
                    overrides[key] = TournamentUserOverride(
                        customMapImageUrl = safeImg,
                        poiDropZone = item.optString("poiDropZone", "").take(160),
                        planBPoiDropZone = item.optString("planBPoiDropZone", "").take(160),
                        rotationNote = item.optString("rotationNote", "").take(500),
                        hudMatchesPlayed = item.optInt("hudMatchesPlayed", 0).coerceIn(0, 100),
                        hudManualPointsOffset = item.optInt("hudManualPointsOffset", 0).coerceIn(-1000, 5000),
                        hudTargetPoints = item.optInt("hudTargetPoints", 0).coerceIn(0, 5000)
                    )
                }
            }

            val customWeapons = mutableMapOf<String, List<WeaponItem>>()
            val weaponsObj = root.optJSONObject("customWeaponsByTournament")
            if (weaponsObj != null) {
                val keys = weaponsObj.keys()
                while (keys.hasNext()) {
                    val tId = keys.next().take(100)
                    val arr = weaponsObj.optJSONArray(tId) ?: continue
                    val list = mutableListOf<WeaponItem>()
                    for (i in 0 until arr.length()) {
                        val w = arr.optJSONObject(i) ?: continue
                        val name = w.optString("name", "").trim()
                        if (name.isEmpty()) continue
                        val rarity = WeaponRarity.fromValue(w.optString("rarity", "Rara")) ?: WeaponRarity.RARE
                        val imgRaw = w.optString("imageUrl", "")
                        val safeImg = sanitizeImageUrl(imgRaw, "drawable://img_weapon_showcase")
                        if (imgRaw.isNotBlank() && safeImg != imgRaw.trim()) {
                            warnings += "Imagen de arma bloqueada por seguridad en '$name'."
                        }
                        list += WeaponItem(
                            id = w.optString("id", "w-$i-$tId").take(80),
                            name = name.take(80),
                            rarity = rarity,
                            imageUrl = safeImg,
                            tacticalNote = w.optString("tacticalNote", "").take(300)
                        )
                    }
                    customWeapons[tId] = list
                }
            }

            val customLoot = mutableMapOf<String, List<LootDistribution>>()
            val lootObj = root.optJSONObject("customLootByTournament")
            if (lootObj != null) {
                val keys = lootObj.keys()
                while (keys.hasNext()) {
                    val tId = keys.next().take(100)
                    val arr = lootObj.optJSONArray(tId) ?: continue
                    val list = mutableListOf<LootDistribution>()
                    for (i in 0 until arr.length()) {
                        val l = arr.optJSONObject(i) ?: continue
                        val zone = l.optString("zoneName", "").trim()
                        if (zone.isEmpty()) continue
                        val ammoObj = l.optJSONObject("ammo") ?: JSONObject()
                        list += LootDistribution(
                            id = l.optString("id", "l-$i-$tId").take(80),
                            zoneName = zone.take(100),
                            normalChests = l.optInt("normalChests", 0).coerceIn(0, 500),
                            rareChests = l.optInt("rareChests", 0).coerceIn(0, 500),
                            ammoBoxes = l.optInt("ammoBoxes", 0).coerceIn(0, 500),
                            ammo = AmmoBreakdown(
                                light = ammoObj.optInt("light", 0).coerceIn(0, 9999),
                                medium = ammoObj.optInt("medium", 0).coerceIn(0, 9999),
                                heavy = ammoObj.optInt("heavy", 0).coerceIn(0, 9999),
                                shells = ammoObj.optInt("shells", 0).coerceIn(0, 9999),
                                rockets = ammoObj.optInt("rockets", 0).coerceIn(0, 9999)
                            ),
                            notes = l.optString("notes", "").take(400)
                        )
                    }
                    customLoot[tId] = list
                }
            }

            val agenda = mutableListOf<TrainingScheduleItem>()
            val agendaArr = root.optJSONArray("trainingAgenda")
            if (agendaArr != null) {
                for (i in 0 until agendaArr.length()) {
                    val item = agendaArr.optJSONObject(i) ?: continue
                    val day = item.optString("dayLabel", "").trim()
                    if (day.isEmpty()) continue
                    agenda += TrainingScheduleItem(
                        id = item.optString("id", "tr-$i").take(80),
                        dayLabel = day.take(40),
                        timeLabel = item.optString("timeLabel", "18:00").take(20),
                        focus = TrainingFocus.fromValue(item.optString("focus", "Aim")) ?: TrainingFocus.AIM,
                        notes = item.optString("notes", "").take(250),
                        completed = item.optBoolean("completed", false)
                    )
                }
            }

            val sessions = mutableListOf<MatchSessionRecord>()
            val sessionsArr = root.optJSONArray("sessionRecords")
            if (sessionsArr != null) {
                for (i in 0 until sessionsArr.length()) {
                    val s = sessionsArr.optJSONObject(i) ?: continue
                    val placement = s.optInt("placement", -1)
                    val elims = s.optInt("eliminations", -1)
                    val totalPts = s.optInt("totalPoints", -1)
                    if (placement !in 1..100 || elims < 0 || totalPts < 0) {
                        warnings += "Se omitió una sesión corrupta en el índice $i."
                        continue
                    }
                    val mode = GameMode.fromLabel(s.optString("mode", "Solitario")) ?: GameMode.SOLO
                    val matchRank = CompetitiveRank.fromLabel(s.optString("playerRankAtMatch", rank.label)) ?: rank
                    val matchPeripheral = PeripheralType.fromValue(s.optString("peripheralAtMatch", peripheral.shortLabel)) ?: peripheral
                    val tags = mutableListOf<SelfCritiqueTag>()
                    val tagsArr = s.optJSONArray("critiqueTags")
                    if (tagsArr != null) {
                        for (j in 0 until tagsArr.length()) {
                            SelfCritiqueTag.fromValue(tagsArr.optString(j, ""))?.let { tags += it }
                        }
                    }
                    val debutScore = if (s.has("debutScore10") && !s.isNull("debutScore10")) {
                        s.optDouble("debutScore10", -1.0).takeIf { it in 1.0..10.0 }
                    } else null
                    val debutGrade = s.optString("debutGrade", "").takeIf { it.isNotBlank() }

                    sessions += MatchSessionRecord(
                        id = s.optString("id", "imp-$i-${System.currentTimeMillis()}").take(80),
                        tournamentId = s.optString("tournamentId", "custom").take(100),
                        tournamentName = s.optString("tournamentName", "Torneo registrado").take(120),
                        mode = mode,
                        teammateOrTeam = s.optString("teammateOrTeam", "").take(80),
                        placement = placement,
                        eliminations = elims.coerceAtMost(99),
                        placementPoints = s.optInt("placementPoints", 0).coerceAtLeast(0),
                        eliminationPoints = s.optInt("eliminationPoints", 0).coerceAtLeast(0),
                        totalPoints = totalPts,
                        mapName = s.optString("mapName", "Isla Competitiva").take(100),
                        notes = s.optString("notes", "").take(400),
                        timestampMillis = s.optLong("timestampMillis", System.currentTimeMillis()),
                        playerRankAtMatch = matchRank,
                        peripheralAtMatch = matchPeripheral,
                        isDebutMatch = s.optBoolean("isDebutMatch", false),
                        critiqueTags = tags,
                        debutScore10 = debutScore,
                        debutGrade = debutGrade
                    )
                }
            }

            val profile = PlayerProfile(
                schemaVersion = 2,
                playerNick = nick,
                peripheral = peripheral,
                sensitivityNotes = sensNotes,
                experienceTier = expTier,
                isFirstOfficialTournament = isFirstOfficial,
                selectedRank = rank,
                favoriteTournamentIds = favorites,
                activeTournamentId = activeTournamentId,
                tournamentOverrides = overrides,
                customWeaponsByTournament = customWeapons,
                customLootByTournament = customLoot,
                sessionRecords = sessions,
                trainingAgenda = agenda,
                readUpdateIds = readUpdates,
                feedUrl = feedUrl,
                lastProfileUpdateMillis = root.optLong("lastProfileUpdateMillis", System.currentTimeMillis())
            )
            ValidationResult.Valid(profile, warnings)
        } catch (e: Exception) {
            ValidationResult.Invalid("JSON inválido o corrupto: ${e.message ?: "error de formato"}. Se conservan los datos anteriores.")
        }
    }

    fun parseAndValidateCompetitiveFeedJson(rawJson: String): ValidationResult<CompetitiveData> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult.Invalid("El feed competitivo está vacío. Se mantienen los datos vigentes.")
        }
        return try {
            val root = JSONObject(trimmed)
            val dataVersion = root.optString("dataVersion", "").trim()
            val seasonObj = root.optJSONObject("activeSeason")
            val tournamentsArr = root.optJSONArray("tournaments")
            if (dataVersion.isEmpty() || seasonObj == null || tournamentsArr == null || tournamentsArr.length() == 0) {
                return ValidationResult.Invalid("El feed no contiene dataVersion, activeSeason o torneos válidos.")
            }

            val warnings = mutableListOf<String>()
            val activeSeason = SeasonInfo(
                id = seasonObj.optString("id", "season-feed").take(80),
                name = seasonObj.optString("name", "Temporada Competitiva").take(120),
                subtitle = seasonObj.optString("subtitle", "").take(120),
                endTimeMillis = seasonObj.optLong("endTimeMillis", System.currentTimeMillis() + 86_400_000L * 14),
                rankedSummary = seasonObj.optString("rankedSummary", "").take(400),
                activeMapPool = seasonObj.optString("activeMapPool", "").take(200)
            )

            val historyList = mutableListOf<SeasonHistoryEntry>()
            val histArr = root.optJSONArray("seasonHistory")
            if (histArr != null) {
                for (i in 0 until histArr.length()) {
                    val h = histArr.optJSONObject(i) ?: continue
                    val name = h.optString("seasonName", "").trim()
                    if (name.isEmpty()) continue
                    historyList += SeasonHistoryEntry(
                        id = h.optString("id", "sh-$i").take(80),
                        seasonName = name.take(100),
                        periodLabel = h.optString("periodLabel", "").take(80),
                        rankedChanges = h.optString("rankedChanges", "").take(300),
                        mapRotationSummary = h.optString("mapRotationSummary", "").take(300)
                    )
                }
            }

            val updatesList = mutableListOf<CompetitiveUpdateItem>()
            val updArr = root.optJSONArray("updatesBoard")
            if (updArr != null) {
                for (i in 0 until updArr.length()) {
                    val u = updArr.optJSONObject(i) ?: continue
                    val title = u.optString("title", "").trim()
                    if (title.isEmpty()) continue
                    updatesList += CompetitiveUpdateItem(
                        id = u.optString("id", "upd-$i").take(80),
                        category = UpdateCategory.fromValue(u.optString("category", "META")) ?: UpdateCategory.META,
                        title = title.take(120),
                        summary = u.optString("summary", "").take(400),
                        publishedAtMillis = u.optLong("publishedAtMillis", System.currentTimeMillis())
                    )
                }
            }

            val parsedTournaments = mutableListOf<Tournament>()
            for (i in 0 until tournamentsArr.length()) {
                val t = tournamentsArr.optJSONObject(i) ?: continue
                val id = t.optString("id", "").trim()
                val name = t.optString("name", "").trim()
                if (id.isEmpty() || name.isEmpty()) continue

                val region = Region.fromCode(t.optString("region", "EU")) ?: Region.EU
                val mode = GameMode.fromLabel(t.optString("mode", "Dúos")) ?: GameMode.DUOS
                val status = TournamentStatus.fromValue(t.optString("status", "Próximo")) ?: TournamentStatus.UPCOMING
                val minRank = CompetitiveRank.fromLabel(t.optString("minRank", "Oro I")) ?: CompetitiveRank.GOLD_1

                val scoringObj = t.optJSONObject("scoringRule")
                val top10Map = mutableMapOf<Int, Int>()
                val top10Obj = scoringObj?.optJSONObject("placementPointsTop1To10")
                for (pos in 1..10) {
                    val defaultPts = (11 - pos) * 4 + if (pos == 1) 15 else 0
                    top10Map[pos] = top10Obj?.optInt(pos.toString(), defaultPts)?.coerceAtLeast(0) ?: defaultPts
                }

                val extraTiers = mutableListOf<PlacementTier>()
                val extraArr = scoringObj?.optJSONArray("extraTiers")
                if (extraArr != null) {
                    for (j in 0 until extraArr.length()) {
                        val tier = extraArr.optJSONObject(j) ?: continue
                        val maxRank = tier.optInt("maxRank", -1)
                        val pts = tier.optInt("totalPointsAtRank", -1)
                        if (maxRank in 11..100 && pts >= 0) {
                            extraTiers += PlacementTier(
                                maxRank = maxRank,
                                label = tier.optString("label", "Top $maxRank").take(30),
                                totalPointsAtRank = pts
                            )
                        }
                    }
                }

                val rawMapImg = t.optString("mapImageUrl", "")
                val safeMapImg = sanitizeImageUrl(rawMapImg, "drawable://img_map_battle_royale")
                if (rawMapImg.isNotBlank() && safeMapImg != rawMapImg.trim()) {
                    warnings += "Imagen de mapa insegura reemplazada en '$name'."
                }

                val rewards = mutableListOf<RewardItem>()
                val rewArr = t.optJSONArray("rewards")
                if (rewArr != null) {
                    for (j in 0 until rewArr.length()) {
                        val r = rewArr.optJSONObject(j) ?: continue
                        val title = r.optString("title", "").trim()
                        if (title.isEmpty()) continue
                        rewards += RewardItem(
                            id = r.optString("id", "rew-$i-$j").take(80),
                            title = title.take(100),
                            criteriaType = RewardCriteriaType.fromValue(r.optString("criteriaType", ""))
                                ?: RewardCriteriaType.PLACEMENT,
                            requirementText = r.optString("requirementText", "").take(250),
                            imageUrl = sanitizeImageUrl(
                                r.optString("imageUrl", ""),
                                "drawable://img_reward_trophy"
                            )
                        )
                    }
                }

                val weapons = mutableListOf<WeaponItem>()
                val wArr = t.optJSONArray("defaultWeapons")
                if (wArr != null) {
                    for (j in 0 until wArr.length()) {
                        val w = wArr.optJSONObject(j) ?: continue
                        val wName = w.optString("name", "").trim()
                        if (wName.isEmpty()) continue
                        weapons += WeaponItem(
                            id = w.optString("id", "w-$i-$j").take(80),
                            name = wName.take(80),
                            rarity = WeaponRarity.fromValue(w.optString("rarity", "Rara")) ?: WeaponRarity.RARE,
                            imageUrl = sanitizeImageUrl(
                                w.optString("imageUrl", ""),
                                "drawable://img_weapon_showcase"
                            ),
                            tacticalNote = w.optString("tacticalNote", "").take(300)
                        )
                    }
                }

                val lootList = mutableListOf<LootDistribution>()
                val lArr = t.optJSONArray("defaultLoot")
                if (lArr != null) {
                    for (j in 0 until lArr.length()) {
                        val l = lArr.optJSONObject(j) ?: continue
                        val zone = l.optString("zoneName", "").trim()
                        if (zone.isEmpty()) continue
                        val ammo = l.optJSONObject("ammo") ?: JSONObject()
                        lootList += LootDistribution(
                            id = l.optString("id", "l-$i-$j").take(80),
                            zoneName = zone.take(100),
                            normalChests = l.optInt("normalChests", 0).coerceIn(0, 500),
                            rareChests = l.optInt("rareChests", 0).coerceIn(0, 500),
                            ammoBoxes = l.optInt("ammoBoxes", 0).coerceIn(0, 500),
                            ammo = AmmoBreakdown(
                                light = ammo.optInt("light", 0).coerceIn(0, 9999),
                                medium = ammo.optInt("medium", 0).coerceIn(0, 9999),
                                heavy = ammo.optInt("heavy", 0).coerceIn(0, 9999),
                                shells = ammo.optInt("shells", 0).coerceIn(0, 9999),
                                rockets = ammo.optInt("rockets", 0).coerceIn(0, 9999)
                            ),
                            notes = l.optString("notes", "").take(300)
                        )
                    }
                }

                parsedTournaments += Tournament(
                    id = id.take(100),
                    name = name.take(120),
                    region = region,
                    mode = mode,
                    teamSizeLabel = t.optString("teamSizeLabel", mode.label).take(60),
                    status = status,
                    minRank = minRank,
                    startTimeMillis = t.optLong("startTimeMillis", System.currentTimeMillis() + 3_600_000L),
                    endTimeMillis = t.optLong("endTimeMillis", System.currentTimeMillis() + 14_400_000L),
                    sessionDurationMinutes = t.optInt("sessionDurationMinutes", 180).coerceIn(30, 600),
                    maxMatchesPerSession = t.optInt("maxMatchesPerSession", 10).coerceIn(1, 50),
                    targetPointsDefault = t.optInt("targetPointsDefault", 200).coerceIn(10, 2000),
                    mapName = t.optString("mapName", "Isla Competitiva").take(100),
                    mapImageUrl = safeMapImg,
                    defaultPoi = t.optString("defaultPoi", "Sin POI asignado").take(120),
                    defaultPlanBPoi = t.optString("defaultPlanBPoi", "Split seguro secundario").take(120),
                    defaultRotationNote = t.optString("defaultRotationNote", "").take(400),
                    roundsSummary = t.optString("roundsSummary", "Sesión única clasificatoria").take(160),
                    scoringRule = ScoringRule(
                        pointsPerElimination = scoringObj?.optInt("pointsPerElimination", 2)?.coerceIn(0, 20) ?: 2,
                        placementPointsTop1To10 = top10Map,
                        extraTiers = extraTiers,
                        description = scoringObj?.optString("description", "")?.take(300) ?: ""
                    ),
                    rewards = rewards,
                    defaultWeapons = weapons,
                    defaultLoot = lootList
                )
            }

            if (parsedTournaments.isEmpty()) {
                return ValidationResult.Invalid("No se encontró ningún torneo válido en el JSON recibido.")
            }

            ValidationResult.Valid(
                CompetitiveData(
                    isMockData = root.optBoolean("isMockData", false),
                    dataVersion = dataVersion.take(40),
                    lastUpdatedIso = root.optString(
                        "lastUpdatedIso",
                        Countdown.formatLocalDateTime(System.currentTimeMillis())
                    ),
                    activeSeason = activeSeason,
                    seasonHistory = historyList,
                    tournaments = parsedTournaments,
                    updatesBoard = updatesList
                ),
                warnings
            )
        } catch (e: Exception) {
            ValidationResult.Invalid("Error al validar el feed competitivo: ${e.message ?: "formato inválido"}.")
        }
    }
}
