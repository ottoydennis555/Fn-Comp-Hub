package com.example.ui.tabs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.Countdown
import com.example.core.UpdateCategory
import com.example.ui.AppUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonoMetricValue
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedSubTabBar
import com.example.ui.components.TacticalCard
import com.example.ui.components.TagPill
import com.example.ui.components.TechnicalOverline
import com.example.ui.components.UrgentUnder24hBadge
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.HudEaseOutExpo
import com.example.ui.theme.HudTransitionMs
import com.example.ui.theme.PillShape
import com.example.ui.theme.StormPurple
import com.example.ui.theme.TechnicalLabelStyle
import com.example.ui.theme.TextSecondary

@Composable
fun SeasonDataTab(
    state: AppUiState,
    subTabIndex: Int,
    onSelectSubTab: (Int) -> Unit,
    onExportProfileJson: () -> String,
    onImportProfileJson: (String) -> Unit,
    onResetProfile: (Boolean) -> Unit,
    onFetchRemoteFeed: (String) -> Unit,
    onImportCompetitiveJson: (String) -> Unit,
    onRestoreDefaultCatalog: () -> Unit,
    onMarkAllUpdatesRead: () -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val season = state.competitiveData.activeSeason
    val seasonCountdown = Countdown.compute(season.endTimeMillis, state.nowMillis)

    var feedUrlDraft by remember(state.playerProfile.feedUrl) { mutableStateOf(state.playerProfile.feedUrl) }
    var showFeedPanel by remember { mutableStateOf(false) }
    var showSeasonHistory by remember { mutableStateOf(false) }
    var showBackupOptions by remember { mutableStateOf(false) }
    var showPasteProfileDialog by remember { mutableStateOf(false) }
    var showPasteFeedDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val hudAnimEnter = fadeIn(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        expandVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))
    val hudAnimExit = fadeOut(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        shrinkVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))

    val profileFileSaver = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = onExportProfileJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onNotify("Perfil exportado a archivo JSON.", false)
            }.onFailure { err ->
                onNotify("No se pudo guardar el archivo: ${err.message}", true)
            }
        }
    }

    val profileFileLoader = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull().orEmpty()
            onImportProfileJson(content)
        }
    }

    val catalogFileLoader = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull().orEmpty()
            onImportCompetitiveJson(content)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Sistema",
                subtitle = if (subTabIndex == 0) {
                    "Novedades del meta competitivo y actualización de feed"
                } else {
                    "Temporada actual, estado del perfil y respaldo JSON"
                }
            )
        }

        item {
            SegmentedSubTabBar(
                tabs = listOf("Novedades y Meta", "Temporada y Datos"),
                selectedIndex = subTabIndex.coerceIn(0, 1),
                onSelect = onSelectSubTab,
                modifier = Modifier.testTag("system_subtab_bar")
            )
        }

        if (subTabIndex.coerceIn(0, 1) == 0) {
            item {
                TacticalCard(borderColor = CyanElectric.copy(alpha = 0.6f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Campaign, null, tint = CyanElectric)
                            Column {
                                Text("Tablón de Novedades", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    if (state.unreadUpdatesCount > 0) "${state.unreadUpdatesCount} novedad(es) sin leer" else "Todo leído al día",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (state.unreadUpdatesCount > 0) AmberAlert else EmeraldWin
                                )
                            }
                        }
                        if (state.unreadUpdatesCount > 0) {
                            TextButton(
                                onClick = onMarkAllUpdatesRead,
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Icon(Icons.Rounded.DoneAll, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Leído")
                            }
                        }
                    }

                    if (state.competitiveData.updatesBoard.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Campaign,
                            title = "Sin novedades publicadas",
                            description = "Carga un feed HTTPS remoto, importa un archivo JSON o restaura los datos iniciales de ejemplo.",
                            actionLabel = "Restaurar MOCK_DATA",
                            onAction = onRestoreDefaultCatalog
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.competitiveData.updatesBoard.forEach { upd ->
                                val isUnread = upd.id !in state.playerProfile.readUpdateIds
                                val catColor = when (upd.category) {
                                    UpdateCategory.META -> CyanElectric
                                    UpdateCategory.TOURNAMENTS -> AmberAlert
                                    UpdateCategory.WEAPONS -> StormPurple
                                    UpdateCategory.SYSTEM -> EmeraldWin
                                }
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = ElevatedCard,
                                    border = BorderStroke(1.dp, if (isUnread) catColor.copy(alpha = 0.65f) else BorderSlate)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            TagPill(upd.category.label, accentColor = catColor)
                                            Text(
                                                text = Countdown.formatLocalDateTime(upd.publishedAtMillis),
                                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                color = TextSecondary
                                            )
                                        }
                                        Text(upd.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(upd.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = BorderSlate)

                    OutlinedButton(
                        onClick = { showFeedPanel = !showFeedPanel },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.CloudDownload, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (showFeedPanel) "Ocultar fuentes de actualización" else "Buscar actualizaciones / Feed JSON")
                        Spacer(Modifier.width(4.dp))
                        Icon(if (showFeedPanel) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, modifier = Modifier.size(18.dp))
                    }

                    AnimatedVisibility(visible = showFeedPanel, enter = hudAnimEnter, exit = hudAnimExit) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = feedUrlDraft,
                                onValueChange = { feedUrlDraft = it },
                                label = { Text("URL HTTPS de feed competitivo") },
                                placeholder = { Text("https://tu-servidor.com/fn-comp-feed.json") },
                                singleLine = true,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onFetchRemoteFeed(feedUrlDraft) },
                                    enabled = !state.isFetchingFeed,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("fetch_updates_button")
                                ) {
                                    if (state.isFetchingFeed) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.CloudDownload, null, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text("Actualizar")
                                }
                                OutlinedButton(
                                    onClick = { catalogFileLoader.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("Archivo .json")
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showPasteFeedDialog = true },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text("Pegar Feed JSON")
                                }
                                OutlinedButton(
                                    onClick = onRestoreDefaultCatalog,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.Restore, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("MOCK_DATA")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                TacticalCard(borderColor = if (seasonCountdown.isUnder24Hours) AmberAlert else BorderSlate) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TagPill(if (state.competitiveData.isMockData) "MOCK_DATA" else "FEED ACTIVO", accentColor = CyanElectric)
                        if (seasonCountdown.isUnder24Hours) {
                            UrgentUnder24hBadge("FIN < 24H")
                        }
                    }
                    Text(season.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(season.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = ElevatedCard,
                        border = BorderStroke(1.dp, BorderSlate)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                TechnicalOverline("FIN DE TEMPORADA (LOCAL)", color = CyanElectric)
                                Text(seasonCountdown.localTargetDateTime, style = MaterialTheme.typography.bodySmall)
                            }
                            MonoMetricValue(
                                value = seasonCountdown.formattedRemaining,
                                color = if (seasonCountdown.isUnder24Hours) DangerCoral else CyanElectric
                            )
                        }
                    }

                    Text("Clasificatoria: ${season.rankedSummary}", style = MaterialTheme.typography.bodySmall)
                    Text("Mapas: ${season.activeMapPool}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                    TextButton(
                        onClick = { showSeasonHistory = !showSeasonHistory },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.History, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (showSeasonHistory) "Ocultar historial de temporadas" else "Ver historial de temporadas (${state.competitiveData.seasonHistory.size})")
                        Spacer(Modifier.width(4.dp))
                        Icon(if (showSeasonHistory) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, modifier = Modifier.size(18.dp))
                    }

                    AnimatedVisibility(visible = showSeasonHistory, enter = hudAnimEnter, exit = hudAnimExit) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.competitiveData.seasonHistory.forEach { hist ->
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = ElevatedCard,
                                    border = BorderStroke(1.dp, BorderSlate)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(hist.seasonName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            TagPill(hist.periodLabel)
                                        }
                                        Text("Cambios Ranked: ${hist.rankedChanges}", style = MaterialTheme.typography.bodySmall)
                                        Text("Mapas: ${hist.mapRotationSummary}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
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
                        Text("Estado y Respaldo del Perfil", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = PillShape,
                            color = if (state.isOnline) EmeraldContainer else DangerContainer,
                            border = BorderStroke(1.dp, if (state.isOnline) EmeraldWin else DangerCoral)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (state.isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                                    contentDescription = null,
                                    tint = if (state.isOnline) EmeraldWin else DangerCoral,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (state.isOnline) "ONLINE" else "OFFLINE",
                                    style = TechnicalLabelStyle,
                                    color = if (state.isOnline) EmeraldWin else DangerCoral
                                )
                            }
                        }
                    }

                    Text(
                        text = "App v${BuildConfig.VERSION_NAME} · Catálogo ${state.competitiveData.dataVersion}\nÚltimo guardado perfil: ${Countdown.formatLocalDateTime(state.playerProfile.lastProfileUpdateMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { profileFileSaver.launch("fn_comp_hub_perfil.json") },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_profile_button")
                        ) {
                            Icon(Icons.Rounded.SaveAlt, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Exportar JSON")
                        }
                        OutlinedButton(
                            onClick = { showBackupOptions = !showBackupOptions },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(if (showBackupOptions) "Ocultar" else "Importar / Más")
                            Spacer(Modifier.width(4.dp))
                            Icon(if (showBackupOptions) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, modifier = Modifier.size(18.dp))
                        }
                    }

                    AnimatedVisibility(visible = showBackupOptions, enter = hudAnimEnter, exit = hudAnimExit) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val json = onExportProfileJson()
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("FN Comp Hub Perfil", json))
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/json"
                                            putExtra(Intent.EXTRA_TEXT, json)
                                            putExtra(Intent.EXTRA_SUBJECT, "Respaldo FN Comp Hub")
                                        }
                                        runCatching {
                                            context.startActivity(Intent.createChooser(shareIntent, "Compartir respaldo JSON"))
                                        }
                                        onNotify("Perfil copiado al portapapeles y listo para compartir.", false)
                                    },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Copiar / Enviar")
                                }
                                OutlinedButton(
                                    onClick = { profileFileLoader.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.FileUpload, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Archivo Perfil")
                                }
                            }

                            OutlinedButton(
                                onClick = { showPasteProfileDialog = true },
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("paste_profile_button")
                            ) {
                                Text("Pegar JSON de Perfil")
                            }

                            OutlinedButton(
                                onClick = { showResetConfirm = true },
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("reset_profile_button"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerCoral),
                                border = BorderStroke(1.dp, DangerCoral.copy(alpha = 0.6f))
                            ) {
                                Icon(Icons.Rounded.DeleteForever, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restablecer Perfil del Jugador")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPasteProfileDialog) {
        PasteJsonDialog(
            title = "Importar Perfil desde JSON",
            hint = "Pega aquí el JSON exportado de FN Comp Hub",
            onDismiss = { showPasteProfileDialog = false },
            onConfirm = { raw ->
                onImportProfileJson(raw)
                showPasteProfileDialog = false
            }
        )
    }

    if (showPasteFeedDialog) {
        PasteJsonDialog(
            title = "Importar Catálogo Competitivo JSON",
            hint = "Pega aquí el JSON del feed de torneos y novedades",
            onDismiss = { showPasteFeedDialog = false },
            onConfirm = { raw ->
                onImportCompetitiveJson(raw)
                showPasteFeedDialog = false
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("¿Restablecer perfil del jugador?") },
            text = {
                Text("Se borrarán tus notas de Plan A/B, periférico, agenda, armas personalizadas, configuración de cofres e historial de partidas. El catálogo competitivo no se verá afectado.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProfile(true)
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerCoral),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Sí, restablecer todo")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun PasteJsonDialog(
    title: String,
    hint: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var jsonText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = jsonText,
                onValueChange = { jsonText = it },
                label = { Text(hint) },
                minLines = 5,
                maxLines = 8,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(jsonText) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Validar e Importar") }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Cancelar") }
        }
    )
}
