package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.PrayerGuideData
import com.example.data.content.PrayerGuideStep
import com.example.ui.theme.ArabicText
import com.example.ui.theme.LocalSahlimThemePalette
import com.example.ui.theme.SahlimGlassCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerGuideScreen(
    onSpeakStep: (PrayerGuideStep) -> Unit,
    onBack: () -> Unit
) {
    val sections = listOf("Semua", "Dasar Hukum", "Wudu", "Gerakan & Bacaan Salat", "Zikir")
    var selectedSection by remember { mutableStateOf("Semua") }
    val filtered = remember(selectedSection) {
        if (selectedSection == "Semua") PrayerGuideData.allSteps
        else PrayerGuideData.allSteps.filter { it.section == selectedSection }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panduan Salat Lengkap") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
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
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sections) { sec ->
                    FilterChip(
                        selected = selectedSection == sec,
                        onClick = { selectedSection = sec },
                        label = { Text(sec) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { step ->
                    SahlimGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    PostureIllustration(stepId = step.id, modifier = Modifier.size(46.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "${step.stepNumber}. ${step.section}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = step.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                IconButton(onClick = { onSpeakStep(step) }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Putar Audio Panduan")
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "Gerakan: ${step.postureGuide}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            ArabicText(text = step.arabic, fontSize = 22.sp, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = step.latin,
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "\"${step.translation}\"", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = step.explanation, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Referensi: ${step.reference}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostureIllustration(stepId: String, modifier: Modifier = Modifier) {
    val bodyColor = MaterialTheme.colorScheme.primary
    val accentColor = LocalSahlimThemePalette.current.accentColor
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(color = accentColor.copy(alpha = 0.16f), radius = w * 0.48f)
        val stroke = 3.dp.toPx()
        when (stepId) {
            "rukuk" -> {
                // Head & bent torso at 90 degrees + legs
                drawCircle(bodyColor, radius = w * 0.09f, center = Offset(w * 0.28f, h * 0.44f))
                drawLine(bodyColor, Offset(w * 0.35f, h * 0.46f), Offset(w * 0.65f, h * 0.46f), stroke, StrokeCap.Round)
                drawLine(bodyColor, Offset(w * 0.65f, h * 0.46f), Offset(w * 0.65f, h * 0.80f), stroke, StrokeCap.Round)
                drawLine(accentColor, Offset(w * 0.45f, h * 0.46f), Offset(w * 0.60f, h * 0.64f), stroke, StrokeCap.Round)
            }
            "sujud" -> {
                // Prostrating silhouette
                drawCircle(bodyColor, radius = w * 0.08f, center = Offset(w * 0.26f, h * 0.72f))
                drawLine(bodyColor, Offset(w * 0.32f, h * 0.70f), Offset(w * 0.54f, h * 0.48f), stroke, StrokeCap.Round)
                drawLine(bodyColor, Offset(w * 0.54f, h * 0.48f), Offset(w * 0.72f, h * 0.75f), stroke, StrokeCap.Round)
                drawLine(bodyColor, Offset(w * 0.72f, h * 0.75f), Offset(w * 0.82f, h * 0.75f), stroke, StrokeCap.Round)
            }
            "duduk-antara-dua-sujud", "tahiyat-awal", "tahiyat-akhir", "salam", "zikir-setelah-salat" -> {
                // Sitting posture
                drawCircle(bodyColor, radius = w * 0.09f, center = Offset(w * 0.45f, h * 0.28f))
                drawLine(bodyColor, Offset(w * 0.45f, h * 0.38f), Offset(w * 0.45f, h * 0.68f), stroke, StrokeCap.Round)
                drawLine(bodyColor, Offset(w * 0.45f, h * 0.68f), Offset(w * 0.72f, h * 0.76f), stroke, StrokeCap.Round)
                drawLine(accentColor, Offset(w * 0.45f, h * 0.48f), Offset(w * 0.62f, h * 0.60f), stroke, StrokeCap.Round)
            }
            else -> {
                // Standing posture (with raised hands for takbiratul ihram)
                drawCircle(bodyColor, radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.22f))
                drawLine(bodyColor, Offset(w * 0.5f, h * 0.32f), Offset(w * 0.5f, h * 0.60f), stroke, StrokeCap.Round)
                drawLine(bodyColor, Offset(w * 0.5f, h * 0.60f), Offset(w * 0.42f, h * 0.84f), stroke, StrokeCap.Round)
                drawLine(bodyColor, Offset(w * 0.5f, h * 0.60f), Offset(w * 0.58f, h * 0.84f), stroke, StrokeCap.Round)
                if (stepId == "takbiratul-ihram" || stepId == "iktidal") {
                    drawLine(accentColor, Offset(w * 0.5f, h * 0.38f), Offset(w * 0.32f, h * 0.26f), stroke, StrokeCap.Round)
                    drawLine(accentColor, Offset(w * 0.5f, h * 0.38f), Offset(w * 0.68f, h * 0.26f), stroke, StrokeCap.Round)
                } else {
                    drawLine(accentColor, Offset(w * 0.5f, h * 0.38f), Offset(w * 0.62f, h * 0.46f), stroke, StrokeCap.Round)
                }
            }
        }
    }
}
