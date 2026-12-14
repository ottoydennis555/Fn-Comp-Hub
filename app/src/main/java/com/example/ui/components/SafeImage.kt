package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.core.Validator
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TacticalSurface

enum class SafeImageCategory {
    MAP, WEAPON, REWARD, GENERIC
}

@Composable
fun SafeImage(
    url: String,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    category: SafeImageCategory = SafeImageCategory.GENERIC,
    contentScale: ContentScale = ContentScale.Crop
) {
    val cleanUrl = url.trim()
    val isSafe = Validator.isValidImageUrl(cleanUrl)
    val bundledDrawableRes = resolveBundledDrawable(cleanUrl)

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(TacticalSurface)
            .border(1.dp, BorderSlate, MaterialTheme.shapes.medium)
    ) {
        when {
            bundledDrawableRes != null -> {
                Image(
                    painter = painterResource(id = bundledDrawableRes),
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale
                )
            }
            isSafe && (cleanUrl.startsWith("https://", ignoreCase = true) || cleanUrl.startsWith("data:image/", ignoreCase = true)) -> {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(cleanUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale,
                    loading = {
                        TacticalImageFallback(
                            title = title,
                            subtitle = "Cargando imagen...",
                            category = category,
                            isBlocked = false
                        )
                    },
                    error = {
                        TacticalImageFallback(
                            title = title,
                            subtitle = subtitle.ifBlank { "Sin conexión o archivo no disponible" },
                            category = category,
                            isBlocked = false
                        )
                    }
                )
            }
            else -> {
                TacticalImageFallback(
                    title = title,
                    subtitle = if (cleanUrl.isNotEmpty() && !isSafe) {
                        "Ruta bloqueada por seguridad"
                    } else {
                        subtitle.ifBlank { "Vista táctica local" }
                    },
                    category = category,
                    isBlocked = cleanUrl.isNotEmpty() && !isSafe
                )
            }
        }
    }
}

private fun resolveBundledDrawable(url: String): Int? {
    return when {
        url == "drawable://img_map_battle_royale" || url.startsWith("/maps/br") ->
            R.drawable.img_map_battle_royale_1797157595237
        url == "drawable://img_map_reload" || url.startsWith("/maps/reload") ->
            R.drawable.img_map_reload_1797157595948
        url == "drawable://img_reward_trophy" || url.startsWith("/rewards/") ->
            R.drawable.img_reward_trophy_1797157594373
        url == "drawable://img_weapon_showcase" || url.startsWith("/weapons/") ->
            R.drawable.img_weapon_showcase_1797157596785
        else -> null
    }
}

@Composable
private fun TacticalImageFallback(
    title: String,
    subtitle: String,
    category: SafeImageCategory,
    isBlocked: Boolean
) {
    val icon: ImageVector = when {
        isBlocked -> Icons.Rounded.BrokenImage
        category == SafeImageCategory.MAP -> Icons.Rounded.Map
        category == SafeImageCategory.WEAPON -> Icons.Rounded.GpsFixed
        category == SafeImageCategory.REWARD -> Icons.Rounded.EmojiEvents
        else -> Icons.Rounded.Map
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(ObsidianBg, ElevatedCard)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 28.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(
                    color = CyanElectric.copy(alpha = 0.08f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = step
            while (y < size.height) {
                drawLine(
                    color = CyanElectric.copy(alpha = 0.08f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isBlocked) MaterialTheme.colorScheme.error else CyanElectric,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
