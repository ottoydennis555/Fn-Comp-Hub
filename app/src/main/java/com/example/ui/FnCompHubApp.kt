package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.CompetitiveRank
import com.example.core.Countdown
import com.example.core.RankedTournamentItem
import com.example.core.TournamentSort
import com.example.core.TournamentStatus
import com.example.ui.components.CompactLeftRail
import com.example.ui.components.ErrorRecoveryScreen
import com.example.ui.components.FloatingBroadcastToast
import com.example.ui.components.LeftExpandedSidebar
import com.example.ui.tabs.ProfileAgendaTab
import com.example.ui.tabs.QuickHudTab
import com.example.ui.tabs.ResultsAnalyticsTab
import com.example.ui.tabs.SeasonDataTab
import com.example.ui.tabs.TournamentsTab
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.HudEaseOutExpo
import com.example.ui.theme.HudTransitionMs
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PillShape
import com.example.ui.theme.SidebarSurface
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TechnicalLabelStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold
import kotlinx.coroutines.delay

@Composable
fun FnCompHubApp(
    viewModel: FnCompHubViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var currentHubName by rememberSaveable { mutableStateOf(AppHub.TOURNAMENTS.name) }
    val currentHub = AppHub.entries.firstOrNull { it.name == currentHubName } ?: AppHub.TOURNAMENTS

    var tournamentsSubTab by rememberSaveable { mutableIntStateOf(0) }
    var performanceSubTab by rememberSaveable { mutableIntStateOf(0) }
    var profileSubTab by rememberSaveable { mutableIntStateOf(0) }
    var systemSubTab by rememberSaveable { mutableIntStateOf(0) }
    var isRailExpanded by rememberSaveable { mutableStateOf(false) }

    // Toast discreto en esquina inferior derecha con autocierre
    LaunchedEffect(state.statusMessage) {
        if (!state.statusMessage.isNullOrBlank()) {
            delay(2_800L)
            viewModel.dismissStatusMessage()
        }
    }

    val openAiCoachInProfileHub: () -> Unit = {
        currentHubName = AppHub.PROFILE_AGENDA.name
        profileSubTab = 2
        isRailExpanded = false
    }

    val immediateTournament = remember(state.competitiveData.tournaments, state.nowMillis / 30_000L) {
        val sorted = TournamentSort.sortByImmediacy(state.competitiveData.tournaments, state.nowMillis)
        sorted.firstOrNull { it.liveStatus != TournamentStatus.FINISHED } ?: sorted.firstOrNull()
    }

    BackHandler(enabled = isRailExpanded || currentHub != AppHub.TOURNAMENTS || tournamentsSubTab != 0) {
        when {
            isRailExpanded -> isRailExpanded = false
            currentHub == AppHub.TOURNAMENTS && tournamentsSubTab != 0 -> tournamentsSubTab = 0
            else -> currentHubName = AppHub.TOURNAMENTS.name
        }
    }

    if (state.fatalError != null) {
        ErrorRecoveryScreen(
            errorTitle = "Recuperación de FN Comp Hub",
            errorDetail = state.fatalError ?: "Se detectó un fallo inesperado al procesar los datos.",
            onRecover = { viewModel.recoverFromError() },
            onResetSafeMode = { viewModel.triggerSafeRecoveryReset() }
        )
        return
    }

    val isCoachActive = currentHub == AppHub.PROFILE_AGENDA && profileSubTab == 2
    val activeRouteLabel = remember(currentHub, tournamentsSubTab, performanceSubTab, profileSubTab, systemSubTab) {
        when (currentHub) {
            AppHub.TOURNAMENTS -> if (tournamentsSubTab == 0) "Torneos / Próximos y En Vivo" else "Torneos / Calendario y Recompensas"
            AppHub.IN_MATCH -> "En Partida / Consulta Rápida HUD"
            AppHub.PERFORMANCE -> when (performanceSubTab) {
                0 -> "Rendimiento / Registrar Partida"
                1 -> "Rendimiento / Análisis y Mejora"
                else -> "Rendimiento / Historial"
            }
            AppHub.PROFILE_AGENDA -> when (profileSubTab) {
                0 -> "Perfil y Agenda / Mi Perfil y Debut"
                1 -> "Perfil y Agenda / Mi Agenda"
                else -> "Perfil y Agenda / Coach IA"
            }
            AppHub.SYSTEM -> if (systemSubTab == 0) "Sistema / Novedades y Meta" else "Sistema / Temporada y Datos"
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val isCompactNarrow = maxWidth < 480.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                BroadcastTopHudBar(
                    playerNick = state.playerProfile.playerNick,
                    peripheralShort = state.playerProfile.peripheral.shortLabel,
                    rank = state.playerProfile.selectedRank,
                    isOnline = state.isOnline,
                    isCoachOpen = isCoachActive,
                    onOpenCoach = openAiCoachInProfileHub
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isCompactNarrow) {
                        CompactLeftRail(
                            currentHub = currentHub,
                            unreadUpdatesCount = state.unreadUpdatesCount,
                            onExpand = { isRailExpanded = true },
                            onSelectHub = { hub ->
                                currentHubName = hub.name
                                isRailExpanded = false
                            }
                        )
                    } else {
                        LeftExpandedSidebar(
                            currentHub = currentHub,
                            unreadUpdatesCount = state.unreadUpdatesCount,
                            showCollapseButton = false,
                            onCollapse = {},
                            onSelectHub = { hub ->
                                currentHubName = hub.name
                            }
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        // Cabecera limpia dentro del área principal con título, ruta/sub-vista y próximo torneo inmediato
                        MainContextHeader(
                            hubTitle = currentHub.fullTitle,
                            routePath = activeRouteLabel,
                            immediateTournament = immediateTournament,
                            nowMillis = state.nowMillis,
                            onJumpToImmediate = { tId ->
                                viewModel.selectTournament(tId)
                                currentHubName = AppHub.TOURNAMENTS.name
                                tournamentsSubTab = 0
                            }
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 880.dp)
                                    .fillMaxSize()
                            ) {
                                Crossfade(
                                    targetState = currentHub,
                                    animationSpec = tween(durationMillis = HudTransitionMs, easing = HudEaseOutExpo),
                                    label = "hub_crossfade"
                                ) { hub ->
                                    when (hub) {
                                        AppHub.TOURNAMENTS -> TournamentsTab(
                                            state = state,
                                            subTabIndex = tournamentsSubTab,
                                            onSelectSubTab = { tournamentsSubTab = it },
                                            onSelectTournament = viewModel::selectTournament,
                                            onSetActiveHud = { id ->
                                                viewModel.setActiveHudTournament(id)
                                                currentHubName = AppHub.IN_MATCH.name
                                            },
                                            onToggleFavorite = viewModel::toggleFavorite,
                                            onSaveMapAndNotes = viewModel::updateTournamentMapAndNotes
                                        )
                                        AppHub.IN_MATCH -> QuickHudTab(
                                            state = state,
                                            onAdjustMatches = viewModel::adjustHudMatches,
                                            onAdjustManualPoints = viewModel::adjustHudManualPoints,
                                            onUpdateTargetPoints = viewModel::updateHudTargetPoints,
                                            onAddWeapon = viewModel::addWeapon,
                                            onRemoveWeapon = viewModel::removeWeapon,
                                            onSaveLootZone = viewModel::saveLootZone,
                                            onRemoveLootZone = viewModel::removeLootZone,
                                            onOpenAiCoach = openAiCoachInProfileHub
                                        )
                                        AppHub.PERFORMANCE -> ResultsAnalyticsTab(
                                            state = state,
                                            subTabIndex = performanceSubTab,
                                            onSelectSubTab = { performanceSubTab = it },
                                            onSelectRank = viewModel::setPlayerRank,
                                            onSelectTournament = viewModel::selectTournament,
                                            onLogSession = viewModel::logMatchSession,
                                            onDeleteSession = viewModel::deleteMatchSession,
                                            onOpenAiCoach = openAiCoachInProfileHub,
                                            onGoToLogTab = { performanceSubTab = 0 }
                                        )
                                        AppHub.PROFILE_AGENDA -> ProfileAgendaTab(
                                            state = state,
                                            subTabIndex = profileSubTab,
                                            onSelectSubTab = { profileSubTab = it },
                                            onUpdatePlayerSetup = viewModel::updatePlayerSetup,
                                            onAddTraining = viewModel::addTrainingSession,
                                            onToggleTraining = viewModel::toggleTrainingCompleted,
                                            onDeleteTraining = viewModel::deleteTrainingSession,
                                            onAskCoach = viewModel::askCoach,
                                            onSaveApiKey = viewModel::saveCoachApiKey,
                                            onClearApiKey = viewModel::clearCoachApiKey,
                                            onNotify = viewModel::showMessage
                                        )
                                        AppHub.SYSTEM -> SeasonDataTab(
                                            state = state,
                                            subTabIndex = systemSubTab,
                                            onSelectSubTab = { systemSubTab = it },
                                            onExportProfileJson = viewModel::exportProfileJson,
                                            onImportProfileJson = viewModel::importProfileJson,
                                            onResetProfile = viewModel::resetProfile,
                                            onFetchRemoteFeed = viewModel::fetchRemoteFeed,
                                            onImportCompetitiveJson = viewModel::importCompetitiveJson,
                                            onRestoreDefaultCatalog = viewModel::restoreDefaultCatalog,
                                            onMarkAllUpdatesRead = viewModel::markAllUpdatesRead,
                                            onNotify = viewModel::showMessage
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Panel desplegable en móviles (<480dp) sobre el contenido para no aplastar la pantalla
                AnimatedVisibility(
                    visible = isCompactNarrow && isRailExpanded,
                    enter = fadeIn(tween(HudTransitionMs, easing = HudEaseOutExpo)),
                    exit = fadeOut(tween(HudTransitionMs, easing = HudEaseOutExpo))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianBg.copy(alpha = 0.65f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { isRailExpanded = false }
                    )
                }

                AnimatedVisibility(
                    visible = isCompactNarrow && isRailExpanded,
                    enter = slideInHorizontally(
                        animationSpec = tween(HudTransitionMs, easing = HudEaseOutExpo),
                        initialOffsetX = { -it }
                    ),
                    exit = slideOutHorizontally(
                        animationSpec = tween(HudTransitionMs, easing = HudEaseOutExpo),
                        targetOffsetX = { -it }
                    )
                ) {
                    LeftExpandedSidebar(
                        currentHub = currentHub,
                        unreadUpdatesCount = state.unreadUpdatesCount,
                        showCollapseButton = true,
                        onCollapse = { isRailExpanded = false },
                        onSelectHub = { hub ->
                            currentHubName = hub.name
                            isRailExpanded = false
                        }
                    )
                }

                // Notificación discreta ("Toast") en la esquina inferior derecha
                AnimatedVisibility(
                    visible = !state.statusMessage.isNullOrBlank(),
                    enter = fadeIn(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
                        slideInVertically(tween(HudTransitionMs, easing = HudEaseOutExpo)) { it / 2 },
                    exit = fadeOut(tween(HudTransitionMs, easing = HudEaseOutExpo)) +
                        slideOutVertically(tween(HudTransitionMs, easing = HudEaseOutExpo)) { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    FloatingBroadcastToast(
                        message = state.statusMessage.orEmpty(),
                        isError = state.statusIsError,
                        onDismiss = viewModel::dismissStatusMessage
                    )
                }
            }
        }
    }
}

@Composable
private fun MainContextHeader(
    hubTitle: String,
    routePath: String,
    immediateTournament: RankedTournamentItem?,
    nowMillis: Long,
    onJumpToImmediate: (String) -> Unit
) {
    Surface(
        color = SidebarSurface, // #0D1117
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = hubTitle.uppercase(),
                        style = TechnicalLabelStyle,
                        color = CyanElectric,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = routePath,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (immediateTournament != null) {
                    val t = immediateTournament.tournament
                    val targetTs = if (immediateTournament.liveStatus == TournamentStatus.LIVE) t.endTimeMillis else t.startTimeMillis
                    val cd = Countdown.compute(targetTs, nowMillis)
                    val (bg, fg) = when {
                        immediateTournament.liveStatus == TournamentStatus.LIVE -> DangerContainer to DangerCoral
                        immediateTournament.isUrgentUnder24h -> AmberContainer to AmberAlert
                        else -> CyanContainer to CyanElectric
                    }

                    Surface(
                        onClick = { onJumpToImmediate(t.id) },
                        shape = PillShape,
                        color = bg,
                        border = BorderStroke(1.dp, fg.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .padding(start = 8.dp)
                            .testTag("immediate_countdown_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "Próximo torneo inmediato",
                                tint = fg,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${if (immediateTournament.liveStatus == TournamentStatus.LIVE) "EN VIVO" else immediateTournament.temporalTag.substringBefore(" •")} · ${cd.formattedRemaining}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = fg,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = BorderSlate)
        }
    }
}

@Composable
private fun BroadcastTopHudBar(
    playerNick: String,
    peripheralShort: String,
    rank: CompetitiveRank,
    isOnline: Boolean,
    isCoachOpen: Boolean,
    onOpenCoach: () -> Unit
) {
    // Oro (#F59E0B) reservado para Rango Unreal / Top 1 / Nota S
    val rankColor = if (rank == CompetitiveRank.UNREAL) VictoryGold else TextSecondary

    Surface(
        color = TacticalSurface,
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "FN COMP HUB",
                    style = MaterialTheme.typography.titleSmall,
                    color = CyanElectric,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "$playerNick · $peripheralShort · ${rank.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = rankColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onOpenCoach,
                    shape = PillShape,
                    color = if (isCoachOpen) CyanElectric else CyanContainer,
                    border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("top_coach_ia_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Ir a Coach IA",
                            tint = if (isCoachOpen) ObsidianBg else CyanElectric,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Coach IA",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCoachOpen) ObsidianBg else CyanElectric,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    shape = PillShape,
                    color = if (isOnline) EmeraldContainer else DangerContainer,
                    border = BorderStroke(1.dp, (if (isOnline) EmeraldWin else DangerCoral).copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isOnline) EmeraldWin else DangerCoral)
                        )
                        Text(
                            text = if (isOnline) "ONLINE" else "OFFLINE",
                            style = TechnicalLabelStyle,
                            color = if (isOnline) EmeraldWin else DangerCoral
                        )
                    }
                }
            }
        }
    }
}
