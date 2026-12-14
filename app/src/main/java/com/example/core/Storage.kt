package com.example.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

class StorageRepository(context: Context) {
    private val appContext = context.applicationContext
    private val profileFile = File(appContext.filesDir, "fn_comp_player_profile.json")
    private val competitiveFile = File(appContext.filesDir, "fn_comp_catalog_data.json")
    private val coachPrefs = appContext.getSharedPreferences("fn_comp_coach_prefs", Context.MODE_PRIVATE)
    private val lock = Any()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    fun loadCompetitiveData(): CompetitiveData {
        synchronized(lock) {
            if (competitiveFile.exists()) {
                val raw = runCatching { competitiveFile.readText(Charsets.UTF_8) }.getOrNull().orEmpty()
                if (raw.isNotBlank()) {
                    val result = Validator.parseAndValidateCompetitiveFeedJson(raw)
                    if (result is ValidationResult.Valid) {
                        // Actualiza automáticamente MOCK_DATA obsoleto (v1) a v2 pro sin tocar nunca el perfil
                        if (result.data.isMockData && result.data.dataVersion != "2026.12-pro.2") {
                            val upgraded = MockData.createDefaultCompetitiveData()
                            saveCompetitiveDataInternal(upgraded)
                            return upgraded
                        }
                        return result.data
                    }
                }
            }
            val initial = MockData.createDefaultCompetitiveData()
            saveCompetitiveDataInternal(initial)
            return initial
        }
    }

    fun loadPlayerProfile(): PlayerProfile {
        synchronized(lock) {
            if (profileFile.exists()) {
                val raw = runCatching { profileFile.readText(Charsets.UTF_8) }.getOrNull().orEmpty()
                if (raw.isNotBlank()) {
                    val result = Validator.parseAndValidateProfileJson(raw)
                    if (result is ValidationResult.Valid) {
                        return result.data
                    }
                }
            }
            val initialProfile = PlayerProfile(
                selectedRank = CompetitiveRank.DIAMOND_1,
                favoriteTournamentIds = setOf("fncs-eu-duos-live"),
                activeTournamentId = "fncs-eu-duos-live",
                sessionRecords = MockData.createInitialSampleSessions(),
                trainingAgenda = MockData.createInitialTrainingAgenda(),
                lastProfileUpdateMillis = System.currentTimeMillis()
            )
            savePlayerProfile(initialProfile)
            return initialProfile
        }
    }

    fun savePlayerProfile(profile: PlayerProfile) {
        synchronized(lock) {
            val json = JsonSerializer.profileToJson(profile, pretty = false)
            atomicWrite(profileFile, json)
        }
    }

    fun saveCompetitiveData(data: CompetitiveData) {
        synchronized(lock) {
            saveCompetitiveDataInternal(data)
        }
    }

    private fun saveCompetitiveDataInternal(data: CompetitiveData) {
        val json = JsonSerializer.competitiveDataToJson(data, pretty = false)
        atomicWrite(competitiveFile, json)
    }

    fun exportProfileJson(profile: PlayerProfile): String {
        return JsonSerializer.profileToJson(profile, pretty = true)
    }

    fun importProfileJson(rawJson: String): ValidationResult<PlayerProfile> {
        val result = Validator.parseAndValidateProfileJson(rawJson)
        if (result is ValidationResult.Valid) {
            val updated = result.data.copy(lastProfileUpdateMillis = System.currentTimeMillis())
            savePlayerProfile(updated)
            return ValidationResult.Valid(updated, result.warnings)
        }
        return result
    }

    fun resetPlayerProfile(keepEmptySessions: Boolean = false): PlayerProfile {
        val fresh = PlayerProfile(
            playerNick = "JugadorPro",
            peripheral = PeripheralType.CONTROLLER,
            sensitivityNotes = "",
            experienceTier = ExperienceTier.UNDER_3M,
            isFirstOfficialTournament = true,
            selectedRank = CompetitiveRank.GOLD_1,
            favoriteTournamentIds = emptySet(),
            activeTournamentId = "fncs-eu-duos-live",
            tournamentOverrides = emptyMap(),
            customWeaponsByTournament = emptyMap(),
            customLootByTournament = emptyMap(),
            sessionRecords = if (keepEmptySessions) emptyList() else MockData.createInitialSampleSessions(),
            trainingAgenda = if (keepEmptySessions) emptyList() else MockData.createInitialTrainingAgenda(),
            readUpdateIds = emptySet(),
            feedUrl = "",
            lastProfileUpdateMillis = System.currentTimeMillis()
        )
        savePlayerProfile(fresh)
        return fresh
    }

    fun importCompetitiveJson(rawJson: String): ValidationResult<CompetitiveData> {
        val result = Validator.parseAndValidateCompetitiveFeedJson(rawJson)
        if (result is ValidationResult.Valid) {
            saveCompetitiveData(result.data)
        }
        return result
    }

    fun restoreDefaultMockCatalog(): CompetitiveData {
        val fresh = MockData.createDefaultCompetitiveData()
        saveCompetitiveData(fresh)
        return fresh
    }

    fun getUserGeminiApiKey(): String {
        return coachPrefs.getString("user_gemini_api_key", "")?.trim().orEmpty()
    }

    fun saveUserGeminiApiKey(key: String) {
        coachPrefs.edit().putString("user_gemini_api_key", key.trim()).commit()
    }

    fun clearUserGeminiApiKey() {
        coachPrefs.edit().remove("user_gemini_api_key").commit()
    }

    suspend fun fetchRemoteCompetitiveFeed(url: String): ValidationResult<CompetitiveData> {
        val cleanUrl = url.trim()
        if (!Validator.isValidHttpsFeedUrl(cleanUrl)) {
            return ValidationResult.Invalid("La URL del feed debe empezar por https:// y ser válida.")
        }
        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(cleanUrl)
                    .header("Accept", "application/json")
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext ValidationResult.Invalid(
                            "El servidor respondió con código ${response.code}. Se mantienen los datos actuales."
                        )
                    }
                    val body = response.body?.string().orEmpty()
                    val parsed = Validator.parseAndValidateCompetitiveFeedJson(body)
                    if (parsed is ValidationResult.Valid) {
                        val normalized = parsed.data.copy(
                            isMockData = false,
                            lastUpdatedIso = Countdown.formatLocalDateTime(System.currentTimeMillis())
                        )
                        saveCompetitiveData(normalized)
                        ValidationResult.Valid(normalized, parsed.warnings)
                    } else {
                        parsed
                    }
                }
            } catch (e: Exception) {
                ValidationResult.Invalid(
                    "No se pudo conectar al feed (${e.message ?: "sin conexión"}). Se usa la caché offline intacta."
                )
            }
        }
    }

    private fun atomicWrite(target: File, content: String) {
        val tmp = File(target.parentFile, "${target.name}.tmp")
        tmp.writeText(content, Charsets.UTF_8)
        if (!tmp.renameTo(target)) {
            target.writeText(content, Charsets.UTF_8)
            tmp.delete()
        }
    }
}
