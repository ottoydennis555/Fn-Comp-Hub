package com.example.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class CoachMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val engineBadge: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

object AiCoachEngine {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(14, TimeUnit.SECONDS)
        .build()

    val quickPrompts = listOf(
        "Mapas de práctica para mi modo",
        "Evalúa mi nota de debut",
        "Analiza mis últimas partidas",
        "¿Qué necesito para el corte?",
        "Consejos para mi periférico"
    )

    suspend fun askHybridCoach(
        question: String,
        profile: PlayerProfile,
        analytics: ProgressAnalytics,
        activeTournament: Tournament,
        override: TournamentUserOverride,
        userApiKey: String,
        isOnline: Boolean
    ): CoachMessage {
        val cleanQuestion = question.trim()
        if (userApiKey.isNotBlank() && isOnline) {
            val onlineReply = tryCallGeminiApi(
                question = cleanQuestion,
                profile = profile,
                analytics = analytics,
                activeTournament = activeTournament,
                override = override,
                apiKey = userApiKey
            )
            if (onlineReply != null) {
                return CoachMessage(
                    id = "coach-${System.currentTimeMillis()}",
                    isUser = false,
                    text = onlineReply,
                    engineBadge = "Gemini Online"
                )
            }
        }

        val localReply = generateLocalTacticalReply(
            question = cleanQuestion,
            profile = profile,
            analytics = analytics,
            activeTournament = activeTournament,
            override = override
        )
        return CoachMessage(
            id = "coach-${System.currentTimeMillis()}",
            isUser = false,
            text = localReply,
            engineBadge = if (userApiKey.isNotBlank() && !isOnline) {
                "Offline · Motor Táctico Local"
            } else {
                "Motor Táctico Local"
            }
        )
    }

