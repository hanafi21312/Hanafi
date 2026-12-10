package com.example.data.repository

import kotlinx.coroutines.delay

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isSampleMode: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)

interface AiRepository {
    val isLiveGeminiEnabled: Boolean
    suspend fun askSahlimAi(question: String, history: List<AiChatMessage>): String
}

/**
 * Sample placeholder implementation used when Firebase AI Logic is not enabled.
 * Provides clearly labeled educational sample responses in polite Indonesian with references,
 * without inventing verses/hadiths or claiming to be a mufti.
 */
class SampleAiRepository : AiRepository {
    override val isLiveGeminiEnabled: Boolean = false

    override suspend fun askSahlimAi(question: String, history: List<AiChatMessage>): String {
        delay(450)
        val q = question.lowercase()
        val body = when {
            "salat" in q || "sholat" in q || "wudu" in q || "khusyuk" in q ->
                """
                Salat adalah tiang agama dan kewajiban utama seorang Muslim. Untuk menjaga kekhusyukan dan kesempurnaan salat:
                1. Sempurnakan wudu sesuai tuntunan (QS. Al-Ma'idah: 6).
                2. Pahami makna bacaan salat mulai dari takbiratul ihram hingga salam.
                3. Lakukan tuma'ninah (tenang sejenak) pada setiap rukun seperti rukuk, iktidal, dan sujud (HR. Bukhari no. 757 & Muslim no. 397).

                Catatan perbedaan mazhab: Mayoritas ulama (Syafi'i, Maliki, Hanbali) membaca basmalah secara sirr atau jahr sebelum Al-Fatihah sesuai riwayat masing-masing.
                """.trimIndent()

            "zakat" in q || "sedekah" in q || "infak" in q ->
                """
                Zakat merupakan rukun Islam ketiga yang membersihkan harta dan membantu delapan golongan penerima (asnaf) sebagaimana disebutkan dalam QS. At-Taubah ayat 60.
                - Nisab zakat mal & penghasilan merujuk pada nilai 85 gram emas (kadar 2,5%).
                - Zakat fitrah ditunaikan sebelum salat Idulfitri sebesar 1 sha' (sekitar 2,5 kg atau 3,5 liter makanan pokok).

                Anda dapat menggunakan menu Kalkulator Zakat di tab Ibadah untuk menghitung perkiraan zakat sesuai standar BAZNAS RI.
                """.trimIndent()

            "tajwid" in q || "qur'an" in q || "quran" in q || "makhraj" in q ->
                """
                Mempelajari tajwid membantu kita membaca Al-Qur'an dengan tartil sebagaimana perintah Allah dalam QS. Al-Muzzammil ayat 4.
                Beberapa hukum dasar yang penting dipelajari terlebih dahulu:
                1. Hukum Nun Sukun & Tanwin (Izhar, Idgham Bighunnah/Bilaghunnah, Iqlab, Ikhfa).
                2. Hukum Mim Sukun (Ikhfa Syafawi, Idgham Mimi, Izhar Syafawi).
                3. Mad (Thabi'i, Wajib Muttashil, Jaiz Munfashil).

                Buka menu Pusat Edukasi Islam -> Tajwid & Makharijul Huruf untuk materi bertahap.
                """.trimIndent()

            "hadis" in q || "nabi" in q || "rasul" in q || "sejarah" in q ->
                """
                Dalam mempelajari hadis dan sirah Nabi Muhammad SAW, penting untuk selalu memeriksa sanad, perawi, dan derajat hadis (Sahih, Hasan, atau Dhaif) dari kitab-kitab muktabar seperti Sahih Bukhari, Sahih Muslim, Sunan Abu Dawud, Jami' At-Tirmidzi, Sunan An-Nasa'i, dan Sunan Ibnu Majah.

                Rasulullah SAW bersabda dalam hadis riwayat Bukhari no. 1 dan Muslim no. 1907 bahwa setiap amal bergantung pada niatnya (*innamal a'malu binniyat*).
                """.trimIndent()

            "doa" in q || "zikir" in q || "istighfar" in q || "gelisah" in q ->
                """
                Allah SWT berfirman dalam QS. Ar-Ra'd ayat 28 bahwa hanya dengan mengingat Allah (zikir), hati menjadi tenteram (*ala bidzikrillahi tathma'innul qulub*).
                Amalan zikir yang diajarkan Rasulullah SAW antara lain:
                - Membaca Subhanallah, Alhamdulillah, Allahu Akbar (33x setelah salat fardu).
                - Memperbanyak istighfar (*Astaghfirullahal 'azhim*).
                - Membaca doa perlindungan pagi dan petang (Al-Ma'tsurat).
                """.trimIndent()

            else ->
                """
                Terima kasih atas pertanyaan Anda mengenai "$question".
                Dalam Islam, setiap persoalan ibadah dan muamalah hendaknya merujuk pada Al-Qur'an, Hadis sahih, serta penjelasan para ulama terpercaya (ijma' dan qiyas). Apabila terdapat perbedaan pendapat ulama yang muktabar (seperti antar mazhab fikih), kita dianjurkan untuk bersikap lapang dada dan mengikuti pendapat yang paling menenteramkan hati berdasarkan dalil.

                Jika ada detail khusus yang ingin ditanyakan atau butuh kepastian hukum fikih spesifik, silakan berkonsultasi pula dengan ustaz atau ulama setempat karena SAHLIM AI bukan pemberi fatwa resmi.
                """.trimIndent()
        }

        return "[Respons Contoh Offline — Memerlukan Firebase AI Logic]\n\n$body\n\nCatatan: Ini adalah contoh respons lokal karena Firebase AI Logic belum diaktifkan. Aktifkan Firebase untuk terhubung langsung ke model Gemini."
    }
}
