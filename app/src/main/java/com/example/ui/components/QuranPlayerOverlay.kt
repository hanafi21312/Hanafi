package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.audio.QuranRepeatMode
import com.example.data.content.QuranSeedData
import com.example.data.local.AppPreferencesState
import com.example.ui.theme.ArabicText
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.SahlimAudioWaveform
import kotlin.math.roundToInt

@Composable
fun GlobalQuranMiniPlayer(
    audioState: AudioPlaybackState,
    prefs: AppPreferencesState,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit,
    onRetry: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSahlimThemePalette.current
    AnimatedVisibility(
        visible = audioState.hasActiveTrack,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 10.dp,
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
            border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("global_quran_mini_player")
                .clickable(onClick = onOpenFullPlayer)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                LinearProgressIndicator(
                    progress = {
                        if (audioState.isBuffering) 0.5f else audioState.progressFraction
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = palette.accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                if (audioState.errorMessage != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = audioState.errorMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = onRetry, contentPadding = PaddingValues(horizontal = 8.dp)) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Coba Lagi", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (audioState.isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            SahlimAudioWaveform(
                                isPlaying = audioState.isPlaying,
                                barColor = palette.accentColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = audioState.currentTitle.ifBlank { "Murottal SAHLIM" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val juzLabel = audioState.currentJuzNumber?.let { "Juz $it • " } ?: ""
                        Text(
                            text = "$juzLabel${audioState.playbackMode.label} • ${prefs.audioSpeed}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(onClick = onPrevious, enabled = audioState.queue.size > 1) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Ayat Sebelumnya")
                    }
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (audioState.isPlaying) "Jeda" else "Putar"
                        )
                    }
                    IconButton(onClick = onNext, enabled = audioState.queue.isNotEmpty()) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Ayat Berikutnya")
                    }
                    IconButton(onClick = onOpenFullPlayer) {
                        Icon(Icons.Default.QueueMusic, contentDescription = "Antrean & Pengaturan Audio")
                    }
                    IconButton(onClick = onStop) {
                        Icon(Icons.Default.Close, contentDescription = "Hentikan Audio")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullQuranPlayerSheet(
    audioState: AudioPlaybackState,
    prefs: AppPreferencesState,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleAutoNextSurah: (Boolean) -> Unit,
    onSetVolume: (Float) -> Unit,
    onSelectQariAndSpeed: (String, Float) -> Unit,
    onJumpToQueueIndex: (Int) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onRemoveQueueItem: (Int) -> Unit,
    onOpenCurrentSurah: (Int, Int) -> Unit
) {
    val palette = LocalSahlimThemePalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = audioState.currentTitle.ifBlank { "Pemutar Al-Qur'an SAHLIM" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${audioState.playbackMode.label} • ${audioState.qariName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (audioState.currentSurahNumber > 0) {
                    TextButton(onClick = {
                        onOpenCurrentSurah(audioState.currentSurahNumber, audioState.currentAyahNumber.coerceAtLeast(1))
                        onDismiss()
                    }) {
                        Text("Buka Ayat")
                    }
                }
            }

            // Current Arabic Preview if available
            val currentItem = audioState.queue.getOrNull(audioState.queueIndex)
            if (currentItem != null && currentItem.arabicPreview.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ArabicText(
                        text = currentItem.arabicPreview,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // SeekBar with actual MediaPlayer duration
            Column {
                val dur = audioState.durationMs.coerceAtLeast(1)
                val pos = audioState.currentPositionMs.coerceIn(0, dur)
                Slider(
                    value = pos.toFloat(),
                    onValueChange = { onSeekTo(it.toInt()) },
                    valueRange = 0f..dur.toFloat(),
                    enabled = audioState.durationMs > 0
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatAudioMillis(audioState.currentPositionMs), style = MaterialTheme.typography.labelSmall)
                    Text(formatAudioMillis(audioState.durationMs), style = MaterialTheme.typography.labelSmall)
                }
            }

            // Main Transport Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCycleRepeat) {
                    Icon(
                        imageVector = if (audioState.repeatMode == QuranRepeatMode.REPEAT_AYAH) {
                            Icons.Default.RepeatOne
                        } else {
                            Icons.Default.Repeat
                        },
                        contentDescription = "Mode Ulang: ${audioState.repeatMode.label}",
                        tint = if (audioState.repeatMode != QuranRepeatMode.OFF) {
                            palette.accentColor
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Sebelumnya", modifier = Modifier.size(30.dp))
                }
                Surface(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(58.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (audioState.isPlaying) "Jeda" else "Putar",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Berikutnya", modifier = Modifier.size(30.dp))
                }
                IconButton(onClick = {
                    onStop()
                    onDismiss()
                }) {
                    Icon(Icons.Default.Stop, contentDescription = "Berhenti")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Lanjutkan ke Surah Berikutnya", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(
                        text = "Ulangi: ${audioState.repeatMode.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = audioState.autoContinueNextSurah,
                    onCheckedChange = onToggleAutoNextSurah
                )
            }

            // Volume & Speed Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Volume", modifier = Modifier.size(20.dp))
                Slider(
                    value = prefs.audioVolume,
                    onValueChange = onSetVolume,
                    valueRange = 0f..1f,
                    modifier = Modifier.weight(1f)
                )
                Text("${(prefs.audioVolume * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(0.75f, 1.0f, 1.25f, 1.5f)) { spd ->
                    FilterChip(
                        selected = prefs.audioSpeed == spd,
                        onClick = { onSelectQariAndSpeed(prefs.selectedQariId, spd) },
                        label = { Text("${spd}x") }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QuranSeedData.qariOptions) { qari ->
                    FilterChip(
                        selected = prefs.selectedQariId == qari.id,
                        onClick = { onSelectQariAndSpeed(qari.id, prefs.audioSpeed) },
                        label = { Text(qari.name) }
                    )
                }
            }

            HorizontalDivider()

            Text(
                text = "Antrean Pemutaran (${audioState.queue.size} ayat)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(audioState.queue) { idx, item ->
                    val isCurrent = idx == audioState.queueIndex
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (isCurrent) BorderStroke(1.dp, palette.accentColor) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onJumpToQueueIndex(idx) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                if (isCurrent) {
                                    SahlimAudioWaveform(isPlaying = audioState.isPlaying, barColor = palette.accentColor)
                                    Spacer(modifier = Modifier.width(8.dp))
                                } else {
                                    Text("${idx + 1}.", style = MaterialTheme.typography.labelSmall)
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = "${item.surahName} : Ayat ${item.ayahNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { onMoveQueueItem(idx, idx - 1) },
                                    enabled = idx > 0,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Naikkan", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onMoveQueueItem(idx, idx + 1) },
                                    enabled = idx < audioState.queue.lastIndex,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Turunkan", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onRemoveQueueItem(idx) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Hapus dari Antrean", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

private fun formatAudioMillis(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%02d:%02d".format(min, sec)
}
