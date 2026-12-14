package com.example.ui.tabs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.Analytics
import com.example.core.CompetitiveRank
import com.example.core.Countdown
import com.example.core.DebutEvaluator
import com.example.core.GameMode
import com.example.core.Scoring
import com.example.core.SelfCritiqueTag
import com.example.core.Tournament
import com.example.ui.AppUiState
import com.example.ui.components.DebutGradeBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GoldPointsPill
import com.example.ui.components.MonoMetricValue
import com.example.ui.components.PerformanceTrendChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedSubTabBar
import com.example.ui.components.TacticalCard
import com.example.ui.components.TagPill
import com.example.ui.components.TechnicalOverline
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.HudEaseOutExpo
import com.example.ui.theme.HudTransitionMs
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PillShape
import com.example.ui.theme.StormPurple
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold
import com.example.ui.theme.VictoryGoldContainer
import kotlin.math.roundToInt

@Composable
fun ResultsAnalyticsTab(
    state: AppUiState,
    subTabIndex: Int,
    onSelectSubTab: (Int) -> Unit,
    onSelectRank: (CompetitiveRank) -> Unit,
    onSelectTournament: (String) -> Unit,
    onLogSession: (Tournament, GameMode, String, Int, Int, String, Boolean, List<SelfCritiqueTag>) -> Unit,
    onDeleteSession: (String) -> Unit,
    onOpenAiCoach: () -> Unit,
    onGoToLogTab: () -> Unit
) {
    val tournament = state.selectedTournament
    val currentRank = state.playerProfile.selectedRank
    val analytics = state.analytics
    val override = state.overrideFor(tournament)

    var showRankDropdown by remember { mutableStateOf(false) }
    var showScoringTable by remember { mutableStateOf(false) }
    var showExtraLogOptions by remember { mutableStateOf(false) }
    var showModeBreakdown by remember { mutableStateOf(false) }

    var cutoffTargetText by remember(tournament.id) {
        mutableStateOf(
            (if (override.hudTargetPoints > 0) override.hudTargetPoints else tournament.targetPointsDefault).toString()
        )
    }
    var remainingMatchesText by remember(tournament.id, override.hudMatchesPlayed) {
        mutableStateOf((tournament.maxMatchesPerSession - override.hudMatchesPlayed).coerceAtLeast(0).toString())
    }
    val tournamentCurrentPoints = remember(state.playerProfile.sessionRecords, tournament.id, override.hudManualPointsOffset) {
        state.playerProfile.sessionRecords
            .filter { it.tournamentId == tournament.id }
            .sumOf { it.totalPoints } + override.hudManualPointsOffset
    }
    val cutoffPlan = remember(cutoffTargetText, tournamentCurrentPoints, remainingMatchesText, tournament.scoringRule) {
        Analytics.calculateCutoffPlan(
            targetPoints = cutoffTargetText.toIntOrNull() ?: tournament.targetPointsDefault,
            currentPoints = tournamentCurrentPoints,
            remainingMatches = remainingMatchesText.toIntOrNull() ?: 5,
            scoringRule = tournament.scoringRule
        )
    }

    var selectedMode by remember(tournament.id) { mutableStateOf(tournament.mode) }
    var placementText by remember { mutableStateOf("5") }
    var eliminationsText by remember { mutableStateOf("3") }
    var teammateText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }
    var isDebutToggle by remember(state.playerProfile.isFirstOfficialTournament) {
        mutableStateOf(state.playerProfile.isFirstOfficialTournament)
    }
    var selectedTags by remember { mutableStateOf<Set<SelfCritiqueTag>>(emptySet()) }
    var expandedSessionId by remember { mutableStateOf<String?>(null) }

    val parsedPlacement = (placementText.toIntOrNull() ?: 100).coerceIn(1, 100)
    val parsedElims = (eliminationsText.toIntOrNull() ?: 0).coerceIn(0, 99)
    val liveScore = remember(parsedPlacement, parsedElims, tournament.scoringRule) {
        Scoring.calculateScore(parsedPlacement, parsedElims, tournament.scoringRule)
    }
    val liveDebutPreview = remember(
        parsedPlacement,
        parsedElims,
        currentRank,
        state.playerProfile.peripheral,
        state.playerProfile.experienceTier,
        isDebutToggle
    ) {
        DebutEvaluator.evaluateMatch(
            placement = parsedPlacement,
            eliminations = parsedElims,
            rank = currentRank,
            peripheral = state.playerProfile.peripheral,
            experience = state.playerProfile.experienceTier,
            isFirstTournament = isDebutToggle
        )
    }
    val placementTable = remember(tournament.scoringRule) {
        Scoring.buildTransparentTable(tournament.scoringRule)
    }

    val hudAnimEnter = fadeIn(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        expandVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))
    val hudAnimExit = fadeOut(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        shrinkVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Rendimiento",
                subtitle = when (subTabIndex) {
                    0 -> "Registra tu partida con cálculo automático y nota de debut"
                    1 -> "Métricas de progreso, gráfica y simulador de clasificación"
                    else -> "${state.playerProfile.sessionRecords.size} partidas registradas"
                },
                trailing = {
                    OutlinedButton(
                        onClick = onOpenAiCoach,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(16.dp), tint = CyanElectric)
                        Spacer(Modifier.width(4.dp))
                        Text("Coach IA")
                    }
                }
            )
        }

        item {
            SegmentedSubTabBar(
                tabs = listOf("Registrar Partida", "Análisis y Mejora", "Historial"),
                selectedIndex = subTabIndex.coerceIn(0, 2),
                onSelect = onSelectSubTab,
                modifier = Modifier.testTag("performance_subtab_bar")
            )
        }

        when (subTabIndex.coerceIn(0, 2)) {
            0 -> {
                item {
                    TacticalCard(borderColor = CyanElectric.copy(alpha = 0.6f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Calculate, null, tint = CyanElectric)
                                Text("Registrar Partida", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            TextButton(
                                onClick = { showScoringTable = !showScoringTable },
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Text(if (showScoringTable) "Ocultar tabla" else "Tabla Top 1-10")
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.competitiveData.tournaments.forEach { t ->
                                FilterChip(
                                    selected = t.id == tournament.id,
                                    onClick = { onSelectTournament(t.id) },
                                    label = { Text("${t.region.code} · ${t.name.take(18)}") },
                                    modifier = Modifier.heightIn(min = 44.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = showScoringTable, enter = hudAnimEnter, exit = hudAnimExit) {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = ElevatedCard,
                                border = BorderStroke(1.dp, BorderSlate)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        TechnicalOverline("TABLA TOP 1-10", color = CyanElectric)
                                        TagPill("+${tournament.scoringRule.pointsPerElimination} pts / elim")
                                    }
                                    placementTable.chunked(2).forEach { pair ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            pair.forEach { row ->
                                                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(row.label, style = MaterialTheme.typography.bodySmall)
                                                    Text(
                                                        "${row.points} pts",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, fontFeatureSettings = "tnum"),
                                                        color = if (row.label.startsWith("Top 1 ")) VictoryGold else CyanElectric,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GameMode.entries.forEach { gm ->
                                FilterChip(
                                    selected = selectedMode == gm,
                                    onClick = { selectedMode = gm },
                                    label = { Text(gm.label) },
                                    modifier = Modifier.heightIn(min = 44.dp)
                                )
                            }
                        }

                        TechnicalOverline("ACCESO RÁPIDO PUESTO (TOP 1-10)", color = CyanElectric)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (pos in 1..10) {
                                val isChosen = parsedPlacement == pos
                                val isTop1 = pos == 1
                                val pillBg = when {
                                    isChosen && isTop1 -> VictoryGoldContainer
                                    isChosen -> CyanContainer
                                    else -> ElevatedCard
                                }
                                val pillFg = when {
                                    isChosen && isTop1 -> VictoryGold
                                    isChosen -> CyanElectric
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                Surface(
                                    onClick = { placementText = pos.toString() },
                                    shape = PillShape,
                                    color = pillBg,
                                    border = BorderStroke(1.dp, if (isChosen) pillFg else BorderSlate),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "#$pos",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = MonoFontFamily,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = pillFg,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = placementText,
                                onValueChange = { v -> placementText = v.filter { it.isDigit() }.take(3) },
                                label = { Text("Puesto (1-100)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.weight(1f).testTag("placement_input")
                            )
                            OutlinedTextField(
                                value = eliminationsText,
                                onValueChange = { v -> eliminationsText = v.filter { it.isDigit() }.take(2) },
                                label = { Text("Eliminaciones") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.weight(1f).testTag("eliminations_input")
                            )
                        }

                        OutlinedButton(
                            onClick = { showExtraLogOptions = !showExtraLogOptions },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Tune, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (showExtraLogOptions) "Ocultar autocrítica, debut y notas"
                                else "Autocrítica, Nota de Debut y notas (${selectedTags.size} tags)"
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(if (showExtraLogOptions) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, modifier = Modifier.size(18.dp))
                        }

                        AnimatedVisibility(visible = showExtraLogOptions, enter = hudAnimEnter, exit = hudAnimExit) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (selectedMode.isTeamMode) {
                                    OutlinedTextField(
                                        value = teammateText,
                                        onValueChange = { teammateText = it },
                                        label = { Text("Compañero / Equipo (opcional)") },
                                        singleLine = true,
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                TechnicalOverline("ETIQUETAS DE AUTOCRÍTICA")
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SelfCritiqueTag.entries.forEach { tag ->
                                        val active = tag in selectedTags
                                        FilterChip(
                                            selected = active,
                                            onClick = {
                                                selectedTags = if (active) selectedTags - tag else selectedTags + tag
                                            },
                                            label = { Text(tag.label) },
                                            modifier = Modifier.heightIn(min = 44.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Evaluar como Debut / Primer torneo", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Pondera ${state.playerProfile.peripheral.shortLabel} y experiencia (${state.playerProfile.experienceTier.label})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Switch(checked = isDebutToggle, onCheckedChange = { isDebutToggle = it })
                                }

                                if (isDebutToggle) {
                                    Surface(
                                        shape = MaterialTheme.shapes.large,
                                        color = ElevatedCard,
                                        border = BorderStroke(1.dp, StormPurple.copy(alpha = 0.6f))
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            DebutGradeBadge(grade = liveDebutPreview.grade, score10 = liveDebutPreview.score10)
                                            Text(liveDebutPreview.verdict, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = notesText,
                                    onValueChange = { notesText = it },
                                    label = { Text("Nota de partida (opcional)") },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = if (parsedPlacement == 1) VictoryGoldContainer.copy(alpha = 0.45f) else CyanContainer.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, (if (parsedPlacement == 1) VictoryGold else CyanElectric).copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(liveScore.matchedRuleLabel, style = MaterialTheme.typography.labelMedium, color = if (parsedPlacement == 1) VictoryGold else CyanElectric)
                                    Text("Colocación: ${liveScore.placementPoints} + Bajas: ${liveScore.eliminationPoints}", style = MaterialTheme.typography.bodySmall)
                                }
                                MonoMetricValue(
                                    value = "${liveScore.totalPoints} PTS",
                                    color = if (parsedPlacement == 1) VictoryGold else CyanElectric,
                                    modifier = Modifier.testTag("live_total_points")
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onLogSession(
                                    tournament,
                                    selectedMode,
                                    teammateText,
                                    parsedPlacement,
                                    parsedElims,
                                    notesText,
                                    isDebutToggle,
                                    selectedTags.toList()
                                )
                                notesText = ""
                                selectedTags = emptySet()
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("log_session_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanElectric,
                                contentColor = ObsidianBg
                            )
                        ) {
                            Icon(Icons.Rounded.AddCircle, null)
                            Spacer(Modifier.width(8.dp))
                            Text("+ Registrar Partida (+${liveScore.totalPoints} pts)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            1 -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KpiMiniCard(
                                label = "PUNTOS / PARTIDA",
                                value = if (analytics.totalSessions > 0) "${analytics.avgPointsPerMatch.roundToInt()}" else "--",
                                accent = CyanElectric,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMiniCard(
                                label = "PUESTO MEDIO",
                                value = if (analytics.totalSessions > 0) "Top ${analytics.avgPlacement.roundToInt()}" else "--",
                                accent = if (analytics.totalSessions > 0 && analytics.avgPlacement <= 1.5) VictoryGold else CyanElectric,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KpiMiniCard(
                                label = "ELIMS / PARTIDA",
                                value = if (analytics.totalSessions > 0) String.format("%.1f", analytics.avgEliminations) else "--",
                                accent = StormPurple,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMiniCard(
                                label = "MEJORA GLOBAL",
                                value = analytics.overallImprovementPercent?.let {
                                    if (it >= 0) "+$it%" else "$it%"
                                } ?: "Min 4 part.",
                                accent = if ((analytics.overallImprovementPercent ?: 0) >= 0) EmeraldWin else DangerCoral,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    PerformanceTrendChart(sessions = analytics.recent10Sessions)
                }

                item {
                    TacticalCard(borderColor = CyanElectric.copy(alpha = 0.55f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Flag, null, tint = CyanElectric)
                            Text("Simulador: ¿Qué necesito para clasificar?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "Torneo: ${tournament.name} · Llevas $tournamentCurrentPoints pts",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = cutoffTargetText,
                                onValueChange = { v -> cutoffTargetText = v.filter { it.isDigit() }.take(4) },
                                label = { Text("Corte objetivo (pts)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = remainingMatchesText,
                                onValueChange = { v -> remainingMatchesText = v.filter { it.isDigit() }.take(2) },
                                label = { Text("Partidas restantes") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = ElevatedCard,
                            border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = cutoffPlan.headline,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                    color = if (cutoffPlan.remainingPoints == 0) EmeraldWin else CyanElectric,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Faltan ${cutoffPlan.remainingPoints} pts (${cutoffPlan.suggestedAvgPlacement}, ~${cutoffPlan.suggestedAvgElims} bajas/part.).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                item {
                    val rankAccent = if (currentRank == CompetitiveRank.UNREAL) VictoryGold else CyanElectric
                    TacticalCard(borderColor = EmeraldWin.copy(alpha = 0.5f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.TrendingUp, null, tint = EmeraldWin)
                                Text("Comparativas y Rango", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Surface {
                                OutlinedButton(
                                    onClick = { showRankDropdown = true },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("rank_selector_button")
                                ) {
                                    Icon(Icons.Rounded.MilitaryTech, null, tint = rankAccent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(currentRank.label, color = rankAccent, fontWeight = FontWeight.Bold)
                                }
                                DropdownMenu(expanded = showRankDropdown, onDismissRequest = { showRankDropdown = false }) {
                                    CompetitiveRank.entries.forEach { rk ->
                                        DropdownMenuItem(text = { Text(rk.label) }, onClick = {
                                            onSelectRank(rk); showRankDropdown = false
                                        })
                                    }
                                }
                            }
                        }

                        Text(
                            text = analytics.overallHeadline,
                            style = MaterialTheme.typography.titleSmall,
                            color = when {
                                (analytics.overallImprovementPercent ?: 0) < 0 -> DangerCoral
                                analytics.isOverallReliable -> EmeraldWin
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("improvement_headline")
                        )
                        Text(
                            text = analytics.metricExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        TextButton(
                            onClick = { showModeBreakdown = !showModeBreakdown },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text(if (showModeBreakdown) "Ocultar desglose por modo y periférico" else "Ver desglose por modo, Mando vs KBM y tags")
                            Spacer(Modifier.width(4.dp))
                            Icon(if (showModeBreakdown) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, modifier = Modifier.size(18.dp))
                        }

                        AnimatedVisibility(visible = showModeBreakdown, enter = hudAnimEnter, exit = hudAnimExit) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = ElevatedCard,
                                    border = BorderStroke(1.dp, BorderSlate)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TechnicalOverline("SOLITARIO VS EQUIPO", color = CyanElectric)
                                        Text(analytics.soloVsTeam.summaryText, style = MaterialTheme.typography.bodySmall)
                                    }
                                }

                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = ElevatedCard,
                                    border = BorderStroke(1.dp, BorderSlate)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TechnicalOverline("MANDO VS TECLADO Y RATÓN (KBM)", color = CyanElectric)
                                        Text(analytics.peripheralComparison.summaryText, style = MaterialTheme.typography.bodySmall)
                                    }
                                }

                                if (analytics.topNegativeTags.isNotEmpty()) {
                                    TechnicalOverline("PATRONES DE AUTOCRÍTICA", color = DangerCoral)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        analytics.topNegativeTags.forEach { (tag, count) ->
                                            TagPill("${tag.label} (${count}x)", accentColor = DangerCoral)
                                        }
                                    }
                                }

                                analytics.byMode.forEach { modeStat ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${modeStat.mode.label} (${modeStat.sessionCount} part.)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            Text(modeStat.reliabilityNote, style = MaterialTheme.typography.bodySmall, color = if (modeStat.isReliable) EmeraldWin else TextSecondary)
                                        }
                                        TagPill("${modeStat.avgPoints.roundToInt()} pts", accentColor = CyanElectric)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                if (state.playerProfile.sessionRecords.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.History,
                            title = "Historial de partidas vacío",
                            description = "Registra tu primera partida de torneo o scrims para desbloquear la gráfica de tendencia, tu Nota de Debut y el análisis por modo.",
                            actionLabel = "Registrar primera partida",
                            onAction = onGoToLogTab
                        )
                    }
                } else {
                    items(state.playerProfile.sessionRecords, key = { it.id }) { session ->
                        val isExpanded = expandedSessionId == session.id
                        val rankEval = Analytics.evaluateSessionAgainstRank(session, currentRank)
                        val isTop1 = session.placement == 1

                        TacticalCard(
                            modifier = Modifier.clickable { expandedSessionId = if (isExpanded) null else session.id },
                            borderColor = if (isTop1) VictoryGold.copy(alpha = 0.65f) else BorderSlate
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(session.tournamentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${Countdown.formatLocalDateTime(session.timestampMillis)} · ${session.mode.label}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (isTop1) {
                                        GoldPointsPill("Top 1 · ${session.totalPoints}p")
                                    } else {
                                        TagPill("Top ${session.placement} · ${session.totalPoints}p", accentColor = CyanElectric)
                                    }
                                    Icon(if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, "Ver ficha")
                                }
                            }

                            if (session.debutScore10 != null && session.debutGrade != null) {
                                DebutGradeBadge(grade = session.debutGrade, score10 = session.debutScore10)
                            }

                            AnimatedVisibility(visible = isExpanded, enter = hudAnimEnter, exit = hudAnimExit) {
                                Column(modifier = Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    HorizontalDivider(color = BorderSlate)
                                    Text(
                                        "Desglose: ${session.placementPoints} pts puesto + ${session.eliminationPoints} pts (${session.eliminations} bajas) = ${session.totalPoints} pts · ${session.peripheralAtMatch.shortLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CyanElectric
                                    )
                                    TagPill(
                                        text = "${rankEval.statusLabel} (${rankEval.detailText})",
                                        accentColor = if (rankEval.isAboveExpectation) EmeraldWin else CyanElectric
                                    )
                                    if (session.critiqueTags.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            session.critiqueTags.forEach { tag ->
                                                TagPill(tag.label, accentColor = if (tag.isPositive) EmeraldWin else DangerCoral)
                                            }
                                        }
                                    }
                                    if (session.notes.isNotBlank()) {
                                        Text("Nota: ${session.notes}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        IconButton(
                                            onClick = { onDeleteSession(session.id) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar sesión", tint = DangerCoral)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiMiniCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = ElevatedCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TechnicalOverline(label, color = TextSecondary)
            MonoMetricValue(value = value, color = accent)
        }
    }
}
