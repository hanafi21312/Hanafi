package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.data.content.QuranSeedData
import com.example.data.local.PrayerStreakDao
import com.example.data.local.PrayerStreakEntity
import com.example.data.repository.MarkPrayerResult
import com.example.data.repository.PrayerStreakRepository
import com.example.domain.AsarMadhhab
import com.example.domain.PrayerCalcMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.domain.QiblaCalculator
import com.example.domain.QuranJuzHelper
import com.example.domain.ZakatCalculator
import com.example.ui.theme.CustomThemeConfig
import com.example.ui.theme.SahlimThemeCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakePrayerStreakDao : PrayerStreakDao {
    private val rows = MutableStateFlow<List<PrayerStreakEntity>>(emptyList())

    override fun observeAllForUser(userId: String): Flow<List<PrayerStreakEntity>> =
        rows.map { list -> list.filter { it.userId == userId } }

    override fun observeForDate(userId: String, dateIso: String): Flow<List<PrayerStreakEntity>> =
        rows.map { list -> list.filter { it.userId == userId && it.dateIso == dateIso } }

    override fun observeRange(userId: String, startDateIso: String, endDateIso: String): Flow<List<PrayerStreakEntity>> =
        rows.map { list -> list.filter { it.userId == userId && it.dateIso in startDateIso..endDateIso } }

    override fun observeTotalCount(userId: String): Flow<Int> =
        rows.map { list -> list.count { it.userId == userId } }

    override suspend fun exists(userId: String, dateIso: String, prayerName: String): Boolean =
        rows.value.any { it.userId == userId && it.dateIso == dateIso && it.prayerName == prayerName }

    override suspend fun insertIgnore(entry: PrayerStreakEntity): Long {
        if (exists(entry.userId, entry.dateIso, entry.prayerName)) return -1L
        val nextId = (rows.value.maxOfOrNull { it.id } ?: 0L) + 1L
        rows.value = rows.value + entry.copy(id = nextId)
        return nextId
    }

    override suspend fun getAllForUserOnce(userId: String): List<PrayerStreakEntity> =
        rows.value.filter { it.userId == userId }
}

class SahlimDomainUnitTest {

    @Test
    fun `qibla bearing from Jakarta points northwest around 295 degrees`() {
        val bearing = QiblaCalculator.calculateQiblaBearing(-6.2088, 106.8456)
        assertTrue("Expected Jakarta Qibla ~295 deg, got $bearing", bearing in 293.0..297.0)
        assertEquals("Barat Laut", QiblaCalculator.compassDirectionLabel(bearing))

        val distanceKm = QiblaCalculator.calculateDistanceKm(-6.2088, 106.8456)
        assertTrue("Expected distance ~7900 km, got $distanceKm", distanceKm in 7700.0..8100.0)
    }

    @Test
    fun `jakarta prayer times preserve strict daily chronological order`() {
        val schedule = PrayerTimeCalculator.calculate(
            year = 2026,
            month = 6,
            day = 15,
            latitude = -6.2088,
            longitude = 106.8456,
            timezoneHours = 7.0,
            method = PrayerCalcMethod.KEMENAG,
            madhhab = AsarMadhhab.SYAFII
        )
        assertTrue(schedule.imsakMinutes < schedule.subuhMinutes)
        assertTrue(schedule.subuhMinutes < schedule.terbitMinutes)
        assertTrue(schedule.terbitMinutes < schedule.zuhurMinutes)
        assertTrue(schedule.zuhurMinutes < schedule.asarMinutes)
        assertTrue(schedule.asarMinutes < schedule.magribMinutes)
        assertTrue(schedule.magribMinutes < schedule.isyaMinutes)
    }

    @Test
    fun `zakat calculator computes fitrah penghasilan and mal accurately`() {
        val fitrah = ZakatCalculator.calculateZakatFitrah(personCount = 4, ricePricePerKg = 15_000.0)
        assertTrue(fitrah.wajibZakat)
        assertEquals(150_000.0, fitrah.zakatAmountIdr, 0.01)

        val belowNisab = ZakatCalculator.calculateZakatPenghasilan(
            monthlyIncomeIdr = 8_000_000.0,
            otherMonthlyIncomeIdr = 0.0,
            monthlyNeedsOrDebtIdr = 0.0
        )
        assertFalse(belowNisab.wajibZakat)
        assertEquals(0.0, belowNisab.zakatAmountIdr, 0.01)

        val aboveNisab = ZakatCalculator.calculateZakatPenghasilan(
            monthlyIncomeIdr = 12_000_000.0,
            otherMonthlyIncomeIdr = 0.0,
            monthlyNeedsOrDebtIdr = 0.0
        )
        assertTrue(aboveNisab.wajibZakat)
        assertEquals(300_000.0, aboveNisab.zakatAmountIdr, 0.01)

        val malNoHaul = ZakatCalculator.calculateZakatMal(
            savingsAndInvestmentsIdr = 200_000_000.0,
            shortTermDebtIdr = 0.0,
            haulMet = false
        )
        assertFalse(malNoHaul.wajibZakat)
    }

