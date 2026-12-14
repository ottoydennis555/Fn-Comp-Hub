package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.core.WeaponRarity

// Broadcast / Esports HUD Palette
val ObsidianBg = Color(0xFF090C10)        // Fondo base
val SidebarSurface = Color(0xFF0D1117)    // Panel lateral
val TacticalSurface = Color(0xFF141923)   // Tarjetas principales
val ElevatedCard = Color(0xFF1B2230)      // Tarjetas internas / elevadas
val BorderSlate = Color(0x12FFFFFF)       // 1px solid rgba(255, 255, 255, 0.07)
val ShadowAmbient = Color(0x59000000)     // rgba(0, 0, 0, 0.35)

// Paleta Semántica Estricta
val VictoryGold = Color(0xFFF59E0B)       // Top 1, Victorias Magistrales, Unreal, Nota S
val VictoryGoldContainer = Color(0xFF3A2504)

val CyanElectric = Color(0xFF06B6D4)      // Acciones principales, pestaña activa, métricas en curso
val CyanContainer = Color(0xFF083344)

val EmeraldWin = Color(0xFF10B981)        // Mejoras positivas, ONLINE, confirmaciones
val EmeraldContainer = Color(0xFF063729)

val DangerCoral = Color(0xFFEF4444)       // EN VIVO, alertas críticas, caída de rendimiento
val DangerContainer = Color(0xFF3F1114)

val AmberAlert = Color(0xFFF97316)        // Alertas < 24h, HOY
val AmberContainer = Color(0xFF3B1B07)

val StormPurple = Color(0xFF9D4EDD)       // Acento secundario técnico
val StormPurpleContainer = Color(0xFF2A1440)

val TextPrimary = Color(0xFFF3F6FA)
val TextSecondary = Color(0xFF9FB0C7)
val TextMuted = Color(0xFF6B7D96)

// Rarezas de Armamento
val RarityCommon = Color(0xFF9CA3AF)
val RarityUncommon = Color(0xFF10B981)
val RarityRare = Color(0xFF06B6D4)
val RarityEpic = Color(0xFFA855F7)
val RarityLegendary = Color(0xFFF59E0B)
val RarityMythic = Color(0xFFFACC15)

fun WeaponRarity.toColor(): Color = when (this) {
    WeaponRarity.COMMON -> RarityCommon
    WeaponRarity.UNCOMMON -> RarityUncommon
    WeaponRarity.RARE -> RarityRare
    WeaponRarity.EPIC -> RarityEpic
    WeaponRarity.LEGENDARY -> RarityLegendary
    WeaponRarity.MYTHIC -> RarityMythic
}
