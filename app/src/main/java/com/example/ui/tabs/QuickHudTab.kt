package com.example.ui.tabs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.Analytics
import com.example.core.LootDistribution
import com.example.core.Tournament
import com.example.core.WeaponRarity
import com.example.ui.AppUiState
import com.example.ui.components.MonoMetricValue
import com.example.ui.components.SafeImage
import com.example.ui.components.SafeImageCategory
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TagPill
import com.example.ui.components.TechnicalOverline
import com.example.ui.components.TournamentStatusBadge
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.HudEaseOutExpo
import com.example.ui.theme.HudTransitionMs
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PillShape
import com.example.ui.theme.TextSecondary

@Composable
fun QuickHudTab(
    state: AppUiState,
    onAdjustMatches: (Tournament, Int) -> Unit,
    onAdjustManualPoints: (String, Int) -> Unit,
    onUpdateTargetPoints: (String, Int) -> Unit,
    onAddWeapon: (Tournament, String, WeaponRarity, String, String) -> Unit,
    onRemoveWeapon: (Tournament, String) -> Unit,
    onSaveLootZone: (Tournament, LootDistribution) -> Unit,
    onRemoveLootZone: (Tournament, String) -> Unit,
    onOpenAiCoach: () -> Unit
) {
    val active = state.activeHudTournament
    val override = state.overrideFor(active)
    val effectiveMapUrl = override.customMapImageUrl.ifBlank { active.mapImageUrl }
    val effectivePlanA = override.poiDropZone.ifBlank { active.defaultPoi }
    val effectivePlanB = override.planBPoiDropZone.ifBlank { active.defaultPlanBPoi }
    val effectiveRotation = override.rotationNote.ifBlank { active.defaultRotationNote }

    val loggedTournamentPoints = remember(state.playerProfile.sessionRecords, active.id) {
        state.playerProfile.sessionRecords
            .filter { it.tournamentId == active.id }
            .sumOf { it.totalPoints }
    }
    val totalPoints = (loggedTournamentPoints + override.hudManualPointsOffset).coerceAtLeast(0)
    val targetPoints = if (override.hudTargetPoints > 0) override.hudTargetPoints else active.targetPointsDefault
    val progress = (totalPoints.toFloat() / targetPoints.coerceAtLeast(1)).coerceIn(0f, 1f)
    val remainingMatches = (active.maxMatchesPerSession - override.hudMatchesPlayed).coerceAtLeast(0)
    val cutoffPlan = remember(targetPoints, totalPoints, remainingMatches, active.scoringRule) {
        Analytics.calculateCutoffPlan(targetPoints, totalPoints, remainingMatches, active.scoringRule)
    }

    var showTargetEditor by remember { mutableStateOf(false) }
    var targetDraft by remember(active.id, targetPoints) { mutableStateOf(targetPoints.toString()) }
    LaunchedEffect(active.id, targetPoints) {
        targetDraft = targetPoints.toString()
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
                title = "Consulta Rápida (HUD)",
                subtitle = "Plan A/B, partidas restantes y recursos entre partidas",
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
            TacticalCard(borderColor = CyanElectric.copy(alpha = 0.65f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TournamentStatusBadge(active.status)
                    TagPill("${active.region.code} · ${active.mode.label}", accentColor = TextSecondary)
                }
                Text(
                    text = active.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                SafeImage(
                    url = effectiveMapUrl,
                    title = active.mapName,
                    subtitle = "Plan A: $effectivePlanA",
                    category = SafeImageCategory.MAP,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                )

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.GpsFixed, null, tint = CyanElectric, modifier = Modifier.size(18.dp))
                            Text("Plan A: $effectivePlanA", style = MaterialTheme.typography.titleSmall, color = CyanElectric)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AltRoute, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                            Text("Plan B: $effectivePlanB", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                        }
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Route, null, tint = EmeraldWin, modifier = Modifier.size(18.dp))
                            Text(effectiveRotation, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item {
            TacticalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        TechnicalOverline("PARTIDAS DE LA SESIÓN")
                        Text(
                            "$remainingMatches restantes de ${active.maxMatchesPerSession}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    MonoMetricValue(
                        value = "${override.hudMatchesPlayed} / ${active.maxMatchesPerSession}",
                        color = CyanElectric,
                        modifier = Modifier.testTag("hud_match_counter")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAdjustMatches(active, -1) },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("hud_matches_minus")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Restar partida")
                        Spacer(Modifier.width(6.dp))
                        Text("-1 Partida")
                    }
                    Button(
                        onClick = { onAdjustMatches(active, +1) },
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("hud_matches_plus")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Sumar partida")
                        Spacer(Modifier.width(6.dp))
                        Text("+1 Partida", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            val cutoffReached = totalPoints >= targetPoints
            TacticalCard(borderColor = if (cutoffReached) EmeraldWin.copy(alpha = 0.7f) else BorderSlate) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        TechnicalOverline("PUNTOS ACUMULADOS")
                        Text(
                            "Corte objetivo: $targetPoints pts",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    MonoMetricValue(
                        value = "$totalPoints PTS",
                        color = if (cutoffReached) EmeraldWin else CyanElectric,
                        modifier = Modifier.testTag("hud_total_points")
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(PillShape),
                    color = if (cutoffReached) EmeraldWin else CyanElectric,
                    trackColor = ElevatedCard
                )

                Text(
                    text = cutoffPlan.headline,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = MonoFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (cutoffPlan.remainingPoints == 0) EmeraldWin else CyanElectric
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onAdjustManualPoints(active.id, -5) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("-5") }
                        OutlinedButton(
                            onClick = { onAdjustManualPoints(active.id, +5) },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("+5") }
                        Button(
                            onClick = { onAdjustManualPoints(active.id, +15) },
                            shape = MaterialTheme.shapes.small,
                            colors = ButtonDefaults.buttonColors(containerColor = CyanElectric, contentColor = ObsidianBg),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("+15", fontWeight = FontWeight.Bold) }
                    }
                    TextButton(
                        onClick = { showTargetEditor = !showTargetEditor },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Corte")
                    }
                }

                AnimatedVisibility(visible = showTargetEditor, enter = hudAnimEnter, exit = hudAnimExit) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = targetDraft,
                            onValueChange = { v -> targetDraft = v.filter { it.isDigit() }.take(4) },
                            label = { Text("Corte objetivo (pts)") },
                            leadingIcon = { Icon(Icons.Rounded.Flag, null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val parsed = targetDraft.toIntOrNull() ?: active.targetPointsDefault
                                onUpdateTargetPoints(active.id, parsed)
                                showTargetEditor = false
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.heightIn(min = 52.dp)
                        ) {
                            Text("Fijar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            WeaponsAccordionCard(
                state = state,
                tournament = active,
                onAddWeapon = onAddWeapon,
                onRemoveWeapon = onRemoveWeapon
            )
        }

        item {
            LootAccordionCard(
                state = state,
                tournament = active,
                onSaveLootZone = onSaveLootZone,
                onRemoveLootZone = onRemoveLootZone
            )
        }
    }
}
