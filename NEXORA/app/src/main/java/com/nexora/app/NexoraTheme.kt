package com.nexora.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class NexoraPalette(
    val background: Color,
    val surface: Color,
    val accent: Color,
    val accentSoft: Color,
    val muted: Color,
    val text: Color,
    val border: Color
)

private val darkPalette = NexoraPalette(
    background = Color(0xFF090811),
    surface = Color(0xFF171426),
    accent = Color(0xFF9B70FF),
    accentSoft = Color(0xFFC6AEFF),
    muted = Color(0xFF9690A8),
    text = Color(0xFFF7F4FF),
    border = Color(0xFF51416F)
)

private val lightPalette = NexoraPalette(
    background = Color(0xFFF7F5FC),
    surface = Color(0xFFFFFFFF),
    accent = Color(0xFF7042C4),
    accentSoft = Color(0xFF8056D5),
    muted = Color(0xFF716B7D),
    text = Color(0xFF211B2C),
    border = Color(0xFFE2D9F0)
)

val LocalNexoraPalette = staticCompositionLocalOf { darkPalette }

@Composable
fun NexoraPaletteProvider(dark: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNexoraPalette provides if (dark) darkPalette else lightPalette, content = content)
}
