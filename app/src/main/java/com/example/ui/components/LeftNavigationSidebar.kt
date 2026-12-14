package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SettingsBackupRestore
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.AppHub
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.PillShape
import com.example.ui.theme.SidebarSurface
import com.example.ui.theme.TechnicalLabelStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun LeftExpandedSidebar(
    currentHub: AppHub,
    unreadUpdatesCount: Int,
    showCollapseButton: Boolean,
    onCollapse: () -> Unit,
    onSelectHub: (AppHub) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(220.dp)
            .fillMaxHeight(),
        color = SidebarSurface, // #0D1117
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TechnicalOverline(text = "5 HUBS TÁCTICOS")
                if (showCollapseButton) {
                    IconButton(
                        onClick = onCollapse,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sidebar_collapse_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuOpen,
                            contentDescription = "Contraer menú lateral",
                            tint = CyanElectric
                        )
                    }
                }
            }

            HorizontalDivider(color = BorderSlate)

            AppHub.entries.forEach { hub ->
                val selected = hub == currentHub
                val icon = hubIcon(hub, selected)
                val showDot = hub == AppHub.SYSTEM && unreadUpdatesCount > 0

                Surface(
                    onClick = { onSelectHub(hub) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) CyanContainer else Color.Transparent,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) CyanElectric.copy(alpha = 0.7f) else Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sidebar_hub_${hub.route}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box {
                            Icon(
                                imageVector = icon,
                                contentDescription = hub.fullTitle,
                                tint = if (selected) CyanElectric else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            if (showDot) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 3.dp, y = (-2).dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(AmberAlert)
                                )
                            }
                        }
                        Text(
                            text = hub.fullTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) CyanElectric else TextPrimary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (showDot) {
                            Surface(
                                shape = PillShape,
                                color = AmberContainer,
                                border = BorderStroke(1.dp, AmberAlert)
                            ) {
                                Text(
                                    text = unreadUpdatesCount.toString(),
                                    style = TechnicalLabelStyle,
                                    color = AmberAlert,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ElevatedCard,
                border = BorderStroke(1.dp, BorderSlate),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "FN COMP HUB · v${BuildConfig.VERSION_NAME}",
                    style = TechnicalLabelStyle,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun CompactLeftRail(
    currentHub: AppHub,
    unreadUpdatesCount: Int,
    onExpand: () -> Unit,
    onSelectHub: (AppHub) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(60.dp)
            .fillMaxHeight(),
        color = SidebarSurface, // #0D1117
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onExpand,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("rail_expand_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Desplegar menú lateral",
                    tint = CyanElectric
                )
            }

            HorizontalDivider(
                color = BorderSlate,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            AppHub.entries.forEach { hub ->
                val selected = hub == currentHub
                val icon = hubIcon(hub, selected)
                val showDot = hub == AppHub.SYSTEM && unreadUpdatesCount > 0

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CyanContainer else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (selected) CyanElectric.copy(alpha = 0.75f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectHub(hub) }
                        .testTag("rail_hub_${hub.route}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = hub.fullTitle,
                        tint = if (selected) CyanElectric else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    if (showDot) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-7).dp, y = 7.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(AmberAlert)
                        )
                    }
                }
            }
        }
    }
}

private fun hubIcon(hub: AppHub, selected: Boolean): ImageVector {
    return when (hub) {
        AppHub.TOURNAMENTS -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
        AppHub.IN_MATCH -> if (selected) Icons.Rounded.Speed else Icons.Outlined.Speed
        AppHub.PERFORMANCE -> if (selected) Icons.Rounded.Analytics else Icons.Outlined.Analytics
        AppHub.PROFILE_AGENDA -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
        AppHub.SYSTEM -> if (selected) Icons.Rounded.SettingsBackupRestore else Icons.Outlined.SettingsBackupRestore
    }
}
