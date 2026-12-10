package com.example.data.content

data class IslamicArticle(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val body: String,
    val source: String,
    val publishedDate: String,
    val url: String
)

object ArticlesData {
    val categories = listOf(
        "Semua",
        "Pengetahuan Islam",
        "Fikih Sehari-hari",
        "Akhlak",
        "Kisah Inspiratif",
        "Informasi Ramadan",
        "Berita Dunia Islam"
    )

    val allArticles: List<IslamicArticle> = listOf(
        IslamicArticle(
            id = "art-1",
            category = "Fikih Sehari-hari",
            title = "Menjaga Tuma'ninah: Rahasia Kekhusyukan Salat Lima Waktu",
            summary = "Mengapa ketenangan sepersekian detik pada setiap rukun salat menentukan sah dan nikmatnya ibadah.",
            body = "Banyak orang tergesa-gesa saat menunaikan salat di tengah kesibukan kerja. Padahal, Rasulullah SAW menegur keras orang yang salatnya terlalu cepat tanpa tuma'ninah (diam sejenak dengan tenang pada rukuk, iktidal, sujud, dan duduk di antara dua sujud). Dengan menjaga ritme pernapasan dan meresapi arti bacaan, salat menjadi sumber ketenangan jiwa yang sejati.",
            source = "Bimas Islam Kementerian Agama RI",
            publishedDate = "10 Desember 2026",
            url = "https://bimasislam.kemenag.go.id"
        ),
        IslamicArticle(
            id = "art-2",
            category = "Pengetahuan Islam",
            title = "Mengenal Hisab dan Rukyat dalam Penetapan Awal Bulan Hijriah",
            summary = "Memahami metode astronomi (hisab) dan pengamatan hilal (rukyat) dalam kalender Islam.",
            body = "Penentuan awal bulan Hijriah seperti Ramadan, Syawal, dan Zulhijah di Indonesia memadukan perhitungan astronomis (hisab) dan pengamatan langsung (rukyatul hilal) melalui sidang isbat Kementerian Agama RI. Kriteria MABIMS terbaru mensyaratkan tinggi hilal minimal 3 derajat dan elongasi 6,4 derajat untuk menjaga persatuan umat.",
            source = "Direktorat Urusan Agama Islam Kemenag RI",
            publishedDate = "8 Desember 2026",
            url = "https://kemenag.go.id"
        ),
        IslamicArticle(
            id = "art-3",
            category = "Akhlak",
            title = "Etika Bermedia Sosial dalam Perspektif Tabayyun Al-Qur'an",
            summary = "Menyaring informasi sebelum membagikan agar terhindar dari fitnah dan ghibah digital.",
            body = "QS. Al-Hujurat ayat 6 memerintahkan orang beriman untuk melakukan tabayyun (verifikasi) sebelum memercayai dan menyebarkan berita. Di era digital, jempol kita memiliki tanggung jawab moral di hadapan Allah. Pastikan berita benar, bermanfaat, dan disampaikan dengan cara yang santun.",
            source = "Majelis Ulama Indonesia (MUI)",
            publishedDate = "5 Desember 2026",
            url = "https://mui.or.id"
        ),
        IslamicArticle(
            id = "art-4",
            category = "Informasi Ramadan",
            title = "Persiapan Spiritual Menyambut Bulan Suci Ramadan Sejak Rajab & Syakban",
            summary = "Membiasakan tilawah harian, puasa sunah, dan sedekah sebelum Ramadan tiba.",
            body = "Para ulama salaf menyamakan bulan Rajab sebagai bulan menanam, Syakban bulan menyiram, dan Ramadan bulan memanen pahala. Mulai membiasakan diri membaca minimal satu halaman Al-Qur'an per hari serta menjaga salat tepat waktu akan membuat ibadah di bulan Ramadan terasa jauh lebih ringan dan bermakna.",
            source = "BAZNAS RI — Edukasi Zakat & Ibadah",
            publishedDate = "3 Desember 2026",
            url = "https://baznas.go.id"
        ),
        IslamicArticle(
            id = "art-5",
            category = "Kisah Inspiratif",
            title = "Kisah Kedermawanan Utsman bin Affan RA dan Sumur Raumah yang Abadi",
            summary = "Bagaimana wakaf produktif sahabat Nabi terus mengalirkan manfaat lintas abad.",
            body = "Saat kaum Muslimin hijrah ke Madinah dan kesulitan air bersih, Utsman bin Affan RA membeli Sumur Raumah dari pemiliknya dengan harga sangat tinggi lalu mewakafkannya untuk kepentingan umum secara gratis. Hingga berabad-abad kemudian, kebun kurma di sekitar sumur wakaf tersebut tetap membiayai anak yatim dan fakir miskin.",
            source = "Badan Wakaf Indonesia (BWI)",
            publishedDate = "1 Desember 2026",
            url = "https://bwi.go.id"
        ),
        IslamicArticle(
            id = "art-6",
            category = "Berita Dunia Islam",
            title = "Transformasi Digital Layanan Al-Qur'an dan Masjid di Dunia Islam",
            summary = "Pemanfaatan teknologi ramah ibadah untuk mempermudah akses mushaf terverifikasi dan jadwal salat global.",
            body = "Berbagai lembaga keislaman internasional kini berkolaborasi menghadirkan mushaf digital bersertifikat, layanan terjemahan multibahasa, serta sistem perhitungan waktu salat presisi tinggi bagi komunitas Muslim di berbagai belahan dunia, termasuk di kawasan minoritas Muslim.",
            source = "Pusat Kajian Peradaban Islam",
            publishedDate = "28 November 2026",
            url = "https://quran.kemenag.go.id"
        )
    )
}
