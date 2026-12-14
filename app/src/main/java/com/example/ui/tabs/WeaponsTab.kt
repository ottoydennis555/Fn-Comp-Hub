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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GpsFixed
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
import androidx.compose.ui.unit.dp
import com.example.core.Tournament
import com.example.core.WeaponRarity
import com.example.ui.AppUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RarityBadge
import com.example.ui.components.SafeImage
import com.example.ui.components.SafeImageCategory
import com.example.ui.components.TacticalCard
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.HudEaseOutExpo
import com.example.ui.theme.HudTransitionMs
import com.example.ui.theme.PillShape
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.toColor

@Composable
fun WeaponsAccordionCard(
    state: AppUiState,
    tournament: Tournament,
    onAddWeapon: (Tournament, String, WeaponRarity, String, String) -> Unit,
    onRemoveWeapon: (Tournament, String) -> Unit
) {
    val weapons = remember(tournament.id, state.playerProfile.customWeaponsByTournament) {
        state.weaponsFor(tournament).sortedByDescending { it.rarity.sortOrder }
    }
    var expanded by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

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
                Icon(Icons.Rounded.GpsFixed, contentDescription = null, tint = CyanElectric)
                Column {
                    Text("Armas Clave (${weapons.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (expanded) "Loadout de ${tournament.name}" else "Ver loadout recomendado",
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
                    .testTag("toggle_weapons_drawer")
            ) {
                Text(if (expanded) "Ocultar" else "Ver armas")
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
                        onClick = { showAddDialog = true },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("add_weapon_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Añadir arma", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("+ Añadir arma")
                    }
                }

                if (weapons.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.GpsFixed,
                        title = "Sin armas en este torneo",
                        description = "Guarda tu escopeta, fusil y movilidad prioritaria para consultarlos rápido entre partidas.",
                        actionLabel = "+ Añadir arma",
                        onAction = { showAddDialog = true }
                    )
                } else {
                    weapons.forEach { weapon ->
                        val rarityColor = weapon.rarity.toColor()
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = ElevatedCard,
                            border = BorderStroke(1.dp, rarityColor.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SafeImage(
                                    url = weapon.imageUrl,
                                    title = weapon.name,
                                    subtitle = weapon.rarity.label,
                                    category = SafeImageCategory.WEAPON,
                                    modifier = Modifier.size(64.dp)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    RarityBadge(weapon.rarity)
                                    Text(weapon.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (weapon.tacticalNote.isNotBlank()) {
                                        Text(
                                            text = weapon.tacticalNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onRemoveWeapon(tournament, weapon.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar ${weapon.name}", tint = DangerCoral)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddWeaponDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, rarity, imgUrl, note ->
                onAddWeapon(tournament, name, rarity, imgUrl, note)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddWeaponDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, WeaponRarity, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var rarity by remember { mutableStateOf(WeaponRarity.EPIC) }
    var imageUrl by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir Arma u Objeto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del arma") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Rareza", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WeaponRarity.entries.forEach { r ->
                        Surface(
                            onClick = { rarity = r },
                            shape = PillShape,
                            color = if (rarity == r) r.toColor().copy(alpha = 0.25f) else ElevatedCard,
                            border = BorderStroke(1.dp, if (rarity == r) r.toColor() else BorderSlate),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text(
                                text = r.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = r.toColor(),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("URL o ruta /weapons/... (opcional)") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nota táctica") },
                    minLines = 2,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, rarity, imageUrl, note) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar")
            }
        }
    )
}
