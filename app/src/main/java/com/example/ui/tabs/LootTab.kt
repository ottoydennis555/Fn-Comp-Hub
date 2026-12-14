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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.example.core.AmmoBreakdown
import com.example.core.LootDistribution
import com.example.core.Tournament
import com.example.ui.AppUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TacticalCard
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.HudEaseOutExpo
import com.example.ui.theme.HudTransitionMs
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PillShape
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TextSecondary

@Composable
fun LootAccordionCard(
    state: AppUiState,
    tournament: Tournament,
    onSaveLootZone: (Tournament, LootDistribution) -> Unit,
    onRemoveLootZone: (Tournament, String) -> Unit
) {
    val lootZones = remember(tournament.id, state.playerProfile.customLootByTournament) {
        state.lootFor(tournament)
    }
    var expanded by remember { mutableStateOf(false) }
    var editingZone by remember { mutableStateOf<LootDistribution?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val hudAnimEnter = fadeIn(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        expandVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))
    val hudAnimExit = fadeOut(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        shrinkVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))

    TacticalCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = CyanElectric)
                Column {
                    Text("Cofres y Balas (${lootZones.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (expanded) "Rutas de loot en ${tournament.name}" else "Ver cofres y distribución",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            OutlinedButton(
                onClick = { expanded = !expanded },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("toggle_loot_drawer")
            ) {
                Text(if (expanded) "Ocultar" else "Ver cofres")
                Spacer(Modifier.width(4.dp))
                Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, modifier = Modifier.size(18.dp))
            }
        }

        AnimatedVisibility(visible = expanded, enter = hudAnimEnter, exit = hudAnimExit) {
            Column(
                modifier = Modifier.padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(color = BorderSlate)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = { showCreateDialog = true },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("add_loot_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Añadir zona", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("+ Añadir zona")
                    }
                }

                if (lootZones.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Inventory2,
                        title = "Sin zonas de botín configuradas",
                        description = "Añade cofres normales, cofres raros y munición estimada para tu Plan A y Plan B.",
                        actionLabel = "+ Añadir zona",
                        onAction = { showCreateDialog = true }
                    )
                } else {
                    lootZones.forEach { zone ->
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
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = zone.zoneName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        IconButton(
                                            onClick = { editingZone = zone },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Editar ${zone.zoneName}", tint = CyanElectric)
                                        }
                                        IconButton(
                                            onClick = { onRemoveLootZone(tournament, zone.id) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar ${zone.zoneName}", tint = DangerCoral)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ResourceCounterBox("Normales", zone.normalChests, CyanElectric, Modifier.weight(1f))
                                    ResourceCounterBox("Raros", zone.rareChests, TextSecondary, Modifier.weight(1f))
                                    ResourceCounterBox("Munición", zone.ammoBoxes, EmeraldWin, Modifier.weight(1f))
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AmmoChip("Ligera", zone.ammo.light)
                                    AmmoChip("Media", zone.ammo.medium)
                                    AmmoChip("Pesada", zone.ammo.heavy)
                                    AmmoChip("Cartuchos", zone.ammo.shells)
                                    AmmoChip("Cohetes", zone.ammo.rockets)
                                }

                                if (zone.notes.isNotBlank()) {
                                    Text(
                                        text = zone.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        LootEditorDialog(
            initial = null,
            onDismiss = { showCreateDialog = false },
            onConfirm = { newLoot ->
                onSaveLootZone(tournament, newLoot)
                showCreateDialog = false
            }
        )
    }

    editingZone?.let { zone ->
        LootEditorDialog(
            initial = zone,
            onDismiss = { editingZone = null },
            onConfirm = { updated ->
                onSaveLootZone(tournament, updated)
                editingZone = null
            }
        )
    }
}

@Composable
private fun ResourceCounterBox(
    label: String,
    count: Int,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = TacticalSurface,
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily, fontFeatureSettings = "tnum"),
                color = color,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun AmmoChip(type: String, amount: Int) {
    Surface(
        shape = PillShape,
        color = TacticalSurface,
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(type, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(
                amount.toString(),
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily, fontFeatureSettings = "tnum"),
                color = CyanElectric,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun LootEditorDialog(
    initial: LootDistribution?,
    onDismiss: () -> Unit,
    onConfirm: (LootDistribution) -> Unit
) {
    var zoneName by remember { mutableStateOf(initial?.zoneName ?: "") }
    var normalChests by remember { mutableStateOf((initial?.normalChests ?: 12).toString()) }
    var rareChests by remember { mutableStateOf((initial?.rareChests ?: 3).toString()) }
    var ammoBoxes by remember { mutableStateOf((initial?.ammoBoxes ?: 16).toString()) }
    var light by remember { mutableStateOf((initial?.ammo?.light ?: 120).toString()) }
    var medium by remember { mutableStateOf((initial?.ammo?.medium ?: 180).toString()) }
    var heavy by remember { mutableStateOf((initial?.ammo?.heavy ?: 24).toString()) }
    var shells by remember { mutableStateOf((initial?.ammo?.shells ?: 48).toString()) }
    var rockets by remember { mutableStateOf((initial?.ammo?.rockets ?: 2).toString()) }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nueva Zona de Botín" else "Editar Zona de Botín") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = zoneName,
                    onValueChange = { zoneName = it },
                    label = { Text("Zona / POI") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NumField("Normales", normalChests, { normalChests = it }, Modifier.weight(1f))
                    NumField("Raros", rareChests, { rareChests = it }, Modifier.weight(1f))
                    NumField("Cajas", ammoBoxes, { ammoBoxes = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NumField("Ligera", light, { light = it }, Modifier.weight(1f))
                    NumField("Media", medium, { medium = it }, Modifier.weight(1f))
                    NumField("Pesada", heavy, { heavy = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NumField("Cartuchos", shells, { shells = it }, Modifier.weight(1f))
                    NumField("Cohetes", rockets, { rockets = it }, Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas de ruta de loot") },
                    minLines = 2,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        LootDistribution(
                            id = initial?.id ?: "loot-${System.currentTimeMillis()}",
                            zoneName = zoneName.trim(),
                            normalChests = normalChests.toIntOrNull()?.coerceIn(0, 500) ?: 0,
                            rareChests = rareChests.toIntOrNull()?.coerceIn(0, 500) ?: 0,
                            ammoBoxes = ammoBoxes.toIntOrNull()?.coerceIn(0, 500) ?: 0,
                            ammo = AmmoBreakdown(
                                light = light.toIntOrNull()?.coerceIn(0, 9999) ?: 0,
                                medium = medium.toIntOrNull()?.coerceIn(0, 9999) ?: 0,
                                heavy = heavy.toIntOrNull()?.coerceIn(0, 9999) ?: 0,
                                shells = shells.toIntOrNull()?.coerceIn(0, 9999) ?: 0,
                                rockets = rockets.toIntOrNull()?.coerceIn(0, 9999) ?: 0
                            ),
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Cancelar") }
        }
    )
}

@Composable
private fun NumField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { next -> onChange(next.filter { it.isDigit() }) },
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    )
}
