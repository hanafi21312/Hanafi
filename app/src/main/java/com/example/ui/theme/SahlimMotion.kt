package com.example.ui.theme

import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Provides reduced-motion / battery-saver awareness across all animations in SAHLIM.
 */
val LocalReducedMotion = staticCompositionLocalOf { false }

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val animatorScale = runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
        val powerSave = runCatching {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isPowerSaveMode == true
        }.getOrDefault(false)
        animatorScale == 0f || powerSave
    }
}

/**
 * Tactile spring press + desktop/tablet pointer hover feedback with ripple.
 */
fun Modifier.sahlimTactileCard(
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val targetScale = when {
        reducedMotion -> 1f
        isPressed -> 0.972f
        isHovered -> 1.012f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tactile_scale"
    )

    val palette = LocalSahlimThemePalette.current
    val hoverModifier = this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(RoundedCornerShape(cornerRadius))
        .hoverable(interactionSource = interactionSource)
        .then(
            if (isHovered && !isPressed) {
                Modifier.border(
                    width = 1.dp,
                    color = palette.accentColor.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(cornerRadius)
                )
            } else {
                Modifier
            }
        )

    if (onClick != null) {
        hoverModifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            onClick = onClick
        )
    } else {
        hoverModifier
    }
}

/**
 * Smooth entrance reveal with subtle stagger delay, gracefully bypassing motion when reduced motion is active.
 */
@Composable
fun SahlimReveal(
    delayMillis: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    var visible by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            visible = true
        } else {
            if (delayMillis > 0) delay(delayMillis.toLong())
            visible = true
        }
    }

    if (reducedMotion) {
        Box(modifier = modifier) { content() }
    } else {
        AnimatedVisibility(
            visible = visible,
            modifier = modifier,
            enter = fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                slideInVertically(
                    animationSpec = tween(360, easing = FastOutSlowInEasing),
                    initialOffsetY = { (it * 0.14f).toInt().coerceIn(12, 42) }
                )
        ) {
            content()
        }
    }
}

/**
 * Gently drifting themed atmospheric backdrop for Home and primary screens.
 */
@Composable
fun SahlimAmbientBackdrop(
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val palette = LocalSahlimThemePalette.current

    val phase = if (reducedMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "ambient_sky")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ambient_phase"
        )
        anim
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val glow1 = palette.ambientGlow1
        val glow2 = palette.ambientGlow2
        val glow3 = palette.ambientGlow3

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow1, Color.Transparent),
                center = Offset(w * (0.2f + 0.55f * phase), h * 0.12f),
                radius = w * 0.8f
            ),
            radius = w * 0.8f,
            center = Offset(w * (0.2f + 0.55f * phase), h * 0.12f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow2, Color.Transparent),
                center = Offset(w * (0.85f - 0.5f * phase), h * 0.42f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * (0.85f - 0.5f * phase), h * 0.42f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow3, Color.Transparent),
                center = Offset(w * 0.5f, h * (0.82f - 0.12f * phase)),
                radius = w * 0.75f
            ),
            radius = w * 0.75f,
            center = Offset(w * 0.5f, h * (0.82f - 0.12f * phase))
        )
    }
}

/**
 * Premium glassmorphic surface with soft elevation and delicate luminous specular rim.
 */
@Composable
fun SahlimGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    accentBorder: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalSahlimThemePalette.current
    val isDark = palette.isDark
    val containerColor = palette.cardContainer
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            accentBorder?.copy(alpha = 0.65f) ?: PureWhite.copy(alpha = if (isDark) 0.20f else 0.88f),
            accentBorder?.copy(alpha = 0.22f) ?: palette.cardBorder.copy(alpha = 0.55f)
        )
    )

    Card(
        modifier = modifier
            .shadow(
                elevation = if (isDark) 8.dp else 5.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = palette.heroGradientStart.copy(alpha = 0.16f),
                spotColor = palette.heroGradientEnd.copy(alpha = 0.18f)
            )
            .sahlimTactileCard(cornerRadius = cornerRadius, onClick = onClick),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, rimBrush)
    ) {
        Column(content = content)
    }
}

/**
 * Multi-layered realistic flickering flame rendered with Compose Canvas for the Prayer Streak system.
 */
