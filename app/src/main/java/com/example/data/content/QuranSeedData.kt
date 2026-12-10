package com.example.data.content

data class SurahMeta(
    val number: Int,
    val arabicName: String,
    val latinName: String,
    val indonesianMeaning: String,
    val verseCount: Int,
    val revelationPlace: String,
    val startJuz: Int
)

data class JuzMeta(
    val juzNumber: Int,
    val arabicTitle: String,
    val rangeDescription: String,
    val startSurahNumber: Int
)

data class QariOption(
    val id: String,
    val name: String
)

data class AyahItem(
    val number: Int,
    val arabic: String,
    val latin: String,
    val translationId: String,
    val audioUrls: Map<String, String> = emptyMap(),
    val tafsir: String? = null,
    val asbabunNuzul: String? = null
)

object QuranSeedData {
    val qariOptions: List<QariOption> = listOf(
        QariOption("05", "Misyari Rasyid Al-Afasi"),
        QariOption("03", "Abdurrahman As-Sudais"),
        QariOption("01", "Abdullah Al-Juhany"),
        QariOption("02", "Abdul Muhsin Al-Qasim"),
        QariOption("04", "Ibrahim Al-Dossari"),
        QariOption("06", "Yasser Al-Dosari")
    )

    val all114Surahs: List<SurahMeta> = listOf(
        SurahMeta(1, "الفاتحة", "Al-Fatihah", "Pembukaan", 7, "Mekah", 1),
        SurahMeta(2, "البقرة", "Al-Baqarah", "Sapi Betina", 286, "Madinah", 1),
        SurahMeta(3, "آل عمران", "Ali 'Imran", "Keluarga Imran", 200, "Madinah", 3),
        SurahMeta(4, "النساء", "An-Nisa'", "Wanita", 176, "Madinah", 4),
        SurahMeta(5, "المائدة", "Al-Ma'idah", "Hidangan", 120, "Madinah", 6),
        SurahMeta(6, "الأنعام", "Al-An'am", "Binatang Ternak", 165, "Mekah", 7),
        SurahMeta(7, "الأعراف", "Al-A'raf", "Tempat Tertinggi", 206, "Mekah", 8),
        SurahMeta(8, "الأنفال", "Al-Anfal", "Rampasan Perang", 75, "Madinah", 9),
        SurahMeta(9, "التوبة", "At-Taubah", "Pengampunan", 129, "Madinah", 10),
        SurahMeta(10, "يونس", "Yunus", "Nabi Yunus", 109, "Mekah", 11),
        SurahMeta(11, "هود", "Hud", "Nabi Hud", 123, "Mekah", 11),
        SurahMeta(12, "يوسف", "Yusuf", "Nabi Yusuf", 111, "Mekah", 12),
        SurahMeta(13, "الرعد", "Ar-Ra'd", "Guruh", 43, "Madinah", 13),
        SurahMeta(14, "إبراهيم", "Ibrahim", "Nabi Ibrahim", 52, "Mekah", 13),
        SurahMeta(15, "الحجر", "Al-Hijr", "Al-Hijr", 99, "Mekah", 14),
        SurahMeta(16, "النحل", "An-Nahl", "Lebah", 128, "Mekah", 14),
        SurahMeta(17, "الإسراء", "Al-Isra'", "Perjalanan Malam", 111, "Mekah", 15),
        SurahMeta(18, "الكهف", "Al-Kahf", "Gua", 110, "Mekah", 15),
        SurahMeta(19, "مريم", "Maryam", "Maryam", 98, "Mekah", 16),
        SurahMeta(20, "طه", "Taha", "Taha", 135, "Mekah", 16),
        SurahMeta(21, "الأنبياء", "Al-Anbiya'", "Para Nabi", 112, "Mekah", 17),
        SurahMeta(22, "الحج", "Al-Hajj", "Haji", 78, "Madinah", 17),
        SurahMeta(23, "المؤمنون", "Al-Mu'minun", "Orang-Orang Mukmin", 118, "Mekah", 18),
        SurahMeta(24, "النور", "An-Nur", "Cahaya", 64, "Madinah", 18),
        SurahMeta(25, "الفرقان", "Al-Furqan", "Pembeda", 77, "Mekah", 18),
        SurahMeta(26, "الشعراء", "Asy-Syu'ara'", "Para Penyair", 227, "Mekah", 19),
        SurahMeta(27, "النمل", "An-Naml", "Semut", 93, "Mekah", 19),
        SurahMeta(28, "القصص", "Al-Qasas", "Kisah-Kisah", 88, "Mekah", 20),
        SurahMeta(29, "العنكبوت", "Al-'Ankabut", "Laba-Laba", 69, "Mekah", 20),
        SurahMeta(30, "الروم", "Ar-Rum", "Bangsa Romawi", 60, "Mekah", 21),
        SurahMeta(31, "لقمان", "Luqman", "Luqman", 34, "Mekah", 21),
        SurahMeta(32, "السجدة", "As-Sajdah", "Sajdah", 30, "Mekah", 21),
        SurahMeta(33, "الأحزاب", "Al-Ahzab", "Golongan Bersekutu", 73, "Madinah", 21),
        SurahMeta(34, "سبأ", "Saba'", "Kaum Saba'", 54, "Mekah", 22),
        SurahMeta(35, "فاطر", "Fatir", "Pencipta", 45, "Mekah", 22),
        SurahMeta(36, "يس", "Yasin", "Yasin", 83, "Mekah", 22),
        SurahMeta(37, "الصافات", "As-Saffat", "Barisan-Barisan", 182, "Mekah", 23),
        SurahMeta(38, "ص", "Sad", "Sad", 88, "Mekah", 23),
        SurahMeta(39, "الزمر", "Az-Zumar", "Rombongan-Rombongan", 75, "Mekah", 23),
        SurahMeta(40, "غافر", "Gafir", "Yang Mengampuni", 85, "Mekah", 24),
        SurahMeta(41, "فصلت", "Fussilat", "Yang Dijelaskan", 54, "Mekah", 24),
        SurahMeta(42, "الشورى", "Asy-Syura", "Musyawarah", 53, "Mekah", 25),
        SurahMeta(43, "الزخرف", "Az-Zukhruf", "Perhiasan", 89, "Mekah", 25),
        SurahMeta(44, "الدخان", "Ad-Dukhan", "Kabut", 59, "Mekah", 25),
        SurahMeta(45, "الجاثية", "Al-Jasiyah", "Yang Berlutut", 37, "Mekah", 25),
        SurahMeta(46, "الأحقاف", "Al-Ahqaf", "Bukit-Bukit Pasir", 35, "Mekah", 26),
        SurahMeta(47, "محمد", "Muhammad", "Nabi Muhammad", 38, "Madinah", 26),
        SurahMeta(48, "الفتح", "Al-Fath", "Kemenangan", 29, "Madinah", 26),
        SurahMeta(49, "الحجرات", "Al-Hujurat", "Kamar-Kamar", 18, "Madinah", 26),
        SurahMeta(50, "ق", "Qaf", "Qaf", 45, "Mekah", 26),
        SurahMeta(51, "الذاريات", "Az-Zariyat", "Angin Yang Menerbangkan", 60, "Mekah", 26),
        SurahMeta(52, "الطور", "At-Tur", "Bukit Tur", 49, "Mekah", 27),
        SurahMeta(53, "النجم", "An-Najm", "Bintang", 62, "Mekah", 27),
        SurahMeta(54, "القمر", "Al-Qamar", "Bulan", 55, "Mekah", 27),
        SurahMeta(55, "الرحمن", "Ar-Rahman", "Yang Maha Pengasih", 78, "Madinah", 27),
        SurahMeta(56, "الواقعة", "Al-Waqi'ah", "Hari Kiamat", 96, "Mekah", 27),
        SurahMeta(57, "الحديد", "Al-Hadid", "Besi", 29, "Madinah", 27),
        SurahMeta(58, "المجادلة", "Al-Mujadalah", "Gugatan", 22, "Madinah", 28),
        SurahMeta(59, "الحشر", "Al-Hasyr", "Pengusiran", 24, "Madinah", 28),
        SurahMeta(60, "الممتحنة", "Al-Mumtahanah", "Wanita Yang Diuji", 13, "Madinah", 28),
        SurahMeta(61, "الصف", "As-Saff", "Barisan", 14, "Madinah", 28),
        SurahMeta(62, "الجمعة", "Al-Jumu'ah", "Hari Jumat", 11, "Madinah", 28),
        SurahMeta(63, "المنافقون", "Al-Munafiqun", "Orang-Orang Munafik", 11, "Madinah", 28),
        SurahMeta(64, "التغابن", "At-Tagabun", "Hari Dinampakkan Kesalahan", 18, "Madinah", 28),
        SurahMeta(65, "الطلاق", "At-Talaq", "Talak", 12, "Madinah", 28),
        SurahMeta(66, "التحريم", "At-Tahrim", "Mengharamkan", 12, "Madinah", 28),
        SurahMeta(67, "الملك", "Al-Mulk", "Kerajaan", 30, "Mekah", 29),
        SurahMeta(68, "القلم", "Al-Qalam", "Pena", 52, "Mekah", 29),
        SurahMeta(69, "الحاقة", "Al-Haqqah", "Hari Kiamat", 52, "Mekah", 29),
        SurahMeta(70, "المعارج", "Al-Ma'arij", "Tempat Naik", 44, "Mekah", 29),
        SurahMeta(71, "نوح", "Nuh", "Nabi Nuh", 28, "Mekah", 29),
        SurahMeta(72, "الجن", "Al-Jinn", "Jin", 28, "Mekah", 29),
        SurahMeta(73, "المزمل", "Al-Muzzammil", "Orang Yang Berselimut", 20, "Mekah", 29),
        SurahMeta(74, "المدثر", "Al-Muddassir", "Orang Yang Berkemul", 56, "Mekah", 29),
        SurahMeta(75, "القيامة", "Al-Qiyamah", "Hari Kiamat", 40, "Mekah", 29),
        SurahMeta(76, "الإنسان", "Al-Insan", "Manusia", 31, "Madinah", 29),
        SurahMeta(77, "المرسلات", "Al-Mursalat", "Malaikat Yang Diutus", 50, "Mekah", 29),
        SurahMeta(78, "النبأ", "An-Naba'", "Berita Besar", 40, "Mekah", 30),
        SurahMeta(79, "النازعات", "An-Nazi'at", "Malaikat Yang Mencabut", 46, "Mekah", 30),
        SurahMeta(80, "عبس", "'Abasa", "Ia Bermuka Masam", 42, "Mekah", 30),
        SurahMeta(81, "التكوير", "At-Takwir", "Menggulung", 29, "Mekah", 30),
        SurahMeta(82, "الانفطار", "Al-Infitar", "Terbelah", 19, "Mekah", 30),
        SurahMeta(83, "المطففين", "Al-Mutaffifin", "Orang-Orang Yang Curang", 36, "Mekah", 30),
        SurahMeta(84, "الانشقاق", "Al-Insyiqaq", "Terbelah", 25, "Mekah", 30),
        SurahMeta(85, "البروج", "Al-Buruj", "Gugusan Bintang", 22, "Mekah", 30),
        SurahMeta(86, "الطارق", "At-Tariq", "Yang Datang Di Malam Hari", 17, "Mekah", 30),
        SurahMeta(87, "الأعلى", "Al-A'la", "Yang Paling Tinggi", 19, "Mekah", 30),
        SurahMeta(88, "الغاشية", "Al-Gasyiyah", "Hari Pembalasan", 26, "Mekah", 30),
        SurahMeta(89, "الفجر", "Al-Fajr", "Fajar", 30, "Mekah", 30),
        SurahMeta(90, "البلد", "Al-Balad", "Negeri", 20, "Mekah", 30),
        SurahMeta(91, "الشمس", "Asy-Syams", "Matahari", 15, "Mekah", 30),
        SurahMeta(92, "الليل", "Al-Lail", "Malam", 21, "Mekah", 30),
        SurahMeta(93, "الضحى", "Ad-Duha", "Waktu Duha", 11, "Mekah", 30),
        SurahMeta(94, "الشرح", "Asy-Syarh", "Lapang", 8, "Mekah", 30),
        SurahMeta(95, "التين", "At-Tin", "Buah Tin", 8, "Mekah", 30),
        SurahMeta(96, "العلق", "Al-'Alaq", "Segumpal Darah", 19, "Mekah", 30),
        SurahMeta(97, "القدر", "Al-Qadr", "Kemuliaan", 5, "Mekah", 30),
        SurahMeta(98, "البينة", "Al-Bayyinah", "Pembuktian", 8, "Madinah", 30),
        SurahMeta(99, "الزلزلة", "Az-Zalzalah", "Kegoncangan", 8, "Madinah", 30),
        SurahMeta(100, "العاديات", "Al-'Adiyat", "Kuda Perang Yang Berlari Kencang", 11, "Mekah", 30),
        SurahMeta(101, "القارعة", "Al-Qari'ah", "Hari Kiamat", 11, "Mekah", 30),
        SurahMeta(102, "التكاثر", "At-Takasur", "Bermegah-Megahan", 8, "Mekah", 30),
        SurahMeta(103, "العصر", "Al-'Asr", "Masa", 3, "Mekah", 30),
        SurahMeta(104, "الهمزة", "Al-Humazah", "Pengumpat", 9, "Mekah", 30),
        SurahMeta(105, "الفيل", "Al-Fil", "Gajah", 5, "Mekah", 30),
        SurahMeta(106, "قريش", "Quraisy", "Suku Quraisy", 4, "Mekah", 30),
        SurahMeta(107, "الماعون", "Al-Ma'un", "Barang-Barang Berguna", 7, "Mekah", 30),
        SurahMeta(108, "الكوثر", "Al-Kausar", "Nikmat Yang Berlimpah", 3, "Mekah", 30),
        SurahMeta(109, "الكافرون", "Al-Kafirun", "Orang-Orang Kafir", 6, "Mekah", 30),
        SurahMeta(110, "النصر", "An-Nasr", "Pertolongan", 3, "Madinah", 30),
        SurahMeta(111, "المسد", "Al-Lahab", "Gejolak Api", 5, "Mekah", 30),
        SurahMeta(112, "الإخلاص", "Al-Ikhlas", "Ikhlas", 4, "Mekah", 30),
        SurahMeta(113, "الفلق", "Al-Falaq", "Waktu Subuh", 5, "Mekah", 30),
        SurahMeta(114, "الناس", "An-Nas", "Manusia", 6, "Mekah", 30)
    )

