package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassBorderFade
import com.example.ui.theme.GlassBorderHighlight
import com.example.ui.theme.GlassCanvasBottom
import com.example.ui.theme.GlassCanvasMid
import com.example.ui.theme.GlassCanvasTop
import com.example.ui.theme.GlassInnerFill
import com.example.ui.theme.GlassSurfaceBottom
import com.example.ui.theme.GlassSurfaceTop
import com.example.ui.theme.GlowAmber
import com.example.ui.theme.GlowCyan
import com.example.ui.theme.GlowEmerald
import com.example.ui.theme.GlowViolet

/**
 * Latar belakang gelap atmosferik dengan pendaran cahaya radial lembut di belakang
 * kartu-kartu transparan (glassmorphism) agar kedalaman visual terasa nyata.
 */
@Composable
fun GlassAmbientBackground(
    activeTab: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val primaryGlowTarget = when (activeTab) {
        0 -> GlowAmber
        1 -> GlowCyan
        2 -> GlowViolet
        else -> GlowEmerald
    }
    val secondaryGlowTarget = when (activeTab) {
        0 -> GlowCyan.copy(alpha = 0.14f)
        1 -> GlowViolet.copy(alpha = 0.16f)
        2 -> GlowAmber.copy(alpha = 0.13f)
        else -> GlowCyan.copy(alpha = 0.16f)
    }

    val primaryGlow by animateColorAsState(
        targetValue = primaryGlowTarget,
        animationSpec = tween(durationMillis = 550),
        label = "PrimaryAmbientGlow"
    )
    val secondaryGlow by animateColorAsState(
        targetValue = secondaryGlowTarget,
        animationSpec = tween(durationMillis = 550),
        label = "SecondaryAmbientGlow"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GlassCanvasTop, GlassCanvasMid, GlassCanvasBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft top-left hero glow orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryGlow, Color.Transparent),
                    center = Offset(size.width * 0.14f, size.height * 0.08f),
                    radius = size.width * 0.88f
                ),
                center = Offset(size.width * 0.14f, size.height * 0.08f),
                radius = size.width * 0.88f
            )
            // Soft bottom-right ambient counter-glow orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondaryGlow, Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.72f),
                    radius = size.width * 0.85f
                ),
                center = Offset(size.width * 0.92f, size.height * 0.72f),
                radius = size.width * 0.85f
            )
            // Subtle mid-right cool depth orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1464748B), Color.Transparent),
                    center = Offset(size.width * 0.78f, size.height * 0.24f),
                    radius = size.width * 0.55f
                ),
                center = Offset(size.width * 0.78f, size.height * 0.24f),
                radius = size.width * 0.55f
            )
        }

        content()
    }
}

/**
 * Kartu transparan glassmorphism berlapis dengan kilau diagonal halus dan
 * garis tepi spekular (top-left catchlight -> bottom-right fade).
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    accentTint: Color? = null,
    borderHighlight: Color = GlassBorderHighlight,
    borderFade: Color = GlassBorderFade,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val topColor = if (accentTint != null) {
        accentTint.copy(alpha = 0.14f)
    } else {
        GlassSurfaceTop
    }
    val bottomColor = if (accentTint != null) {
        Color(0xB80E1525)
    } else {
        GlassSurfaceBottom
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable { onClick() }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0x700F172A))
            .background(
                Brush.linearGradient(
                    colors = listOf(topColor, Color(0x121E293B), bottomColor)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentTint?.copy(alpha = 0.42f) ?: borderHighlight,
                        Color(0x16FFFFFF),
                        borderFade
                    )
                ),
                shape = shape
            )
            .then(clickableModifier)
    ) {
        Column(content = content)
    }
}

/**
 * Panel dalam (nested recessed glass tile) untuk sub-metrik, nomor token,
 * tabel stand meter, atau baris item di dalam GlassCard.
 */
@Composable
fun GlassInnerSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    accentBorder: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val clickableModifier = if (onClick != null) {
        Modifier.clickable { onClick() }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(GlassInnerFill)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentBorder?.copy(alpha = 0.38f) ?: Color(0x22FFFFFF),
                        Color(0x0DFFFFFF)
                    )
                ),
                shape = shape
            )
            .then(clickableModifier),
        content = content
    )
}
