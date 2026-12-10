package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.AppPreferencesState
import com.example.domain.AsarMadhhab
import com.example.domain.DailyPrayerSchedule
import com.example.domain.PrayerCalcMethod
import com.example.domain.PrayerTimeCalculator
import com.example.ui.NextPrayerCountdown
import com.example.ui.theme.IslamicOrnamentCard
import com.example.ui.theme.LocalSahlimThemePalette
import com.google.android.gms.location.LocationServices
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    prefs: AppPreferencesState,
    schedule: DailyPrayerSchedule,
    countdown: NextPrayerCountdown,
    onUpdateGpsLocation: (Double, Double) -> Unit,
    onSetManualLocation: (String, Double, Double, Double, Boolean) -> Unit,
    onSetMethodAndMadhhab: (PrayerCalcMethod, AsarMadhhab) -> Unit,
    onToggleNotif: (String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalSahlimThemePalette.current
    var showCityDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }
    var locationStatus by remember { mutableStateOf<String?>(null) }

    @SuppressLint("MissingPermission")
    fun fetchDeviceLocation() {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                onUpdateGpsLocation(loc.latitude, loc.longitude)
                locationStatus = "Lokasi GPS terdeteksi."
            } else {
                locationStatus = "Sinyal lokasi belum tersedia, pilih kota secara manual."
            }
        }.addOnFailureListener {
            locationStatus = "Gagal membaca GPS. Gunakan input kota manual."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchDeviceLocation()
        } else {
            locationStatus = "Izin lokasi ditolak. Anda tetap dapat memilih kota secara manual."
        }
    }

    val cal = Calendar.getInstance()
    val monthlySchedules = remember(
        prefs.latitude,
        prefs.longitude,
        prefs.timezoneHours,
        prefs.useManualTimezone,
        prefs.calcMethod,
        prefs.asarMadhhab
    ) {
        val tz = if (prefs.useManualTimezone) prefs.timezoneHours else PrayerTimeCalculator.defaultTimezoneOffsetHours()
        PrayerTimeCalculator.calculateMonthly(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            prefs.latitude,
            prefs.longitude,
            tz,
            prefs.calcMethod,
            prefs.asarMadhhab
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jadwal Salat Otomatis") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { showMethodDialog = true }) {
                        Icon(Icons.Default.Tune, contentDescription = "Metode Perhitungan")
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                IslamicOrnamentCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Salat Berikutnya: ${countdown.nextPrayer.label} (${countdown.timeFormatted})",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.heroSubAccent
                        )
                        Text(
                            text = countdown.countdownText,
                            style = MaterialTheme.typography.displayLarge,
                            color = palette.heroOnSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${prefs.locationCity} • ${prefs.calcMethod.displayName} • ${prefs.asarMadhhab.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.accentColor
                        )
                    }
                }
            }

            // Location Controls
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) fetchDeviceLocation()
                            else permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_detect_gps")
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Deteksi GPS")
                    }
                    OutlinedButton(
                        onClick = { showCityDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_manual_location")
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pilih Kota")
                    }
                }
                if (!locationStatus.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(locationStatus!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            // Today's 7 timings
            item {
                val rows = listOf(
                    "Imsak" to schedule.formatTime(schedule.imsakMinutes),
                    "Subuh" to schedule.formatTime(schedule.subuhMinutes),
                    "Terbit Matahari" to schedule.formatTime(schedule.terbitMinutes),
                    "Zuhur" to schedule.formatTime(schedule.zuhurMinutes),
                    "Asar" to schedule.formatTime(schedule.asarMinutes),
                    "Magrib" to schedule.formatTime(schedule.magribMinutes),
                    "Isya" to schedule.formatTime(schedule.isyaMinutes)
                )
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Jadwal Hari Ini (${schedule.dateLabel})", style = MaterialTheme.typography.titleMedium)
                        rows.forEach { (name, time) ->
                            val isNext = name == countdown.nextPrayer.label
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = time,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNext) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Notification switches
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Notifications, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Notifikasi Waktu Salat")
                            }
                            Switch(
                                checked = prefs.notifPrayer,
                                onCheckedChange = { onToggleNotif("prayer", it) }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Pengingat Menjelang Azan", modifier = Modifier.padding(start = 32.dp))
                            Switch(
                                checked = prefs.notifAdhanReminder,
                                onCheckedChange = { onToggleNotif("adhan", it) }
                            )
                        }
                    }
                }
            }

            // Monthly Schedule Table
            item {
                Text("Kalender Jadwal Salat Bulanan", style = MaterialTheme.typography.titleMedium)
            }
            items(monthlySchedules) { daySched ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(daySched.dateLabel.substring(0, 5), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text("S:${daySched.formatTime(daySched.subuhMinutes)}", style = MaterialTheme.typography.labelSmall)
                        Text("Z:${daySched.formatTime(daySched.zuhurMinutes)}", style = MaterialTheme.typography.labelSmall)
                        Text("A:${daySched.formatTime(daySched.asarMinutes)}", style = MaterialTheme.typography.labelSmall)
                        Text("M:${daySched.formatTime(daySched.magribMinutes)}", style = MaterialTheme.typography.labelSmall)
                        Text("I:${daySched.formatTime(daySched.isyaMinutes)}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }

    if (showCityDialog) {
        var customCity by remember { mutableStateOf(prefs.locationCity) }
        var customTz by remember { mutableStateOf(prefs.timezoneHours.toString()) }
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("Pilih Lokasi & Zona Waktu") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    item {
                        OutlinedTextField(
                            value = customTz,
                            onValueChange = { customTz = it },
                            label = { Text("Penyesuaian Zona Waktu (UTC+ jam, mis. 7 / 8 / 9)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Kota Populer:", style = MaterialTheme.typography.labelLarge)
                    }
                    items(PrayerTimeCalculator.presetCities) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val tzVal = customTz.toDoubleOrNull() ?: city.timezoneOffsetHours
                                    onSetManualLocation(city.name, city.latitude, city.longitude, tzVal, true)
                                    showCityDialog = false
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(city.name, fontWeight = FontWeight.Medium)
                            Text("UTC+${city.timezoneOffsetHours.toInt()}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val tzVal = customTz.toDoubleOrNull() ?: prefs.timezoneHours
                    onSetManualLocation(customCity, prefs.latitude, prefs.longitude, tzVal, true)
                    showCityDialog = false
                }) {
                    Text("Simpan Zona Waktu")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCityDialog = false }) { Text("Tutup") }
            }
        )
    }

    if (showMethodDialog) {
        var selectedMethod by remember { mutableStateOf(prefs.calcMethod) }
        var selectedMadhhab by remember { mutableStateOf(prefs.asarMadhhab) }
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            title = { Text("Metode Perhitungan & Mazhab") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    item { Text("Metode Perhitungan:", style = MaterialTheme.typography.titleSmall) }
                    items(PrayerCalcMethod.entries) { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedMethod = m },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedMethod == m, onClick = { selectedMethod = m })
                            Text(m.displayName, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Mazhab Waktu Asar:", style = MaterialTheme.typography.titleSmall)
                    }
                    items(AsarMadhhab.entries) { mz ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedMadhhab = mz },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedMadhhab == mz, onClick = { selectedMadhhab = mz })
                            Text(mz.displayName, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSetMethodAndMadhhab(selectedMethod, selectedMadhhab)
                    showMethodDialog = false
                }) { Text("Terapkan") }
            },
            dismissButton = {
                TextButton(onClick = { showMethodDialog = false }) { Text("Batal") }
            }
        )
    }
}
