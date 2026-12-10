package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.DuasAndDhikrData
import com.example.data.local.TasbihHistoryEntity
import com.example.ui.theme.ArabicText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.SahlimEmptyState
import com.example.ui.theme.SahlimGlassCard
import com.example.ui.theme.StreakCelebrationParticles
import com.example.ui.theme.sahlimHeroBrush
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    history: List<TasbihHistoryEntity>,
    onSaveSession: (title: String, arabic: String, count: Int, target: Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val reducedMotion = LocalReducedMotion.current
    val palette = LocalSahlimThemePalette.current
    var selectedPreset by remember { mutableStateOf(DuasAndDhikrData.tasbihPresets.first()) }
    var count by remember { mutableIntStateOf(0) }
    var target by remember { mutableIntStateOf(33) }
    var vibrateEnabled by remember { mutableStateOf(true) }
    var soundEnabled by remember { mutableStateOf(false) }
    var autoCountEnabled by remember { mutableStateOf(false) }
    var fullScreen by remember { mutableStateOf(false) }

    val toneGen = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 40) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose { toneGen?.release() }
    }

    fun triggerFeedback(isTargetReached: Boolean) {
        if (vibrateEnabled) {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator
            }
            val duration = if (isTargetReached) 180L else 35L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(duration)
            }
        }
        if (soundEnabled) {
            toneGen?.startTone(if (isTargetReached) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP, 45)
        }
    }

    fun increment() {
        count += 1
        triggerFeedback(count == target)
    }

    LaunchedEffect(autoCountEnabled) {
        while (autoCountEnabled) {
            delay(1100L)
            increment()
        }
    }

    val progress by animateFloatAsState(
        targetValue = (count.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "tasbih_progress"
    )
    val targetReached = count >= target

    val dialInteraction = remember { MutableInteractionSource() }
    val isDialPressed by dialInteraction.collectIsPressedAsState()
    val dialScale by animateFloatAsState(
        targetValue = if (!reducedMotion && isDialPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tasbih_dial_scale"
    )

    Scaffold(
        topBar = {
            if (!fullScreen) {
                TopAppBar(
                    title = { Text("Tasbih Digital") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    },
                    actions = {
                        IconButton(onClick = { fullScreen = true }) {
                            Icon(Icons.Default.Fullscreen, contentDescription = "Mode Layar Penuh")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        if (fullScreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(sahlimHeroBrush())
                    .clickable(
                        interactionSource = dialInteraction,
                        indication = ripple(color = palette.accentColor)
                    ) { increment() }
                    .padding(24.dp)
            ) {
                if (targetReached) {
                    StreakCelebrationParticles(trigger = count >= target, modifier = Modifier.fillMaxSize())
                }
                IconButton(
                    onClick = { fullScreen = false },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(Icons.Default.FullscreenExit, contentDescription = "Keluar Layar Penuh", tint = palette.heroOnSurface)
                }
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ArabicText(text = selectedPreset.arabic, fontSize = 36.sp, color = palette.accentColor, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(selectedPreset.latin, style = MaterialTheme.typography.titleMedium, color = palette.heroSubAccent)
                    Spacer(modifier = Modifier.height(24.dp))
                    AnimatedContent(
                        targetState = count,
                        transitionSpec = {
                            (slideInVertically { -it / 2 } + fadeIn(tween(150))) togetherWith
                                (slideOutVertically { it / 2 } + fadeOut(tween(120)))
                        },
                        label = "fullscreen_tasbih_roll"
                    ) { c ->
                        Text(
                            text = "$c / $target",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 56.sp),
                            color = if (c >= target) EmeraldSuccess else palette.heroOnSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Ketuk di mana saja untuk berzikir", style = MaterialTheme.typography.bodyMedium, color = palette.heroOnSurface.copy(alpha = 0.75f))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Preset dhikr chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DuasAndDhikrData.tasbihPresets) { preset ->
                            FilterChip(
                                selected = selectedPreset.id == preset.id,
                                onClick = {
                                    selectedPreset = preset
                                    target = preset.defaultTarget
                                    count = 0
                                },
                                label = { Text(preset.title) }
                            )
                        }
                    }
                }

                // Target selector & toggles
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(33, 99, 100, 1000).forEach { t ->
                                FilterChip(
                                    selected = target == t,
                                    onClick = { target = t },
                                    label = { Text("$t") }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = vibrateEnabled,
                                onClick = { vibrateEnabled = !vibrateEnabled },
                                leadingIcon = { Icon(Icons.Default.Vibration, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Getar") }
                            )
                            FilterChip(
                                selected = soundEnabled,
                                onClick = { soundEnabled = !soundEnabled },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Suara") }
                            )
                            FilterChip(
                                selected = autoCountEnabled,
                                onClick = { autoCountEnabled = !autoCountEnabled },
                                leadingIcon = {
                                    Icon(
                                        if (autoCountEnabled) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(if (autoCountEnabled) "Otomatis Aktif" else "Otomatis") }
                            )
                        }
                    }
                }

                // Main Animated Tap Circle
                item {
                    SahlimGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 26.dp,
                        accentBorder = if (targetReached) EmeraldSuccess else palette.accentColor.copy(alpha = 0.45f)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (targetReached) {
                                StreakCelebrationParticles(
                                    trigger = targetReached,
                                    modifier = Modifier.matchParentSize()
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ArabicText(
                                    text = selectedPreset.arabic,
                                    fontSize = 31.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                                Text(selectedPreset.latin, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(selectedPreset.meaning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                Spacer(modifier = Modifier.height(22.dp))

                                Box(
                                    modifier = Modifier
                                        .size(204.dp)
                                        .graphicsLayer {
                                            scaleX = dialScale
                                            scaleY = dialScale
                                        }
                                        .shadow(14.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(sahlimHeroBrush())
                                        .border(1.5.dp, palette.accentColor.copy(alpha = 0.55f), CircleShape)
                                        .clickable(
                                            interactionSource = dialInteraction,
                                            indication = ripple(color = palette.accentColor)
                                        ) { increment() }
                                        .testTag("tasbih_tap_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Smooth progress ring rendered on Canvas with rounded cap
                                    Canvas(modifier = Modifier.size(186.dp)) {
                                        val strokePx = 8.dp.toPx()
                                        drawArc(
                                            color = palette.heroOnSurface.copy(alpha = 0.16f),
                                            startAngle = -90f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = strokePx)
                                        )
                                        drawArc(
                                            brush = Brush.sweepGradient(
                                                colors = if (targetReached) {
                                                    listOf(EmeraldSuccess, palette.heroSubAccent, EmeraldSuccess)
                                                } else {
                                                    listOf(palette.accentColor, palette.heroSubAccent, palette.accentColor)
                                                },
                                                center = Offset(size.width / 2f, size.height / 2f)
                                            ),
                                            startAngle = -90f,
                                            sweepAngle = 360f * progress,
                                            useCenter = false,
                                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        AnimatedContent(
                                            targetState = count,
                                            transitionSpec = {
                                                (slideInVertically { -it / 2 } + fadeIn(tween(150))) togetherWith
                                                    (slideOutVertically { it / 2 } + fadeOut(tween(120)))
                                            },
                                            label = "tasbih_count_anim"
                                        ) { c ->
                                            Text(
                                                text = c.toString(),
                                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                                                color = palette.heroOnSurface,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Text(
                                            text = "Target $target",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.heroSubAccent
                                        )
                                    }
                                }

                                AnimatedVisibility(
                                    visible = targetReached,
                                    enter = scaleIn(spring()) + fadeIn(),
                                    exit = scaleOut() + fadeOut()
                                ) {
                                    Surface(
                                        color = EmeraldSuccess.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.55f)),
                                        modifier = Modifier.padding(top = 14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Alhamdulillah! Target $target zikir tercapai.",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = EmeraldSuccess,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            autoCountEnabled = false
                                            count = 0
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Reset")
                                    }
                                    Button(
                                        onClick = {
                                            onSaveSession(selectedPreset.title, selectedPreset.arabic, count, target)
                                            count = 0
                                        },
                                        enabled = count > 0,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Default.Save, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Simpan")
                                    }
                                }
                            }
                        }
                    }
                }

                // History
                item {
                    Text("Riwayat Zikir Tersimpan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                }
                if (history.isEmpty()) {
                    item {
                        SahlimEmptyState(
                            title = "Belum Ada Riwayat Zikir",
                            subtitle = "Ketuk tombol tasbih lalu tekan Simpan untuk mencatat riwayat zikir harian Anda."
                        )
                    }
                } else {
                    items(history, key = { it.id }) { item ->
                        val sdf = SimpleDateFormat("dd MMM HH:mm", Locale("id", "ID"))
                        SahlimGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(item.dhikrTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(sdf.format(Date(item.completedAtMillis)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = "${item.count}x",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
