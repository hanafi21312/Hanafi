package com.example.data.repository

import com.example.data.content.HadithBookInfo
import com.example.data.content.HadithItem
import com.example.data.content.HadithSeedData
import com.example.data.local.BookmarkDao
import com.example.data.local.BookmarkEntity
import com.example.data.network.HadithApiService
import kotlinx.coroutines.flow.Flow

class HadithRepository(
    private val api: HadithApiService,
    private val bookmarkDao: BookmarkDao
) {
    fun getBooks(): List<HadithBookInfo> = HadithSeedData.sixBooks

    fun getVerifiedSeed(): List<HadithItem> = HadithSeedData.verifiedHadiths

    suspend fun fetchRemoteHadiths(bookId: String, start: Int = 1, end: Int = 20): Result<List<HadithItem>> {
        val bookInfo = HadithSeedData.sixBooks.firstOrNull { it.id == bookId }
            ?: return Result.failure(IllegalArgumentException("Kitab hadis tidak dikenal."))
        return try {
            val resp = api.getHadiths(bookId, "$start-$end")
            val remote = resp.data?.hadiths.orEmpty().map { h ->
                HadithItem(
                    id = "$bookId-${h.number}",
                    bookId = bookId,
                    bookName = bookInfo.name,
                    number = h.number,
                    narrator = "Perawi tercantum dalam teks sanad (${bookInfo.compiler})",
                    grade = if (bookId == "bukhari" || bookId == "muslim") "Sahih" else "Terverifikasi Kitab",
                    category = "Koleksi Kitab",
                    arabic = h.arab,
                    translationId = h.id
                )
            }
            if (remote.isEmpty()) {
                Result.success(HadithSeedData.verifiedHadiths.filter { it.bookId == bookId })
            } else {
                Result.success(remote)
            }
        } catch (_: Exception) {
            // Fall back cleanly to local verified hadiths for the book
            Result.success(HadithSeedData.verifiedHadiths.filter { it.bookId == bookId })
        }
    }

    fun observeHadithBookmarks(userId: String): Flow<List<BookmarkEntity>> =
        bookmarkDao.observeByType(userId, "HADITH")

    suspend fun toggleBookmark(userId: String, hadith: HadithItem, isBookmarked: Boolean) {
        if (isBookmarked) {
            bookmarkDao.delete(userId, "HADITH", hadith.id)
        } else {
            bookmarkDao.insert(
                BookmarkEntity(
                    userId = userId,
                    type = "HADITH",
                    refId = hadith.id,
                    title = "${hadith.bookName} No. ${hadith.number}",
                    subtitle = "${hadith.narrator} • ${hadith.grade}",
                    arabicText = hadith.arabic,
                    translation = hadith.translationId
                )
            )
        }
    }
}
