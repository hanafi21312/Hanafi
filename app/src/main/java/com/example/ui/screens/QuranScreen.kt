package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.QuranSeedData
import com.example.data.local.AppPreferencesState
import com.example.data.local.BookmarkEntity
import com.example.data.local.LastReadQuranEntity
import com.example.ui.theme.ArabicText
import com.example.ui.theme.AyahNumberBadge
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.SahlimEmptyState
import com.example.ui.theme.SahlimGlassCard
import com.example.ui.theme.sahlimTactileCard

@Composable
fun QuranScreen(
    lastRead: LastReadQuranEntity?,
    prefs: AppPreferencesState,
    quranBookmarks: List<BookmarkEntity>,
    onOpenSurah: (surahNumber: Int, initialAyah: Int) -> Unit,
    onPlaySurah: (surahNumber: Int) -> Unit,
    onPlayJuz: (juzNumber: Int) -> Unit,
    onResumeLastAudio: () -> Unit
) {
    val palette = LocalSahlimThemePalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredSurahs = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) QuranSeedData.all114Surahs
        else QuranSeedData.all114Surahs.filter {
            it.latinName.lowercase().contains(q) ||
                it.indonesianMeaning.lowercase().contains(q) ||
                it.number.toString() == q ||
                it.arabicName.contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Ornate Quran Header Banner with dynamic theme colors
        Surface(
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .shadow(8.dp, RoundedCornerShape(22.dp))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_quran_ornament),
                    contentDescription = "Ornamen Al-Qur'an SAHLIM",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    palette.heroGradientStart.copy(alpha = 0.90f),
                                    palette.heroGradientMid.copy(alpha = 0.74f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Al-Qur'an Digital",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lastRead != null) {
                            "Terakhir dibaca: ${lastRead.surahName} Ayat ${lastRead.ayahNumber}"
                        } else {
                            "114 Surah • 30 Juz • Terjemahan Kemenag & Murottal"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.heroOnSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (lastRead != null) {
                            Surface(
                                color = palette.heroSubAccent.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.sahlimTactileCard(50.dp) {
                                    onOpenSurah(lastRead.surahNumber, lastRead.ayahNumber)
                                }
                            ) {
                                Text(
                                    text = "Lanjutkan Baca →",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.heroSubAccent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                        if (prefs.lastAudioSurah > 0 && prefs.lastAudioAyah > 0) {
                            val surahTitle = QuranSeedData.all114Surahs
                                .firstOrNull { it.number == prefs.lastAudioSurah }?.latinName
                                ?: "Surah ${prefs.lastAudioSurah}"
                            Surface(
                                color = palette.accentColor.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.sahlimTactileCard(50.dp) {
                                    onResumeLastAudio()
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Headphones, contentDescription = null, tint = palette.accentColor, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Audio: $surahTitle:${prefs.lastAudioAyah}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.heroOnSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari nama surah, arti, atau nomor (1-114)...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("quran_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Surah (114)") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Juz (30)") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Bookmark (${quranBookmarks.size})") })
        }

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "quran_tab_crossfade",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                0 -> {
                    if (filteredSurahs.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            SahlimEmptyState(
                                title = "Surah Tidak Ditemukan",
                                subtitle = "Coba kata kunci lain atau masukkan nomor surah 1 hingga 114.",
                                actionLabel = "Reset Pencarian",
                                onAction = { searchQuery = "" }
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredSurahs, key = { it.number }) { surah ->
                                SahlimGlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("surah_card_${surah.number}"),
                                    cornerRadius = 18.dp,
                                    onClick = { onOpenSurah(surah.number, 1) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            AyahNumberBadge(
                                                number = surah.number,
                                                modifier = Modifier.size(42.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = surah.latinName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${surah.indonesianMeaning} • ${surah.revelationPlace} • ${surah.verseCount} Ayat",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            ArabicText(
                                                text = surah.arabicName,
                                                fontSize = 21.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            IconButton(onClick = { onPlaySurah(surah.number) }) {
                                                Icon(
                                                    Icons.Default.PlayArrow,
                                                    contentDescription = "Putar Murottal Surah ${surah.latinName}",
                                                    tint = palette.accentColor
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(QuranSeedData.all30Juz, key = { it.juzNumber }) { juz ->
                            SahlimGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 18.dp,
                                onClick = { onOpenSurah(juz.startSurahNumber, 1) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        AyahNumberBadge(number = juz.juzNumber, modifier = Modifier.size(40.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text("Juz ${juz.juzNumber}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                juz.rangeDescription,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ArabicText(text = juz.arabicTitle, fontSize = 19.sp, color = MaterialTheme.colorScheme.primary)
                                        IconButton(onClick = { onPlayJuz(juz.juzNumber) }) {
                                            Icon(
                                                Icons.Default.PlayArrow,
                                                contentDescription = "Putar Juz ${juz.juzNumber}",
                                                tint = palette.accentColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (quranBookmarks.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            SahlimEmptyState(
                                title = "Belum Ada Bookmark Ayat",
                                subtitle = "Ketuk ikon bookmark saat membaca surah untuk menyimpan ayat favorit atau renungan harian Anda."
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(quranBookmarks, key = { it.id }) { bm ->
                                val parts = bm.refId.split(":")
                                val sNum = parts.getOrNull(0)?.toIntOrNull() ?: 1
                                val aNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
                                SahlimGlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 18.dp,
                                    accentBorder = palette.accentColor.copy(alpha = 0.5f),
                                    onClick = { onOpenSurah(sNum, aNum) }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(bm.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        ArabicText(text = bm.arabicText, fontSize = 20.sp, modifier = Modifier.fillMaxWidth())
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(bm.translation, style = MaterialTheme.typography.bodySmall)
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
