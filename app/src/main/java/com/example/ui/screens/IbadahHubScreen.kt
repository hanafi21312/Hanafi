package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.navigation.SahlimRoutes
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.SahlimGlassCard
import com.example.ui.theme.SahlimReveal

private data class IbadahMenuCard(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val route: String
)

@Composable
fun IbadahHubScreen(
    todayStreakCount: Int,
    onNavigate: (String) -> Unit
) {
    val palette = LocalSahlimThemePalette.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    val menus = listOf(
        IbadahMenuCard("Streak Salat", "Hari ini: $todayStreakCount/5 salat • Statistik & kalender", Icons.Default.LocalFireDepartment, FlameOrange, SahlimRoutes.STREAK_DETAIL),
        IbadahMenuCard("Pusat Tema SAHLIM", "13 tema premium & pembuat tema kustom", Icons.Default.Palette, palette.accentColor, SahlimRoutes.THEME_STORE),
        IbadahMenuCard("Jadwal Salat Otomatis", "Subuh, Zuhur, Asar, Magrib, Isya, Imsak & bulanan", Icons.Default.AccessTime, secondaryColor, SahlimRoutes.PRAYER_TIMES),
        IbadahMenuCard("Kompas Kiblat Digital", "Sensor kompas langsung, derajat & peta arah Ka'bah", Icons.Default.Explore, palette.accentColor, SahlimRoutes.QIBLA),
        IbadahMenuCard("Panduan Salat Lengkap", "Wudu, syarat, rukun, gerakan, bacaan & audio", Icons.Default.Mosque, primaryColor, SahlimRoutes.PRAYER_GUIDE),
        IbadahMenuCard("Doa & Zikir Lengkap", "17+ kategori doa harian, pagi-petang & audio", Icons.Default.Favorite, EmeraldSuccess, SahlimRoutes.DUAS),
        IbadahMenuCard("Tasbih Digital", "Penghitung zikir interaktif, getar, suara & riwayat", Icons.Default.TrackChanges, FlameOrange, SahlimRoutes.TASBIH),
        IbadahMenuCard("Perpustakaan Hadis", "Sahih Bukhari, Muslim, Abu Dawud, Tirmidzi, Nasa'i, Ibnu Majah", Icons.AutoMirrored.Filled.MenuBook, primaryColor, SahlimRoutes.HADITH),
        IbadahMenuCard("Ibadah Sunah", "Duha, Tahajud, Witir, Rawatib, Tarawih & Puasa Sunah", Icons.Default.AutoAwesome, EmeraldSuccess, SahlimRoutes.SUNNAH),
        IbadahMenuCard("Tracker Ibadah", "Catat tilawah, zikir, sedekah, puasa & target pribadi", Icons.Default.VolunteerActivism, secondaryColor, SahlimRoutes.TRACKER),
        IbadahMenuCard("Kalender Islam", "Kalender Hijriah & Masehi, Ramadan & hari penting", Icons.Default.CalendarMonth, palette.accentColor, SahlimRoutes.CALENDAR),
        IbadahMenuCard("Kalkulator Zakat", "Zakat fitrah, mal, emas/perak, perdagangan & penghasilan", Icons.Default.Calculate, palette.accentColor, SahlimRoutes.ZAKAT),
        IbadahMenuCard("Kisah Nabi & Sejarah", "25 Nabi, Sirah Nabawiyah, Sahabat & Ulama", Icons.Default.HistoryEdu, primaryColor, SahlimRoutes.STORIES),
        IbadahMenuCard("Pusat Edukasi Islam", "Akidah, Fikih, Tajwid, Makhraj & Muamalah bertingkat", Icons.Default.School, EmeraldSuccess, SahlimRoutes.EDUCATION),
        IbadahMenuCard("Artikel & Berita Islam", "Wawasan keislaman, fikih sehari-hari & informasi umat", Icons.Default.Newspaper, secondaryColor, SahlimRoutes.ARTICLES)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SahlimReveal(delayMillis = 0) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .shadow(8.dp, RoundedCornerShape(24.dp))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_islamic_night_sky_1796906490684),
                            contentDescription = "Ilustrasi Masjid Tepi Laut & Bulan Sabit",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(palette.heroGradientStart.copy(alpha = 0.52f), palette.heroGradientMid.copy(alpha = 0.88f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                "Pusat Ibadah & Edukasi SAHLIM",
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.accentColor,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Seluruh fitur ibadah harian, pembelajaran Islam, kitab hadis, kalender Hijriah, dan kalkulator zakat dalam satu tempat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.heroOnSurface.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }
        }

        itemsIndexed(menus) { index, item ->
            SahlimReveal(delayMillis = (index.coerceAtMost(5) * 35)) {
                SahlimGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    accentBorder = item.tint.copy(alpha = 0.4f),
                    onClick = { onNavigate(item.route) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(item.tint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = item.tint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
