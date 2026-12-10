package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.content.AyahItem
import com.example.data.content.QuranSeedData
import com.example.data.content.SurahMeta
import com.example.data.local.AppPreferencesState
import com.example.data.local.BookmarkEntity
import com.example.ui.SurahLoadState
import com.example.ui.theme.ArabicText
import com.example.ui.theme.AyahNumberBadge
import com.example.ui.theme.IslamicOrnamentCard
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.SahlimAudioWaveform
import com.example.ui.theme.SahlimEmptyState
import com.example.ui.theme.SahlimSkeletonList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahDetailScreen(
    surahNumber: Int,
    initialAyah: Int,
    loadState: SurahLoadState,
    prefs: AppPreferencesState,
    audioState: AudioPlaybackState,
    bookmarks: List<BookmarkEntity>,
    onRetry: () -> Unit,
    onPlaySingleAyah: (SurahMeta, AyahItem) -> Unit,
    onPlayFromAyahToEnd: (SurahMeta, AyahItem) -> Unit,
    onPlayFullSurah: (Int) -> Unit,
    onPlayFullJuz: (Int) -> Unit,
    onEnqueueAyah: (SurahMeta, AyahItem) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSelectQariAndSpeed: (String, Float) -> Unit,
    onUpdateReaderDisplay: (Float, Boolean, Boolean) -> Unit,
    onToggleBookmark: (SurahMeta, AyahItem, Boolean) -> Unit,
    onSaveLastRead: (SurahMeta, Int) -> Unit,
    onBack: () -> Unit,
    onSwitchSurah: ((Int) -> Unit)? = null
) {
    val palette = LocalSahlimThemePalette.current
    var fullScreenMode by remember { mutableStateOf(false) }
    var showReaderSettings by remember { mutableStateOf(false) }
    var showAyahSearch by remember { mutableStateOf(false) }
    var ayahSearchQuery by remember { mutableStateOf("") }
    var selectedTafsirAyah by remember { mutableStateOf<AyahItem?>(null) }

    val surahMeta = remember(surahNumber) {
        QuranSeedData.all114Surahs.firstOrNull { it.number == surahNumber }
    }
    val listState = rememberLazyListState()

    // Scroll to initial ayah when opened from bookmark or last read
    LaunchedEffect(loadState, initialAyah) {
        if (loadState is SurahLoadState.Success && initialAyah > 1) {
            val idx = loadState.detail.verses.indexOfFirst { it.number == initialAyah }
            if (idx >= 0) listState.scrollToItem(idx + 1)
        }
    }

    // Auto-scroll cleanly to whichever ayah is currently playing in this surah
    LaunchedEffect(audioState.currentSurahNumber, audioState.currentAyahNumber, loadState, ayahSearchQuery) {
        if (loadState is SurahLoadState.Success &&
            audioState.currentSurahNumber == surahNumber &&
            audioState.currentAyahNumber > 0 &&
            ayahSearchQuery.isBlank()
        ) {
            val idx = loadState.detail.verses.indexOfFirst { it.number == audioState.currentAyahNumber }
            if (idx >= 0) {
                listState.animateScrollToItem(idx + 1)
            }
        }
    }

    Scaffold(
        topBar = {
            if (!fullScreenMode) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                surahMeta?.latinName ?: "Surah $surahNumber",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (surahMeta != null) {
                                Text(
                                    "${surahMeta.indonesianMeaning} • ${surahMeta.verseCount} Ayat",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    },
                    actions = {
                        IconButton(onClick = { showAyahSearch = !showAyahSearch }) {
                            Icon(Icons.Default.Search, contentDescription = "Cari Ayat/Kata")
                        }
                        IconButton(onClick = { showReaderSettings = true }) {
                            Icon(Icons.Default.Tune, contentDescription = "Pengaturan Bacaan & Qari")
                        }
                        IconButton(onClick = { fullScreenMode = true }) {
                            Icon(Icons.Default.Fullscreen, contentDescription = "Mode Layar Penuh")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = loadState,
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                label = "surah_load_transition"
            ) { state ->
                when (state) {
                    is SurahLoadState.Loading, SurahLoadState.Idle -> {
                        SahlimSkeletonList(count = 5)
                    }
                    is SurahLoadState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            SahlimEmptyState(
                                title = "Gagal Memuat Surah",
                                subtitle = state.message,
                                actionLabel = "Coba Lagi",
                                onAction = onRetry
                            )
                        }
                    }
                    is SurahLoadState.Success -> {
                        val detail = state.detail
                        val bookmarkedRefs = bookmarks.filter { it.type == "QURAN" }.map { it.refId }.toSet()
                        val filteredVerses = remember(detail.verses, ayahSearchQuery) {
                            val q = ayahSearchQuery.trim().lowercase()
                            if (q.isBlank()) detail.verses
                            else detail.verses.filter {
                                it.translationId.lowercase().contains(q) ||
                                    it.latin.lowercase().contains(q) ||
                                    it.number.toString() == q
                            }
                        }

                        Column(modifier = Modifier.fillMaxSize()) {
                            if (fullScreenMode) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(detail.meta.latinName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { fullScreenMode = false }) {
                                        Icon(Icons.Default.FullscreenExit, contentDescription = "Keluar Layar Penuh")
                                    }
                                }
                            }

                            AnimatedVisibility(visible = showAyahSearch) {
                                OutlinedTextField(
                                    value = ayahSearchQuery,
                                    onValueChange = { ayahSearchQuery = it },
                                    placeholder = { Text("Cari kata dalam terjemahan atau nomor ayat...") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }

                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    IslamicOrnamentCard(modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = detail.meta.arabicName,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = palette.accentColor
                                            )
                                            Text(
                                                text = "${detail.meta.latinName} (${detail.meta.indonesianMeaning})",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = palette.heroOnSurface,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${detail.meta.revelationPlace} • ${detail.meta.verseCount} Ayat • Juz ${detail.meta.startJuz}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.heroSubAccent
                                            )
                                            if (detail.meta.number != 1 && detail.meta.number != 9) {
                                                Spacer(modifier = Modifier.height(10.dp))
                                                ArabicText(
                                                    text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                                                    fontSize = 23.sp,
                                                    color = palette.heroOnSurface
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(12.dp))
                                            // Continuous Audio Play Buttons for Full Surah & Full Juz
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = { onPlayFullSurah(detail.meta.number) },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = palette.accentColor,
                                                        contentColor = MaterialTheme.colorScheme.onTertiary
                                                    ),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("play_full_surah_button")
                                                ) {
                                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Putar Surah", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                }
                                                OutlinedButton(
                                                    onClick = { onPlayFullJuz(detail.meta.startJuz) },
                                                    border = BorderStroke(1.dp, palette.heroSubAccent.copy(alpha = 0.7f)),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("play_full_juz_button")
                                                ) {
                                                    Icon(Icons.AutoMirrored.Filled.PlaylistPlay, contentDescription = null, tint = palette.heroSubAccent, modifier = Modifier.size(18.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Putar Juz ${detail.meta.startJuz}", color = palette.heroOnSurface, style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                            if (onSwitchSurah != null) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    if (detail.meta.number > 1) {
                                                        TextButton(onClick = { onSwitchSurah(detail.meta.number - 1) }) {
                                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = palette.heroSubAccent)
                                                            Text("Surah Sebelumnya", color = palette.heroSubAccent, style = MaterialTheme.typography.labelMedium)
                                                        }
                                                    } else {
                                                        Spacer(modifier = Modifier.width(1.dp))
                                                    }
                                                    if (detail.meta.number < 114) {
                                                        TextButton(onClick = { onSwitchSurah(detail.meta.number + 1) }) {
                                                            Text("Surah Berikutnya", color = palette.accentColor, style = MaterialTheme.typography.labelMedium)
                                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = palette.accentColor)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                items(filteredVerses, key = { it.number }) { ayah ->
                                    val refId = "${detail.meta.number}:${ayah.number}"
                                    val isBookmarked = refId in bookmarkedRefs
                                    val isActiveAyah = audioState.currentSurahNumber == detail.meta.number &&
                                        audioState.currentAyahNumber == ayah.number
                                    val isPlayingThis = isActiveAyah && audioState.isPlaying

                                    val cardColor by animateColorAsState(
                                        targetValue = if (isActiveAyah) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                        animationSpec = tween(260),
                                        label = "ayah_play_bg"
                                    )
                                    val bookmarkScale by animateFloatAsState(
                                        targetValue = if (isBookmarked) 1.18f else 1f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                                        label = "bookmark_bounce"
                                    )

                                    var showPlayMenu by remember(ayah.number) { mutableStateOf(false) }

                                    Card(
                                        shape = RoundedCornerShape(18.dp),
                                        border = BorderStroke(
                                            if (isActiveAyah) 2.dp else 1.dp,
                                            if (isActiveAyah) palette.accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                                        ),
                                        colors = CardDefaults.cardColors(containerColor = cardColor),
                                        elevation = CardDefaults.cardElevation(defaultElevation = if (isActiveAyah) 6.dp else 1.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    AyahNumberBadge(number = ayah.number, modifier = Modifier.size(34.dp))
                                                    if (isActiveAyah) {
                                                        Spacer(modifier = Modifier.width(10.dp))
                                                        SahlimAudioWaveform(
                                                            isPlaying = isPlayingThis,
                                                            barColor = palette.accentColor
                                                        )
                                                    }
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = {
                                                            if (isActiveAyah) {
                                                                onTogglePlayPause()
                                                            } else {
                                                                onPlayFromAyahToEnd(detail.meta, ayah)
                                                            }
                                                        }
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                            contentDescription = "Putar Berkelanjutan Mulai Ayat ${ayah.number}"
                                                        )
                                                    }
                                                    Box {
                                                        IconButton(onClick = { showPlayMenu = true }) {
                                                            Icon(Icons.Default.MoreVert, contentDescription = "Opsi Putar Ayat ${ayah.number}")
                                                        }
                                                        DropdownMenu(
                                                            expanded = showPlayMenu,
                                                            onDismissRequest = { showPlayMenu = false }
                                                        ) {
                                                            DropdownMenuItem(
                                                                text = { Text("Putar Ayat Ini Saja") },
                                                                leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                                                                onClick = {
                                                                    showPlayMenu = false
                                                                    onPlaySingleAyah(detail.meta, ayah)
                                                                }
                                                            )
                                                            DropdownMenuItem(
                                                                text = { Text("Putar Dari Ayat Ini Sampai Akhir Surah") },
                                                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistPlay, contentDescription = null) },
                                                                onClick = {
                                                                    showPlayMenu = false
                                                                    onPlayFromAyahToEnd(detail.meta, ayah)
                                                                }
                                                            )
                                                            DropdownMenuItem(
                                                                text = { Text("Tambahkan ke Antrean") },
                                                                leadingIcon = { Icon(Icons.Default.PlaylistAdd, contentDescription = null) },
                                                                onClick = {
                                                                    showPlayMenu = false
                                                                    onEnqueueAyah(detail.meta, ayah)
                                                                }
                                                            )
                                                        }
                                                    }
                                                    IconButton(onClick = { selectedTafsirAyah = ayah }) {
                                                        Icon(Icons.Default.Info, contentDescription = "Tafsir & Asbabun Nuzul")
                                                    }
                                                    IconButton(onClick = {
                                                        onToggleBookmark(detail.meta, ayah, isBookmarked)
                                                    }) {
                                                        Icon(
                                                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                            contentDescription = "Bookmark Ayat",
                                                            tint = if (isBookmarked) palette.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.scale(bookmarkScale)
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))
                                            // Original Mushaf Arabic text preserved verbatim
                                            ArabicText(
                                                text = ayah.arabic,
                                                fontSize = prefs.arabicFontSizeSp.sp,
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            AnimatedVisibility(visible = prefs.showLatin && ayah.latin.isNotBlank()) {
                                                Column {
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text(
                                                        text = ayah.latin,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontStyle = FontStyle.Italic,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }

                                            AnimatedVisibility(visible = prefs.showTranslation) {
                                                Column {
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text(
                                                        text = ayah.translationId,
                                                        style = MaterialTheme.typography.bodyLarge
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(6.dp))
                                            TextButton(
                                                onClick = { onSaveLastRead(detail.meta, ayah.number) },
                                                contentPadding = PaddingValues(0.dp)
                                            ) {
                                                Text("Tandai Bacaan Terakhir", style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Tafsir & Asbabun Nuzul Dialog
    selectedTafsirAyah?.let { ayah ->
        AlertDialog(
            onDismissRequest = { selectedTafsirAyah = null },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Tafsir ${surahMeta?.latinName ?: ""} Ayat ${ayah.number}") },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    item {
                        if (!ayah.asbabunNuzul.isNullOrBlank()) {
                            Text("Asbabun Nuzul:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(ayah.asbabunNuzul, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        Text("Tafsir Ayat:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ayah.tafsir
                                ?: "Tafsir lengkap Kemenag tersedia otomatis saat ayat dimuat dalam keadaan online.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTafsirAyah = null }) { Text("Tutup") }
            }
        )
    }

    // Reader Settings & Qari Selector Dialog
    if (showReaderSettings) {
        var fontSize by remember { mutableFloatStateOf(prefs.arabicFontSizeSp) }
        var showLatin by remember { mutableStateOf(prefs.showLatin) }
        var showTrans by remember { mutableStateOf(prefs.showTranslation) }
        var selectedQari by remember { mutableStateOf(prefs.selectedQariId) }

        AlertDialog(
            onDismissRequest = { showReaderSettings = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Pengaturan Mushaf & Qari") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Text("Ukuran Tulisan Arab: ${fontSize.toInt()} sp", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = fontSize,
                            onValueChange = { fontSize = it },
                            valueRange = 20f..40f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Transliterasi Latin")
                            Switch(checked = showLatin, onCheckedChange = { showLatin = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Terjemahan Indonesia")
                            Switch(checked = showTrans, onCheckedChange = { showTrans = it })
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Pilihan Qari Murottal:", style = MaterialTheme.typography.labelLarge)
                    }
                    items(QuranSeedData.qariOptions) { qari ->
                        FilterChip(
                            selected = selectedQari == qari.id,
                            onClick = { selectedQari = qari.id },
                            label = { Text(qari.name) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateReaderDisplay(fontSize, showLatin, showTrans)
                    onSelectQariAndSpeed(selectedQari, prefs.audioSpeed)
                    showReaderSettings = false
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showReaderSettings = false }) { Text("Batal") }
            }
        )
    }
}
