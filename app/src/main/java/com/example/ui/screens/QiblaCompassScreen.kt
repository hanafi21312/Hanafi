package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.AppPreferencesState
import com.example.domain.QiblaCalculator
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.LocalSahlimThemePalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaCompassScreen(
    prefs: AppPreferencesState,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalSahlimThemePalette.current
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) }
    var hasSensor by remember { mutableStateOf(true) }
    var showCalibrationHelp by remember { mutableStateOf(false) }

    val qiblaBearing = remember(prefs.latitude, prefs.longitude) {
        QiblaCalculator.calculateQiblaBearing(prefs.latitude, prefs.longitude).toFloat()
    }
    val distanceKm = remember(prefs.latitude, prefs.longitude) {
        QiblaCalculator.calculateDistanceKm(prefs.latitude, prefs.longitude)
    }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotSensor == null && (accelSensor == null || magSensor == null)) {
            hasSensor = false
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGrav = false
        var hasMag = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        val rotMatrix = FloatArray(9)
                        val orientation = FloatArray(3)
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuthDeg = smoothAngle(azimuthDeg, deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGrav = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                    }
                }
                if (rotSensor == null && hasGrav && hasMag) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(r, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuthDeg = smoothAngle(azimuthDeg, deg)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                sensorAccuracy = accuracy
            }
        }

        if (rotSensor != null) {
            sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magSensor?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        onDispose {
            sm.unregisterListener(listener)
        }
    }

    val diffToQibla = ((qiblaBearing - azimuthDeg + 540f) % 360f) - 180f
    val isAligned = abs(diffToQibla) <= 5f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kompas Kiblat Digital") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Accuracy & Calibration Status
            item {
                val (accText, accColor) = when (sensorAccuracy) {
                    SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "Akurasi Kompas: Tinggi" to EmeraldSuccess
                    SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Akurasi Kompas: Sedang" to MaterialTheme.colorScheme.secondary
                    else -> "Akurasi Rendah — Kalibrasi Angka 8" to FlameOrange
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = accColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (hasSensor) accText else "Sensor Kompas Tidak Tersedia (Mode Geografis)",
                            color = accColor,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    OutlinedButton(onClick = { showCalibrationHelp = !showCalibrationHelp }) {
                        Icon(Icons.Default.CompassCalibration, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kalibrasi")
                    }
                }
                if (showCalibrationHelp) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Text(
                            text = "Pegang ponsel secara mendatar, jauhkan dari benda logam atau magnet, lalu gerakkan membentuk pola angka 8 di udara beberapa kali.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Live Rotating Compass Dial
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    QiblaCompassDial(
                        deviceAzimuth = azimuthDeg,
                        qiblaBearing = qiblaBearing,
                        isAligned = isAligned,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isAligned) "Tepat Menghadap Arah Kiblat" else "Arahkan panah emas sejajar garis atas",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isAligned) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            // Degree, Distance & Location Info
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = palette.accentColor)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${prefs.locationCity} (%.4f°, %.4f°)".format(prefs.latitude, prefs.longitude),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Derajat Kiblat", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = "%.1f° (%s)".format(qiblaBearing, QiblaCalculator.compassDirectionLabel(qiblaBearing.toDouble())),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Jarak ke Ka'bah", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = "%.0f km".format(distanceKm),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Visual Great-Circle Qibla Map Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.heroGradientMid)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Peta Vektor Arah Kiblat menuju Makkah",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.accentColor
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        QiblaGeodesicMapCanvas(
                            userLat = prefs.latitude,
                            userLon = prefs.longitude,
                            cityName = prefs.locationCity,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun smoothAngle(current: Float, target: Float): Float {
    val diff = ((target - current + 540f) % 360f) - 180f
    return (current + diff * 0.25f + 360f) % 360f
}

@Composable
private fun QiblaCompassDial(
    deviceAzimuth: Float,
    qiblaBearing: Float,
    isAligned: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalSahlimThemePalette.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val ringColor = if (isAligned) EmeraldSuccess else primaryColor
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.44f

        // Outer ring
        drawCircle(
            color = ringColor.copy(alpha = 0.12f),
            radius = radius,
            center = center
        )
        drawCircle(
            color = ringColor,
            radius = radius,
            center = center,
            style = Stroke(width = 4.dp.toPx())
        )

        // Fixed phone heading marker at top
        drawLine(
            color = if (isAligned) EmeraldSuccess else secondaryColor,
            start = Offset(center.x, center.y - radius - 14.dp.toPx()),
            end = Offset(center.x, center.y - radius + 8.dp.toPx()),
            strokeWidth = 4.dp.toPx()
        )

        // Rotate dial opposite to device azimuth
        rotate(degrees = -deviceAzimuth, pivot = center) {
            for (deg in 0 until 360 step 15) {
                val rad = deg * PI / 180.0
                val inner = if (deg % 90 == 0) radius * 0.80f else radius * 0.90f
                val start = Offset(
                    center.x + (inner * sin(rad)).toFloat(),
                    center.y - (inner * cos(rad)).toFloat()
                )
                val end = Offset(
                    center.x + (radius * sin(rad)).toFloat(),
                    center.y - (radius * cos(rad)).toFloat()
                )
                drawLine(
                    color = if (deg == 0) Color.Red else primaryColor.copy(alpha = 0.55f),
                    start = start,
                    end = end,
                    strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx()
                )
            }

            // Qibla Pointer Needle
            rotate(degrees = qiblaBearing, pivot = center) {
                val tipY = center.y - radius * 0.78f
                val needlePath = Path().apply {
                    moveTo(center.x, tipY)
                    lineTo(center.x - 12.dp.toPx(), center.y)
                    lineTo(center.x, center.y - 10.dp.toPx())
                    lineTo(center.x + 12.dp.toPx(), center.y)
                    close()
                }
                drawPath(needlePath, color = palette.accentColor)
                // Kaaba square symbol near tip
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(center.x - 9.dp.toPx(), tipY - 4.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(18.dp.toPx(), 18.dp.toPx())
                )
                drawRect(
                    color = palette.accentColor,
                    topLeft = Offset(center.x - 9.dp.toPx(), tipY + 1.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(18.dp.toPx(), 3.dp.toPx())
                )
            }
        }
        drawCircle(color = palette.accentColor, radius = 6.dp.toPx(), center = center)
    }
}

@Composable
private fun QiblaGeodesicMapCanvas(
    userLat: Double,
    userLon: Double,
    cityName: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalSahlimThemePalette.current
    Canvas(modifier = modifier) {
        // Simple equirectangular projection frame covering Indonesia -> Makkah
        fun project(lat: Double, lon: Double): Offset {
            val minLon = 30.0
            val maxLon = 145.0
            val minLat = -15.0
            val maxLat = 35.0
            val x = ((lon - minLon) / (maxLon - minLon)).toFloat().coerceIn(0.08f, 0.92f) * size.width
            val y = (1f - ((lat - minLat) / (maxLat - minLat)).toFloat()).coerceIn(0.12f, 0.88f) * size.height
            return Offset(x, y)
        }

        // Subtle grid
        for (i in 1..4) {
            val y = size.height * i / 5f
            drawLine(palette.heroOnSurface.copy(alpha = 0.08f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        }
        for (i in 1..5) {
            val x = size.width * i / 6f
            drawLine(palette.heroOnSurface.copy(alpha = 0.08f), Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
        }

        val userPt = project(userLat, userLon)
        val kaabaPt = project(QiblaCalculator.KAABA_LAT, QiblaCalculator.KAABA_LON)
        val ctrlPt = Offset((userPt.x + kaabaPt.x) / 2f, minOf(userPt.y, kaabaPt.y) - 24.dp.toPx())

        val arc = Path().apply {
            moveTo(userPt.x, userPt.y)
            quadraticTo(ctrlPt.x, ctrlPt.y, kaabaPt.x, kaabaPt.y)
        }
        drawPath(
            path = arc,
            color = palette.accentColor,
            style = Stroke(
                width = 2.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
            )
        )
        // User pin
        drawCircle(palette.heroSubAccent, radius = 7.dp.toPx(), center = userPt)
        // Ka'bah pin
        drawCircle(palette.accentColor, radius = 9.dp.toPx(), center = kaabaPt)
        drawRect(
            color = Color.Black,
            topLeft = Offset(kaabaPt.x - 5.dp.toPx(), kaabaPt.y - 5.dp.toPx()),
            size = androidx.compose.ui.geometry.Size(10.dp.toPx(), 10.dp.toPx())
        )
    }
}
