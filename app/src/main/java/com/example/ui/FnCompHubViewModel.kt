package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AiCoachEngine
import com.example.core.Analytics
import com.example.core.CoachMessage
import com.example.core.CompetitiveData
import com.example.core.CompetitiveRank
import com.example.core.DebutEvaluator
import com.example.core.ExperienceTier
import com.example.core.GameMode
import com.example.core.LootDistribution
import com.example.core.MatchSessionRecord
import com.example.core.MockData
import com.example.core.NetworkStatusObserver
import com.example.core.PeripheralType
import com.example.core.PlayerProfile
import com.example.core.ProgressAnalytics
import com.example.core.Scoring
import com.example.core.SelfCritiqueTag
import com.example.core.StorageRepository
import com.example.core.Tournament
import com.example.core.TournamentSort
import com.example.core.TournamentUserOverride
import com.example.core.TrainingFocus
import com.example.core.TrainingScheduleItem
import com.example.core.ValidationResult
import com.example.core.Validator
import com.example.core.WeaponItem
import com.example.core.WeaponRarity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppHub(val route: String, val shortLabel: String, val fullTitle: String) {
    TOURNAMENTS("torneos", "Torneos", "Torneos"),
    IN_MATCH("en_partida", "En Partida", "En Partida"),
    PERFORMANCE("rendimiento", "Rendimiento", "Rendimiento"),
    PROFILE_AGENDA("perfil_agenda", "Perfil", "Perfil y Agenda"),
    SYSTEM("sistema", "Sistema", "Sistema")
}

data class AppUiState(
    val competitiveData: CompetitiveData,
    val playerProfile: PlayerProfile,
    val selectedTournamentId: String,
    val nowMillis: Long = System.currentTimeMillis(),
    val isOnline: Boolean = false,
    val isFetchingFeed: Boolean = false,
    val coachMessages: List<CoachMessage> = emptyList(),
    val isCoachThinking: Boolean = false,
    val userGeminiApiKey: String = "",
    val statusMessage: String? = null,
    val statusIsError: Boolean = false,
    val fatalError: String? = null
) {
    val selectedTournament: Tournament
        get() = competitiveData.tournaments.firstOrNull { it.id == selectedTournamentId }
            ?: TournamentSort.sortByImmediacy(competitiveData.tournaments, nowMillis).first().tournament

    val activeHudTournament: Tournament
        get() = competitiveData.tournaments.firstOrNull { it.id == playerProfile.activeTournamentId }
            ?: TournamentSort.sortByImmediacy(competitiveData.tournaments, nowMillis).first().tournament

    val analytics: ProgressAnalytics
        get() = Analytics.computeProgressAnalytics(playerProfile.sessionRecords)

    val unreadUpdatesCount: Int
        get() = competitiveData.updatesBoard.count { it.id !in playerProfile.readUpdateIds }

    fun weaponsFor(tournament: Tournament): List<WeaponItem> {
        return playerProfile.customWeaponsByTournament[tournament.id] ?: tournament.defaultWeapons
    }

    fun lootFor(tournament: Tournament): List<LootDistribution> {
        return playerProfile.customLootByTournament[tournament.id] ?: tournament.defaultLoot
    }

    fun overrideFor(tournament: Tournament): TournamentUserOverride {
        return playerProfile.tournamentOverrides[tournament.id] ?: TournamentUserOverride()
    }
}

class FnCompHubViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StorageRepository(application)
    private val networkObserver = NetworkStatusObserver(application)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            networkObserver.isOnline.collect { online ->
                _uiState.update { it.copy(isOnline = online) }
            }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                _uiState.update { it.copy(nowMillis = System.currentTimeMillis()) }
            }
        }
    }

    private fun loadInitialState(): AppUiState {
        return try {
            val now = System.currentTimeMillis()
            val catalog = repository.loadCompetitiveData()
            val profile = repository.loadPlayerProfile()
            val sortedFirst = TournamentSort.sortByImmediacy(catalog.tournaments, now).first().tournament
            val validSelected = if (catalog.tournaments.any { it.id == profile.activeTournamentId }) {
                profile.activeTournamentId
            } else {
                sortedFirst.id
            }
            val welcomeCoach = CoachMessage(
                id = "coach-welcome",
                isUser = false,
                text = "Hola ${profile.playerNick}. Soy tu Coach Táctico híbrido (100 % operativo offline). Pregúntame por tu nota de debut, puntos para el corte, Plan A/B o consejos para ${profile.peripheral.shortLabel}.",
                engineBadge = "Motor Táctico Local"
            )
            AppUiState(
                competitiveData = catalog,
                playerProfile = profile,
                selectedTournamentId = validSelected,
                nowMillis = now,
                isOnline = networkObserver.checkCurrentlyOnline(),
                coachMessages = listOf(welcomeCoach),
                userGeminiApiKey = repository.getUserGeminiApiKey()
            )
        } catch (e: Exception) {
            val fallback = MockData.createDefaultCompetitiveData()
            AppUiState(
                competitiveData = fallback,
                playerProfile = PlayerProfile(),
                selectedTournamentId = fallback.tournaments.first().id,
                fatalError = "Error al inicializar datos locales: ${e.message ?: "error desconocido"}"
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        networkObserver.unregister()
    }

    fun selectTournament(tournamentId: String) {
        _uiState.update { it.copy(selectedTournamentId = tournamentId) }
    }

    fun setActiveHudTournament(tournamentId: String) {
        updateProfile { profile ->
            profile.copy(activeTournamentId = tournamentId)
        }
        _uiState.update {
            it.copy(
                selectedTournamentId = tournamentId,
                statusMessage = "Mapa, Plan A/B y objetivo enviados a Consulta Rápida (HUD).",
                statusIsError = false
            )
        }
    }

    fun toggleFavorite(tournamentId: String) {
        updateProfile { profile ->
            val updatedFavs = if (tournamentId in profile.favoriteTournamentIds) {
                profile.favoriteTournamentIds - tournamentId
            } else {
                profile.favoriteTournamentIds + tournamentId
            }
            profile.copy(favoriteTournamentIds = updatedFavs)
        }
    }

    fun updateTournamentMapAndNotes(
        tournamentId: String,
        rawMapUrl: String,
        planAPoi: String,
        planBPoi: String,
        rotationNote: String
    ) {
        val trimmedUrl = rawMapUrl.trim()
        if (trimmedUrl.isNotEmpty() && !Validator.isValidImageUrl(trimmedUrl)) {
            showMessage(
                "Ruta o URL de imagen no válida. Usa /maps/..., https:// o data:image/...",
                isError = true
            )
            return
        }
        updateProfile { profile ->
            val current = profile.tournamentOverrides[tournamentId] ?: TournamentUserOverride()
            val updated = current.copy(
                customMapImageUrl = trimmedUrl,
                poiDropZone = planAPoi.trim().take(160),
                planBPoiDropZone = planBPoi.trim().take(160),
                rotationNote = rotationNote.trim().take(500)
            )
            profile.copy(
                tournamentOverrides = profile.tournamentOverrides + (tournamentId to updated)
            )
        }
        showMessage("Mapa, Plan A/B y notas guardados en tu perfil.", isError = false)
    }

    fun updatePlayerSetup(
        nick: String,
        peripheral: PeripheralType,
        sensitivityNotes: String,
        experienceTier: ExperienceTier,
        isFirstOfficial: Boolean
    ) {
        val cleanNick = nick.trim().ifBlank { "JugadorPro" }.take(30)
        updateProfile { profile ->
            profile.copy(
                playerNick = cleanNick,
                peripheral = peripheral,
                sensitivityNotes = sensitivityNotes.trim().take(240),
                experienceTier = experienceTier,
                isFirstOfficialTournament = isFirstOfficial
            )
        }
        showMessage("Perfil competitivo y periférico actualizados.", isError = false)
    }

    fun addTrainingSession(
        dayLabel: String,
        timeLabel: String,
        focus: TrainingFocus,
        notes: String
    ) {
        if (dayLabel.isBlank()) {
            showMessage("Indica el día de entrenamiento.", isError = true)
            return
        }
        updateProfile { profile ->
            val item = TrainingScheduleItem(
                id = "tr-${System.currentTimeMillis()}",
                dayLabel = dayLabel.trim().take(40),
                timeLabel = timeLabel.trim().ifBlank { "18:00" }.take(20),
                focus = focus,
                notes = notes.trim().take(250),
                completed = false
            )
            profile.copy(trainingAgenda = listOf(item) + profile.trainingAgenda)
        }
        showMessage("Sesión añadida a tu Agenda de entrenamiento.", isError = false)
    }

    fun toggleTrainingCompleted(id: String) {
        var nowCompleted = false
        updateProfile { profile ->
            profile.copy(
                trainingAgenda = profile.trainingAgenda.map {
                    if (it.id == id) {
                        nowCompleted = !it.completed
                        it.copy(completed = nowCompleted)
                    } else it
                }
            )
        }
        showMessage(
            if (nowCompleted) "Bloque marcado como completado." else "Bloque reabierto en tu agenda.",
            isError = false
        )
    }

    fun deleteTrainingSession(id: String) {
        updateProfile { profile ->
            profile.copy(trainingAgenda = profile.trainingAgenda.filterNot { it.id == id })
        }
        showMessage("Sesión eliminada de la agenda.", isError = false)
    }

    fun addWeapon(
        tournament: Tournament,
        name: String,
        rarity: WeaponRarity,
        imageUrl: String,
        tacticalNote: String
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            showMessage("Escribe el nombre del arma u objeto.", isError = true)
            return
        }
        val cleanUrl = imageUrl.trim()
        if (cleanUrl.isNotEmpty() && !Validator.isValidImageUrl(cleanUrl)) {
            showMessage("URL de imagen bloqueada. Usa /weapons/..., https:// o data:image/...", isError = true)
            return
        }
        val finalUrl = if (cleanUrl.isEmpty()) "drawable://img_weapon_showcase" else cleanUrl

        updateProfile { profile ->
            val existing = profile.customWeaponsByTournament[tournament.id] ?: tournament.defaultWeapons
            val newItem = WeaponItem(
                id = "w-${System.currentTimeMillis()}",
                name = cleanName.take(80),
                rarity = rarity,
                imageUrl = finalUrl,
                tacticalNote = tacticalNote.trim().take(300)
            )
            profile.copy(
                customWeaponsByTournament = profile.customWeaponsByTournament +
                    (tournament.id to (listOf(newItem) + existing))
            )
        }
        showMessage("Arma añadida al loadout de ${tournament.name}.", isError = false)
    }

    fun removeWeapon(tournament: Tournament, weaponId: String) {
        updateProfile { profile ->
            val existing = profile.customWeaponsByTournament[tournament.id] ?: tournament.defaultWeapons
            profile.copy(
                customWeaponsByTournament = profile.customWeaponsByTournament +
                    (tournament.id to existing.filterNot { it.id == weaponId })
            )
        }
        showMessage("Arma eliminada de tu lista.", isError = false)
    }

    fun saveLootZone(tournament: Tournament, loot: LootDistribution) {
        if (loot.zoneName.isBlank()) {
            showMessage("Indica el nombre de la zona o POI.", isError = true)
            return
        }
        updateProfile { profile ->
            val existing = profile.customLootByTournament[tournament.id] ?: tournament.defaultLoot
            val exists = existing.any { it.id == loot.id }
            val updated = if (exists) {
                existing.map { if (it.id == loot.id) loot else it }
            } else {
                listOf(loot) + existing
            }
            profile.copy(
                customLootByTournament = profile.customLootByTournament + (tournament.id to updated)
            )
        }
        showMessage("Distribución de cofres y balas guardada.", isError = false)
    }

    fun removeLootZone(tournament: Tournament, lootId: String) {
        updateProfile { profile ->
            val existing = profile.customLootByTournament[tournament.id] ?: tournament.defaultLoot
            profile.copy(
                customLootByTournament = profile.customLootByTournament +
                    (tournament.id to existing.filterNot { it.id == lootId })
            )
        }
        showMessage("Zona de botín eliminada.", isError = false)
    }

    fun setPlayerRank(rank: CompetitiveRank) {
        updateProfile { profile ->
            profile.copy(selectedRank = rank)
        }
        showMessage("Rango actualizado a ${rank.label}.", isError = false)
    }

    fun logMatchSession(
        tournament: Tournament,
        mode: GameMode,
        teammateOrTeam: String,
        placement: Int,
        eliminations: Int,
        notes: String,
        isDebutMatch: Boolean,
        critiqueTags: List<SelfCritiqueTag>
    ) {
        val breakdown = Scoring.calculateScore(placement, eliminations, tournament.scoringRule)
        val profile = _uiState.value.playerProfile
        val shouldScoreDebut = isDebutMatch ||
            profile.isFirstOfficialTournament ||
            profile.experienceTier == ExperienceTier.UNDER_3M ||
            profile.experienceTier == ExperienceTier.M3_TO_6M

        val debutEval = if (shouldScoreDebut) {
            DebutEvaluator.evaluateMatch(
                placement = breakdown.placement,
                eliminations = breakdown.eliminations,
                rank = profile.selectedRank,
                peripheral = profile.peripheral,
                experience = profile.experienceTier,
                isFirstTournament = isDebutMatch || profile.isFirstOfficialTournament
            )
        } else null

        val newRecord = MatchSessionRecord(
            id = "sess-${System.currentTimeMillis()}",
            tournamentId = tournament.id,
            tournamentName = tournament.name,
            mode = mode,
            teammateOrTeam = if (mode.isTeamMode) teammateOrTeam.trim().take(80) else "",
            placement = breakdown.placement,
            eliminations = breakdown.eliminations,
            placementPoints = breakdown.placementPoints,
            eliminationPoints = breakdown.eliminationPoints,
            totalPoints = breakdown.totalPoints,
            mapName = tournament.mapName,
            notes = notes.trim().take(400),
            timestampMillis = System.currentTimeMillis(),
            playerRankAtMatch = profile.selectedRank,
            peripheralAtMatch = profile.peripheral,
            isDebutMatch = isDebutMatch,
            critiqueTags = critiqueTags,
            debutScore10 = debutEval?.score10,
            debutGrade = debutEval?.grade
        )

        updateProfile { current ->
            val currentOverride = current.tournamentOverrides[tournament.id] ?: TournamentUserOverride()
            val updatedOverride = currentOverride.copy(
                hudMatchesPlayed = (currentOverride.hudMatchesPlayed + 1).coerceAtMost(tournament.maxMatchesPerSession)
            )
            current.copy(
                sessionRecords = listOf(newRecord) + current.sessionRecords,
                tournamentOverrides = current.tournamentOverrides + (tournament.id to updatedOverride)
            )
        }

        val debutInfo = if (debutEval != null) " · Nota Debut ${debutEval.score10}/10 (${debutEval.grade})" else ""
        showMessage("Partida guardada: +${breakdown.totalPoints} pts (Top ${breakdown.placement})$debutInfo", isError = false)
    }

    fun deleteMatchSession(sessionId: String) {
        updateProfile { profile ->
            profile.copy(sessionRecords = profile.sessionRecords.filterNot { it.id == sessionId })
        }
        showMessage("Registro eliminado.", isError = false)
    }

    fun adjustHudMatches(tournament: Tournament, delta: Int) {
        updateProfile { profile ->
            val current = profile.tournamentOverrides[tournament.id] ?: TournamentUserOverride()
            val next = (current.hudMatchesPlayed + delta).coerceIn(0, tournament.maxMatchesPerSession)
            profile.copy(
                tournamentOverrides = profile.tournamentOverrides +
                    (tournament.id to current.copy(hudMatchesPlayed = next))
            )
        }
    }

    fun adjustHudManualPoints(tournamentId: String, delta: Int) {
        updateProfile { profile ->
            val current = profile.tournamentOverrides[tournamentId] ?: TournamentUserOverride()
            val next = (current.hudManualPointsOffset + delta).coerceIn(-500, 3000)
            profile.copy(
                tournamentOverrides = profile.tournamentOverrides +
                    (tournamentId to current.copy(hudManualPointsOffset = next))
            )
        }
    }

    fun updateHudTargetPoints(tournamentId: String, targetPoints: Int) {
        updateProfile { profile ->
            val current = profile.tournamentOverrides[tournamentId] ?: TournamentUserOverride()
            profile.copy(
                tournamentOverrides = profile.tournamentOverrides +
                    (tournamentId to current.copy(hudTargetPoints = targetPoints.coerceIn(1, 3000)))
            )
        }
        showMessage("Objetivo de corte actualizado.", isError = false)
    }

    fun markAllUpdatesRead() {
        val allIds = _uiState.value.competitiveData.updatesBoard.map { it.id }.toSet()
        if (allIds.isEmpty()) return
        updateProfile { profile ->
            profile.copy(readUpdateIds = profile.readUpdateIds + allIds)
        }
    }

    fun askCoach(question: String) {
        val clean = question.trim()
        if (clean.isEmpty()) return
        val userMsg = CoachMessage(
            id = "user-${System.currentTimeMillis()}",
            isUser = true,
            text = clean,
            engineBadge = "Tú"
        )
        _uiState.update {
            it.copy(
                coachMessages = it.coachMessages + userMsg,
                isCoachThinking = true
            )
        }
        viewModelScope.launch {
            val snap = _uiState.value
            val activeT = snap.activeHudTournament
            val reply = AiCoachEngine.askHybridCoach(
                question = clean,
                profile = snap.playerProfile,
                analytics = snap.analytics,
                activeTournament = activeT,
                override = snap.overrideFor(activeT),
                userApiKey = snap.userGeminiApiKey,
                isOnline = snap.isOnline
            )
            _uiState.update {
                it.copy(
                    coachMessages = it.coachMessages + reply,
                    isCoachThinking = false
                )
            }
        }
    }

    fun saveCoachApiKey(key: String) {
        repository.saveUserGeminiApiKey(key)
        _uiState.update {
            it.copy(
                userGeminiApiKey = key.trim(),
                statusMessage = if (key.isBlank()) "Clave API vaciada." else "Clave Gemini guardada localmente para Modo Avanzado Online.",
                statusIsError = false
            )
        }
    }

    fun clearCoachApiKey() {
        repository.clearUserGeminiApiKey()
        _uiState.update {
            it.copy(
                userGeminiApiKey = "",
                statusMessage = "Clave API borrada. Coach IA operando en Motor Táctico Local.",
                statusIsError = false
            )
        }
    }

    fun exportProfileJson(): String {
        return repository.exportProfileJson(_uiState.value.playerProfile)
    }

    fun importProfileJson(rawJson: String) {
        when (val result = repository.importProfileJson(rawJson)) {
            is ValidationResult.Valid -> {
                val warnNote = if (result.warnings.isNotEmpty()) {
                    " (${result.warnings.size} aviso(s) de seguridad)"
                } else ""
                _uiState.update {
                    it.copy(
                        playerProfile = result.data,
                        statusMessage = "Perfil importado correctamente$warnNote.",
                        statusIsError = false
                    )
                }
            }
            is ValidationResult.Invalid -> showMessage(result.errorMessage, isError = true)
        }
    }

    fun resetProfile(clearAllSessions: Boolean) {
        val fresh = repository.resetPlayerProfile(keepEmptySessions = clearAllSessions)
        _uiState.update {
            it.copy(
                playerProfile = fresh,
                selectedTournamentId = it.competitiveData.tournaments.first().id,
                statusMessage = "Perfil restablecido. El catálogo competitivo se mantiene intacto.",
                statusIsError = false
            )
        }
    }

    fun fetchRemoteFeed(url: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingFeed = true) }
            val result = repository.fetchRemoteCompetitiveFeed(url)
            when (result) {
                is ValidationResult.Valid -> {
                    updateProfile { it.copy(feedUrl = url.trim()) }
                    _uiState.update {
                        it.copy(
                            competitiveData = result.data,
                            isFetchingFeed = false,
                            statusMessage = "Actualizado (${result.data.dataVersion}): ${result.data.tournaments.size} torneos y ${result.data.updatesBoard.size} novedades. Tus datos siguen intactos.",
                            statusIsError = false
                        )
                    }
                }
                is ValidationResult.Invalid -> {
                    _uiState.update {
                        it.copy(
                            isFetchingFeed = false,
                            statusMessage = result.errorMessage,
                            statusIsError = true
                        )
                    }
                }
            }
        }
    }

    fun importCompetitiveJson(rawJson: String) {
        when (val result = repository.importCompetitiveJson(rawJson)) {
            is ValidationResult.Valid -> {
                _uiState.update {
                    it.copy(
                        competitiveData = result.data,
                        statusMessage = "Catálogo actualizado (${result.data.dataVersion}). Tus notas y partidas siguen intactas.",
                        statusIsError = false
                    )
                }
            }
            is ValidationResult.Invalid -> showMessage(result.errorMessage, isError = true)
        }
    }

    fun restoreDefaultCatalog() {
        val restored = repository.restoreDefaultMockCatalog()
        _uiState.update {
            it.copy(
                competitiveData = restored,
                statusMessage = "Catálogo MOCK_DATA restaurado sin modificar tu perfil personal.",
                statusIsError = false
            )
        }
    }

    fun recoverFromError() {
        val freshState = loadInitialState()
        _uiState.value = freshState.copy(fatalError = null)
    }

    fun triggerSafeRecoveryReset() {
        val restored = repository.restoreDefaultMockCatalog()
        _uiState.update {
            it.copy(
                competitiveData = restored,
                fatalError = null,
                statusMessage = "Recuperado en modo seguro.",
                statusIsError = false
            )
        }
    }

    fun dismissStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun showMessage(message: String, isError: Boolean) {
        _uiState.update { it.copy(statusMessage = message, statusIsError = isError) }
    }

    private fun updateProfile(transform: (PlayerProfile) -> PlayerProfile) {
        _uiState.update { current ->
            val updated = transform(current.playerProfile).copy(
                lastProfileUpdateMillis = System.currentTimeMillis()
            )
            repository.savePlayerProfile(updated)
            current.copy(playerProfile = updated)
        }
    }
}
