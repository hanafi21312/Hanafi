package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.WorshipLogEntity
import com.example.data.local.WorshipTargetEntity
import com.example.data.repository.WorshipCategory
import com.example.domain.ZakatCalculator
import com.example.ui.GlobalSearchResult
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IslamicOrnamentCard
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.SahlimEmptyState
import com.example.ui.theme.SahlimGlassCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZakatCalculatorScreen(onBack: () -> Unit) {
    val palette = LocalSahlimThemePalette.current
    val types = listOf("Penghasilan", "Fitrah", "Mal / Tabungan", "Emas & Perak", "Perdagangan", "Penerima (8 Asnaf)")
    var selectedType by remember { mutableStateOf("Penghasilan") }

    var goldPriceStr by remember { mutableStateOf(ZakatCalculator.DEFAULT_GOLD_PRICE_PER_GRAM.toLong().toString()) }
    var silverPriceStr by remember { mutableStateOf(ZakatCalculator.DEFAULT_SILVER_PRICE_PER_GRAM.toLong().toString()) }
    var ricePriceStr by remember { mutableStateOf(ZakatCalculator.DEFAULT_RICE_PRICE_PER_KG.toLong().toString()) }

    var inputA by remember { mutableStateOf("10000000") }
    var inputB by remember { mutableStateOf("0") }
    var inputC by remember { mutableStateOf("0") }
    var haulMet by remember { mutableStateOf(true) }
    var annualMode by remember { mutableStateOf(false) }

    val goldPrice = goldPriceStr.toDoubleOrNull() ?: ZakatCalculator.DEFAULT_GOLD_PRICE_PER_GRAM
    val silverPrice = silverPriceStr.toDoubleOrNull() ?: ZakatCalculator.DEFAULT_SILVER_PRICE_PER_GRAM
    val ricePrice = ricePriceStr.toDoubleOrNull() ?: ZakatCalculator.DEFAULT_RICE_PRICE_PER_KG
    val valA = inputA.toDoubleOrNull() ?: 0.0
    val valB = inputB.toDoubleOrNull() ?: 0.0
    val valC = inputC.toDoubleOrNull() ?: 0.0

    val result = remember(selectedType, valA, valB, valC, goldPrice, silverPrice, ricePrice, haulMet, annualMode) {
        when (selectedType) {
            "Fitrah" -> ZakatCalculator.calculateZakatFitrah(valA.toInt().coerceAtLeast(1), ricePrice)
            "Penghasilan" -> ZakatCalculator.calculateZakatPenghasilan(valA, valB, valC, goldPrice, annualMode)
            "Mal / Tabungan" -> ZakatCalculator.calculateZakatMal(valA, valB, goldPrice, haulMet)
            "Emas & Perak" -> ZakatCalculator.calculateZakatEmasPerak(valA, valB, goldPrice, silverPrice, haulMet)
            "Perdagangan" -> ZakatCalculator.calculateZakatPerdagangan(valA, valB, valC, goldPrice, haulMet)
            else -> null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kalkulator Zakat (Standar BAZNAS)") },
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
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(types) { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = {
                                selectedType = t
                                when (t) {
                                    "Fitrah" -> { inputA = "1"; inputB = "0"; inputC = "0" }
                                    "Emas & Perak" -> { inputA = "85"; inputB = "0"; inputC = "0" }
                                    else -> { inputA = "10000000"; inputB = "0"; inputC = "0" }
                                }
                            },
                            label = { Text(t) }
                        )
                    }
                }
            }

            if (selectedType != "Penerima (8 Asnaf)") {
                item {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Parameter Harga Acuan Nisab (Dapat Diperbarui)", style = MaterialTheme.typography.titleSmall)
                            if (selectedType == "Fitrah") {
                                OutlinedTextField(
                                    value = ricePriceStr,
                                    onValueChange = { ricePriceStr = it },
                                    label = { Text("Harga Beras per Kg (Rp)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                OutlinedTextField(
                                    value = goldPriceStr,
                                    onValueChange = { goldPriceStr = it },
                                    label = { Text("Harga Emas per Gram (Rp)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (selectedType == "Emas & Perak") {
                                OutlinedTextField(
                                    value = silverPriceStr,
                                    onValueChange = { silverPriceStr = it },
                                    label = { Text("Harga Perak per Gram (Rp)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                item {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val labelA = when (selectedType) {
                                "Fitrah" -> "Jumlah Jiwa"
                                "Penghasilan" -> "Penghasilan Pokok per Bulan (Rp)"
                                "Mal / Tabungan" -> "Total Tabungan, Deposito & Aset Investasi (Rp)"
                                "Emas & Perak" -> "Berat Emas Dimiliki (gram)"
                                else -> "Modal Berputar + Stok Barang Dagangan (Rp)"
                            }
                            OutlinedTextField(
                                value = inputA,
                                onValueChange = { inputA = it },
                                label = { Text(labelA) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (selectedType != "Fitrah") {
                                val labelB = when (selectedType) {
                                    "Penghasilan" -> "Pendapatan Tambahan / Bonus per Bulan (Rp)"
                                    "Mal / Tabungan" -> "Utang Jatuh Tempo (Rp)"
                                    "Emas & Perak" -> "Berat Perak Dimiliki (gram)"
                                    else -> "Piutang Lancar (Rp)"
                                }
                                OutlinedTextField(
                                    value = inputB,
                                    onValueChange = { inputB = it },
                                    label = { Text(labelB) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (selectedType == "Penghasilan" || selectedType == "Perdagangan") {
                                val labelC = if (selectedType == "Penghasilan") {
                                    "Kebutuhan Pokok / Cicilan Utang Wajib per Bulan (Rp)"
                                } else {
                                    "Utang Usaha Jangka Pendek (Rp)"
                                }
                                OutlinedTextField(
                                    value = inputC,
                                    onValueChange = { inputC = it },
                                    label = { Text(labelC) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (selectedType == "Penghasilan") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Hitung Akumulasi Tahunan")
                                    Switch(checked = annualMode, onCheckedChange = { annualMode = it })
                                }
                            } else if (selectedType != "Fitrah") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Sudah Mencapai Haul (1 Tahun Hijriah)")
                                    Switch(checked = haulMet, onCheckedChange = { haulMet = it })
                                }
                            }
                        }
                    }
                }

                result?.let { res ->
                    item {
                        IslamicOrnamentCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = if (res.wajibZakat) "WAJIB ZAKAT" else "BELUM WAJIB ZAKAT",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (res.wajibZakat) palette.accentColor else palette.heroSubAccent
                                )
                                Text(
                                    text = ZakatCalculator.formatRupiah(res.zakatAmountIdr),
                                    style = MaterialTheme.typography.displayLarge,
                                    color = palette.heroOnSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                if (res.nisabIdr > 0) {
                                    Text(
                                        text = "Batas Nisab: ${ZakatCalculator.formatRupiah(res.nisabIdr)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.heroSubAccent
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(res.explanation, style = MaterialTheme.typography.bodySmall, color = palette.heroOnSurface.copy(alpha = 0.9f))
                            }
                        }
                    }
                }

                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Panduan Sedekah & Infak", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Jika harta belum mencapai nisab, Anda tetap sangat dianjurkan menunaikan infak dan sedekah semampunya karena sedekah tidak memiliki batas minimal dan membuka pintu keberkahan.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            } else {
                item {
                    Text("8 Golongan Penerima Zakat (Asnaf) — QS. At-Taubah: 60", style = MaterialTheme.typography.titleMedium)
                }
                items(ZakatCalculator.eightAsnaf) { asnaf ->
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${asnaf.number}. ${asnaf.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(asnaf.arabic, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(asnaf.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorshipTrackerScreen(
    logs: List<WorshipLogEntity>,
    targets: List<WorshipTargetEntity>,
    onLogWorship: (WorshipCategory, String, Int, String) -> Unit,
    onAddTarget: (String, WorshipCategory, Int) -> Unit,
    onIncrementTarget: (WorshipTargetEntity) -> Unit,
    onDeleteLog: (Long) -> Unit,
    onDeleteTarget: (Long) -> Unit,
    onBack: () -> Unit
) {
    var showAddLog by remember { mutableStateOf(false) }
    var showAddTarget by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tracker Ibadah & Target Pribadi") },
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
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Catatan Terpisah dari Streak Salat Wajib", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Pantau tilawah Al-Qur'an, zikir harian, sedekah, puasa sunah, dan salat sunah Anda secara mandiri.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { showAddLog = true }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Catat Ibadah")
                    }
                    Button(onClick = { showAddTarget = true }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tambah Target")
                    }
                }
            }

            item { Text("Target Ibadah Pribadi (${targets.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            if (targets.isEmpty() && logs.isEmpty()) {
                item {
                    SahlimEmptyState(
                        title = "Mulai Catatan Ibadah Pribadi",
                        subtitle = "Tambahkan target tilawah Al-Qur'an, zikir harian, sedekah, atau puasa sunah untuk memantau konsistensi Anda."
                    )
                }
            } else if (targets.isEmpty()) {
                item { Text("Belum ada target. Tambahkan target tilawah atau zikir harian Anda.", style = MaterialTheme.typography.bodySmall) }
            }
            items(targets, key = { it.id }) { target ->
                val prog = (target.currentCount.toFloat() / target.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                SahlimGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(target.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${target.currentCount} / ${target.targetCount}", style = MaterialTheme.typography.bodySmall)
                            }
                            Row {
                                TextButton(onClick = { onIncrementTarget(target) }) { Text("+1") }
                                IconButton(onClick = { onDeleteTarget(target.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus Target")
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { prog },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = EmeraldSuccess
                        )
                    }
                }
            }

            item { Text("Riwayat Aktivitas Ibadah (${logs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(logs, key = { it.id }) { log ->
                val cat = runCatching { WorshipCategory.valueOf(log.category) }.getOrNull()
                SahlimGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${log.title} (${log.valueInt} ${cat?.unit ?: ""})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("${log.dateIso}${if (log.note.isNotBlank()) " • ${log.note}" else ""}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { onDeleteLog(log.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus Catatan")
                        }
                    }
                }
            }
        }
    }

    if (showAddLog) {
        var cat by remember { mutableStateOf(WorshipCategory.QURAN) }
        var title by remember { mutableStateOf("") }
        var valueStr by remember { mutableStateOf("2") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddLog = false },
            title = { Text("Catat Aktivitas Ibadah") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(WorshipCategory.entries) { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c.label) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul (mis. Tilawah Juz 1)") })
                    OutlinedTextField(
                        value = valueStr,
                        onValueChange = { valueStr = it },
                        label = { Text("Jumlah (${cat.unit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan perkembangan (opsional)") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onLogWorship(cat, title, valueStr.toIntOrNull() ?: 1, note)
                    showAddLog = false
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddLog = false }) { Text("Batal") } }
        )
    }

    if (showAddTarget) {
        var cat by remember { mutableStateOf(WorshipCategory.QURAN) }
        var title by remember { mutableStateOf("Baca Al-Qur'an 4 Halaman") }
        var targetCount by remember { mutableIntStateOf(4) }
        AlertDialog(
            onDismissRequest = { showAddTarget = false },
            title = { Text("Tambah Target Pribadi") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(WorshipCategory.entries) { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c.label) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nama Target") })
                    OutlinedTextField(
                        value = targetCount.toString(),
                        onValueChange = { targetCount = it.toIntOrNull() ?: 1 },
                        label = { Text("Target (${cat.unit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) onAddTarget(title, cat, targetCount)
                    showAddTarget = false
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddTarget = false }) { Text("Batal") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchScreen(
    onSearch: (String) -> List<GlobalSearchResult>,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query) { onSearch(query) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pencarian Global SAHLIM") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari surah, doa, hadis, kisah nabi, materi, artikel...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (query.isBlank()) {
                SahlimEmptyState(
                    title = "Jelajahi Ekosistem SAHLIM",
                    subtitle = "Ketik kata kunci untuk mencari Al-Qur'an, Hadis, Doa, Kisah Nabi, Edukasi, Ibadah Sunah, Panduan Salat, dan Artikel."
                )
            } else if (results.isEmpty()) {
                SahlimEmptyState(
                    title = "Hasil Tidak Ditemukan",
                    subtitle = "Tidak ditemukan hasil untuk \"$query\". Coba gunakan kata kunci yang lebih umum.",
                    actionLabel = "Hapus Kata Kunci",
                    onAction = { query = "" }
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(results) { item ->
                        SahlimGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            onClick = { onNavigate(item.route) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(item.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
