package com.example.ui.tabs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.CompetitiveRank
import com.example.core.ExperienceTier
import com.example.core.PeripheralType
import com.example.core.TrainingFocus
import com.example.ui.AppUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RecommendedPracticeMapsCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedSubTabBar
import com.example.ui.components.TacticalCard
import com.example.ui.components.TagPill
import com.example.ui.components.TechnicalOverline
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.HudEaseOutExpo
import com.example.ui.theme.HudTransitionMs
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold

@Composable
fun ProfileAgendaTab(
    state: AppUiState,
    subTabIndex: Int,
    onSelectSubTab: (Int) -> Unit,
    onUpdatePlayerSetup: (String, PeripheralType, String, ExperienceTier, Boolean) -> Unit,
    onAddTraining: (String, String, TrainingFocus, String) -> Unit,
    onToggleTraining: (String) -> Unit,
    onDeleteTraining: (String) -> Unit,
    onAskCoach: (String) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader(
                title = "Perfil y Agenda",
                subtitle = when (subTabIndex.coerceIn(0, 2)) {
                    0 -> "Periférico, experiencia y evaluación de debut"
                    1 -> "Mapas recomendados por modo y bloques semanales"
                    else -> "Coach IA táctico offline y modo avanzado opcional"
                }
            )
            SegmentedSubTabBar(
                tabs = listOf("Mi Perfil y Debut", "Mi Agenda", "Coach IA"),
                selectedIndex = subTabIndex.coerceIn(0, 2),
                onSelect = onSelectSubTab,
                modifier = Modifier.testTag("profile_subtab_bar")
            )
        }

        when (subTabIndex.coerceIn(0, 2)) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        PlayerProfileSummaryAndEditorCard(
                            state = state,
                            onSave = onUpdatePlayerSetup
                        )
                    }
                }
            }
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        RecommendedPracticeMapsCard(
                            state = state,
                            onAddToAgenda = onAddTraining,
                            onNotify = onNotify
                        )
                    }
                    item {
                        TrainingAgendaCard(
                            state = state,
                            onAddTraining = onAddTraining,
                            onToggleTraining = onToggleTraining,
                            onDeleteTraining = onDeleteTraining
                        )
                    }
                }
            }
            else -> {
                AiCoachScreen(
                    state = state,
                    onAskCoach = onAskCoach,
                    onSaveApiKey = onSaveApiKey,
                    onClearApiKey = onClearApiKey
                )
            }
        }
    }
}