    @Test
    fun `prayer streak repository enforces 1 prayer equals 1 streak max 5 per day and no duplicates`() = runBlocking {
        val repo = PrayerStreakRepository(FakePrayerStreakDao())
        val userA = "user_a"
        val userB = "user_b"

        val r1 = repo.markPrayerCompleted(userA, PrayerName.SUBUH)
        assertTrue(r1 is MarkPrayerResult.Marked)
        assertEquals(1, (r1 as MarkPrayerResult.Marked).newTodayCount)

        // Duplicate Subuh same date is ignored
        val rDup = repo.markPrayerCompleted(userA, PrayerName.SUBUH)
        assertTrue(rDup is MarkPrayerResult.AlreadyMarked)

        // Mark remaining 4 prayers
        repo.markPrayerCompleted(userA, PrayerName.ZUHUR)
        repo.markPrayerCompleted(userA, PrayerName.ASAR)
        repo.markPrayerCompleted(userA, PrayerName.MAGRIB)
        val r5 = repo.markPrayerCompleted(userA, PrayerName.ISYA)
        assertTrue(r5 is MarkPrayerResult.Marked)
        assertEquals(5, (r5 as MarkPrayerResult.Marked).newTodayCount)

        val statsA = repo.observeStreakStats(userA).first()
        assertEquals(5, statsA.todayCount)
        assertEquals(5, statsA.totalAccumulatedPrayers)
        assertEquals(5, statsA.completedToday.size)

        // User B remains isolated at 0
        val statsB = repo.observeStreakStats(userB).first()
        assertEquals(0, statsB.todayCount)
        assertEquals(0, statsB.totalAccumulatedPrayers)
    }

    @Test
    fun `theme catalog includes default and all 12 premium presets plus custom builder`() {
        val expectedIds = listOf(
            SahlimThemeCatalog.DEFAULT_ID,
            "dark_blue",
            "matcha",
            "red_velvet",
            "emerald",
            "midnight_black",
            "royal_purple",
            "ocean",
            "sunset",
            "gold_luxury",
            "rose_gold",
            "arctic",
            "coffee"
        )
        assertEquals(13, SahlimThemeCatalog.presets.size)
        val actualIds = SahlimThemeCatalog.presets.map { it.id }
        assertEquals(expectedIds, actualIds)
        SahlimThemeCatalog.presets.forEach { preset ->
            assertEquals(4, preset.previewSwatches.size)
            assertEquals(preset.id, preset.lightVisual.activeThemeId)
            assertEquals(preset.id, preset.darkVisual.activeThemeId)
            assertFalse(preset.lightVisual.isDark)
            assertTrue(preset.darkVisual.isDark)
        }

        val customConfig = CustomThemeConfig(
            name = "Zamrud Fajar",
            primaryArgb = Color(0xFF065F46).toArgb(),
            secondaryArgb = Color(0xFF34D399).toArgb(),
            backgroundArgb = Color(0xFFF0FDF4).toArgb(),
            cardArgb = Color(0xFFFFFFFF).toArgb(),
            buttonArgb = Color(0xFF047857).toArgb(),
            textArgb = Color(0xFF064E3B).toArgb(),
            accentArgb = Color(0xFFD4AF37).toArgb()
        )
        val customPreset = SahlimThemeCatalog.buildCustomPreset(customConfig)
        assertEquals(SahlimThemeCatalog.CUSTOM_ID, customPreset.id)
        assertEquals("Zamrud Fajar", customPreset.name)

        val (resolvedLightScheme, resolvedLightVisual) = SahlimThemeCatalog.resolve(
            themeId = SahlimThemeCatalog.CUSTOM_ID,
            customConfig = customConfig,
            isDark = false
        )
        assertEquals(Color(customConfig.buttonArgb), resolvedLightScheme.primary)
        assertEquals(Color(customConfig.accentArgb), resolvedLightVisual.accentColor)

        val (_, fallbackDarkVisual) = SahlimThemeCatalog.resolve(
            themeId = "non_existent_theme",
            customConfig = null,
            isDark = true
        )
        assertEquals(SahlimThemeCatalog.DEFAULT_ID, fallbackDarkVisual.activeThemeId)
        assertTrue(fallbackDarkVisual.isDark)
    }

    @Test
    fun `quran juz helper partitions all 30 juz cleanly across 6236 ayahs`() {
        val juz1 = QuranJuzHelper.segmentsForJuz(1)
        assertEquals(2, juz1.size)
        assertEquals(1, juz1[0].surahNumber)
        assertEquals(1, juz1[0].startAyah)
        assertEquals(7, juz1[0].endAyah)
        assertEquals(2, juz1[1].surahNumber)
        assertEquals(1, juz1[1].startAyah)
        assertEquals(141, juz1[1].endAyah)

        val juz2 = QuranJuzHelper.segmentsForJuz(2)
        assertEquals(1, juz2.size)
        assertEquals(2, juz2[0].surahNumber)
        assertEquals(142, juz2[0].startAyah)
        assertEquals(252, juz2[0].endAyah)

        val juz30 = QuranJuzHelper.segmentsForJuz(30)
        assertEquals(37, juz30.size) // Surah 78..114
        assertEquals(78, juz30.first().surahNumber)
        assertEquals(114, juz30.last().surahNumber)
        assertEquals(6, juz30.last().endAyah)

        var totalAyahs = 0
        for (juz in 1..30) {
            val segments = QuranJuzHelper.segmentsForJuz(juz)
            assertTrue("Juz $juz should not be empty", segments.isNotEmpty())
            segments.forEach { seg ->
                val surahMeta = QuranSeedData.all114Surahs.first { it.number == seg.surahNumber }
                assertTrue(seg.startAyah >= 1)
                assertTrue(seg.endAyah <= surahMeta.verseCount)
                assertTrue(seg.startAyah <= seg.endAyah)
                totalAyahs += (seg.endAyah - seg.startAyah + 1)
            }
        }
        assertEquals(6236, totalAyahs)
        assertTrue(QuranJuzHelper.segmentsForJuz(0).isEmpty())
        assertTrue(QuranJuzHelper.segmentsForJuz(31).isEmpty())
    }
}
