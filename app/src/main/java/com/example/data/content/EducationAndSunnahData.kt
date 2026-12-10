package com.example.data.content

data class EducationLesson(
    val id: String,
    val category: String,
    val level: String, // "Pemula", "Menengah", "Lanjutan"
    val title: String,
    val summary: String,
    val content: String,
    val reference: String
)

data class SunnahWorshipGuide(
    val id: String,
    val type: String, // "Salat Sunah", "Puasa Sunah"
    val title: String,
    val ruling: String, // Hukum
    val timing: String,
    val rakaatOrDuration: String,
    val niatArabic: String,
    val niatLatin: String,
    val niatMeaning: String,
    val steps: List<String>,
    val reference: String
)

object EducationAndSunnahData {
    val educationLevels = listOf("Semua", "Pemula", "Menengah", "Lanjutan")

    val educationLessons: List<EducationLesson> = listOf(
        EducationLesson(
            "edu-akidah-tauhid",
            "Akidah & Tauhid",
            "Pemula",
            "Mengenal Rukun Iman & Tauhid Murni",
            "Memahami enam rukun iman serta pembagian tauhid Rububiyah, Uluhiyah, dan Asma wa Shifat.",
            "Tauhid adalah mengesakan Allah SWT dalam penciptaan-Nya (Rububiyah), dalam penyembahan dan doa (Uluhiyah), serta dalam nama dan sifat-sifat kesempurnaan-Nya (Asma wa Shifat). Rukun iman meliputi iman kepada Allah, malaikat, kitab-kitab, rasul-rasul, hari akhir, serta qada dan qadar.",
            "QS. Al-Ikhlas: 1–4 & Hadis Jibril (HR. Muslim no. 8)"
        ),
        EducationLesson(
            "edu-taharah",
            "Taharah (Bersuci)",
            "Pemula",
            "Jenis Air, Hadas Kecil & Hadas Besar",
            "Panduan praktis bersuci sebelum ibadah: istinja, wudu, tayamum, dan mandi wajib.",
            "Bersuci merupakan kunci sahnya salat. Hadas kecil disucikan dengan wudu (atau tayamum saat tidak ada air/sakit), sedangkan hadas besar disucikan dengan mandi wajib. Najis terbagi menjadi mukhaffafah (ringan), mutawassithah (sedang), dan mughallazhah (berat).",
            "QS. Al-Ma'idah: 6 & HR. Muslim no. 224"
        ),
        EducationLesson(
            "edu-tajwid",
            "Tajwid & Makharijul Huruf",
            "Pemula",
            "Hukum Nun Sukun, Mim Sukun & 5 Tempat Keluar Huruf",
            "Dasar membaca Al-Qur'an dengan tartil sesuai makhraj dan sifat huruf.",
            "Makharijul Huruf terbagi menjadi 5 tempat utama: Al-Jauf (rongga mulut/tenggorokan untuk huruf mad), Al-Halq (tenggorokan: ء هـ ع ح غ خ), Al-Lisan (lidah), Asy-Syafatan (dua bibir: ب م و ف), dan Al-Khaisyum (pangkal hidung untuk ghunnah). Hukum Nun Sukun/Tanwin meliputi Izhar Halqi, Idgham Bighunnah, Idgham Bilaghunnah, Iqlab, dan Ikhfa Haqiqi.",
            "QS. Al-Muzzammil: 4 & Kitab Matan Al-Jazariyah"
        ),
        EducationLesson(
            "edu-adab-akhlak",
            "Akhlak & Adab Muslim",
            "Pemula",
            "Adab kepada Allah, Orang Tua, Guru & Sesama",
            "Membangun karakter Muslim yang santun, jujur, amanah, dan berbakti kepada orang tua.",
            "Rasulullah SAW diutus untuk menyempurnakan akhlak mulia. Di antara adab utama seorang Muslim: menjaga lisan, berbakti kepada kedua orang tua (birrul walidain), memuliakan tamu dan tetangga, menepati janji, serta menjauhi ghibah dan hasad.",
            "HR. Ahmad & Bukhari dalam Al-Adab Al-Mufrad"
        ),
        EducationLesson(
            "edu-puasa-zakat",
            "Puasa & Zakat",
            "Menengah",
            "Fikih Puasa Ramadan, Pembatal & Pengelolaan Zakat",
            "Syarat sah puasa, hal yang membatalkan, fidyah/qada, dan perbedaan zakat fitrah serta mal.",
            "Puasa wajib dilaksanakan dari terbit fajar hingga terbenam matahari dengan niat sebelum fajar. Hal yang membatalkan puasa antara lain makan/minum sengaja, muntah sengaja, dan haid/nifas. Zakat membersihkan harta dan menyucikan jiwa (QS. At-Taubah: 103).",
            "QS. Al-Baqarah: 183–185 & QS. At-Taubah: 60"
        ),
        EducationLesson(
            "edu-haji-umrah",
            "Haji & Umrah",
            "Menengah",
            "Rukun, Wajib Haji & Tata Cara Manasik",
            "Perbedaan haji dan umrah, ihram di miqat, tawaf, sa'i, wukuf di Arafah, dan tahalul.",
            "Rukun Umrah: Ihram, Tawaf, Sa'i, Tahalul, dan Tartib. Rukun Haji ditambah dengan Wukuf di Arafah pada 9 Zulhijah yang merupakan puncak ibadah haji ('Al-Hajju Arafah'). Setiap jemaah menjaga larangan ihram hingga tahalul.",
            "QS. Ali 'Imran: 97 & HR. At-Tirmidzi no. 889"
        ),
        EducationLesson(
            "edu-muamalah-halal",
            "Muamalah & Halal Haram",
            "Menengah",
            "Prinsip Ekonomi Syariah, Riba, Gharar & Makanan Halal",
            "Kaidah jual beli yang sah, menghindari riba dan penipuan, serta memilih rezeki halal.",
            "Hukum asal dalam muamalah adalah mubah (boleh) selama tidak ada dalil yang mengharamkan. Islam melarang transaksi yang mengandung riba (bunga berbunga yang menzalimi), gharar (ketidakjelasan objek akad), dan maisir (judi). Konsumsi halal dan thayyib memengaruhi terkabulnya doa.",
            "QS. Al-Baqarah: 275 & HR. Muslim no. 1015"
        ),
        EducationLesson(
            "edu-ilmu-quran",
            "Ilmu Al-Qur'an",
            "Lanjutan",
            "Makkiyah-Madaniyah, Asbabun Nuzul & Kaidah Tafsir",
            "Memahami konteks turunnya wahyu agar penafsiran Al-Qur'an tetap lurus dan berimbang.",
            "Surah Makkiyah umumnya turun sebelum hijrah dengan fokus penguatan tauhid dan hari akhir, sedangkan Madaniyah turun setelah hijrah dengan penekanan syariat hukum dan kemasyarakatan. Mengetahui Asbabun Nuzul membantu memahami hikmah pensyariatan ayat secara tepat.",
            "Al-Itqan fi 'Ulumil Qur'an (Imam As-Suyuthi)"
        ),
        EducationLesson(
            "edu-ilmu-hadis",
            "Ilmu Hadis (Musthalah)",
            "Lanjutan",
            "Memahami Sanad, Matan & Klasifikasi Sahih, Hasan, Dhaif",
            "Kriteria keshahihan hadis menurut ulama hadis agar tidak keliru menisbatkan sabda Nabi.",
            "Sebuah hadis dinilai Sahih bila memenuhi 5 syarat: (1) Sanad bersambung, (2) Perawi adil, (3) Perawi dhabit (kuat hafalan/catatan), (4) Tidak syadz (menyalahi riwayat lebih kuat), dan (5) Tidak ber-'illat (cacat tersembunyi). Hadis Dhaif tidak boleh dijadikan landasan akidah atau hukum halal-haram.",
            "Nukhbatul Fikar (Ibnu Hajar Al-Asqalani)"
        ),
        EducationLesson(
            "edu-fikih-ikhtilaf",
            "Fikih & Adab Perbedaan Ulama",
            "Lanjutan",
            "Memahami Ushul Fikih dan Sebab Perbedaan Mazhab",
            "Mengapa ulama fikih berbeda dalam cabang ibadah namun tetap bersatu dalam akidah.",
            "Perbedaan pendapat di kalangan ulama fikih (seperti Hanafi, Maliki, Syafi'i, Hanbali) terjadi karena perbedaan metode istinbat, perbedaan jangkauan riwayat hadis, atau keluwesan makna bahasa Arab. Sikap bijak seorang Muslim adalah berilmu dan saling menghargai dalam perkara furu'iyah.",
            "Raf'ul Malam 'anil A'immatil A'lam (Ibnu Taimiyah)"
        )
    )

