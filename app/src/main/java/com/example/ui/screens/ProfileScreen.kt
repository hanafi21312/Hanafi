package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.local.AppPreferencesState
import com.example.data.local.BookmarkEntity
import com.example.data.local.UserEntity
import com.example.data.repository.PrayerStreakStats
import com.example.ui.navigation.SahlimRoutes
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.IslamicOrnamentCard
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.SahlimGlassCard
import com.example.ui.theme.SahlimThemeCatalog
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    user: UserEntity,
    prefs: AppPreferencesState,
    streakStats: PrayerStreakStats,
    bookmarks: List<BookmarkEntity>,
    onUpdateDisplayName: (String) -> Unit,
    onUpdateAvatarUri: (String?) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onToggleNotif: (String, Boolean) -> Unit,
    onTestNotif: () -> Unit,
    onExportBackupJson: suspend () -> String,
    onImportBackupJson: suspend (String) -> Result<String>,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalSahlimThemePalette.current
    var showEditNameDialog by remember { mutableStateOf(false) }
    var backupStatus by remember { mutableStateOf<String?>(null) }

    // Zero-permission Photo Picker per Google Play Policy
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onUpdateAvatarUri(uri.toString())
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onTestNotif()
    }

    val exportDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onExportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray())
                }
                backupStatus = "Cadangan data berhasil diekspor."
            }
        }
    }

    val importDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                }.getOrDefault("")
                if (raw.isBlank()) {
                    backupStatus = "File cadangan kosong atau tidak dapat dibaca."
                } else {
                    onImportBackupJson(raw)
                        .onSuccess { msg -> backupStatus = msg }
                        .onFailure { err -> backupStatus = err.localizedMessage ?: "Gagal mengimpor cadangan." }
                }
            }
        }
    }

    val activeThemePreset = remember(prefs.activeThemeId, prefs.parsedCustomTheme) {
        if (prefs.activeThemeId == SahlimThemeCatalog.CUSTOM_ID && prefs.parsedCustomTheme != null) {
            SahlimThemeCatalog.buildCustomPreset(prefs.parsedCustomTheme!!)
        } else {
            SahlimThemeCatalog.presetById(prefs.activeThemeId)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // User Profile Header
        item {
            IslamicOrnamentCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(palette.heroOnSurface.copy(alpha = 0.2f))
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!user.avatarUri.isNullOrBlank()) {
                            AsyncImage(
                                model = user.avatarUri,
                                contentDescription = "Foto Profil",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Pilih Foto Profil",
                                tint = palette.heroOnSurface,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.displayName, style = MaterialTheme.typography.titleLarge, color = palette.heroOnSurface, fontWeight = FontWeight.Bold)
                        Text("@${user.username}", style = MaterialTheme.typography.bodySmall, color = palette.heroSubAccent)
                        Text(
                            text = "Akumulasi Salat: ${streakStats.totalAccumulatedPrayers} • Lokasi: ${prefs.locationCity}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentColor
                        )
                    }
                    IconButton(onClick = { showEditNameDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Ubah Nama", tint = palette.heroOnSurface)
                    }
                }
            }
        }

        // Pusat Tema (Theme Store)
        item {
            SahlimGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_theme_store_button"),
                cornerRadius = 18.dp,
                accentBorder = palette.accentColor.copy(alpha = 0.65f),
                onClick = { onNavigate(SahlimRoutes.THEME_STORE) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(palette.accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Palette,
                                contentDescription = "Pusat Tema",
                                tint = palette.accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Pusat Tema (Theme Store)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Tema Aktif: ${activeThemePreset.name} • 13 Tema & Kustom",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                activeThemePreset.previewSwatches.forEach { sw ->
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(sw)
                                            .border(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                                    )
                                }
                            }
                        }
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Buka Pusat Tema",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Theme Mode (Light / Dark / System)
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tampilan Mode Terang & Gelap", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            AppThemeMode.SYSTEM to "Sistem",
                            AppThemeMode.LIGHT to "Terang",
                            AppThemeMode.DARK to "Gelap"
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        // Location & Language Settings
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pengaturan Lokasi & Bahasa", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Bahasa Aplikasi: Bahasa Indonesia", style = MaterialTheme.typography.bodySmall)
                    Text("Kota Jadwal Salat & Kiblat: ${prefs.locationCity}", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { onNavigate(SahlimRoutes.PRAYER_TIMES) }) {
                        Text("Ubah Lokasi & Metode Perhitungan")
                    }
                }
            }
        }

        // 8 Individual Notification Switches
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pengaturan Notifikasi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onTestNotif()
                            }
                        }) {
                            Text("Uji Notif")
                        }
                    }

                    val notifItems = listOf(
                        Triple("prayer", "Pengingat Waktu Salat", prefs.notifPrayer),
                        Triple("adhan", "Pengingat Menjelang Azan", prefs.notifAdhanReminder),
                        Triple("quran", "Pengingat Membaca Al-Qur'an", prefs.notifQuran),
                        Triple("dhikr", "Pengingat Zikir Pagi & Petang", prefs.notifDhikr),
                        Triple("sunnah_fast", "Pengingat Puasa Sunah", prefs.notifSunnahFast),
                        Triple("daily_hadith", "Hadis Harian", prefs.notifDailyHadith),
                        Triple("daily_ayah", "Ayat Harian", prefs.notifDailyAyah),
                        Triple("worship_target", "Pengingat Target Ibadah", prefs.notifWorshipTarget)
                    )
                    notifItems.forEach { (key, label, checked) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = checked, onCheckedChange = { onToggleNotif(key, it) })
                        }
                    }
                }
            }
        }

        // Bookmarks & Backup
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = palette.accentColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Bookmark Tersimpan (${bookmarks.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    if (bookmarks.isEmpty()) {
                        Text("Belum ada bookmark ayat, hadis, atau doa.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        bookmarks.take(5).forEach { bm ->
                            Text("• [${bm.type}] ${bm.title}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    OutlinedButton(
                        onClick = { exportDocLauncher.launch("sahlim_backup_${user.username}.json") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ekspor Cadangan Data Akun (JSON)")
                    }
                    OutlinedButton(
                        onClick = { importDocLauncher.launch(arrayOf("application/json", "text/plain")) },
                        border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_backup_button")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Impor & Pulihkan Tema/Data (JSON)")
                    }
                    if (!backupStatus.isNullOrBlank()) {
                        Text(backupStatus!!, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Logout
        item {
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonError),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keluar dari Akun", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showEditNameDialog) {
        var newName by remember { mutableStateOf(user.displayName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Ubah Nama Tampilan") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nama Lengkap") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateDisplayName(newName)
                    showEditNameDialog = false
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showEditNameDialog = false }) { Text("Batal") } }
        )
    }
}