@Composable
fun RealisticPrayerFlame(
    active: Boolean,
    bursting: Boolean,
    streakCount: Int,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val flicker = if (reducedMotion || !active) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "realistic_flame")
        val f by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (bursting) 320 else 680, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "flame_flicker"
        )
        f
    }

    val burstScale by animateFloatAsState(
        targetValue = if (bursting) 1.24f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "flame_burst_scale"
    )

    Canvas(
        modifier = modifier.graphicsLayer {
            scaleX = burstScale
            scaleY = burstScale
        }
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val sway = (flicker - 0.5f) * w * 0.09f
        val intensity = (0.55f + (streakCount / 5f) * 0.45f).coerceIn(0.45f, 1f)

        if (active) {
            // Soft radial halo behind flame
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        FlameAmber.copy(alpha = if (bursting) 0.58f else 0.32f * intensity),
                        FlameOrange.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(cx, h * 0.56f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(cx, h * 0.56f)
            )
        }

        val outerColorTop = if (active) FlameAmber else SlateMuted.copy(alpha = 0.45f)
        val outerColorBottom = if (active) FlameOrange else SlateMuted.copy(alpha = 0.25f)

        // Outer flame teardrop
        val outerPath = Path().apply {
            moveTo(cx, h * 0.90f)
            cubicTo(
                cx - w * 0.42f, h * 0.84f,
                cx - w * 0.34f, h * 0.42f,
                cx + sway, h * (0.10f - if (bursting) 0.04f else 0f)
            )
            cubicTo(
                cx + w * 0.34f, h * 0.42f,
                cx + w * 0.42f, h * 0.84f,
                cx, h * 0.90f
            )
            close()
        }
        drawPath(
            path = outerPath,
            brush = Brush.verticalGradient(colors = listOf(outerColorTop, outerColorBottom))
        )

        if (active) {
            // Inner bright incandescent core
            val innerPath = Path().apply {
                moveTo(cx, h * 0.84f)
                cubicTo(
                    cx - w * 0.22f, h * 0.78f,
                    cx - w * 0.18f, h * 0.50f,
                    cx + sway * 0.6f, h * 0.32f
                )
                cubicTo(
                    cx + w * 0.18f, h * 0.50f,
                    cx + w * 0.22f, h * 0.78f,
                    cx, h * 0.84f
                )
                close()
            }
            drawPath(
                path = innerPath,
                brush = Brush.verticalGradient(colors = listOf(PureWhite, SahlimGoldSoft, FlameAmber))
            )
        }
    }
}

/**
 * Subtle golden spark & ember burst displayed momentarily when a prayer is marked.
 */
@Composable
fun StreakCelebrationParticles(
    trigger: Any?,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    if (trigger == null || reducedMotion) return

    var progressTarget by remember(trigger) { mutableStateOf(0f) }
    LaunchedEffect(trigger) {
        progressTarget = 0f
        delay(16)
        progressTarget = 1f
    }

    val progress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "particles_progress"
    )

    Canvas(modifier = modifier) {
        if (progress <= 0f || progress >= 1f) return@Canvas
        val cx = size.width * 0.16f
        val cy = size.height * 0.32f
        val alpha = (1f - progress).coerceIn(0f, 1f)
        val angles = listOf(-140.0, -105.0, -75.0, -45.0, -15.0, 20.0, 155.0)
        angles.forEachIndexed { idx, deg ->
            val rad = deg * PI / 180.0
            val dist = (28.dp.toPx() + idx * 9.dp.toPx()) * progress
            val px = cx + (dist * cos(rad)).toFloat()
            val py = cy + (dist * sin(rad)).toFloat() - (18.dp.toPx() * progress)
            val color = if (idx % 2 == 0) SahlimGoldBright else FlameAmber
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = (4.dp.toPx() - 2.dp.toPx() * progress).coerceAtLeast(1.5f),
                center = Offset(px, py)
            )
        }
    }
}

/**
 * Special 5/5 Complete Achievement Banner with luminous gold shimmer.
 */
@Composable
fun StreakCompleteBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = EmeraldSuccess.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, SahlimGold.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = SahlimGold,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Pencapaian 5/5 Salat Hari Ini Lengkap!",
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldSuccess,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Animated 5-bar waveform visualizer when Quran murottal audio is playing.
 */
@Composable
fun SahlimAudioWaveform(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = LocalSahlimThemePalette.current.accentColor
) {
    val reducedMotion = LocalReducedMotion.current
    val phase = if (!isPlaying || reducedMotion) {
        0.35f
    } else {
        val transition = rememberInfiniteTransition(label = "audio_wave")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        )
        p
    }

    Canvas(modifier = modifier.size(width = 28.dp, height = 18.dp)) {
        val barCount = 5
        val spacing = size.width / (barCount * 2f - 1f)
        for (i in 0 until barCount) {
            val factor = if (!isPlaying) {
                0.28f
            } else if (reducedMotion) {
                0.65f
            } else {
                0.3f + 0.7f * ((sin(phase + i * 1.15f) + 1f) / 2f)
            }
            val barH = (size.height * factor).coerceAtLeast(3.dp.toPx())
            val x = i * spacing * 2f
            drawLine(
                color = barColor,
                start = Offset(x + spacing / 2f, size.height),
                end = Offset(x + spacing / 2f, size.height - barH),
                strokeWidth = spacing.coerceAtLeast(2.dp.toPx())
            )
        }
    }
}

/**
 * Reusable shimmer brush for smooth skeleton placeholders.
 */
@Composable
fun rememberSahlimShimmerBrush(): Brush {
    val reducedMotion = LocalReducedMotion.current
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surface

    if (reducedMotion) {
        return Brush.linearGradient(colors = listOf(base, base))
    }

    val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val offset by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(offset, 0f),
        end = Offset(offset + 280f, 180f)
    )
}

@Composable
fun SahlimSkeletonList(
    count: Int = 5,
    modifier: Modifier = Modifier
) {
    val shimmer = rememberSahlimShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(count) { idx ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(shimmer)
                        )
                        Box(
                            modifier = Modifier
                                .width(110.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(shimmer)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (idx % 2 == 0) 0.92f else 0.78f)
                            .height(24.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(shimmer)
                            .align(Alignment.End)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(shimmer)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(shimmer)
                    )
                }
            }
        }
    }
}

/**
 * Illustrated empty state backed by our realistic 3D lantern & book artwork.
 */
@Composable
fun SahlimEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val palette = LocalSahlimThemePalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 210.dp, height = 154.dp)
                .shadow(10.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .border(1.5.dp, palette.accentColor.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_lantern_1796906491876),
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(actionLabel)
            }
        }
    }
}
