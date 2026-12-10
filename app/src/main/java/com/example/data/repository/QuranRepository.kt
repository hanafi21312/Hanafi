package com.example.data.repository

import com.example.data.content.AyahItem
import com.example.data.content.QuranSeedData
import com.example.data.content.SurahMeta
import com.example.data.local.BookmarkDao
import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedSurahEntity
import com.example.data.local.LastReadQuranEntity
import com.example.data.local.QuranCacheDao
import com.example.data.network.EquranApiService
import com.example.data.network.EquranAyatDto
import com.example.data.network.NetworkModule
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow

data class SurahDetailLoaded(
    val meta: SurahMeta,
    val description: String,
    val audioFull: Map<String, String>,
    val verses: List<AyahItem>,
    val isFromCacheOrOffline: Boolean
)

class QuranRepository(
    private val api: EquranApiService,
    private val cacheDao: QuranCacheDao,
    private val bookmarkDao: BookmarkDao
) {
    private val listAdapter by lazy {
        val type = Types.newParameterizedType(List::class.java, AyahItem::class.java)
        NetworkModule.moshi.adapter<List<AyahItem>>(type)
    }

    fun getAllSurahs(): List<SurahMeta> = QuranSeedData.all114Surahs

    fun searchSurahs(query: String): List<SurahMeta> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return QuranSeedData.all114Surahs
        return QuranSeedData.all114Surahs.filter {
            it.latinName.lowercase().contains(q) ||
                it.indonesianMeaning.lowercase().contains(q) ||
                it.number.toString() == q ||
                it.arabicName.contains(q)
        }
    }

    suspend fun loadSurahDetail(surahNumber: Int, forceRefresh: Boolean = false): Result<SurahDetailLoaded> {
        val meta = QuranSeedData.all114Surahs.firstOrNull { it.number == surahNumber }
            ?: return Result.failure(IllegalArgumentException("Surah $surahNumber tidak ditemukan."))

        // 1. Check Room cache first
        if (!forceRefresh) {
            val cached = cacheDao.getSurah(surahNumber)
            if (cached != null) {
                val parsed = runCatching { listAdapter.fromJson(cached.versesJson) }.getOrNull()
                if (!parsed.isNullOrEmpty()) {
                    return Result.success(
                        SurahDetailLoaded(
                            meta = meta,
                            description = "Tersimpan lokal untuk akses cepat & offline.",
                            audioFull = emptyMap(),
                            verses = parsed,
                            isFromCacheOrOffline = true
                        )
                    )
                }
            }
        }

        // 2. Fetch live from EQuran.id v2 API (Kemenag RI text + audio + tafsir)
        return try {
            val detailResp = api.getSurahDetail(surahNumber)
            val data = detailResp.data
                ?: throw IllegalStateException("Data surah kosong dari server.")
            val tafsirMap = runCatching {
                api.getSurahTafsir(surahNumber).data?.tafsir?.associate { it.ayat to it.teks }
            }.getOrNull() ?: emptyMap()

            val verses = data.ayat.map { dto: EquranAyatDto ->
                AyahItem(
                    number = dto.nomorAyat,
                    arabic = dto.teksArab,
                    latin = dto.teksLatin,
                    translationId = dto.teksIndonesia,
                    audioUrls = dto.audio,
                    tafsir = tafsirMap[dto.nomorAyat],
                    asbabunNuzul = QuranSeedData.offlineFallbackVerses[surahNumber]
                        ?.firstOrNull { it.number == dto.nomorAyat }?.asbabunNuzul
                )
            }
            val json = listAdapter.toJson(verses)
            cacheDao.saveSurah(CachedSurahEntity(surahNumber = surahNumber, versesJson = json))

            Result.success(
                SurahDetailLoaded(
                    meta = meta,
                    description = data.deskripsi?.replace(Regex("<[^>]*>"), "") ?: "",
                    audioFull = data.audioFull ?: emptyMap(),
                    verses = verses,
                    isFromCacheOrOffline = false
                )
            )
        } catch (e: Exception) {
            // 3. Offline fallback if available for bundled surahs
            val offline = QuranSeedData.offlineFallbackVerses[surahNumber]
            if (offline != null) {
                Result.success(
                    SurahDetailLoaded(
                        meta = meta,
                        description = "Menampilkan teks Al-Qur'an terverifikasi offline.",
                        audioFull = emptyMap(),
                        verses = offline,
                        isFromCacheOrOffline = true
                    )
                )
            } else {
                Result.failure(
                    IllegalStateException(
                        "Tidak dapat memuat Surah ${meta.latinName}. Pastikan koneksi internet aktif untuk mengunduh teks & murottal dari Kemenag/EQuran.id."
                    )
                )
            }
        }
    }

    fun observeLastRead(userId: String): Flow<LastReadQuranEntity?> = bookmarkDao.observeLastRead(userId)

    suspend fun saveLastRead(userId: String, surahNumber: Int, surahName: String, ayahNumber: Int) {
        bookmarkDao.saveLastRead(
            LastReadQuranEntity(
                userId = userId,
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber
            )
        )
    }

    fun observeBookmarks(userId: String): Flow<List<BookmarkEntity>> =
        bookmarkDao.observeByType(userId, "QURAN")

    suspend fun toggleAyahBookmark(
        userId: String,
        surah: SurahMeta,
        ayah: AyahItem,
        currentlyBookmarked: Boolean
    ) {
        val refId = "${surah.number}:${ayah.number}"
        if (currentlyBookmarked) {
            bookmarkDao.delete(userId, "QURAN", refId)
        } else {
            bookmarkDao.insert(
                BookmarkEntity(
                    userId = userId,
                    type = "QURAN",
                    refId = refId,
                    title = "${surah.latinName} Ayat ${ayah.number}",
                    subtitle = "QS. ${surah.latinName} (${surah.number}):${ayah.number}",
                    arabicText = ayah.arabic,
                    translation = ayah.translationId
                )
            )
        }
    }
}