    fun generateLocalTacticalReply(
        question: String,
        profile: PlayerProfile,
        analytics: ProgressAnalytics,
        activeTournament: Tournament,
        override: TournamentUserOverride
    ): String {
        val q = question.lowercase()
        val planA = override.poiDropZone.ifBlank { activeTournament.defaultPoi }
        val planB = override.planBPoiDropZone.ifBlank { activeTournament.defaultPlanBPoi }
        val loggedPts = profile.sessionRecords
            .filter { it.tournamentId == activeTournament.id }
            .sumOf { it.totalPoints } + override.hudManualPointsOffset
        val targetPts = if (override.hudTargetPoints > 0) override.hudTargetPoints else activeTournament.targetPointsDefault
        val remainingMatches = (activeTournament.maxMatchesPerSession - override.hudMatchesPlayed).coerceAtLeast(0)

        return when {
            "debut" in q || "primer torneo" in q || "nota" in q -> {
                val debutSessions = profile.sessionRecords.filter { it.isDebutMatch || it.debutScore10 != null }
                val latest = debutSessions.maxByOrNull { it.timestampMillis } ?: profile.sessionRecords.firstOrNull()
                if (latest == null) {
                    "Todavía no hay partidas registradas para evaluar tu debut, ${profile.playerNick}. Registra tu primera partida en 'Puntos' marcando 'Primer torneo oficial' y calcularé tu nota del 1 al 10 (S/A/B/C/D) ajustada a ${profile.peripheral.shortLabel} y ${profile.experienceTier.label}."
                } else {
                    val eval = DebutEvaluator.evaluateMatch(
                        placement = latest.placement,
                        eliminations = latest.eliminations,
                        rank = profile.selectedRank,
                        peripheral = profile.peripheral,
                        experience = profile.experienceTier,
                        isFirstTournament = profile.isFirstOfficialTournament
                    )
                    buildString {
                        appendLine(eval.verdict)
                        appendLine()
                        append("Siguiente paso recomendado: ")
                        if (latest.placement > 15) {
                            append("Evita peleas 50/50 en $planA; si ves más de 2 equipos cayendo, gira directo al Plan B ($planB) para asegurar Top 15.")
                        } else {
                            append("Tu lectura de supervivencia ya es competitiva. Mantén el enfoque de tags en 3.ª zona para sumar 1-2 bajas extra en endgame.")
                        }
                    }
                }
            }

            "corte" in q || "clasificar" in q || "necesito" in q || "puntos" in q -> {
                val plan = Analytics.calculateCutoffPlan(
                    targetPoints = targetPts,
                    currentPoints = loggedPts,
                    remainingMatches = remainingMatches,
                    scoringRule = activeTournament.scoringRule
                )
                buildString {
                    appendLine("Análisis de corte para ${activeTournament.name}:")
                    appendLine("• Puntos actuales: $loggedPts / $targetPts pts")
                    appendLine("• Partidas restantes: $remainingMatches de ${activeTournament.maxMatchesPerSession}")
                    appendLine("• ${plan.headline}")
                    append("Plan de caída activo: Plan A ($planA) · Plan B ($planB).")
                }
            }

            "perif" in q || "mando" in q || "kbm" in q || "teclado" in q || "sens" in q -> {
                val comp = analytics.peripheralComparison
                buildString {
                    appendLine("Perfil técnico de ${profile.playerNick}: ${profile.peripheral.label} (${profile.experienceTier.label}).")
                    if (profile.sensitivityNotes.isNotBlank()) {
                        appendLine("Configuración guardada: \"${profile.sensitivityNotes}\".")
                    }
                    appendLine("Comparativa registrada: ${comp.summaryText}")
                    append(
                        when (profile.peripheral) {
                            PeripheralType.CONTROLLER -> "Consejo Mando: prioriza ángulos de derecha en boxfights, aprovecha el tracking en mid-range para Storm Surge y evita edits arriesgados sin cobertura."
                            PeripheralType.KBM -> "Consejo KBM: explota tus edits rápidos en túneles de 6.ª-8.ª zona, juega tarping diagonal para ahorrar materiales y busca refrescos agresivos de pared."
                            PeripheralType.HYBRID -> "Consejo Híbrido: unifica tu rutina diaria en un único periférico principal durante al menos 14 días antes del torneo para fijar memoria muscular."
                        }
                    )
                }
            }

            "últimas" in q || "ultimas" in q || "analiza" in q || "partidas" in q || "mejora" in q -> {
                if (analytics.totalSessions == 0) {
                    "Aún no has registrado partidas. Ve a la pestaña 'Puntos', introduce tu puesto, bajas y etiquetas rápidas para detectar tus patrones."
                } else {
                    val topTag = analytics.topNegativeTags.firstOrNull()
                    val weaknessHint = when (topTag?.first) {
                        SelfCritiqueTag.BAD_ROTATION -> "Tu etiqueta más repetida es 'Mala rotación' (${topTag.second}x): rota 20 segundos antes de que cierre la zona y usa el Plan B ($planB) si el bus cruza tu POI."
                        SelfCritiqueTag.MECHANIC_ERROR -> "Detectado patrón 'Fallo mecánico' (${topTag.second}x): dedica 15 min previos a Piece Control y Boxfights en tu Agenda."
                        SelfCritiqueTag.NO_MATS -> "Detectado 'Sin materiales' (${topTag.second}x): prioriza piedra/metal en $planA y busca refresh entre 4.ª y 5.ª zona."
                        else -> "Sin bloqueos críticos repetidos; mantén la consistencia de Top 10."
                    }
                    buildString {
                        appendLine("Resumen Coach de tus ${analytics.totalSessions} partidas (${profile.selectedRank.label}):")
                        appendLine("• Media: ${analytics.avgPointsPerMatch.roundToInt()} pts/part. · Puesto medio Top ${analytics.avgPlacement.roundToInt()} · ${String.format("%.1f", analytics.avgEliminations)} bajas/part.")
                        appendLine("• Progreso: ${analytics.overallHeadline}")
                        append(weaknessHint)
                    }
                }
            }

            "mapa" in q || "práctica" in q || "practica" in q || "calent" in q || "entren" in q || "código" in q || "codigo" in q -> {
                val explicitMode = when {
                    "cero" in q || "zero" in q || "sin constr" in q -> GameMode.ZERO_BUILD
                    "recarga" in q || "reload" in q -> GameMode.RELOAD
                    "solitario" in q || "solo" in q -> GameMode.SOLO
                    "dúo" in q || "duo" in q -> GameMode.DUOS
                    "trío" in q || "trio" in q -> GameMode.TRIOS
                    "escuadr" in q || "squad" in q -> GameMode.SQUADS
                    "battle royale" in q -> GameMode.BATTLE_ROYALE
                    else -> null
                }
                val detection = PracticeMapRecommender.detectPrimaryMode(profile, activeTournament)
                val targetMode = explicitMode ?: detection.detectedMode
                val plan = PracticeMapRecommender.recommendForMode(
                    mode = targetMode,
                    profile = profile,
                    analytics = analytics,
                    activeTournament = activeTournament
                )
                buildString {
                    appendLine("Mapas de práctica recomendados para ${targetMode.label}:")
                    if (explicitMode == null) {
                        appendLine("(${plan.detection.explanation})")
                    }
                    plan.maps.forEachIndexed { idx, map ->
                        appendLine("${idx + 1}. ${map.name} [${map.islandCode}] · ${map.recommendedMinutes} min (${map.focus.label})")
                        appendLine("   → ${map.reason}")
                    }
                    append("Consejo: puedes copiar el código o añadirlos en 1 toque desde Perfil y Agenda → Mi Agenda.")
                }
            }

            else -> {
                buildString {
                    appendLine("Briefing táctico para ${profile.playerNick} (${profile.selectedRank.label} · ${profile.peripheral.shortLabel}):")
                    appendLine("• Torneo activo: ${activeTournament.name} (${activeTournament.mode.label})")
                    appendLine("• Plan A: $planA | Plan B: $planB")
                    appendLine("• Rotación: ${override.rotationNote.ifBlank { activeTournament.defaultRotationNote }}")
                    append("• Estado de corte: $loggedPts/$targetPts pts con $remainingMatches partidas disponibles.")
                }
            }
        }
    }

