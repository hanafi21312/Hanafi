package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppPreferencesState
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CustomThemeConfig
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.SahlimGlassCard
import com.example.ui.theme.SahlimReveal
import com.example.ui.theme.SahlimThemeCatalog
import com.example.ui.theme.SahlimThemePreset

private enum class CustomColorSlot(val label: String) {
    PRIMARY("Warna Utama"),
    SECONDARY("Warna Sekunder"),
    BACKGROUND("Latar Belakang"),
    CARD("Kartu / Permukaan"),
    BUTTON("Tombol"),
    TEXT("Tulisan"),
    ACCENT("Aksen & Ornamen")
}

private val builderSwatches: List<Color> = listOf(
    Color(0xFF0A2647), Color(0xFF1D4ED8), Color(0xFF0369A1), Color(0xFF047857),
    Color(0xFF4B7748), Color(0xFF881337), Color(0xFF5B21B6), Color(0xFFC2410C),
    Color(0xFFD4AF37), Color(0xFF9D4E63), Color(0xFF5D4037), Color(0xFF1F242D),
    Color(0xFF38BDF8), Color(0xFF10B981), Color(0xFFF97316), Color(0xFFFECDD3),
    Color(0xFFF8FAFC), Color(0xFFFAF7EE), Color(0xFFFFFFFF), Color(0xFF0F172A)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStoreScreen(
    prefs: AppPreferencesState,
    onSelectTheme: (String) -> Unit,
    onSaveCustomTheme: (CustomThemeConfig) -> Unit,
    onResetDefaultTheme: () -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onBack: () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = when (prefs.themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf("Semua") }

    val categories = remember {
        listOf("Semua", "Klasik", "Elegan", "Alami", "Islami", "Mewah", "Minimalis", "Segar", "Hangat")
    }
    val visiblePresets = remember(selectedCategory) {
        if (selectedCategory == "Semua") SahlimThemeCatalog.presets
        else SahlimThemeCatalog.presets.filter { it.category == selectedCategory }
    }

    val palette = LocalSahlimThemePalette.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Pusat Tema SAHLIM", fontWeight = FontWeight.Bold)
                        Text(
                            "13 Tema Premium + Pembuat Tema Kustom",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    TextButton(
                        onClick = onResetDefaultTheme,
                        modifier = Modifier.testTag("reset_default_theme_button")
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Default")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Mode Terang / Gelap / Sistem cepat
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    Triple(AppThemeMode.SYSTEM, "Sistem", Icons.Default.Palette),
                    Triple(AppThemeMode.LIGHT, "Terang", Icons.Default.LightMode),
                    Triple(AppThemeMode.DARK, "Gelap", Icons.Default.DarkMode)
                ).forEach { (mode, label, icon) ->
                    FilterChip(
                        selected = prefs.themeMode == mode,
                        onClick = { onSetThemeMode(mode) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(label) }
                    )
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Koleksi Tema (${SahlimThemeCatalog.presets.size})") },
                    icon = { Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Buat Tema Sendiri") },
                    icon = { Icon(Icons.Default.Brush, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_custom_theme_builder")
                )
            }

            if (selectedTab == 0) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Show saved Custom Theme card at top if user created one
                    prefs.parsedCustomTheme?.let { customCfg ->
                        item(key = "saved_custom_theme") {
                            val customPreset = remember(customCfg) {
                                SahlimThemeCatalog.buildCustomPreset(customCfg)
                            }
                            ThemePreviewCard(
                                preset = customPreset,
                                isDark = effectiveDark,
                                isActive = prefs.activeThemeId == SahlimThemeCatalog.CUSTOM_ID,
                                onApply = { onSaveCustomTheme(customCfg) },
                                onEditCustom = { selectedTab = 1 }
                            )
                        }
                    }

                    items(visiblePresets, key = { it.id }) { preset ->
                        SahlimReveal(delayMillis = 25) {
                            ThemePreviewCard(
                                preset = preset,
                                isDark = effectiveDark,
                                isActive = prefs.activeThemeId == preset.id,
                                onApply = { onSelectTheme(preset.id) }
                            )
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = onResetDefaultTheme,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .padding(bottom = 8.dp),
                            border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Kembalikan ke Tema Default SAHLIM")
                        }
                    }
                }
            } else {
                CustomThemeBuilderSection(
                    initialConfig = prefs.parsedCustomTheme ?: CustomThemeConfig(),
                    isDarkPreview = effectiveDark,
                    onApplyCustomTheme = onSaveCustomTheme
                )
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    preset: SahlimThemePreset,
    isDark: Boolean,
    isActive: Boolean,
    onApply: () -> Unit,
    onEditCustom: (() -> Unit)? = null
) {
    val scheme = if (isDark) preset.darkScheme else preset.lightScheme
    val visual = if (isDark) preset.darkVisual else preset.lightVisual

    SahlimGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_card_${preset.id}"),
        cornerRadius = 22.dp,
        accentBorder = if (isActive) visual.accentColor else null
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = preset.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = preset.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isActive) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = visual.buttonContainer.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, visual.accentColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Tema Aktif",
                                tint = visual.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Aktif",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Live Miniature App Preview using the Theme's actual Scheme + Visual Palette
            ThemeLiveMiniaturePreview(preset = preset, isDark = isDark)

            // Color Palette Swatches
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    preset.previewSwatches.forEach { swatch ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onEditCustom != null) {
                        OutlinedButton(onClick = onEditCustom) {
                            Text("Ubah")
                        }
                    }
                    Button(
                        onClick = onApply,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("apply_theme_${preset.id}")
                    ) {
                        if (isActive) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Diterapkan", fontWeight = FontWeight.Bold)
                        } else {
                            Text("Terapkan Tema", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeLiveMiniaturePreview(
    preset: SahlimThemePreset,
    isDark: Boolean
) {
    val scheme = if (isDark) preset.darkScheme else preset.lightScheme
    val visual = if (isDark) preset.darkVisual else preset.lightVisual

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = scheme.background,
        border = BorderStroke(1.dp, visual.accentColor.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Mini Header Hero
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(visual.heroGradientStart, visual.heroGradientMid, visual.heroGradientEnd)
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SAHLIM • Magrib 18:02",
                            style = MaterialTheme.typography.labelSmall,
                            color = visual.heroSubAccent
                        )
                        Text(
                            text = "01:24:15 Menuju Salat",
                            style = MaterialTheme.typography.titleSmall,
                            color = visual.heroOnSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = visual.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Mini Dashboard Card + Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = scheme.surface,
                    border = BorderStroke(1.dp, visual.cardBorder.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Streak Salat 4/5",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Al-Qur'an & AI siap",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = visual.buttonContainer
                ) {
                    Text(
                        text = "Tombol",
                        style = MaterialTheme.typography.labelMedium,
                        color = visual.buttonContent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            // Mini Bottom Navigation Bar
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = scheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Beranda", style = MaterialTheme.typography.labelSmall, color = scheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Text("Al-Qur'an", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    Text("Ibadah", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    Icon(Icons.Default.Person, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

@Composable
private fun CustomThemeBuilderSection(
    initialConfig: CustomThemeConfig,
    isDarkPreview: Boolean,
    onApplyCustomTheme: (CustomThemeConfig) -> Unit
) {
    var config by remember { mutableStateOf(initialConfig) }
    var activeSlot by remember { mutableStateOf(CustomColorSlot.PRIMARY) }

    fun colorFor(slot: CustomColorSlot): Color = when (slot) {
        CustomColorSlot.PRIMARY -> Color(config.primaryArgb)
        CustomColorSlot.SECONDARY -> Color(config.secondaryArgb)
        CustomColorSlot.BACKGROUND -> Color(config.backgroundArgb)
        CustomColorSlot.CARD -> Color(config.cardArgb)
        CustomColorSlot.BUTTON -> Color(config.buttonArgb)
        CustomColorSlot.TEXT -> Color(config.textArgb)
        CustomColorSlot.ACCENT -> Color(config.accentArgb)
    }

    fun updateSlot(slot: CustomColorSlot, color: Color) {
        val argb = color.toArgb()
        config = when (slot) {
            CustomColorSlot.PRIMARY -> config.copy(primaryArgb = argb)
            CustomColorSlot.SECONDARY -> config.copy(secondaryArgb = argb)
            CustomColorSlot.BACKGROUND -> config.copy(backgroundArgb = argb)
            CustomColorSlot.CARD -> config.copy(cardArgb = argb)
            CustomColorSlot.BUTTON -> config.copy(buttonArgb = argb)
            CustomColorSlot.TEXT -> config.copy(textArgb = argb)
            CustomColorSlot.ACCENT -> config.copy(accentArgb = argb)
        }
    }

    val previewPreset = remember(config) { SahlimThemeCatalog.buildCustomPreset(config) }
    val selectedColor = colorFor(activeSlot)
    var red by remember(activeSlot, selectedColor) { mutableFloatStateOf(selectedColor.red) }
    var green by remember(activeSlot, selectedColor) { mutableFloatStateOf(selectedColor.green) }
    var blue by remember(activeSlot, selectedColor) { mutableFloatStateOf(selectedColor.blue) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                "Pratinjau Langsung Tema Kustom",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            ThemeLiveMiniaturePreview(preset = previewPreset, isDark = isDarkPreview)
        }

        item {
            OutlinedTextField(
                value = config.name,
                onValueChange = { config = config.copy(name = it.take(28)) },
                label = { Text("Nama Tema Kustom") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text("Pilih Bagian Warna:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CustomColorSlot.entries) { slot ->
                    FilterChip(
                        selected = activeSlot == slot,
                        onClick = { activeSlot = slot },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(colorFor(slot))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            )
                        },
                        label = { Text(slot.label) }
                    )
                }
            }
        }

        item {
            SahlimGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Palet Cepat untuk ${activeSlot.label}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    val rows = builderSwatches.chunked(5)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { rowColors ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                rowColors.forEach { swatch ->
                                    val isChosen = swatch.toArgb() == selectedColor.toArgb()
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                            .border(
                                                width = if (isChosen) 3.dp else 1.dp,
                                                color = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                                shape = CircleShape
                                            )
                                            .clickable { updateSlot(activeSlot, swatch) }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Penyesuaian Halus RGB:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("Merah (${(red * 255).toInt()})", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = red,
                        onValueChange = {
                            red = it
                            updateSlot(activeSlot, Color(red, green, blue))
                        }
                    )
                    Text("Hijau (${(green * 255).toInt()})", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = green,
                        onValueChange = {
                            green = it
                            updateSlot(activeSlot, Color(red, green, blue))
                        }
                    )
                    Text("Biru (${(blue * 255).toInt()})", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = blue,
                        onValueChange = {
                            blue = it
                            updateSlot(activeSlot, Color(red, green, blue))
                        }
                    )
                }
            }
        }

        item {
            Button(
                onClick = { onApplyCustomTheme(config.copy(name = config.name.ifBlank { "Tema Kustom Saya" })) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_custom_theme_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simpan & Terapkan Tema Kustom", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
