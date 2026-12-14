package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.AiCoachEngine
import com.example.core.Analytics
import com.example.core.CompetitiveRank
import com.example.core.Countdown
import com.example.core.DebutEvaluator
import com.example.core.ExperienceTier
import com.example.core.GameMode
import com.example.core.JsonSerializer
import com.example.core.MatchSessionRecord
import com.example.core.MockData
import com.example.core.PeripheralType
import com.example.core.PlayerProfile
import com.example.core.PracticeMapRecommender
import com.example.core.Scoring
import com.example.core.SelfCritiqueTag
import com.example.core.StorageRepository
import com.example.core.TournamentSort
import com.example.core.TournamentStatus
import com.example.core.TournamentUserOverride
import com.example.core.TrainingFocus
import com.example.core.ValidationResult
import com.example.core.Validator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CoreLogicTest {

    @Test
    fun tournamentSortOrdersLiveTodayTomorrowFutureAndFinished() {
        val now = 1_760_000_000_000L
        val data = MockData.createDefaultCompetitiveData(nowMillis = now)
        val sorted = TournamentSort.sortByImmediacy(data.tournaments, now)

        assertEquals(6, sorted.size)
        assertEquals(TournamentStatus.LIVE, sorted[0].liveStatus)
        assertEquals("EN VIVO", sorted[0].temporalTag)

        assertEquals("solo-victory-today", sorted[1].tournament.id)
        assertTrue(sorted[1].temporalTag.startsWith("HOY"))

        assertEquals("reload-squads-tomorrow", sorted[2].tournament.id)
        assertTrue(sorted[2].temporalTag.startsWith("MAÑANA"))

        assertEquals("zb-trios-4d", sorted[3].tournament.id)
        assertEquals("fncs-global-championship-3m", sorted[4].tournament.id)
        assertTrue(sorted[4].temporalTag.contains("MES"))

        assertEquals(TournamentStatus.FINISHED, sorted[5].liveStatus)
        assertEquals("FINALIZADO", sorted[5].temporalTag)

        val day18Tournament = data.tournaments.first().copy(
            id = "mid-term-18d",
            startTimeMillis = now + 18L * 86_400_000L,
            endTimeMillis = now + 18L * 86_400_000L + 10_800_000L
        )
        val tag18d = TournamentSort.buildTemporalTag(day18Tournament, TournamentStatus.UPCOMING, now)
        assertEquals("EN 18 DÍAS", tag18d)
        assertEquals(5, com.example.ui.AppHub.entries.size)
    }

    @Test
    fun debutEvaluatorCalculatesGradeAndVerdictAndPeripheralComparison() {
        val eval = DebutEvaluator.evaluateMatch(
            placement = 7,
            eliminations = 5,
            rank = CompetitiveRank.DIAMOND_1,
            peripheral = PeripheralType.CONTROLLER,
            experience = ExperienceTier.M3_TO_6M,
            isFirstTournament = true
        )
        assertTrue(eval.score10 >= 8.0)
        assertTrue(eval.grade == "S" || eval.grade == "A")
        assertTrue(eval.verdict.contains("Mando"))
        assertTrue(eval.verdict.contains("3-6 meses"))

        val sessions = MockData.createInitialSampleSessions()
        val comp = DebutEvaluator.comparePeripherals(sessions)
        assertTrue(comp.controllerCount > 0)
        assertTrue(comp.kbmCount > 0)
    }

    @Test
    fun cutoffSimulatorComputesRequiredPointsPerMatch() {
        val data = MockData.createDefaultCompetitiveData()
        val duos = data.tournaments.first { it.id == "fncs-eu-duos-live" }
        val plan = Analytics.calculateCutoffPlan(
            targetPoints = 200,
            currentPoints = 100,
            remainingMatches = 4,
            scoringRule = duos.scoringRule
        )
        assertEquals(100, plan.remainingPoints)
        assertEquals(25.0, plan.requiredAvgPointsPerMatch, 0.01)
        assertTrue(plan.suggestedAvgElims >= 1)
    }

    @Test
    fun offlineAiCoachAnswersAllQuickPromptsWithoutNetwork() {
        val data = MockData.createDefaultCompetitiveData()
        val activeT = data.tournaments.first { it.id == "fncs-eu-duos-live" }
        val sessions = MockData.createInitialSampleSessions()
        val profile = PlayerProfile(
            playerNick = "TestPro",
            peripheral = PeripheralType.CONTROLLER,
            experienceTier = ExperienceTier.M3_TO_6M,
            isFirstOfficialTournament = true,
            sessionRecords = sessions
        )
        val analytics = Analytics.computeProgressAnalytics(sessions)

        AiCoachEngine.quickPrompts.forEach { prompt ->
            val reply = AiCoachEngine.generateLocalTacticalReply(
                question = prompt,
                profile = profile,
                analytics = analytics,
                activeTournament = activeT,
                override = TournamentUserOverride()
            )
            assertTrue("Empty reply for $prompt", reply.isNotBlank())
        }
    }

    @Test
    fun scoringCalculatesTop1To10AndEliminationsCorrectly() {
        val data = MockData.createDefaultCompetitiveData(nowMillis = 1_700_000_000_000L)
        val duos = data.tournaments.first { it.id == "fncs-eu-duos-live" }

        val top1 = Scoring.calculateScore(placement = 1, eliminations = 5, rule = duos.scoringRule)
        assertEquals(65, top1.placementPoints)
        assertEquals(20, top1.eliminationPoints)
        assertEquals(85, top1.totalPoints)

        val top10 = Scoring.calculateScore(placement = 10, eliminations = 2, rule = duos.scoringRule)
        assertEquals(25, top10.placementPoints)
        assertEquals(8, top10.eliminationPoints)
        assertEquals(33, top10.totalPoints)

        val top20 = Scoring.calculateScore(placement = 18, eliminations = 1, rule = duos.scoringRule)
        assertEquals(12, top20.placementPoints)
        assertEquals(4, top20.eliminationPoints)
        assertEquals(16, top20.totalPoints)
    }

    @Test
    fun imageValidatorBlocksUnsafeSchemesAndAllowsSafePaths() {
        assertFalse(Validator.isValidImageUrl("javascript:alert(1)"))
        assertFalse(Validator.isValidImageUrl("http://insecure.example.com/map.png"))
        assertFalse(Validator.isValidImageUrl("file:///etc/passwd"))
        assertFalse(Validator.isValidImageUrl("/maps/../secret.png"))
        assertFalse(Validator.isValidImageUrl("data:image/svg+xml;base64,PHN2Zz4="))

        assertTrue(Validator.isValidImageUrl("/maps/br_island.png"))
        assertTrue(Validator.isValidImageUrl("/weapons/pump.png"))
        assertTrue(Validator.isValidImageUrl("/rewards/umbrella.png"))
        assertTrue(Validator.isValidImageUrl("https://cdn.example.com/maps/island.jpg"))
        assertTrue(Validator.isValidImageUrl("data:image/png;base64,iVBORw0KGgoAAAANSUhEUg=="))
    }

    @Test
    fun profileJsonValidationRejectsCorruptJsonAndPreservesValidRoundtrip() {
        val emptyResult = Validator.parseAndValidateProfileJson("")
        assertTrue(emptyResult is ValidationResult.Invalid)

        val corruptResult = Validator.parseAndValidateProfileJson("{not_valid_json")
        assertTrue(corruptResult is ValidationResult.Invalid)

        val profile = PlayerProfile(
            playerNick = "VortexEU",
            peripheral = PeripheralType.KBM,
            selectedRank = CompetitiveRank.ELITE,
            favoriteTournamentIds = setOf("fncs-eu-duos-live"),
            sessionRecords = MockData.createInitialSampleSessions()
        )
        val json = JsonSerializer.profileToJson(profile)
        val parsed = Validator.parseAndValidateProfileJson(json)
        assertTrue(parsed is ValidationResult.Valid)
        val validProfile = (parsed as ValidationResult.Valid).data
        assertEquals("VortexEU", validProfile.playerNick)
        assertEquals(PeripheralType.KBM, validProfile.peripheral)
        assertEquals(CompetitiveRank.ELITE, validProfile.selectedRank)
        assertEquals(profile.sessionRecords.size, validProfile.sessionRecords.size)
    }

    @Test
    fun competitiveCatalogUpdateDoesNotOverwritePlayerProfile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = StorageRepository(context)
        val customProfile = PlayerProfile(
            playerNick = "ApexDuo",
            selectedRank = CompetitiveRank.UNREAL,
            tournamentOverrides = mapOf(
                "fncs-eu-duos-live" to TournamentUserOverride(
                    poiDropZone = "Mi Drop Privado",
                    planBPoiDropZone = "Mi Plan B",
                    rotationNote = "Rotar por tirolina sur"
                )
            )
        )
        repo.savePlayerProfile(customProfile)

        val newCatalog = MockData.createDefaultCompetitiveData().copy(
            isMockData = false,
            dataVersion = "2026.12.real"
        )
        val catalogJson = JsonSerializer.competitiveDataToJson(newCatalog)
        val importResult = repo.importCompetitiveJson(catalogJson)
        assertTrue(importResult is ValidationResult.Valid)

        val reloadedProfile = repo.loadPlayerProfile()
        assertEquals("ApexDuo", reloadedProfile.playerNick)
        assertEquals(CompetitiveRank.UNREAL, reloadedProfile.selectedRank)
        assertEquals("Mi Drop Privado", reloadedProfile.tournamentOverrides["fncs-eu-duos-live"]?.poiDropZone)
        assertEquals("Mi Plan B", reloadedProfile.tournamentOverrides["fncs-eu-duos-live"]?.planBPoiDropZone)
    }

    @Test
    fun analyticsComputesImprovementAndFlagsLowSampleModes() {
        val sessions = listOf(
            MatchSessionRecord("1", "t1", "Cup", GameMode.DUOS, "Mate", 20, 1, 12, 4, 16, "Map", "", 1000L, CompetitiveRank.GOLD_1),
            MatchSessionRecord("2", "t1", "Cup", GameMode.DUOS, "Mate", 16, 2, 18, 8, 26, "Map", "", 2000L, CompetitiveRank.GOLD_1),
            MatchSessionRecord("3", "t1", "Cup", GameMode.DUOS, "Mate", 6, 4, 40, 16, 56, "Map", "", 3000L, CompetitiveRank.GOLD_1),
            MatchSessionRecord("4", "t1", "Cup", GameMode.DUOS, "Mate", 2, 6, 56, 24, 80, "Map", "", 4000L, CompetitiveRank.GOLD_1),
            MatchSessionRecord("5", "t2", "Solo", GameMode.SOLO, "", 10, 2, 22, 4, 26, "Map", "", 5000L, CompetitiveRank.GOLD_1)
        )

        val analytics = Analytics.computeProgressAnalytics(sessions)
        assertTrue(analytics.isOverallReliable)
        assertNotNull(analytics.overallImprovementPercent)
        assertTrue((analytics.overallImprovementPercent ?: 0) > 0)

        val soloSummary = analytics.byMode.first { it.mode == GameMode.SOLO }
        assertFalse(soloSummary.isReliable)
        assertNull(soloSummary.improvementPercent)
        assertTrue(soloSummary.reliabilityNote.contains("Faltan partidas"))
    }

    @Test
    fun countdownFlagsUnder24HoursCorrectly() {
        val now = 1_700_000_000_000L
        val under24 = Countdown.compute(now + 3_600_000L * 6, now)
        assertFalse(under24.isFinished)
        assertTrue(under24.isUnder24Hours)

        val over24 = Countdown.compute(now + 3_600_000L * 48, now)
        assertFalse(over24.isFinished)
        assertFalse(over24.isUnder24Hours)
    }

    @Test
    fun practiceMapRecommenderAdaptsToPlayedModeAndWeaknesses() {
        val catalog = MockData.createDefaultCompetitiveData()
        val activeTournament = catalog.tournaments.first() // DUOS

        // 1. Sin historial, detecta el modo del torneo activo
        val emptyProfile = PlayerProfile()
        val fallbackDetection = PracticeMapRecommender.detectPrimaryMode(emptyProfile, activeTournament)
        assertEquals(activeTournament.mode, fallbackDetection.detectedMode)

        // 2. Con historial mayoritario en Zero Build y fallo mecánico
        val zbSessions = listOf(
            MatchSessionRecord("1", "t-zb", "ZB", GameMode.ZERO_BUILD, "Mate", 5, 4, 20, 8, 28, "Map", "", 1000L, CompetitiveRank.ELITE),
            MatchSessionRecord("2", "t-zb", "ZB", GameMode.ZERO_BUILD, "Mate", 8, 2, 16, 4, 20, "Map", "", 2000L, CompetitiveRank.ELITE)
        )
        val zbProfile = emptyProfile.copy(sessionRecords = zbSessions)
        val zbDetection = PracticeMapRecommender.detectPrimaryMode(zbProfile, activeTournament)
        assertEquals(GameMode.ZERO_BUILD, zbDetection.detectedMode)

        val zbPlan = PracticeMapRecommender.recommendForMode(
            mode = zbDetection.detectedMode,
            profile = zbProfile,
            analytics = Analytics.computeProgressAnalytics(zbSessions),
            activeTournament = activeTournament
        )
        assertEquals(3, zbPlan.maps.size)
        assertTrue(zbPlan.maps.any { it.islandCode == "4472-5388-8581" })

        // 3. Priorización por fallo mecánico en Dúos promueve Piece Control / Boxfights al puesto #1
        val duosWeakSessions = listOf(
            MatchSessionRecord(
                id = "d1", tournamentId = "t1", tournamentName = "Duos", mode = GameMode.DUOS,
                teammateOrTeam = "Mate", placement = 18, eliminations = 1, placementPoints = 8,
                eliminationPoints = 4, totalPoints = 12, mapName = "Map", notes = "", timestampMillis = 1000L,
                playerRankAtMatch = CompetitiveRank.DIAMOND_1,
                critiqueTags = listOf(SelfCritiqueTag.MECHANIC_ERROR)
            )
        )
        val duosProfile = emptyProfile.copy(sessionRecords = duosWeakSessions)
        val duosPlan = PracticeMapRecommender.recommendForMode(
            mode = GameMode.DUOS,
            profile = duosProfile,
            analytics = Analytics.computeProgressAnalytics(duosWeakSessions),
            activeTournament = activeTournament
        )
        assertTrue(duosPlan.maps.first().focus in listOf(TrainingFocus.PIECE_CONTROL, TrainingFocus.BOXFIGHTS))
        assertTrue(duosPlan.maps.first().priorityTag.contains("MECÁNICO"))

        // 4. Todos los modos devuelven 3 mapas con código válido
        GameMode.entries.forEach { mode ->
            val plan = PracticeMapRecommender.recommendForMode(
                mode = mode,
                profile = duosProfile,
                analytics = Analytics.computeProgressAnalytics(duosWeakSessions),
                activeTournament = activeTournament
            )
            assertEquals(3, plan.maps.size)
            assertTrue(plan.maps.all { it.islandCode.matches(Regex("\\d{4}-\\d{4}-\\d{4}")) })
        }

        // 5. Coach IA responde con códigos de práctica para el modo detectado o pedido
        val coachReply = AiCoachEngine.generateLocalTacticalReply(
            question = "Mapas de práctica para mi modo",
            profile = zbProfile,
            analytics = Analytics.computeProgressAnalytics(zbSessions),
            activeTournament = activeTournament,
            override = TournamentUserOverride()
        )
        assertTrue(coachReply.contains("Cero Construcción"))
        assertTrue(coachReply.contains("4472-5388-8581"))
    }
}
