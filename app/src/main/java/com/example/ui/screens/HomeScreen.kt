package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.IslamicArticle
import com.example.data.local.AppPreferencesState
import com.example.data.local.UserEntity
import com.example.data.local.WorshipLogEntity
import com.example.data.repository.PrayerStreakStats
import com.example.domain.DailyPrayerSchedule
import com.example.domain.HijriCalendarHelper
import com.example.domain.HijriDateInfo
import com.example.domain.PrayerName
import com.example.domain.QiblaCalculator
import com.example.ui.NextPrayerCountdown
import com.example.ui.navigation.SahlimRoutes
import com.example.ui.theme.ArabicText
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FlameAmber
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.IslamicOrnamentCard
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.RealisticPrayerFlame
import com.example.ui.theme.SahlimAmbientBackdrop
import com.example.ui.theme.SahlimGlassCard
import com.example.ui.theme.SahlimReveal
import com.example.ui.theme.StreakCelebrationParticles
import com.example.ui.theme.StreakCompleteBadge
import com.example.ui.theme.sahlimTactileCard
import kotlinx.coroutines.delay

private data class QuickMenuFeature(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val accent: Color
)

@Composable
fun HomeScreen(
    user: UserEntity,
    prefs: AppPreferencesState,
    hijriToday: HijriDateInfo,
    schedule: DailyPrayerSchedule,
    countdown: NextPrayerCountdown,
    streakStats: PrayerStreakStats,
    celebratedPrayer: PrayerName?,
    worshipLogs: List<WorshipLogEntity>,
    dailyAyah: Triple<String, String, String>,
    dailyHadithTitle: String,
    dailyHadithArabic: String,
    dailyHadithTranslation: String,
    dailyDuaTitle: String,
    dailyDuaArabic: String,
    dailyDuaTranslation: String,
    dailyDuaSource: String,
    articles: List<IslamicArticle>,
    onMarkPrayer: (PrayerName) -> Unit,
    onDismissCelebration: () -> Unit,
    onNavigate: (String) -> Unit
) {
    LaunchedEffect(celebratedPrayer) {
        if (celebratedPrayer != null) {
            delay(2300)
            onDismissCelebration()
        }
    }

    val reducedMotion = LocalReducedMotion.current
    val palette = LocalSahlimThemePalette.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    val heroGlowPhase = if (reducedMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "prayer_hero_glow")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glow_pos"
        )
        p
    }

    val qiblaBearing = QiblaCalculator.calculateQiblaBearing(prefs.latitude, prefs.longitude)
    val qiblaDistance = QiblaCalculator.calculateDistanceKm(prefs.latitude, prefs.longitude)

    val quickMenus = listOf(
        QuickMenuFeature("Pusat Tema", Icons.Default.Palette, SahlimRoutes.THEME_STORE, palette.accentColor),
        QuickMenuFeature("Jadwal Salat", Icons.Default.AccessTime, SahlimRoutes.PRAYER_TIMES, secondaryColor),
        QuickMenuFeature("Kompas Kiblat", Icons.Default.Explore, SahlimRoutes.QIBLA, palette.accentColor),
        QuickMenuFeature("Panduan Salat", Icons.Default.Mosque, SahlimRoutes.PRAYER_GUIDE, primaryColor),
        QuickMenuFeature("Doa & Zikir", Icons.Default.Favorite, SahlimRoutes.DUAS, EmeraldSuccess),
        QuickMenuFeature("Tasbih Digital", Icons.Default.TrackChanges, SahlimRoutes.TASBIH, FlameOrange),
        QuickMenuFeature("Hadis Lengkap", Icons.AutoMirrored.Filled.MenuBook, SahlimRoutes.HADITH, primaryColor),
        QuickMenuFeature("Kisah Nabi", Icons.Default.HistoryEdu, SahlimRoutes.STORIES, palette.accentColor),
        QuickMenuFeature("Kalender Islam", Icons.Default.CalendarMonth, SahlimRoutes.CALENDAR, secondaryColor),
        QuickMenuFeature("Edukasi Islam", Icons.Default.School, SahlimRoutes.EDUCATION, primaryColor),
        QuickMenuFeature("Ibadah Sunah", Icons.Default.AutoAwesome, SahlimRoutes.SUNNAH, EmeraldSuccess),
        QuickMenuFeature("Kalkulator Zakat", Icons.Default.Calculate, SahlimRoutes.ZAKAT, palette.accentColor),
        QuickMenuFeature("Tracker Ibadah", Icons.Default.VolunteerActivism, SahlimRoutes.TRACKER, FlameOrange),
        QuickMenuFeature("Artikel Islam", Icons.Default.Newspaper, SahlimRoutes.ARTICLES, primaryColor)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        SahlimAmbientBackdrop(modifier = Modifier.fillMaxSize())

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Greeting, Name, Dates & Quick Actions
            item {
                SahlimReveal(delayMillis = 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = HijriCalendarHelper.timeGreeting(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = user.displayName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${hijriToday.formatted} • ${HijriCalendarHelper.formatGregorianIndonesian()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                tonalElevation = 4.dp,
                                border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .sahlimTactileCard(cornerRadius = 24.dp) {
                                        onNavigate(SahlimRoutes.THEME_STORE)
                                    }
                                    .testTag("home_theme_store_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = "Pusat Tema",
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                tonalElevation = 4.dp,
                                border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .sahlimTactileCard(cornerRadius = 24.dp) {
                                        onNavigate(SahlimRoutes.GLOBAL_SEARCH)
                                    }
                                    .testTag("home_global_search_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Pencarian Global",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Hero Mosque Banner + Luminous Prayer Countdown + Today's Schedule
            item {
                SahlimReveal(delayMillis = 45) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 10.dp,
                                shape = RoundedCornerShape(26.dp),
                                ambientColor = palette.heroGradientStart.copy(alpha = 0.28f),
                                spotColor = palette.heroSubAccent.copy(alpha = 0.22f)
                            )
                            .sahlimTactileCard(cornerRadius = 26.dp) {
                                onNavigate(SahlimRoutes.PRAYER_TIMES)
                            },
                        shape = RoundedCornerShape(26.dp),
                        border = BorderStroke(
                            1.dp,
                            Brush.horizontalGradient(
                                colors = listOf(
                                    palette.accentColor.copy(alpha = 0.55f),
                                    palette.heroSubAccent.copy(alpha = 0.45f),
                                    palette.accentColor.copy(alpha = 0.3f)
                                )
                            )
                        )
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_mosque),
                                contentDescription = "Ilustrasi Masjid SAHLIM",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(242.dp),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                palette.heroGradientStart.copy(alpha = 0.64f),
                                                palette.heroGradientMid.copy(alpha = 0.90f)
                                            )
                                        )
                                    )
                            )
                            // Gentle drifting celestial light sheen across the prayer card
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val cx = size.width * (0.25f + 0.5f * heroGlowPhase)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            palette.heroSubAccent.copy(alpha = 0.16f),
                                            palette.accentColor.copy(alpha = 0.08f),
                                            Color.Transparent
                                        ),
                                        center = Offset(cx, size.height * 0.22f),
                                        radius = size.width * 0.58f
                                    ),
                                    radius = size.width * 0.58f,
                                    center = Offset(cx, size.height * 0.22f)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = palette.heroOnSurface.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(0.8.dp, palette.heroOnSurface.copy(alpha = 0.25f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = palette.accentColor,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = prefs.locationCity,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = palette.heroOnSurface
                                            )
                                        }
                                    }
                                    Surface(
                                        color = palette.heroSubAccent.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = prefs.calcMethod.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.heroSubAccent,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = "Menuju ${countdown.nextPrayer.label} (${countdown.timeFormatted})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.heroSubAccent
                                )
                                Text(
                                    text = countdown.countdownText,
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                                    color = palette.heroOnSurface,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Glassmorphic 6-time prayer strip
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.heroOnSurface.copy(alpha = 0.13f))
                                        .border(0.8.dp, palette.heroOnSurface.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val items = listOf(
                                        "Imsak" to schedule.formatTime(schedule.imsakMinutes),
                                        "Subuh" to schedule.formatTime(schedule.subuhMinutes),
                                        "Zuhur" to schedule.formatTime(schedule.zuhurMinutes),
                                        "Asar" to schedule.formatTime(schedule.asarMinutes),
                                        "Magrib" to schedule.formatTime(schedule.magribMinutes),
                                        "Isya" to schedule.formatTime(schedule.isyaMinutes)
                                    )
                                    items.forEach { (label, time) ->
                                        val isNext = label == countdown.nextPrayer.label
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isNext) palette.accentColor.copy(alpha = 0.20f) else Color.Transparent)
                                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isNext) palette.accentColor else palette.heroOnSurface.copy(alpha = 0.80f),
                                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                                            )
                                            Text(
                                                text = time,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isNext) palette.accentColor else palette.heroOnSurface,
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

            // 3. SISTEM STREAK SALAT — CENTERPIECE REALISTIC ANIMATION
            item {
                SahlimReveal(delayMillis = 90) {
                    PrayerStreakHeroCard(
                        stats = streakStats,
                        celebratedPrayer = celebratedPrayer,
                        onMarkPrayer = onMarkPrayer,
                        onOpenDetail = { onNavigate(SahlimRoutes.STREAK_DETAIL) }
                    )
                }
            }

            // 4. Qibla & Worship Reminders Row
            item {
                SahlimReveal(delayMillis = 120) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SahlimGlassCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 20.dp,
                            accentBorder = palette.accentColor,
                            onClick = { onNavigate(SahlimRoutes.QIBLA) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(palette.accentColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Explore,
                                            contentDescription = "Arah Kiblat",
                                            tint = palette.accentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Arah Kiblat", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "%.1f° %s".format(qiblaBearing, QiblaCalculator.compassDirectionLabel(qiblaBearing)),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "%.0f km ke Ka'bah".format(qiblaDistance),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        SahlimGlassCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 20.dp,
                            accentBorder = secondaryColor,
                            onClick = { onNavigate(SahlimRoutes.TRACKER) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(secondaryColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.NotificationsActive,
                                            contentDescription = "Statistik Ibadah",
                                            tint = secondaryColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Aktivitas Ibadah", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${worshipLogs.size} Catatan",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Tilawah, zikir & sedekah",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 5. Quick Access to All SAHLIM Features
            item {
                SahlimReveal(delayMillis = 150) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Akses Cepat Ekosistem SAHLIM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { onNavigate(SahlimRoutes.IBADAH) }) {
                                Text("Semua")
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(quickMenus) { item ->
                                SahlimGlassCard(
                                    modifier = Modifier.width(102.dp),
                                    cornerRadius = 18.dp,
                                    accentBorder = item.accent.copy(alpha = 0.45f),
                                    onClick = { onNavigate(item.route) }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        colors = listOf(
                                                            item.accent.copy(alpha = 0.22f),
                                                            item.accent.copy(alpha = 0.08f)
                                                        )
                                                    )
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = item.title,
                                                tint = item.accent,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Pengingat Ibadah Harian
            item {
                val todayCells = HijriCalendarHelper.buildMonthGrid(
                    java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
                    java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1
                )
                val todayCell = todayCells.firstOrNull { it.isToday }
                val reminderText = when {
                    todayCell?.holiday != null -> "${todayCell.holiday.title}: ${todayCell.holiday.description}"
                    todayCell?.isAyyamulBidh == true -> "Hari ini termasuk Puasa Sunah Ayyamul Bidh (${hijriToday.day} ${hijriToday.monthName})."
                    todayCell?.isSeninKamis == true -> "Hari ini dianjurkan Puasa Sunah Senin-Kamis dan memperbanyak istighfar."
                    else -> "Jaga salat tepat waktu, luangkan membaca Al-Qur'an minimal 1 halaman, dan berzikir pagi-petang."
                }
                SahlimReveal(delayMillis = 180) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(palette.accentColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Pengingat Ibadah Hari Ini",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = reminderText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // 7. Ayat Al-Qur'an Harian (with elegant transition)
            item {
                SahlimReveal(delayMillis = 210) {
                    IslamicOrnamentCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(22.dp))
                            .sahlimTactileCard(22.dp) { onNavigate(SahlimRoutes.QURAN) }
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Ayat Al-Qur'an Harian",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = palette.heroSubAccent.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = dailyAyah.third,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.heroSubAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            ArabicText(
                                text = dailyAyah.first,
                                fontSize = 24.sp,
                                color = palette.heroOnSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "\"${dailyAyah.second}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.heroOnSurface.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            // 8. Hadis Harian & Doa Harian
            item {
                SahlimGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    onClick = { onNavigate(SahlimRoutes.HADITH) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Hadis Harian", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(dailyHadithTitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ArabicText(
                            text = dailyHadithArabic,
                            fontSize = 20.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(dailyHadithTranslation, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                SahlimGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    accentBorder = EmeraldSuccess.copy(alpha = 0.45f),
                    onClick = { onNavigate(SahlimRoutes.DUAS) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Doa Harian: $dailyDuaTitle", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(dailyDuaSource, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        ArabicText(
                            text = dailyDuaArabic,
                            fontSize = 20.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(dailyDuaTranslation, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // 9. Artikel Islam
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Artikel & Kajian Islam", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { onNavigate(SahlimRoutes.ARTICLES) }) {
                        Text("Lihat Semua")
                    }
                }
            }

            items(articles.take(3)) { article ->
                SahlimGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    onClick = { onNavigate(SahlimRoutes.ARTICLES) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${article.category} • ${article.publishedDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(article.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = article.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PrayerStreakHeroCard(
    stats: PrayerStreakStats,
    celebratedPrayer: PrayerName?,
    onMarkPrayer: (PrayerName) -> Unit,
    onOpenDetail: () -> Unit
) {
    val palette = LocalSahlimThemePalette.current
    val nextUnmarked = PrayerName.entries.firstOrNull { it !in stats.completedToday }
    val animatedProgress by animateFloatAsState(
        targetValue = (stats.todayCount / 5f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "streak_progress_bar"
    )
    val flashBorderColor by animateColorAsState(
        targetValue = when {
            celebratedPrayer != null -> FlameAmber
            stats.todayCount == 5 -> EmeraldSuccess
            else -> palette.accentColor.copy(alpha = 0.55f)
        },
        animationSpec = tween(420),
        label = "streak_border_flash"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (celebratedPrayer != null) 10.dp else 4.dp),
        border = BorderStroke(if (celebratedPrayer != null) 2.dp else 1.5.dp, flashBorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle particle ember burst when user marks a prayer
            StreakCelebrationParticles(
                trigger = celebratedPrayer,
                modifier = Modifier.matchParentSize()
            )

            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            FlameAmber.copy(alpha = 0.24f),
                                            FlameOrange.copy(alpha = 0.08f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            RealisticPrayerFlame(
                                active = stats.todayCount > 0 || celebratedPrayer != null,
                                bursting = celebratedPrayer != null,
                                streakCount = stats.todayCount,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "STREAK SALAT HARI INI",
                                style = MaterialTheme.typography.labelMedium,
                                color = FlameOrange,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                AnimatedContent(
                                    targetState = stats.todayCount,
                                    transitionSpec = {
                                        (slideInVertically { -it } + fadeIn()) togetherWith
                                            (slideOutVertically { it } + fadeOut())
                                    },
                                    label = "streak_today_roll"
                                ) { count ->
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = "/5 SALAT",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Total Akumulasi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AnimatedContent(
                            targetState = stats.totalAccumulatedPrayers,
                            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                            label = "total_acc_anim"
                        ) { total ->
                            Text(
                                text = "$total salat",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (stats.todayCount == 5) EmeraldSuccess else FlameOrange,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                AnimatedVisibility(
                    visible = celebratedPrayer != null,
                    enter = scaleIn(spring()) + fadeIn() + expandVertically(),
                    exit = scaleOut() + fadeOut() + shrinkVertically()
                ) {
                    Surface(
                        color = FlameAmber.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, FlameAmber.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    ) {
                        Text(
                            text = "MasyaAllah! Salat ${celebratedPrayer?.label.orEmpty()} +1 Streak tercatat!",
                            style = MaterialTheme.typography.labelLarge,
                            color = FlameOrange,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                AnimatedVisibility(
                    visible = stats.todayCount == 5,
                    enter = fadeIn(tween(350)) + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    StreakCompleteBadge(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 5 Prayer Status Pills (tappable to mark individual prayer)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PrayerName.entries.forEach { prayer ->
                        val done = prayer in stats.completedToday
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (done) EmeraldSuccess.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (done) EmeraldSuccess else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 52.dp)
                                .sahlimTactileCard(14.dp) {
                                    if (!done) onMarkPrayer(prayer)
                                }
                                .testTag("streak_chip_${prayer.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = if (done) "${prayer.label} Selesai" else "${prayer.label} Belum",
                                    tint = if (done) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = prayer.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (done) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (done) "Selesai" else "Belum",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = if (done) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val motivation = when (stats.todayCount) {
                    0 -> "Awali hari dengan penuh keberkahan. Tandai salat pertama Anda hari ini."
                    in 1..4 -> "Langkah yang baik! Setiap satu salat yang ditandai menambah +1 streak Anda."
                    else -> "Alhamdulillah, 5/5 salat hari ini lengkap! Semoga Allah menerima amal ibadah Anda."
                }
                Text(
                    text = motivation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (nextUnmarked != null) {
                        Button(
                            onClick = { onMarkPrayer(nextUnmarked) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_saya_sudah_salat"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FlameOrange)
                        ) {
                            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Saya Sudah Salat (${nextUnmarked.label})",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenDetail,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("btn_streak_detail")
                    ) {
                        Text("Statistik")
                    }
                }
            }
        }
    }
}
