package com.example.domain

import com.example.data.content.QuranSeedData

data class JuzSegment(
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int
)

private data class JuzBounds(
    val juzNumber: Int,
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int
)

object QuranJuzHelper {
    private val boundaries = listOf(
        JuzBounds(1, 1, 1, 2, 141),
        JuzBounds(2, 2, 142, 2, 252),
        JuzBounds(3, 2, 253, 3, 92),
        JuzBounds(4, 3, 93, 4, 23),
        JuzBounds(5, 4, 24, 4, 147),
        JuzBounds(6, 4, 148, 5, 81),
        JuzBounds(7, 5, 82, 6, 110),
        JuzBounds(8, 6, 111, 7, 87),
        JuzBounds(9, 7, 88, 8, 40),
        JuzBounds(10, 8, 41, 9, 92),
        JuzBounds(11, 9, 93, 11, 5),
        JuzBounds(12, 11, 6, 12, 52),
        JuzBounds(13, 12, 53, 14, 52),
        JuzBounds(14, 15, 1, 16, 128),
        JuzBounds(15, 17, 1, 18, 74),
        JuzBounds(16, 18, 75, 20, 135),
        JuzBounds(17, 21, 1, 22, 78),
        JuzBounds(18, 23, 1, 25, 20),
        JuzBounds(19, 25, 21, 27, 55),
        JuzBounds(20, 27, 56, 29, 45),
        JuzBounds(21, 29, 46, 33, 30),
        JuzBounds(22, 33, 31, 36, 27),
        JuzBounds(23, 36, 28, 39, 31),
        JuzBounds(24, 39, 32, 41, 46),
        JuzBounds(25, 41, 47, 45, 37),
        JuzBounds(26, 46, 1, 51, 30),
        JuzBounds(27, 51, 31, 57, 29),
        JuzBounds(28, 58, 1, 66, 12),
        JuzBounds(29, 67, 1, 77, 50),
        JuzBounds(30, 78, 1, 114, 6)
    )

    fun segmentsForJuz(juzNumber: Int): List<JuzSegment> {
        val bounds = boundaries.firstOrNull { it.juzNumber == juzNumber } ?: return emptyList()
        val result = mutableListOf<JuzSegment>()
        for (surahNum in bounds.startSurah..bounds.endSurah) {
            val meta = QuranSeedData.all114Surahs.firstOrNull { it.number == surahNum } ?: continue
            val start = if (surahNum == bounds.startSurah) bounds.startAyah else 1
            val end = if (surahNum == bounds.endSurah) bounds.endAyah else meta.verseCount
            result.add(JuzSegment(surahNum, start.coerceAtLeast(1), end.coerceAtMost(meta.verseCount)))
        }
        return result
    }
}