@Composable
private fun PlayerProfileSummaryAndEditorCard(
    state: AppUiState,
    onSave: (String, PeripheralType, String, ExperienceTier, Boolean) -> Unit
) {
    val p = state.playerProfile
    var showEditForm by remember { mutableStateOf(false) }

    var nick by remember(p.playerNick) { mutableStateOf(p.playerNick) }
    var peripheral by remember(p.peripheral) { mutableStateOf(p.peripheral) }
    var sensNotes by remember(p.sensitivityNotes) { mutableStateOf(p.sensitivityNotes) }
    var experience by remember(p.experienceTier) { mutableStateOf(p.experienceTier) }
    var isFirstOfficial by remember(p.isFirstOfficialTournament) { mutableStateOf(p.isFirstOfficialTournament) }

    LaunchedEffect(p) {
        nick = p.playerNick
        peripheral = p.peripheral
        sensNotes = p.sensitivityNotes
        experience = p.experienceTier
        isFirstOfficial = p.isFirstOfficialTournament
    }

    val hudAnimEnter = fadeIn(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        expandVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))
    val hudAnimExit = fadeOut(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        shrinkVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))

    val rankAccent = if (p.selectedRank == CompetitiveRank.UNREAL) VictoryGold else CyanElectric

    TacticalCard(borderColor = CyanElectric.copy(alpha = 0.55f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Gamepad, null, tint = CyanElectric)
                Column {
                    Text(p.playerNick, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${p.peripheral.shortLabel} · ${p.selectedRank.label}", style = MaterialTheme.typography.bodySmall, color = rankAccent)
                }
            }
            OutlinedButton(
                onClick = { showEditForm = !showEditForm },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (showEditForm) "Cerrar" else "Ver ficha")
                Spacer(Modifier.width(2.dp))
                Icon(if (showEditForm) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, modifier = Modifier.size(16.dp))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TagPill("Exp: ${p.experienceTier.label}", accentColor = CyanElectric)
            TagPill(
                text = if (p.isFirstOfficialTournament) "Nota Debut: ACTIVA" else "Nota Debut: Opcional",
                accentColor = if (p.isFirstOfficialTournament) EmeraldWin else TextMuted
            )
        }

        if (p.sensitivityNotes.isNotBlank()) {
            Text(
                text = "Sensibilidad / Binds: ${p.sensitivityNotes}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        AnimatedVisibility(visible = showEditForm, enter = hudAnimEnter, exit = hudAnimExit) {
            Column(
                modifier = Modifier.padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(color = BorderSlate)

                OutlinedTextField(
                    value = nick,
                    onValueChange = { nick = it },
                    label = { Text("Nick competitivo en Fortnite") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                TechnicalOverline("PERIFÉRICO PRINCIPAL")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PeripheralType.entries.forEach { pt ->
                        FilterChip(
                            selected = peripheral == pt,
                            onClick = { peripheral = pt },
                            label = { Text(pt.label) },
                            modifier = Modifier.heightIn(min = 44.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = sensNotes,
                    onValueChange = { sensNotes = it },
                    label = { Text("Notas de sensibilidad / binds / DPI") },
                    minLines = 2,
                    maxLines = 3,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )

                TechnicalOverline("EXPERIENCIA COMPETITIVA")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExperienceTier.entries.forEach { exp ->
                        FilterChip(
                            selected = experience == exp,
                            onClick = { experience = exp },
                            label = { Text(exp.label) },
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
                        Text("¿Es tu primer torneo oficial?", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Activa la Nota de Debut (1-10 con S/A/B/C/D) al registrar tus resultados",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = isFirstOfficial,
                        onCheckedChange = { isFirstOfficial = it }
                    )
                }

                Button(
                    onClick = {
                        onSave(nick, peripheral, sensNotes, experience, isFirstOfficial)
                        showEditForm = false
                    },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("save_player_setup_button")
                ) {
                    Icon(Icons.Rounded.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Guardar perfil competitivo", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TrainingAgendaCard(
    state: AppUiState,
    onAddTraining: (String, String, TrainingFocus, String) -> Unit,
    onToggleTraining: (String) -> Unit,
    onDeleteTraining: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val completedCount = state.playerProfile.trainingAgenda.count { it.completed }
    val totalCount = state.playerProfile.trainingAgenda.size

    TacticalCard(borderColor = CyanElectric.copy(alpha = 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.FitnessCenter, null, tint = CyanElectric)
                Column {
                    Text("Agenda de Entrenamiento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "$completedCount / $totalCount completadas",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = TextSecondary
                    )
                }
            }
            Button(
                onClick = { showAddDialog = true },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("+ Añadir")
            }
        }

        if (state.playerProfile.trainingAgenda.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.FitnessCenter,
                title = "Agenda de entrenamiento vacía",
                description = "Planifica bloques semanales de Aim, Piece Control, Boxfights o Scrims antes de tus copas.",
                actionLabel = "+ Añadir primera sesión",
                onAction = { showAddDialog = true }
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.playerProfile.trainingAgenda.forEach { item ->
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = ElevatedCard,
                        border = BorderStroke(1.dp, if (item.completed) EmeraldWin.copy(alpha = 0.55f) else BorderSlate)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.completed,
                                onCheckedChange = { onToggleTraining(item.id) }
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${item.dayLabel} · ${item.timeLabel}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                        color = CyanElectric
                                    )
                                    TagPill(item.focus.label, accentColor = TextSecondary)
                                }
                                if (item.notes.isNotBlank()) {
                                    Text(
                                        text = item.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onDeleteTraining(item.id) },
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

    if (showAddDialog) {
        var day by remember { mutableStateOf("Sábado") }
        var time by remember { mutableStateOf("17:30") }
        var focus by remember { mutableStateOf(TrainingFocus.PIECE_CONTROL) }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nueva Sesión en Agenda") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = day, onValueChange = { day = it }, label = { Text("Día (ej. Sábado)") }, singleLine = true, shape = MaterialTheme.shapes.small)
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Hora (ej. 17:30)") }, singleLine = true, shape = MaterialTheme.shapes.small)
                    TechnicalOverline("ENFOQUE")
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TrainingFocus.entries.forEach { f ->
                            FilterChip(
                                selected = focus == f,
                                onClick = { focus = f },
                                label = { Text(f.label) },
                                modifier = Modifier.heightIn(min = 44.dp)
                            )
                        }
                    }
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Objetivo de la sesión") }, minLines = 2, shape = MaterialTheme.shapes.small)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddTraining(day, time, focus, notes)
                        showAddDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Cancelar") }
            }
        )
    }
}
