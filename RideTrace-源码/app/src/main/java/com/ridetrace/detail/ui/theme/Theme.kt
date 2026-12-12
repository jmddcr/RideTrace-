package com.ridetrace.detail.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 浅色卡片式配色：全站只有一种底色 + 纯白卡片 + 五个强调色。
 */
object RideColors {
    val CanvasBg = Color(0xFFF4F5F7)
    val CardWhite = Color(0xFFFFFFFF)
    val Ink = Color(0xFF12151A)
    val SubInk = Color(0xFF8A9099)
    val TileGray = Color(0xFFF5F6F8)
    val LineGray = Color(0xFFEEF0F3)
    val TrackGray = Color(0xFFE7E9ED)
    val CursorGray = Color(0xFF9AA2AD)

    val Blue = Color(0xFF2F6BFF)
    val Orange = Color(0xFFFF8A2B)
    val Teal = Color(0xFF10B5A5)
    val Purple = Color(0xFF7C5CFF)
    val Pink = Color(0xFFF2547D)
    val Green = Color(0xFF17B26A)
}

private val RideLightScheme = lightColorScheme(
    primary = RideColors.Ink,
    onPrimary = Color.White,
    secondary = RideColors.Blue,
    onSecondary = Color.White,
    background = RideColors.CanvasBg,
    onBackground = RideColors.Ink,
    surface = RideColors.CardWhite,
    onSurface = RideColors.Ink,
    surfaceVariant = RideColors.TileGray,
    onSurfaceVariant = RideColors.SubInk,
    outline = RideColors.LineGray
)

@Composable
fun RideTraceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RideLightScheme,
        typography = Typography(),
        content = content
    )
}