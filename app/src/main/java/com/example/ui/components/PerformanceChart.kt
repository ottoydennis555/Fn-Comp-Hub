package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.MatchSessionRecord
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.VictoryGold

@Composable
fun PerformanceTrendChart(
    sessions: List<MatchSessionRecord>,
    modifier: Modifier = Modifier
) {
    val last10 = sessions.takeLast(10)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(ElevatedCard)
            .border(1.dp, BorderSlate, MaterialTheme.shapes.medium)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Evolución últimas ${last10.size} partidas",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("■ Puntos", style = MaterialTheme.typography.labelSmall, color = CyanElectric)
                Text("● Top (mejor arriba)", style = MaterialTheme.typography.labelSmall, color = VictoryGold)
            }
        }

        if (last10.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Sin partidas suficientes para trazar evolución.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val maxPts = (last10.maxOfOrNull { it.totalPoints } ?: 50).coerceAtLeast(30).toFloat()

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val w = size.width
                val h = size.height
                val padTop = 14.dp.toPx()
                val padBottom = 14.dp.toPx()
                val chartH = (h - padTop - padBottom).coerceAtLeast(20f)

                // Líneas horizontales guía
                for (i in 0..2) {
                    val y = padTop + (chartH / 2f) * i
                    drawLine(
                        color = BorderSlate,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val slotW = w / last10.size.coerceAtLeast(1)
                val barW = (slotW * 0.44f).coerceAtMost(24.dp.toPx())
                val placementPath = Path()

                last10.forEachIndexed { idx, s ->
                    val centerX = slotW * idx + slotW / 2f
                    val ptsRatio = (s.totalPoints / maxPts).coerceIn(0.05f, 1f)
                    val barH = chartH * ptsRatio
                    val barTop = padTop + chartH - barH

                    drawRoundRect(
                        color = if (s.placement <= 10) EmeraldWin.copy(alpha = 0.42f) else CyanElectric.copy(alpha = 0.35f),
                        topLeft = Offset(centerX - barW / 2f, barTop),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    // Puesto (Top 1 arriba, Top 100 abajo)
                    val placeRatio = (1f - ((s.placement - 1).coerceIn(0, 99) / 99f)).coerceIn(0.04f, 1f)
                    val py = padTop + chartH * (1f - placeRatio)

                    if (idx == 0) {
                        placementPath.moveTo(centerX, py)
                    } else {
                        placementPath.lineTo(centerX, py)
                    }
                }

                drawPath(
                    path = placementPath,
                    color = VictoryGold,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )

                last10.forEachIndexed { idx, s ->
                    val centerX = slotW * idx + slotW / 2f
                    val placeRatio = (1f - ((s.placement - 1).coerceIn(0, 99) / 99f)).coerceIn(0.04f, 1f)
                    val py = padTop + chartH * (1f - placeRatio)
                    drawCircle(
                        color = VictoryGold,
                        radius = 4.dp.toPx(),
                        center = Offset(centerX, py)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                last10.forEach { s ->
                    Text(
                        text = "${s.totalPoints}p\n#${s.placement}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (s.placement <= 10) VictoryGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
