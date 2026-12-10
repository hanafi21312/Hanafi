package com.example.data.network

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class EquranSurahDetailResponse(
    val code: Int,
    val message: String? = null,
    val data: EquranSurahDetailData? = null
)

@JsonClass(generateAdapter = true)
data class EquranSurahDetailData(
    val nomor: Int,
    val nama: String,
    val namaLatin: String,
    val jumlahAyat: Int,
    val tempatTurun: String,
    val arti: String,
    val deskripsi: String? = null,
    val audioFull: Map<String, String>? = null,
    val ayat: List<EquranAyatDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class EquranAyatDto(
    val nomorAyat: Int,
    val teksArab: String,
    val teksLatin: String,
    val teksIndonesia: String,
    val audio: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class EquranTafsirResponse(
    val code: Int,
    val message: String? = null,
    val data: EquranTafsirData? = null
)

@JsonClass(generateAdapter = true)
data class EquranTafsirData(
    val nomor: Int,
    val tafsir: List<EquranTafsirItemDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class EquranTafsirItemDto(
    val ayat: Int,
    val teks: String
)

interface EquranApiService {
    @GET("api/v2/surat/{nomor}")
    suspend fun getSurahDetail(@Path("nomor") surahNumber: Int): EquranSurahDetailResponse

    @GET("api/v2/tafsir/{nomor}")
    suspend fun getSurahTafsir(@Path("nomor") surahNumber: Int): EquranTafsirResponse
}

@JsonClass(generateAdapter = true)
data class HadithBookResponse(
    val code: Int,
    val message: String? = null,
    val data: HadithBookData? = null
)

@JsonClass(generateAdapter = true)
data class HadithBookData(
    val name: String,
    val id: String,
    val available: Int,
    val hadiths: List<HadithRemoteItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class HadithRemoteItem(
    val number: Int,
    val arab: String,
    val id: String
)

interface HadithApiService {
    @GET("books/{book}")
    suspend fun getHadiths(
        @Path("book") bookId: String,
        @Query("range") range: String
    ): HadithBookResponse
}
