package com.rw.chch

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

data class Paint(
    val background: Color,
    val card: Color,
    val text: Color,
    val secondary: Color,
    val accent: Color,
    val border: Color,
    val onAccent: Color,
    val quote: Color = accent,
    val title: Color = text,
    val index: Color = Color(0xFF4F7942),
    val info: Color = secondary,
    val sage: Color = Color(0xFF993333),
    val trip: Color = Color(0xFF228854),
    val op: Color = Color(0xFF008000),
    val spoiler: Color = Color.Black,
    val spoilerText: Color = Color(0xFFC8C8C8),
    val classic: Boolean = false,
)

private val quoteGreen = Color(0xFF789922)

enum class Classic(val key: String, val title: String, val dark: Boolean) {
    White("white", "Белая", false),
    Black("black", "Черная", true),
    Neutron("neutron", "Neutron", true),
    Photon("photon", "Photon", false),
    ;

    val paint: Paint
        get() = when (this) {
            White -> classicPaint(
                Color(0xFFF4F4F4), Color(0xFFF1F1F1), Color.Black, Color(0xFF323232),
                Color(0xFF0000EE), Color.Blue, Color(0xFF666666), Color(0xFFBBBBBB), Color.Black,
            )
            Black -> classicPaint(
                Color.Black, Color(0xFF030303), Color.White, Color(0xFFBEBEBE),
                Color(0xFF76A1BD), Color.White, Color(0xFF999999), Color(0xFF575757), Color.White,
            )
            Neutron -> classicPaint(
                Color(0xFF212121), Color(0xFF2C2C2C), Color(0xFF698CC0), Color(0xFFBEBEBE),
                Color(0xFFC9BE89), Color(0xFF3941AC), Color(0xFF999999), Color(0xFF575757), Color(0xFF48B0FD),
            )
            Photon -> classicPaint(
                Color(0xFFEEEEEE), Color(0xFFDDDDDD), Color(0xFF333333), Color(0xFF323232),
                Color(0xFFFF6600), Color(0xFF002244), Color(0xFF666666), Color(0xFFBBBBBB), Color(0xFF333333),
            )
        }

    companion object {
        fun stored(raw: String?) = entries.firstOrNull { it.key == raw } ?: Black
    }
}

private fun classicPaint(
    background: Color,
    card: Color,
    text: Color,
    secondary: Color,
    link: Color,
    title: Color,
    info: Color,
    spoiler: Color,
    spoilerText: Color,
) = Paint(
    background, card, text, secondary, link, card, card,
    quote = quoteGreen, title = title, info = info, spoiler = spoiler, spoilerText = spoilerText, classic = true,
)

enum class Ink(val key: String, val title: String) {
    Ink("ink", "Чернила"),
    Teal("teal", "Бирюза"),
    Plum("plum", "Слива"),
    ;

    fun paint(dark: Boolean): Paint = if (dark) darkPaint else lightPaint

    private val lightPaint: Paint
        get() = when (this) {
            Ink -> Paint(Color(0xFFF7F3EA), Color(0xFFFFFCF5), Color(0xFF1E2230), Color(0xFF5B6170), Color(0xFF4169E1), Color(0xFFE4DDD0), Color(0xFFFFFCF5))
            Teal -> Paint(Color(0xFFF7F3EA), Color(0xFFFFFCF5), Color(0xFF1A2324), Color(0xFF56666A), Color(0xFF0E6E66), Color(0xFFE4DDD0), Color(0xFFFFFCF5))
            Plum -> Paint(Color(0xFFF7F3EA), Color(0xFFFFFCF5), Color(0xFF251C26), Color(0xFF655A67), Color(0xFF963A80), Color(0xFFE4DDD0), Color(0xFFFFFCF5))
        }

    private val darkPaint: Paint
        get() = when (this) {
            Ink -> Paint(Color(0xFF0E1116), Color(0xFF171B22), Color(0xFFE8EAF0), Color(0xFF9AA3B2), Color(0xFF5A7BE8), Color(0xFF2A3140), Color(0xFF0E1116))
            Teal -> Paint(Color(0xFF0D1314), Color(0xFF162022), Color(0xFFE4EEEF), Color(0xFF94A8AB), Color(0xFF5CD3C8), Color(0xFF243033), Color(0xFF0D1314))
            Plum -> Paint(Color(0xFF141015), Color(0xFF1F1921), Color(0xFFEEE7EF), Color(0xFFA99BAC), Color(0xFFE08FCB), Color(0xFF322830), Color(0xFF141015))
        }

    companion object {
        fun stored(raw: String?) = entries.firstOrNull { it.key == raw } ?: Ink
    }
}

enum class ThemeMode(val key: String, val title: String) {
    System("system", "Системный"),
    Light("light", "Светлый"),
    Dark("dark", "Темный"),
    ;

    companion object {
        fun stored(raw: String?) = entries.firstOrNull { it.key == raw } ?: System
    }
}

fun Paint.scheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val selected = accent.copy(alpha = 0.16f).compositeOver(card)
    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = selected,
        onPrimaryContainer = text,
        secondary = secondary,
        onSecondary = background,
        secondaryContainer = selected,
        onSecondaryContainer = text,
        background = background,
        onBackground = text,
        surface = card,
        onSurface = text,
        surfaceTint = accent,
        surfaceVariant = card,
        onSurfaceVariant = secondary,
        surfaceContainerLowest = background,
        surfaceContainerLow = background,
        surfaceContainer = card,
        surfaceContainerHigh = card,
        surfaceContainerHighest = card,
        outline = secondary,
        outlineVariant = border,
    )
}