    val all30Juz: List<JuzMeta> = listOf(
        JuzMeta(1, "الجزء ١", "Al-Fatihah 1 – Al-Baqarah 141", 1),
        JuzMeta(2, "الجزء ٢", "Al-Baqarah 142 – Al-Baqarah 252", 2),
        JuzMeta(3, "الجزء ٣", "Al-Baqarah 253 – Ali 'Imran 92", 2),
        JuzMeta(4, "الجزء ٤", "Ali 'Imran 93 – An-Nisa' 23", 3),
        JuzMeta(5, "الجزء ٥", "An-Nisa' 24 – An-Nisa' 147", 4),
        JuzMeta(6, "الجزء ٦", "An-Nisa' 148 – Al-Ma'idah 81", 4),
        JuzMeta(7, "الجزء ٧", "Al-Ma'idah 82 – Al-An'am 110", 5),
        JuzMeta(8, "الجزء ٨", "Al-An'am 111 – Al-A'raf 87", 6),
        JuzMeta(9, "الجزء ٩", "Al-A'raf 88 – Al-Anfal 40", 7),
        JuzMeta(10, "الجزء ١٠", "Al-Anfal 41 – At-Taubah 92", 8),
        JuzMeta(11, "الجزء ١١", "At-Taubah 93 – Hud 5", 9),
        JuzMeta(12, "الجزء ١٢", "Hud 6 – Yusuf 52", 11),
        JuzMeta(13, "الجزء ١٣", "Yusuf 53 – Ibrahim 52", 12),
        JuzMeta(14, "الجزء ١٤", "Al-Hijr 1 – An-Nahl 128", 15),
        JuzMeta(15, "الجزء ١٥", "Al-Isra' 1 – Al-Kahf 74", 17),
        JuzMeta(16, "الجزء ١٦", "Al-Kahf 75 – Taha 135", 18),
        JuzMeta(17, "الجزء ١٧", "Al-Anbiya' 1 – Al-Hajj 78", 21),
        JuzMeta(18, "الجزء ١٨", "Al-Mu'minun 1 – Al-Furqan 20", 23),
        JuzMeta(19, "الجزء ١٩", "Al-Furqan 21 – An-Naml 55", 25),
        JuzMeta(20, "الجزء ٢٠", "An-Naml 56 – Al-'Ankabut 45", 27),
        JuzMeta(21, "الجزء ٢١", "Al-'Ankabut 46 – Al-Ahzab 30", 29),
        JuzMeta(22, "الجزء ٢٢", "Al-Ahzab 31 – Yasin 27", 33),
        JuzMeta(23, "الجزء ٢٣", "Yasin 28 – Az-Zumar 31", 36),
        JuzMeta(24, "الجزء ٢٤", "Az-Zumar 32 – Fussilat 46", 39),
        JuzMeta(25, "الجزء ٢٥", "Fussilat 47 – Al-Jasiyah 37", 41),
        JuzMeta(26, "الجزء ٢٦", "Al-Ahqaf 1 – Az-Zariyat 30", 46),
        JuzMeta(27, "الجزء ٢٧", "Az-Zariyat 31 – Al-Hadid 29", 51),
        JuzMeta(28, "الجزء ٢٨", "Al-Mujadalah 1 – At-Tahrim 12", 58),
        JuzMeta(29, "الجزء ٢٩", "Al-Mulk 1 – Al-Mursalat 50", 67),
        JuzMeta(30, "الجزء ٣٠", "An-Naba' 1 – An-Nas 6", 78)
    )

