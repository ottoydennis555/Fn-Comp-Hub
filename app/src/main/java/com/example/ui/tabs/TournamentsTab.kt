package com.example.ui.tabs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.CompetitiveRank
import com.example.core.Countdown
import com.example.core.GameMode
import com.example.core.RankedTournamentItem
import com.example.core.Region
import com.example.core.RewardCriteriaType
import com.example.core.TournamentSort
import com.example.core.TournamentStatus
import com.example.ui.AppUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonoMetricValue
import com.example.ui.components.SafeImage
import com.example.ui.components.SafeImageCategory
import com.example.ui.components.SegmentedSubTabBar
import com.example.ui.components.TacticalCard
import com.example.ui.components.TagPill
import com.example.ui.components.TechnicalOverline
import com.example.ui.components.TemporalBadge
import com.example.ui.components.UrgentUnder24hBadge
import com.example.ui.theme.AmberAlert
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold
import com.example.ui.theme.VictoryGoldContainer

@Composable
fun TournamentsTab(
    state: AppUiState,
    subTabIndex: Int,
    onSelectSubTab: (Int) -> Unit,
    onSelectTournament: (String) -> Unit,
    onSetActiveHud: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSaveMapAndNotes: (tournamentId: String, mapUrl: String, planAPoi: String, planBPoi: String, rotationNote: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showFilters by remember { mutableStateOf(false) }
    var selectedRegion by remember { mutableStateOf<Region?>(null) }
    var selectedMode by remember { mutableStateOf<GameMode?>(null) }
    var selectedStatus by remember { mutableStateOf<TournamentStatus?>(null) }
    var selectedMinRank by remember { mutableStateOf<CompetitiveRank?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }

    var showRegionMenu by remember { mutableStateOf(false) }
    var showModeMenu by remember { mutableStateOf(false) }
    var showStatusMenu by remember { mutableStateOf(false) }
    var showRankMenu by remember { mutableStateOf(false) }

    var expandedFichaId by remember { mutableStateOf<String?>(null) }
    var expandedRewardsId by remember { mutableStateOf<String?>(null) }

    val allSorted = remember(state.competitiveData.tournaments, state.nowMillis / 30_000L) {
        TournamentSort.sortByImmediacy(state.competitiveData.tournaments, state.nowMillis)
    }

    val filteredSorted = remember(
        allSorted,
        searchQuery,
        selectedRegion,
        selectedMode,
        selectedStatus,
        selectedMinRank,
        favoritesOnly,
        state.playerProfile.favoriteTournamentIds
    ) {
        allSorted.filter { ranked ->
            val t = ranked.tournament
            val matchesQuery = searchQuery.isBlank() ||
                t.name.contains(searchQuery, ignoreCase = true) ||
                t.mapName.contains(searchQuery, ignoreCase = true)
            val matchesRegion = selectedRegion == null || t.region == selectedRegion
            val matchesMode = selectedMode == null || t.mode == selectedMode
            val matchesStatus = selectedStatus == null || ranked.liveStatus == selectedStatus
            val matchesRank = selectedMinRank == null || t.minRank.tierOrder >= selectedMinRank!!.tierOrder
            val matchesFav = !favoritesOnly || t.id in state.playerProfile.favoriteTournamentIds
            matchesQuery && matchesRegion && matchesMode && matchesStatus && matchesRank && matchesFav
        }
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
            SegmentedSubTabBar(
                tabs = listOf("Próximos y En Vivo", "Calendario y Recompensas"),
                selectedIndex = subTabIndex.coerceIn(0, 1),
                onSelect = onSelectSubTab,
                modifier = Modifier.testTag("tournaments_subtab_bar")
            )
        }

        if (subTabIndex == 0) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tournament_search_input"),
                        placeholder = { Text("Buscar torneo o mapa...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Buscar") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small
                    )
                    FilterChip(
                        selected = showFilters || favoritesOnly || selectedRegion != null || selectedMode != null || selectedStatus != null || selectedMinRank != null,
                        onClick = { showFilters = !showFilters },
                        label = { Text("Filtros") },
                        leadingIcon = { Icon(Icons.Rounded.FilterList, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            item {
                AnimatedVisibility(visible = showFilters, enter = hudAnimEnter, exit = hudAnimExit) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = favoritesOnly,
                            onClick = { favoritesOnly = !favoritesOnly },
                            label = { Text("Favoritos") },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (favoritesOnly) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "Solo favoritos",
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanContainer,
                                selectedLabelColor = CyanElectric
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )

                        Surface(shape = MaterialTheme.shapes.small, color = ElevatedCard) {
                            FilterChip(
                                selected = selectedRegion != null,
                                onClick = { showRegionMenu = true },
                                label = { Text(selectedRegion?.code ?: "Región") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            DropdownMenu(expanded = showRegionMenu, onDismissRequest = { showRegionMenu = false }) {
                                DropdownMenuItem(text = { Text("Todas las regiones") }, onClick = {
                                    selectedRegion = null; showRegionMenu = false
                                })
                                Region.entries.forEach { reg ->
                                    DropdownMenuItem(text = { Text("${reg.code} · ${reg.label}") }, onClick = {
                                        selectedRegion = reg; showRegionMenu = false
                                    })
                                }
                            }
                        }

                        Surface(shape = MaterialTheme.shapes.small, color = ElevatedCard) {
                            FilterChip(
                                selected = selectedMode != null,
                                onClick = { showModeMenu = true },
                                label = { Text(selectedMode?.label ?: "Modo") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            DropdownMenu(expanded = showModeMenu, onDismissRequest = { showModeMenu = false }) {
                                DropdownMenuItem(text = { Text("Todos los modos") }, onClick = {
                                    selectedMode = null; showModeMenu = false
                                })
                                GameMode.entries.forEach { mode ->
                                    DropdownMenuItem(text = { Text(mode.label) }, onClick = {
                                        selectedMode = mode; showModeMenu = false
                                    })
                                }
                            }
                        }

                        Surface(shape = MaterialTheme.shapes.small, color = ElevatedCard) {
                            FilterChip(
                                selected = selectedStatus != null,
                                onClick = { showStatusMenu = true },
                                label = { Text(selectedStatus?.label ?: "Estado") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            DropdownMenu(expanded = showStatusMenu, onDismissRequest = { showStatusMenu = false }) {
                                DropdownMenuItem(text = { Text("Todos los estados") }, onClick = {
                                    selectedStatus = null; showStatusMenu = false
                                })
                                TournamentStatus.entries.forEach { st ->
                                    DropdownMenuItem(text = { Text(st.label) }, onClick = {
                                        selectedStatus = st; showStatusMenu = false
                                    })
                                }
                            }
                        }

                        Surface(shape = MaterialTheme.shapes.small, color = ElevatedCard) {
                            FilterChip(
                                selected = selectedMinRank != null,
                                onClick = { showRankMenu = true },
                                label = { Text(selectedMinRank?.let { "Min: ${it.label}" } ?: "Rango") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            DropdownMenu(expanded = showRankMenu, onDismissRequest = { showRankMenu = false }) {
                                DropdownMenuItem(text = { Text("Cualquier rango") }, onClick = {
                                    selectedMinRank = null; showRankMenu = false
                                })
                                listOf(
                                    CompetitiveRank.BRONZE_1,
                                    CompetitiveRank.SILVER_1,
                                    CompetitiveRank.GOLD_1,
                                    CompetitiveRank.PLATINUM_1,
                                    CompetitiveRank.DIAMOND_1,
                                    CompetitiveRank.ELITE
                                ).forEach { rk ->
                                    DropdownMenuItem(text = { Text("Desde ${rk.label}") }, onClick = {
                                        selectedMinRank = rk; showRankMenu = false
                                    })
                                }
                            }
                        }
                    }
                }
            }

            val activeOrUpcoming = filteredSorted.filter { it.liveStatus != TournamentStatus.FINISHED }
            val finished = filteredSorted.filter { it.liveStatus == TournamentStatus.FINISHED }

            if (filteredSorted.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = if (favoritesOnly) Icons.Rounded.StarBorder else Icons.Rounded.SearchOff,
                        title = if (favoritesOnly) "Sin torneos favoritos" else "Sin resultados con estos filtros",
                        description = if (favoritesOnly) {
                            "Marca torneos con la estrella para tener acceso inmediato a tus clasificatorios clave."
                        } else {
                            "Ningún torneo coincide con tu búsqueda o filtros actuales."
                        },
                        actionLabel = "Limpiar filtros",
                        onAction = {
                            searchQuery = ""
                            selectedRegion = null
                            selectedMode = null
                            selectedStatus = null
                            selectedMinRank = null
                            favoritesOnly = false
                        }
                    )
                }
            } else {
                if (activeOrUpcoming.isNotEmpty()) {
                    item {
                        TechnicalOverline(
                            text = if (state.competitiveData.isMockData) "PRÓXIMOS Y EN VIVO · MOCK_DATA" else "PRÓXIMOS Y EN VIVO",
                            color = CyanElectric
                        )
                    }
                }
                items(activeOrUpcoming, key = { it.tournament.id }) { ranked ->
                    TournamentCleanCard(
                        ranked = ranked,
                        state = state,
                        isExpanded = expandedFichaId == ranked.tournament.id,
                        onToggleExpand = {
                            onSelectTournament(ranked.tournament.id)
                            expandedFichaId = if (expandedFichaId == ranked.tournament.id) null else ranked.tournament.id
                        },
                        onToggleFavorite = { onToggleFavorite(ranked.tournament.id) },
                        onSetActiveHud = { onSetActiveHud(ranked.tournament.id) },
                        onSaveMapAndNotes = onSaveMapAndNotes
                    )
                }

                if (finished.isNotEmpty()) {
                    item {
                        TechnicalOverline(
                            text = "TORNEOS FINALIZADOS",
                            color = TextMuted,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(finished, key = { it.tournament.id }) { ranked ->
                        TournamentCleanCard(
                            ranked = ranked,
                            state = state,
                            isExpanded = expandedFichaId == ranked.tournament.id,
                            onToggleExpand = {
                                onSelectTournament(ranked.tournament.id)
                                expandedFichaId = if (expandedFichaId == ranked.tournament.id) null else ranked.tournament.id
                            },
                            onToggleFavorite = { onToggleFavorite(ranked.tournament.id) },
                            onSetActiveHud = { onSetActiveHud(ranked.tournament.id) },
                            onSaveMapAndNotes = onSaveMapAndNotes
                        )
                    }
                }
            }
        } else {
            val activeOrUpcoming = allSorted.filter { it.liveStatus != TournamentStatus.FINISHED }
            val finished = allSorted.filter { it.liveStatus == TournamentStatus.FINISHED }

            if (activeOrUpcoming.isNotEmpty()) {
                item {
                    TechnicalOverline(text = "CALENDARIO INMEDIATO Y RECOMPENSAS", color = CyanElectric)
                }
            }
            items(activeOrUpcoming, key = { "cal_${it.tournament.id}" }) { ranked ->
                CalendarRewardCleanCard(
                    ranked = ranked,
                    nowMillis = state.nowMillis,
                    isExpanded = expandedRewardsId == ranked.tournament.id,
                    onToggleExpand = {
                        expandedRewardsId = if (expandedRewardsId == ranked.tournament.id) null else ranked.tournament.id
                    },
                    onOpenInTournaments = {
                        onSelectTournament(ranked.tournament.id)
                        expandedFichaId = ranked.tournament.id
                        onSelectSubTab(0)
                    }
                )
            }

            if (finished.isNotEmpty()) {
                item {
                    TechnicalOverline(
                        text = "TORNEOS FINALIZADOS",
                        color = TextMuted,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(finished, key = { "cal_${it.tournament.id}" }) { ranked ->
                    CalendarRewardCleanCard(
                        ranked = ranked,
                        nowMillis = state.nowMillis,
                        isExpanded = expandedRewardsId == ranked.tournament.id,
                        onToggleExpand = {
                            expandedRewardsId = if (expandedRewardsId == ranked.tournament.id) null else ranked.tournament.id
                        },
                        onOpenInTournaments = {
                            onSelectTournament(ranked.tournament.id)
                            expandedFichaId = ranked.tournament.id
                            onSelectSubTab(0)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TournamentCleanCard(
    ranked: RankedTournamentItem,
    state: AppUiState,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSetActiveHud: () -> Unit,
    onSaveMapAndNotes: (tournamentId: String, mapUrl: String, planAPoi: String, planBPoi: String, rotationNote: String) -> Unit
) {
    val t = ranked.tournament
    val isFav = t.id in state.playerProfile.favoriteTournamentIds
    val isActiveHud = state.playerProfile.activeTournamentId == t.id
    val targetTimestamp = if (ranked.liveStatus == TournamentStatus.LIVE) t.endTimeMillis else t.startTimeMillis
    val countdown = Countdown.compute(targetTimestamp, state.nowMillis)

    val override = state.overrideFor(t)
    val effectiveMapUrl = override.customMapImageUrl.ifBlank { t.mapImageUrl }
    val effectivePlanA = override.poiDropZone.ifBlank { t.defaultPoi }
    val effectivePlanB = override.planBPoiDropZone.ifBlank { t.defaultPlanBPoi }
    val effectiveRotation = override.rotationNote.ifBlank { t.defaultRotationNote }

    var showEditMapForm by remember(t.id) { mutableStateOf(false) }
    var mapUrlDraft by remember(t.id) { mutableStateOf(override.customMapImageUrl) }
    var planADraft by remember(t.id) { mutableStateOf(effectivePlanA) }
    var planBDraft by remember(t.id) { mutableStateOf(effectivePlanB) }
    var rotationDraft by remember(t.id) { mutableStateOf(effectiveRotation) }

    LaunchedEffect(t.id, override) {
        mapUrlDraft = override.customMapImageUrl
        planADraft = override.poiDropZone.ifBlank { t.defaultPoi }
        planBDraft = override.planBPoiDropZone.ifBlank { t.defaultPlanBPoi }
        rotationDraft = override.rotationNote.ifBlank { t.defaultRotationNote }
    }

    val hudAnimEnter = fadeIn(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        expandVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))
    val hudAnimExit = fadeOut(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        shrinkVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))

    TacticalCard(
        borderColor = when {
            isActiveHud -> EmeraldWin.copy(alpha = 0.7f)
            ranked.liveStatus == TournamentStatus.LIVE -> DangerCoral.copy(alpha = 0.65f)
            ranked.isUrgentUnder24h -> AmberAlert.copy(alpha = 0.65f)
            isExpanded -> CyanElectric.copy(alpha = 0.7f)
            else -> BorderSlate
        },
        modifier = Modifier.testTag("tournament_card_${t.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                TemporalBadge(ranked.temporalTag, ranked.liveStatus)
                TagPill("${t.region.code} · ${t.mode.label}", accentColor = TextSecondary)
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Favorito",
                    tint = if (isFav) CyanElectric else TextMuted
                )
            }
        }

        Text(
            text = t.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (ranked.liveStatus) {
                        TournamentStatus.LIVE -> "Termina en ${countdown.formattedRemaining}"
                        TournamentStatus.UPCOMING -> "Empieza en ${countdown.formattedRemaining}"
                        TournamentStatus.FINISHED -> "Finalizado · ${Countdown.formatLocalDateTime(t.endTimeMillis)}"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = MonoFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = when {
                        ranked.liveStatus == TournamentStatus.LIVE -> DangerCoral
                        ranked.isUrgentUnder24h -> AmberAlert
                        ranked.liveStatus == TournamentStatus.FINISHED -> TextMuted
                        else -> CyanElectric
                    }
                )
                if (isActiveHud) {
                    Text(
                        text = "Activo en En Partida (HUD)",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldWin
                    )
                }
            }

            OutlinedButton(
                onClick = onToggleExpand,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("ver_ficha_${t.id}")
            ) {
                Text(if (isExpanded) "Ocultar" else "Ver ficha")
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        AnimatedVisibility(visible = isExpanded, enter = hudAnimEnter, exit = hudAnimExit) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(color = BorderSlate)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        TechnicalOverline("FORMATO Y RANGO")
                        Text("${t.teamSizeLabel} · ${t.minRank.label}+", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        TechnicalOverline("SESIÓN")
                        Text("${t.maxMatchesPerSession} partidas · ${t.sessionDurationMinutes / 60}h", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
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
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.Timer, null, tint = CyanElectric, modifier = Modifier.size(15.dp))
                                TechnicalOverline(
                                    text = if (ranked.liveStatus == TournamentStatus.LIVE) "CIERRE LOCAL" else "INICIO LOCAL",
                                    color = CyanElectric
                                )
                            }
                            Text(countdown.localTargetDateTime, style = MaterialTheme.typography.bodySmall)
                        }
                        MonoMetricValue(
                            value = countdown.formattedRemaining,
                            color = if (ranked.liveStatus == TournamentStatus.LIVE) DangerCoral else CyanElectric
                        )
                    }
                }

                Button(
                    onClick = onSetActiveHud,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("pin_hud_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActiveHud) EmeraldWin else CyanElectric,
                        contentColor = ObsidianBg
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isActiveHud) "Activo en En Partida (HUD)" else "Activar en Consulta Rápida",
                        fontWeight = FontWeight.Bold
                    )
                }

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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Map, null, tint = CyanElectric, modifier = Modifier.size(18.dp))
                                Text("Mapa y Plan A/B", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            TextButton(
                                onClick = { showEditMapForm = !showEditMapForm },
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (showEditMapForm) "Cerrar" else "Editar Plan A/B")
                            }
                        }

                        SafeImage(
                            url = effectiveMapUrl,
                            title = t.mapName,
                            subtitle = "Plan A: $effectivePlanA",
                            category = SafeImageCategory.MAP,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(165.dp)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.GpsFixed, null, tint = CyanElectric, modifier = Modifier.size(16.dp))
                            Text("Plan A: $effectivePlanA", style = MaterialTheme.typography.bodySmall, color = CyanElectric, fontWeight = FontWeight.SemiBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AltRoute, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                            Text("Plan B: $effectivePlanB", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Text(
                            text = effectiveRotation,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )

                        AnimatedVisibility(visible = showEditMapForm, enter = hudAnimEnter, exit = hudAnimExit) {
                            Column(
                                modifier = Modifier.padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = mapUrlDraft,
                                    onValueChange = { mapUrlDraft = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Ruta o URL del mapa (opcional)") },
                                    placeholder = { Text("/maps/mi_mapa.png o https://...") },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small
                                )
                                OutlinedTextField(
                                    value = planADraft,
                                    onValueChange = { planADraft = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("tournament_poi_input"),
                                    label = { Text("Plan A · Drop principal") },
                                    leadingIcon = { Icon(Icons.Rounded.EditLocationAlt, contentDescription = null) },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small
                                )
                                OutlinedTextField(
                                    value = planBDraft,
                                    onValueChange = { planBDraft = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Plan B · Drop alternativo") },
                                    leadingIcon = { Icon(Icons.Rounded.AltRoute, contentDescription = null) },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.small
                                )
                                OutlinedTextField(
                                    value = rotationDraft,
                                    onValueChange = { rotationDraft = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Nota de rotación y Surge") },
                                    minLines = 2,
                                    maxLines = 3,
                                    shape = MaterialTheme.shapes.small
                                )
                                Button(
                                    onClick = {
                                        onSaveMapAndNotes(t.id, mapUrlDraft, planADraft, planBDraft, rotationDraft)
                                        showEditMapForm = false
                                    },
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("save_map_notes_button")
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Guardar mapa y Plan A/B", fontWeight = FontWeight.Bold)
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
private fun CalendarRewardCleanCard(
    ranked: RankedTournamentItem,
    nowMillis: Long,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenInTournaments: () -> Unit
) {
    val event = ranked.tournament
    val targetTs = if (ranked.liveStatus == TournamentStatus.LIVE) event.endTimeMillis else event.startTimeMillis
    val countdown = Countdown.compute(targetTs, nowMillis)

    val hudAnimEnter = fadeIn(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        expandVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))
    val hudAnimExit = fadeOut(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
        shrinkVertically(tween(HudTransitionMs, easing = HudEaseOutExpo))

    TacticalCard(
        borderColor = when {
            ranked.liveStatus == TournamentStatus.LIVE -> DangerCoral.copy(alpha = 0.65f)
            ranked.isUrgentUnder24h -> AmberAlert.copy(alpha = 0.65f)
            else -> BorderSlate
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                TemporalBadge(ranked.temporalTag, ranked.liveStatus)
                if (ranked.isUrgentUnder24h) UrgentUnder24hBadge()
            }
            TagPill(event.region.code, accentColor = TextSecondary)
        }

        Text(
            text = event.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.CalendarMonth, null, tint = CyanElectric, modifier = Modifier.size(16.dp))
            Text(
                text = "${Countdown.formatLocalDateTime(event.startTimeMillis)} · ${countdown.formattedRemaining}",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = if (ranked.liveStatus == TournamentStatus.LIVE) DangerCoral else CyanElectric
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onToggleExpand,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.EmojiEvents, null, tint = CyanElectric, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isExpanded) "Ocultar premios" else "Ver recompensas (${event.rewards.size})")
            }
            TextButton(
                onClick = onOpenInTournaments,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Ver ficha")
            }
        }

        AnimatedVisibility(visible = isExpanded, enter = hudAnimEnter, exit = hudAnimExit) {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(color = BorderSlate)
                Text(
                    text = "Rondas: ${event.roundsSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyanElectric
                )
                event.rewards.forEach { reward ->
                    val isVictoryReward = reward.criteriaType == RewardCriteriaType.VICTORY_ROYALE
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = ElevatedCard,
                        border = BorderStroke(1.dp, BorderSlate)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SafeImage(
                                url = reward.imageUrl,
                                title = reward.title,
                                category = SafeImageCategory.REWARD,
                                modifier = Modifier.size(52.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(reward.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                TagPill(
                                    text = reward.criteriaType.label,
                                    accentColor = if (isVictoryReward) VictoryGold else CyanElectric,
                                    containerColor = if (isVictoryReward) VictoryGoldContainer else CyanContainer
                                )
                                Text(reward.requirementText, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