    val sunnahGuides: List<SunnahWorshipGuide> = listOf(
        SunnahWorshipGuide(
            "sunnah-duha",
            "Salat Sunah",
            "Salat Duha",
            "Sunah Muakkad",
            "Sekitar 15 menit setelah terbit matahari hingga menjelang Zuhur (± 07.00–11.00)",
            "2 hingga 8 rakaat (atau 12 rakaat), salam tiap 2 rakaat",
            "أُصَلِّي سُنَّةَ الضُّحَى رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
            "Uṣallī sunnataḍ-ḍuḥā rak‘ataini lillāhi ta‘ālā.",
            "Aku niat salat sunah Duha dua rakaat karena Allah Ta'ala.",
            listOf(
                "Niat salat Duha di dalam hati.",
                "Mengerjakan 2 rakaat seperti salat sunah biasa (dianjurkan membaca Asy-Syams / Ad-Duha).",
                "Menutup dengan doa memohon kelapangan rezeki yang halal dan berkah."
            ),
            "HR. Muslim no. 720 (Sedekah setiap persendian)"
        ),
        SunnahWorshipGuide(
            "sunnah-tahajud",
            "Salat Sunah",
            "Salat Tahajud",
            "Sunah Muakkad",
            "Sepertiga malam terakhir setelah bangun dari tidur hingga sebelum Subuh",
            "Minimal 2 rakaat tanpa batas maksimal, diakhiri Witir",
            "أُصَلِّي سُنَّةَ التَّهَجُّدِ رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
            "Uṣallī sunnatat-tahajjudi rak‘ataini lillāhi ta‘ālā.",
            "Aku niat salat sunah Tahajud dua rakaat karena Allah Ta'ala.",
            listOf(
                "Tidur terlebih dahulu di malam hari (meski sebentar).",
                "Bangun di sepertiga malam terakhir, berwudu.",
                "Salat dua rakaat demi dua rakaat dengan bacaan khusyuk, lalu tutup dengan Witir dan doa."
            ),
            "QS. Al-Isra': 79 & HR. Bukhari no. 1120"
        ),
        SunnahWorshipGuide(
            "sunnah-witir",
            "Salat Sunah",
            "Salat Witir",
            "Sunah Muakkad",
            "Setelah salat Isya hingga menjelang terbit fajar Subuh",
            "Jumlah ganjil: 1, 3, 5, 7, 9, atau 11 rakaat",
            "أُصَلِّي سُنَّةَ الْوِتْرِ رَكْعَةً لِلَّهِ تَعَالَى",
            "Uṣallī sunnatal-witri rak‘atan lillāhi ta‘ālā.",
            "Aku niat salat sunah Witir satu rakaat karena Allah Ta'ala.",
            listOf(
                "Jika 3 rakaat, boleh dikerjakan 2 rakaat salam + 1 rakaat salam, atau 3 rakaat sekaligus satu salam.",
                "Disunahkan membaca Al-A'la, Al-Kafirun, dan Al-Ikhlas.",
                "Membaca 'Subhanal Malikil Quddus' 3x setelah salam."
            ),
            "HR. Abu Dawud no. 1422 & Bukhari no. 998"
        ),
        SunnahWorshipGuide(
            "sunnah-rawatib",
            "Salat Sunah",
            "Salat Sunah Rawatib",
            "Sunah Muakkad (12 Rakaat)",
            "Mengiringi salat fardu (Qabliyah sebelum & Ba'diyah sesudah)",
            "2 sebelum Subuh, 4 sebelum & 2 sesudah Zuhur, 2 sesudah Magrib, 2 sesudah Isya",
            "أُصَلِّي سُنَّةَ الظُّهْرِ رَكْعَتَيْنِ قَبْلِيَّةً لِلَّهِ تَعَالَى",
            "Uṣallī sunnataẓ-ẓuhri rak‘ataini qabliyyatan lillāhi ta‘ālā.",
            "Aku niat salat sunah qabliyah Zuhur dua rakaat karena Allah Ta'ala.",
            listOf(
                "Dikerjakan 2 rakaat salam secara munfarid (sendiri).",
                "Keutamaan besar: dibangunkan rumah di surga bagi yang menjaga 12 rakaat rawatib sehari semalam."
            ),
            "HR. Muslim no. 728 & At-Tirmidzi no. 415"
        ),
        SunnahWorshipGuide(
            "sunnah-taubat",
            "Salat Sunah",
            "Salat Taubat",
            "Sunah",
            "Kapan saja saat ingin bertaubat dari dosa (selain waktu terlarang)",
            "2 rakaat",
            "أُصَلِّي سُنَّةَ التَّوْبَةِ رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
            "Uṣallī sunnatat-taubati rak‘ataini lillāhi ta‘ālā.",
            "Aku niat salat sunah Taubat dua rakaat karena Allah Ta'ala.",
            listOf(
                "Berwudu dengan sempurna dan menyesali perbuatan dosa.",
                "Salat 2 rakaat dengan khusyuk.",
                "Memohon ampun (istighfar) dan bertekad tidak mengulangi dosa tersebut."
            ),
            "HR. Abu Dawud no. 1521 & At-Tirmidzi no. 406"
        ),
        SunnahWorshipGuide(
            "sunnah-istikharah",
            "Salat Sunah",
            "Salat Istikharah",
            "Sunah",
            "Kapan saja saat menghadapi pilihan penting yang mubah",
            "2 rakaat diakhiri doa Istikharah",
            "أُصَلِّي سُنَّةَ الْاِسْتِخَارَةِ رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
            "Uṣallī sunnatal-istikhārati rak‘ataini lillāhi ta‘ālā.",
            "Aku niat salat sunah Istikharah dua rakaat karena Allah Ta'ala.",
            listOf(
                "Salat sunah 2 rakaat di luar salat fardu.",
                "Setelah salam, membaca doa Istikharah sambil menyebutkan urusan yang sedang dipilih.",
                "Melangkah dengan mantap disertai musyawarah dan tawakal."
            ),
            "HR. Bukhari no. 1162"
        ),
        SunnahWorshipGuide(
            "sunnah-tarawih",
            "Salat Sunah",
            "Salat Tarawih",
            "Sunah Muakkad di Bulan Ramadan",
            "Malam hari bulan Ramadan setelah salat Isya",
            "8 atau 20 rakaat (salam tiap 2 rakaat) + 3 rakaat Witir",
            "أُصَلِّي سُنَّةَ التَّرَاوِيحِ رَكْعَتَيْنِ مَأْمُومًا لِلَّهِ تَعَالَى",
            "Uṣallī sunnatat-tarāwīḥi rak‘ataini ma'mūman lillāhi ta‘ālā.",
            "Aku niat salat sunah Tarawih dua rakaat sebagai makmum karena Allah Ta'ala.",
            listOf(
                "Dianjurkan berjamaah di masjid atau munfarid di rumah.",
                "Dikerjakan dua rakaat satu salam dengan tenang, lalu ditutup salat Witir."
            ),
            "HR. Bukhari no. 37 & Muslim no. 759"
        ),
        SunnahWorshipGuide(
            "sunnah-id",
            "Salat Sunah",
            "Salat Id (Idulfitri & Iduladha)",
            "Sunah Muakkad",
            "Pagi 1 Syawal & 10 Zulhijah setelah matahari terbit setinggi tombak",
            "2 rakaat (7 takbir zawaid pada rakaat 1, 5 takbir pada rakaat 2)",
            "أُصَلِّي سُنَّةً لِعِيدِ الْفِطْرِ رَكْعَتَيْنِ مَأْمُومًا لِلَّهِ تَعَالَى",
            "Uṣallī sunnatan li‘īdil-fiṭri rak‘ataini ma'mūman lillāhi ta‘ālā.",
            "Aku niat salat sunah Idulfitri dua rakaat sebagai makmum karena Allah Ta'ala.",
            listOf(
                "Mandi sunah, memakai pakaian terbaik, dan makan ringan sebelum Idulfitri (atau setelah salat pada Iduladha).",
                "Takbir 7x setelah takbiratul ihram di rakaat pertama dan 5x di rakaat kedua diselingi tasbih.",
                "Mendengarkan dua khotbah Id setelah salam."
            ),
            "HR. Bukhari no. 953 & Abu Dawud no. 1149"
        ),
        SunnahWorshipGuide(
            "sunnah-jenazah",
            "Salat Sunah",
            "Salat Jenazah",
            "Fardu Kifayah",
            "Setelah jenazah dimandikan dan dikafani sebelum dimakamkan",
            "4 kali takbir berdiri (tanpa rukuk dan sujud)",
            "أُصَلِّي عَلَى هَذَا الْمَيِّتِ أَرْبَعَ تَكْبِيرَاتٍ فَرْضَ كِفَايَةٍ لِلَّهِ تَعَالَى",
            "Uṣallī ‘alā hāżal-mayyiti arba‘a takbīrātin farḍa kifāyatin lillāhi ta‘ālā.",
            "Aku niat menyalatkan jenazah ini empat takbir fardu kifayah karena Allah Ta'ala.",
            listOf(
                "Takbir 1: Membaca Surah Al-Fatihah.",
                "Takbir 2: Membaca Selawat Nabi (Allahumma shalli 'ala Muhammad).",
                "Takbir 3: Mendoakan jenazah ('Allahummaghfir lahu warhamhu wa'afihi wa'fu 'anhu').",
                "Takbir 4: Doa penutup lalu salam ke kanan dan kiri."
            ),
            "HR. Muslim no. 963 & Bukhari no. 1333"
        ),
        SunnahWorshipGuide(
            "puasa-senin-kamis",
            "Puasa Sunah",
            "Puasa Senin & Kamis",
            "Sunah",
            "Setiap hari Senin dan hari Kamis (selain hari yang diharamkan berpuasa)",
            "Dari terbit fajar hingga terbenam matahari",
            "نَوَيْتُ صَوْمَ يَوْمِ الِاثْنَيْنِ سُنَّةً لِلَّهِ تَعَالَى",
            "Nawaitu ṣauma yaumil-iṡnaini sunnatan lillāhi ta‘ālā.",
            "Aku niat puasa sunah hari Senin karena Allah Ta'ala.",
            listOf(
                "Amal manusia diangkat ke hadapan Allah pada hari Senin dan Kamis.",
                "Dianjurkan sahur sebelum Subuh dan menyegerakan berbuka saat Magrib."
            ),
            "HR. At-Tirmidzi no. 747 & Muslim no. 1162"
        ),
        SunnahWorshipGuide(
            "puasa-ayyamul-bidh",
            "Puasa Sunah",
            "Puasa Ayyamul Bidh",
            "Sunah Muakkad",
            "Setiap tanggal 13, 14, dan 15 bulan Hijriah (kecuali 13 Zulhijah / hari Tasyrik)",
            "3 hari setiap bulan Hijriah",
            "نَوَيْتُ صَوْمَ أَيَّامِ الْبِيضِ سُنَّةً لِلَّهِ تَعَالَى",
            "Nawaitu ṣauma ayyāmil-bīḍi sunnatan lillāhi ta‘ālā.",
            "Aku niat puasa sunah Ayyamul Bidh karena Allah Ta'ala.",
            listOf(
                "Berpuasa 3 hari setiap bulan pahalanya setara puasa sepanjang tahun (satu kebaikan dibalas 10x lipat)."
            ),
            "HR. Bukhari no. 1981 & An-Nasa'i no. 2434"
        ),
        SunnahWorshipGuide(
            "puasa-arafah",
            "Puasa Sunah",
            "Puasa Arafah (9 Zulhijah)",
            "Sunah Muakkad (bagi yang tidak berhaji)",
            "Tanggal 9 Zulhijah",
            "1 hari",
            "نَوَيْتُ صَوْمَ عَرَفَةَ سُنَّةً لِلَّهِ تَعَالَى",
            "Nawaitu ṣauma ‘Arafata sunnatan lillāhi ta‘ālā.",
            "Aku niat puasa sunah Arafah karena Allah Ta'ala.",
            listOf(
                "Menghapus dosa setahun yang lalu dan setahun yang akan datang (HR. Muslim no. 1162).",
                "Perbanyak takbir, tahlil, dan doa di hari Arafah."
            ),
            "HR. Muslim no. 1162"
        ),
        SunnahWorshipGuide(
            "puasa-asyura",
            "Puasa Sunah",
            "Puasa Tasu'a & Asyura (9–10 Muharam)",
            "Sunah Muakkad",
            "Tanggal 9 dan 10 bulan Muharam",
            "1–2 hari",
            "نَوَيْتُ صَوْمَ عَاشُورَاءَ سُنَّةً لِلَّهِ تَعَالَى",
            "Nawaitu ṣauma ‘Āsyūrā'a sunnatan lillāhi ta‘ālā.",
            "Aku niat puasa sunah Asyura karena Allah Ta'ala.",
            listOf(
                "Puasa Asyura (10 Muharam) menghapus dosa setahun yang lalu.",
                "Disunahkan mengiringinya dengan puasa tanggal 9 Muharam (Tasu'a) sebagai pembeda."
            ),
            "HR. Muslim no. 1162 & 1134"
        ),
        SunnahWorshipGuide(
            "puasa-syawal",
            "Puasa Sunah",
            "Puasa 6 Hari Bulan Syawal",
            "Sunah Muakkad",
            "Mulai 2 Syawal hingga akhir bulan Syawal (boleh berurutan atau terpisah)",
            "6 hari di bulan Syawal",
            "نَوَيْتُ صَوْمَ غَدٍ عَنْ أَدَاءِ سُنَّةِ الشَّوَّالِ لِلَّهِ تَعَالَى",
            "Nawaitu ṣauma gadin ‘an adā'i sunnatisy-syawwāli lillāhi ta‘ālā.",
            "Aku niat puasa sunah Syawal esok hari karena Allah Ta'ala.",
            listOf(
                "Barang siapa berpuasa Ramadan lalu mengikutinya dengan 6 hari di bulan Syawal, ia seperti berpuasa sepanjang tahun."
            ),
            "HR. Muslim no. 1164"
        )
    )
}