    val dailyAyatList: List<Triple<String, String, String>> = listOf(
        Triple(
            "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            "Maka sesungguhnya beserta kesulitan ada kemudahan. Sesungguhnya beserta kesulitan itu ada kemudahan.",
            "QS. Asy-Syarh: 5–6"
        ),
        Triple(
            "وَمَنْ يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
            "Dan barang siapa bertawakal kepada Allah, niscaya Allah akan mencukupkan (keperluan)nya.",
            "QS. At-Talaq: 3"
        ),
        Triple(
            "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            "Maka ingatlah kepada-Ku, Aku pun akan ingat kepadamu. Bersyukurlah kepada-Ku, dan janganlah kamu ingkar kepada-Ku.",
            "QS. Al-Baqarah: 152"
        ),
        Triple(
            "الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُمْ بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            "Orang-orang yang beriman dan hati mereka menjadi tenteram dengan mengingat Allah. Ingatlah, hanya dengan mengingat Allah hati menjadi tenteram.",
            "QS. Ar-Ra'd: 28"
        ),
        Triple(
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            "Ya Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, dan lindungilah kami dari azab neraka.",
            "QS. Al-Baqarah: 201"
        )
    )

    val offlineFallbackVerses: Map<Int, List<AyahItem>> = mapOf(
        1 to listOf(
            AyahItem(1, "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", "Bismillāhir-raḥmānir-raḥīm(i).", "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang.", tafsir = "Memulai setiap amal kebaikan dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang."),
            AyahItem(2, "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَۙ", "Al-ḥamdu lillāhi rabbil-‘ālamīn(a).", "Segala puji bagi Allah, Tuhan seluruh alam,"),
            AyahItem(3, "الرَّحْمٰنِ الرَّحِيْمِۙ", "Ar-raḥmānir-raḥīm(i).", "Yang Maha Pengasih, Maha Penyayang,"),
            AyahItem(4, "مٰلِكِ يَوْمِ الدِّيْنِۗ", "Māliki yaumid-dīn(i).", "Pemilik hari pembalasan."),
            AyahItem(5, "اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَعِيْنُۗ", "Iyyāka na‘budu wa iyyāka nasta‘īn(u).", "Hanya kepada Engkaulah kami menyembah dan hanya kepada Engkaulah kami mohon pertolongan."),
            AyahItem(6, "اِهْدِنَا الصِّرَاطَ الْمُسْتَقِيْمَۙ", "Ihdinaṣ-ṣirāṭal-mustaqīm(a).", "Tunjukilah kami jalan yang lurus,"),
            AyahItem(7, "صِرَاطَ الَّذِيْنَ اَنْعَمْتَ عَلَيْهِمْ ەۙ غَيْرِ الْمَغْضُوْبِ عَلَيْهِمْ وَلَا الضَّاۤلِّيْنَ", "Ṣirāṭal-lażīna an‘amta ‘alaihim, gairil-magḍūbi ‘alaihim wa laḍ-ḍāllīn(a).", "(yaitu) jalan orang-orang yang telah Engkau beri nikmat kepadanya; bukan (jalan) mereka yang dimurkai, dan bukan (pula jalan) mereka yang sesat.")
        ),
        103 to listOf(
            AyahItem(1, "وَالْعَصْرِۙ", "Wal-‘aṣr(i).", "Demi masa,"),
            AyahItem(2, "اِنَّ الْاِنْسَانَ لَفِيْ خُسْرٍۙ", "Innal-insāna lafī khusr(in).", "sungguh, manusia berada dalam kerugian,"),
            AyahItem(3, "اِلَّا الَّذِيْنَ اٰمَنُوْا وَعَمِلُوا الصّٰلِحٰتِ وَتَوَاصَوْا بِالْحَقِّ ەۙ وَتَوَاصَوْا بِالصَّبْرِ", "Illal-lażīna āmanū wa ‘amiluṣ-ṣāliḥāti wa tawāṣau bil-ḥaqqi wa tawāṣau biṣ-ṣabr(i).", "kecuali orang-orang yang beriman dan mengerjakan kebajikan serta saling menasihati untuk kebenaran dan saling menasihati untuk kesabaran.")
        ),
        108 to listOf(
            AyahItem(1, "اِنَّآ اَعْطَيْنٰكَ الْكَوْثَرَۗ", "Innā a‘ṭainākal-kauṡar(a).", "Sungguh, Kami telah memberimu (Muhammad) nikmat yang banyak."),
            AyahItem(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْۗ", "Faṣalli lirabbika wanḥar.", "Maka laksanakanlah salat karena Tuhanmu, dan berkurbanlah (sebagai ibadah dan mendekatkan diri kepada Allah)."),
            AyahItem(3, "اِنَّ شَانِئَكَ هُوَ الْاَبْتَرُ", "Inna syāni'aka huwal-abtar(u).", "Sungguh, orang-orang yang membencimu dialah yang terputus (dari rahmat Allah).", asbabunNuzul = "Diturunkan berkenaan dengan kaum musyrikin yang mengejek Nabi Muhammad SAW sebagai orang yang terputus keturunannya setelah wafatnya putra beliau.")
        ),
        112 to listOf(
            AyahItem(1, "قُلْ هُوَ اللّٰهُ اَحَدٌۚ", "Qul huwallāhu aḥad(un).", "Katakanlah (Muhammad), \"Dialah Allah, Yang Maha Esa.", asbabunNuzul = "Kaum musyrikin bertanya kepada Nabi Muhammad SAW tentang sifat-sifat Tuhan, maka turunlah Surah Al-Ikhlas menegaskan tauhid murni."),
            AyahItem(2, "اَللّٰهُ الصَّمَدُۚ", "Allāhuṣ-ṣamad(u).", "Allah tempat meminta segala sesuatu."),
            AyahItem(3, "لَمْ يَلِدْ وَلَمْ يُوْلَدْۙ", "Lam yalid wa lam yūlad.", "(Allah) tidak beranak dan tidak pula diperanakkan."),
            AyahItem(4, "وَلَمْ يَكُنْ لَّهٗ كُفُوًا اَحَدٌ", "Wa lam yakul lahū kufuwan aḥad(un).", "Dan tidak ada sesuatu yang setara dengan Dia.\"")
        ),
        113 to listOf(
            AyahItem(1, "قُلْ اَعُوْذُ بِرَبِّ الْفَلَقِۙ", "Qul a‘ūżu birabbil-falaq(i).", "Katakanlah, \"Aku berlindung kepada Tuhan yang menguasai subuh (fajar),"),
            AyahItem(2, "مِنْ شَرِّ مَا خَلَقَۙ", "Min syarri mā khalaq(a).", "dari kejahatan (makhluk yang) Dia ciptakan,"),
            AyahItem(3, "وَمِنْ شَرِّ غَاسِقٍ اِذَا وَقَبَۙ", "Wa min syarri gāsiqin iżā waqab(a).", "dan dari kejahatan malam apabila telah gelap gulita,"),
            AyahItem(4, "وَمِنْ شَرِّ النَّفّٰثٰتِ فِى الْعُقَدِۙ", "Wa min syarrin-naffāṡāti fil-‘uqad(i).", "dan dari kejahatan (perempuan-perempuan) penyihir yang meniup pada buhul-buhul (talinya),"),
            AyahItem(5, "وَمِنْ شَرِّ حَاسِدٍ اِذَا حَسَدَ", "Wa min syarri ḥāsidin iżā ḥasad(a).", "dan dari kejahatan orang yang dengki apabila dia dengki.\"")
        ),
        114 to listOf(
            AyahItem(1, "قُلْ اَعُوْذُ بِرَبِّ النَّاسِۙ", "Qul a‘ūżu birabbin-nās(i).", "Katakanlah, \"Aku berlindung kepada Tuhannya manusia,"),
            AyahItem(2, "مَلِكِ النَّاسِۙ", "Malikin-nās(i).", "Raja manusia,"),
            AyahItem(3, "اِلٰهِ النَّاسِۙ", "Ilāhin-nās(i).", "sembahan manusia,"),
            AyahItem(4, "مِنْ شَرِّ الْوَسْوَاسِ ەۙ الْخَنَّاسِۙ", "Min syarril-waswāsil-khannās(i).", "dari kejahatan (bisikan) setan yang bersembunyi,"),
            AyahItem(5, "الَّذِيْ يُوَسْوِسُ فِيْ صُدُوْرِ النَّاسِۙ", "Allażī yuwaswisu fī ṣudūrin-nās(i).", "yang membisikkan (kejahatan) ke dalam dada manusia,"),
            AyahItem(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "Minal-jinnati wan-nās(i).", "dari (golongan) jin dan manusia.\"")
        )
    )
}
