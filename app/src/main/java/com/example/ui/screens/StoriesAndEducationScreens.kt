package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.ArticlesData
import com.example.data.content.EducationAndSunnahData
import com.example.data.content.IslamicArticle
import com.example.data.content.IslamicStoryItem
import com.example.data.content.StoriesAndHistoryData
import com.example.domain.CalendarDayCell
import com.example.domain.HijriCalendarHelper
import com.example.ui.theme.ArabicText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.SahlimGlassCard
import com.example.ui.theme.sahlimTactileCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoriesScreen(onBack: () -> Unit) {
    var selectedCategory by remember { mutableStateOf("Semua") }
    var selectedStory by remember { mutableStateOf<IslamicStoryItem?>(null) }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "Semua") StoriesAndHistoryData.allStories
        else StoriesAndHistoryData.allStories.filter { it.category == selectedCategory }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kisah Nabi & Sejarah Islam") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(StoriesAndHistoryData.categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { story ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStory = story },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "${story.category} • ${story.eraOrSubtitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(story.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(story.summary, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Referensi: ${story.reference}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    selectedStory?.let { st ->
        AlertDialog(
            onDismissRequest = { selectedStory = null },
            title = { Text(st.title) },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Text(st.fullStory, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Hikmah & Pelajaran:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    items(st.lessons) { lesson ->
                        Text("• $lesson", style = MaterialTheme.typography.bodySmall)
                    }
                    item {
                        Text("Sumber Referensi: ${st.reference}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedStory = null }) { Text("Tutup") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicCalendarScreen(onBack: () -> Unit) {
    val palette = LocalSahlimThemePalette.current
    val today = remember { Calendar.getInstance() }
    var currentYear by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH) + 1) }
    var selectedCell by remember { mutableStateOf<CalendarDayCell?>(null) }

    val gridCells = remember(currentYear, currentMonth) {
        HijriCalendarHelper.buildMonthGrid(currentYear, currentMonth)
    }
    val monthLabel = remember(currentYear, currentMonth) {
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, currentYear)
            set(Calendar.MONTH, currentMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(c.time)
    }
    val hijriToday = remember { HijriCalendarHelper.toHijri() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kalender Islam (Hijriah & Masehi)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                        .shadow(8.dp, RoundedCornerShape(22.dp))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_islamic_night_sky_1796906490684),
                            contentDescription = "Bulan Sabit & Langit Malam Kalender Hijriah",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(palette.heroGradientStart.copy(alpha = 0.90f), palette.heroGradientMid.copy(alpha = 0.62f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("Tanggal Hijriah Hari Ini", style = MaterialTheme.typography.labelLarge, color = palette.heroSubAccent)
                            Text(hijriToday.formatted, style = MaterialTheme.typography.headlineMedium, color = palette.accentColor, fontWeight = FontWeight.Bold)
                            Text(HijriCalendarHelper.formatGregorianIndonesian(), style = MaterialTheme.typography.bodyMedium, color = palette.heroOnSurface)
                        }
                    }
                }
            }

            item {
                SahlimGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                if (currentMonth == 1) {
                                    currentMonth = 12; currentYear -= 1
                                } else currentMonth -= 1
                            }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Bulan Sebelumnya")
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(monthLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                val firstHijri = gridCells.firstOrNull()?.hijri
                                val lastHijri = gridCells.lastOrNull()?.hijri
                                if (firstHijri != null && lastHijri != null) {
                                    Text(
                                        text = if (firstHijri.monthName == lastHijri.monthName) {
                                            "${firstHijri.monthName} ${firstHijri.year} H"
                                        } else {
                                            "${firstHijri.monthName} – ${lastHijri.monthName} ${lastHijri.year} H"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            IconButton(onClick = {
                                if (currentMonth == 12) {
                                    currentMonth = 1; currentYear += 1
                                } else currentMonth += 1
                            }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Bulan Berikutnya")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        AnimatedContent(
                            targetState = Pair(currentYear, currentMonth),
                            transitionSpec = {
                                val forward = (targetState.first * 12 + targetState.second) >= (initialState.first * 12 + initialState.second)
                                (slideInHorizontally(tween(240)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(220))) togetherWith
                                    (slideOutHorizontally(tween(180)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(180)))
                            },
                            label = "calendar_month_anim"
                        ) { _ ->
                            val weeks = gridCells.chunked(7)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                weeks.forEach { rowCells ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        rowCells.forEach { cell ->
                                            val bg = when {
                                                cell.isToday -> MaterialTheme.colorScheme.primaryContainer
                                                cell.holiday?.isMajorHoliday == true -> palette.accentColor.copy(alpha = 0.22f)
                                                cell.isAyyamulBidh -> EmeraldSuccess.copy(alpha = 0.16f)
                                                cell.isSeninKamis -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = bg,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .sahlimTactileCard(10.dp) { selectedCell = cell }
                                                    .border(
                                                        width = if (cell.isToday) 1.5.dp else 0.5.dp,
                                                        color = if (cell.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                                        shape = RoundedCornerShape(10.dp)
                                                    )
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(vertical = 6.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text("${cell.gregorianDay}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                    Text("${cell.hijri.day}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.secondary)
                                                }
                                            }
                                        }
                                        repeat(7 - rowCells.size) { Spacer(modifier = Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Keterangan: Hijau = Ayyamul Bidh • Biru = Senin-Kamis • Emas = Hari Besar Islam",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text("Hari Penting & Bulan Mulia Islam", style = MaterialTheme.typography.titleMedium)
            }
            items(HijriCalendarHelper.importantHolidays) { hol ->
                val mName = HijriCalendarHelper.hijriMonthNames.getOrElse(hol.hijriMonth - 1) { "" }
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${hol.hijriDay} $mName",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text(hol.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(hol.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    selectedCell?.let { cell ->
        AlertDialog(
            onDismissRequest = { selectedCell = null },
            title = { Text("${cell.gregorianDay}/${cell.gregorianMonth}/${cell.gregorianYear}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tanggal Hijriah: ${cell.hijri.formatted}", fontWeight = FontWeight.Bold)
                    if (cell.holiday != null) Text("Peristiwa: ${cell.holiday.title} — ${cell.holiday.description}")
                    if (cell.isAyyamulBidh) Text("• Dianjurkan Puasa Sunah Ayyamul Bidh (13, 14, 15 Hijriah).")
                    if (cell.isSeninKamis) Text("• Dianjurkan Puasa Sunah Senin / Kamis.")
                }
            },
            confirmButton = { TextButton(onClick = { selectedCell = null }) { Text("Tutup") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationScreen(onBack: () -> Unit) {
    var selectedLevel by remember { mutableStateOf("Semua") }
    val filtered = remember(selectedLevel) {
        if (selectedLevel == "Semua") EducationAndSunnahData.educationLessons
        else EducationAndSunnahData.educationLessons.filter { it.level == selectedLevel }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pusat Edukasi Islam") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(EducationAndSunnahData.educationLevels) { lvl ->
                    FilterChip(
                        selected = selectedLevel == lvl,
                        onClick = { selectedLevel = lvl },
                        label = { Text(lvl) }
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { lesson ->
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(lesson.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = lesson.level,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(lesson.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(lesson.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(lesson.content, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Rujukan: ${lesson.reference}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SunnahWorshipScreen(onBack: () -> Unit) {
    var filterType by remember { mutableStateOf("Semua") }
    val filtered = remember(filterType) {
        if (filterType == "Semua") EducationAndSunnahData.sunnahGuides
        else EducationAndSunnahData.sunnahGuides.filter { it.type == filterType }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panduan Ibadah Sunah") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Semua", "Salat Sunah", "Puasa Sunah").forEach { t ->
                    FilterChip(selected = filterType == t, onClick = { filterType = t }, label = { Text(t) })
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { guide ->
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(guide.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Text(guide.ruling, style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(guide.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Waktu: ${guide.timing}", style = MaterialTheme.typography.bodySmall)
                            Text("Jumlah: ${guide.rakaatOrDuration}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Niat:", style = MaterialTheme.typography.labelLarge)
                            ArabicText(text = guide.niatArabic, fontSize = 21.sp, modifier = Modifier.fillMaxWidth())
                            Text(guide.niatLatin, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic)
                            Text("\"${guide.niatMeaning}\"", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Tata Cara:", style = MaterialTheme.typography.labelLarge)
                            guide.steps.forEachIndexed { idx, s ->
                                Text("${idx + 1}. $s", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Dalil: ${guide.reference}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticlesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("Semua") }
    var selectedArticle by remember { mutableStateOf<IslamicArticle?>(null) }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "Semua") ArticlesData.allArticles
        else ArticlesData.allArticles.filter { it.category == selectedCategory }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Artikel & Berita Islam") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ArticlesData.categories) { cat ->
                    FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { art ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedArticle = art },
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("${art.category} • ${art.publishedDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(art.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(art.summary, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Sumber: ${art.source}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                TextButton(onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(art.url)))
                                    }
                                }) {
                                    Text("Tautan")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Buka Tautan", modifier = Modifier.height(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedArticle?.let { art ->
        AlertDialog(
            onDismissRequest = { selectedArticle = null },
            title = { Text(art.title) },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Text("${art.source} • ${art.publishedDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(art.body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(art.url)))
                    }
                }) { Text("Buka Sumber") }
            },
            dismissButton = {
                TextButton(onClick = { selectedArticle = null }) { Text("Tutup") }
            }
        )
    }
}
