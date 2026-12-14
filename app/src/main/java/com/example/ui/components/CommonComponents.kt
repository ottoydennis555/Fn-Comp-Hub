package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.TournamentStatus
import com.example.core.WeaponRarity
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
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PillShape
import com.example.ui.theme.ShadowAmbient
import com.example.ui.theme.StormPurple
import com.example.ui.theme.StormPurpleContainer
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TechnicalLabelStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VictoryGold
import com.example.ui.theme.VictoryGoldContainer
import com.example.ui.theme.toColor

@Composable
fun TacticalCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BorderSlate,
    containerColor: Color = TacticalSurface,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large, // 12.dp
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
fun TechnicalOverline(
    text: String,
    color: Color = TextMuted,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        style = TechnicalLabelStyle,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun TournamentStatusBadge(status: TournamentStatus) {
    val (bg, fg) = when (status) {
        TournamentStatus.LIVE -> DangerContainer to DangerCoral
        TournamentStatus.UPCOMING -> CyanContainer to CyanElectric
        TournamentStatus.FINISHED -> ElevatedCard to TextMuted
    }
    Row(
        modifier = Modifier
            .clip(PillShape)
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.55f), PillShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (status == TournamentStatus.LIVE) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(DangerCoral)
            )
        }
        Text(
            text = if (status == TournamentStatus.LIVE) "EN VIVO" else status.label.uppercase(),
            style = TechnicalLabelStyle,
            color = fg
        )
    }
}

@Composable
fun TemporalBadge(temporalTag: String, status: TournamentStatus) {
    val (bg, fg) = when {
        status == TournamentStatus.LIVE -> DangerContainer to DangerCoral
        temporalTag.startsWith("HOY") -> AmberContainer to AmberAlert
        temporalTag.startsWith("MAÑANA") -> CyanContainer to CyanElectric
        status == TournamentStatus.FINISHED -> ElevatedCard to TextMuted
        else -> StormPurpleContainer to StormPurple
    }
    Row(
        modifier = Modifier
            .clip(PillShape)
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.6f), PillShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (status == TournamentStatus.LIVE) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(DangerCoral)
            )
        }
        Text(
            text = temporalTag.uppercase(),
            style = TechnicalLabelStyle,
            color = fg
        )
    }
}

@Composable
fun DebutGradeBadge(grade: String, score10: Double) {
    // Oro (#F59E0B) reservado para Nota S / Top 1 / Unreal
    val (bg, fg) = when (grade) {
        "S" -> VictoryGoldContainer to VictoryGold
        "A" -> EmeraldContainer to EmeraldWin
        "B" -> CyanContainer to CyanElectric
        "C" -> AmberContainer to AmberAlert
        else -> DangerContainer to DangerCoral
    }
    Box(
        modifier = Modifier
            .clip(PillShape)
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.7f), PillShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = "DEBUT $grade · $score10/10",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = MonoFontFamily,
                fontFeatureSettings = "tnum"
            ),
            color = fg,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun UrgentUnder24hBadge(text: String = "< 24H ALERTA") {
    Box(
        modifier = Modifier
            .clip(PillShape)
            .background(DangerContainer)
            .border(1.dp, DangerCoral, PillShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = TechnicalLabelStyle,
            color = DangerCoral
        )
    }
}

@Composable
fun TagPill(
    text: String,
    accentColor: Color = CyanElectric,
    containerColor: Color = ElevatedCard
) {
    Box(
        modifier = Modifier
            .clip(PillShape)
            .background(containerColor)
            .border(1.dp, accentColor.copy(alpha = 0.45f), PillShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RarityBadge(rarity: WeaponRarity) {
    val color = rarity.toColor()
    Box(
        modifier = Modifier
            .clip(PillShape)
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.65f), PillShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = rarity.label.uppercase(),
            style = TechnicalLabelStyle,
            color = color
        )
    }
}

@Composable
fun MonoMetricValue(
    value: String,
    color: Color = CyanElectric,
    modifier: Modifier = Modifier
) {
    Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = MonoFontFamily,
            fontFeatureSettings = "tnum"
        ),
        color = color,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

@Composable
fun GoldPointsPill(pointsText: String) {
    TagPill(
        text = pointsText,
        accentColor = VictoryGold,
        containerColor = VictoryGoldContainer
    )
}

@Composable
fun SegmentedSubTabBar(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large, // 12.dp outer shell
        color = SidebarSurfaceCompat,
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                Surface(
                    onClick = { onSelect(index) },
                    shape = MaterialTheme.shapes.small, // 8.dp
                    color = if (selected) CyanContainer else Color.Transparent,
                    border = if (selected) BorderStroke(1.dp, CyanElectric.copy(alpha = 0.7f)) else null,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) CyanElectric else TextMuted,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private val SidebarSurfaceCompat = Color(0xFF0D1117)

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    accentColor: Color = CyanElectric
) {
    TacticalCard(borderColor = BorderSlate) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ElevatedCard)
                    .border(1.dp, accentColor.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Button(
                    onClick = onAction,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FloatingBroadcastToast(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (isError) DangerCoral else EmeraldWin
    val bg = if (isError) DangerContainer else ElevatedCard

    Surface(
        modifier = modifier
            .widthIn(max = 320.dp)
            .clickable { onDismiss() },
        shape = MaterialTheme.shapes.large,
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.75f)),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Cerrar aviso",
                tint = TextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