    private suspend fun tryCallGeminiApi(
        question: String,
        profile: PlayerProfile,
        analytics: ProgressAnalytics,
        activeTournament: Tournament,
        override: TournamentUserOverride,
        apiKey: String
    ): String? = withContext(Dispatchers.IO) {
        try {
            val planA = override.poiDropZone.ifBlank { activeTournament.defaultPoi }
            val planB = override.planBPoiDropZone.ifBlank { activeTournament.defaultPlanBPoi }
            val practicePlan = PracticeMapRecommender.recommendForMode(
                mode = PracticeMapRecommender.detectPrimaryMode(profile, activeTournament).detectedMode,
                profile = profile,
                analytics = analytics,
                activeTournament = activeTournament
            )
            val mapsSummary = practicePlan.maps.joinToString("; ") { "${it.name} (${it.islandCode})" }
            val systemContext = """
                Eres un Coach profesional Tier 1 de Fortnite competitivo en español. Responde en máximo 120 palabras, directo y accionable.
                Datos del jugador: Nick=${profile.playerNick}, Periférico=${profile.peripheral.label}, Experiencia=${profile.experienceTier.label}, Rango=${profile.selectedRank.label}, PrimerTorneo=${profile.isFirstOfficialTournament}.
                Estadísticas: ${analytics.totalSessions} partidas, ${analytics.avgPointsPerMatch.roundToInt()} pts medios, Top ${analytics.avgPlacement.roundToInt()} medio, ${analytics.overallHeadline}.
                Modo principal (${practicePlan.detection.explanation}): ${practicePlan.selectedMode.label}. Mapas recomendados: $mapsSummary.
                Torneo activo: ${activeTournament.name} (${activeTournament.mode.label}), Plan A=$planA, Plan B=$planB.
                Pregunta del jugador: $question
            """.trimIndent()

            val payload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", systemContext) })
                        })
                    })
                })
            }.toString()

            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"
            val request = Request.Builder()
                .url(endpoint)
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey.trim())
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val body = resp.body?.string().orEmpty()
                val json = JSONObject(body)
                val candidates = json.optJSONArray("candidates") ?: return@withContext null
                if (candidates.length() == 0) return@withContext null
                val content = candidates.getJSONObject(0).optJSONObject("content") ?: return@withContext null
                val parts = content.optJSONArray("parts") ?: return@withContext null
                if (parts.length() == 0) return@withContext null
                parts.getJSONObject(0).optString("text", "").trim().takeIf { it.isNotEmpty() }
            }
        } catch (_: Exception) {
            null
        }
    }
}
