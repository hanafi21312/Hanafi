package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.DayPrayerBar
import com.example.data.repository.PrayerStreakStats
import com.example.domain.PrayerName
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.IslamicOrnamentCard
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.RealisticPrayerFlame
import com.example.ui.theme.SahlimGlassCard
import com.example.ui.theme.SahlimReveal
import com.example.ui.theme.StreakCompleteBadge
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreakDetailScreen(
    stats: PrayerStreakStats,
    onMarkPrayer: (PrayerName) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalSahlimThemePalette.current
    val timeFormatter = SimpleDateFormat("HH:mm", Locale("id", "ID"))
    val progress by animateFloatAsState(
        targetValue = (stats.todayCount / 5f).coerceIn(0f, 1f),
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "detail_progress"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Streak & Statistik Salat") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SahlimReveal(delayMillis = 0) {
                    IslamicOrnamentCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            RealisticPrayerFlame(
                                active = stats.todayCount > 0,
                                bursting = stats.todayCount == 5,
                                streakCount = stats.todayCount,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "STREAK HARI INI",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.accentColor
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                AnimatedContent(
                                    targetState = stats.todayCount,
                                    transitionSpec = {
                                        (slideInVertically { -it } + fadeIn()) togetherWith
                                            (slideOutVertically { it } + fadeOut())
                                    },
                                    label = "detail_count_roll"
                                ) { cnt ->
                                    Text(
                                        text = "$cnt",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = palette.heroOnSurface,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = "/5 SALAT",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = palette.heroOnSurface,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth(0.8f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (stats.todayCount == 5) EmeraldSuccess else palette.accentColor,
                                trackColor = palette.heroOnSurface.copy(alpha = 0.2f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Total akumulasi sepanjang waktu: ${stats.totalAccumulatedPrayers} salat",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.heroSubAccent
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Aturan: 1 salat wajib selesai ditandai = +1 streak (maksimal 5/hari).",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.heroOnSurface.copy(alpha = 0.78f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(visible = stats.todayCount == 5) {
                    StreakCompleteBadge(modifier = Modifier.fillMaxWidth())
                }
            }

            // Individual 5 Prayer Cards with Timestamp & Action
            item {
                Text("Status Salat Hari Ini (${stats.todayDateIso})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrayerName.entries.forEach { prayer ->
                        val isDone = prayer in stats.completedToday
                        val completedTime = stats.completedTimestampsToday[prayer]
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isDone) EmeraldSuccess.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDone) EmeraldSuccess.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (isDone) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = if (isDone) "${prayer.label}: Selesai" else "${prayer.label}: Belum ditandai",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (isDone && completedTime != null) {
                                            Text(
                                                text = "Ditandai pukul ${timeFormatter.format(Date(completedTime))}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = EmeraldSuccess
                                            )
                                        }
                                    }
                                }
                                if (!isDone) {
                                    Button(
                                        onClick = { onMarkPrayer(prayer) },
                                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("Saya Sudah Salat", style = MaterialTheme.typography.labelMedium)
                                    }
                                } else {
                                    Icon(
                                        Icons.Default.LocalFireDepartment,
                                        contentDescription = "Streak",
                                        tint = FlameOrange
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Weekly Bar Chart
            item {
                SahlimGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Grafik Perkembangan Mingguan (7 Hari)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(14.dp))
                        WeeklyPrayerChart(bars = stats.last7Days)
                    }
                }
            }

            // Monthly & Yearly Summaries
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SahlimGlassCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 18.dp,
                        accentBorder = MaterialTheme.colorScheme.secondary
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Bulan Ini", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "${stats.monthlyCompletedCount} / ${stats.monthlyPossibleCount}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text("salat tercatat", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    SahlimGlassCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 18.dp,
                        accentBorder = palette.accentColor
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Tahun Ini", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "${stats.yearlyCompletedCount}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text("total salat", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Monthly Calendar Grid with Streak Indicators
            item {
                MonthlyStreakCalendar(completedDatesMap = stats.completedDatesMap)
            }
        }
    }
}

@Composable
private fun WeeklyPrayerChart(bars: List<DayPrayerBar>) {
    val barColor = FlameOrange
    val fullColor = EmeraldSuccess
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    var reveal by remember { mutableStateOf(false) }
    LaunchedEffect(bars) { reveal = true }
    val heightFactor by animateFloatAsState(
        targetValue = if (reveal) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "chart_grow"
    )

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
        ) {
            if (bars.isEmpty()) return@Canvas
            val slotWidth = size.width / bars.size
            val barWidth = slotWidth * 0.48f
            bars.forEachIndexed { idx, bar ->
                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                val ratio = ((bar.count / 5f).coerceIn(0f, 1f)) * heightFactor
                val h = size.height * ratio
                if (h > 0f) {
                    drawRoundRect(
                        color = if (bar.count == 5) fullColor else barColor,
                        topLeft = Offset(x, size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            bars.forEach { bar ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${bar.count}/5",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = bar.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyStreakCalendar(completedDatesMap: Map<String, Int>) {
    val cal = Calendar.getInstance()
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val monthTitle = SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(cal.time)

    SahlimGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Kalender Riwayat Salat — $monthTitle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            val weeks = (1..daysInMonth).chunked(7)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                weeks.forEach { weekDays ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weekDays.forEach { day ->
                            val iso = "%04d-%02d-%02d".format(year, month, day)
                            val count = completedDatesMap[iso] ?: 0
                            val bg = when {
                                count == 5 -> EmeraldSuccess.copy(alpha = 0.22f)
                                count > 0 -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.dp,
                                        if (count == 5) EmeraldSuccess else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                        RoundedCornerShape(10.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("$day", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (count > 0) "$count/5" else "·",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = if (count == 5) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        repeat(7 - weekDays.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
