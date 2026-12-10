package com.example.data.content

data class PrayerGuideStep(
    val id: String,
    val stepNumber: Int,
    val section: String, // "Dasar Hukum", "Wudu", "Gerakan & Bacaan Salat", "Zikir"
    val title: String,
    val postureGuide: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val explanation: String,
    val reference: String
)

object PrayerGuideData {
    val allSteps: List<PrayerGuideStep> = listOf(
        PrayerGuideStep(
            id = "syarat-wajib",
            stepNumber = 1,
            section = "Dasar Hukum",
            title = "Syarat Wajib Salat",
            postureGuide = "Persiapan diri sebelum menunaikan kewajiban salat",
            arabic = "وَأَقِيمُوا الصَّلَاةَ وَآتُوا الزَّكَاةَ",
            latin = "Wa aqīmuṣ-ṣalāta wa ātuz-zakāh.",
            translation = "Dan dirikanlah salat serta tunaikanlah zakat.",
            explanation = "Syarat wajib salat ada 3: (1) Beragama Islam, (2) Baligh (dewasa menurut syariat), dan (3) Berakal sehat (tidak gila atau hilang kesadaran).",
            reference = "QS. Al-Baqarah: 43 & Kitab Fikih Sunnah"
        ),
        PrayerGuideStep(
            id = "syarat-sah",
            stepNumber = 2,
            section = "Dasar Hukum",
            title = "Syarat Sah Salat",
            postureGuide = "Pastikan kesucian diri, pakaian, tempat, waktu, dan kiblat",
            arabic = "فَوَلِّ وَجْهَكَ شَطْرَ الْمَسْجِدِ الْحَرَامِ",
            latin = "Fawalli wajhaka syaṭral-masjidil-ḥarām.",
            translation = "Maka hadapkanlah wajahmu ke arah Masjidilharam.",
            explanation = "Syarat sah salat: (1) Suci dari hadas kecil & besar, (2) Suci badan, pakaian, dan tempat dari najis, (3) Menutup aurat, (4) Telah masuk waktu salat, dan (5) Menghadap kiblat.",
            reference = "QS. Al-Baqarah: 144 & HR. Bukhari-Muslim"
        ),
        PrayerGuideStep(
            id = "rukun-salat",
            stepNumber = 3,
            section = "Dasar Hukum",
            title = "13 Rukun Salat",
            postureGuide = "Rangkaian pokok yang wajib dikerjakan secara berurutan (tartib)",
            arabic = "صَلُّوا كَمَا رَأَيْتُمُونِي أُصَلِّي",
            latin = "Ṣallū kamā ra'aitumūnī uṣallī.",
            translation = "Salatlah kalian sebagaimana kalian melihat aku salat.",
            explanation = "Rukun salat: (1) Niat, (2) Berdiri bagi yang mampu, (3) Takbiratul ihram, (4) Membaca Al-Fatihah, (5) Rukuk + tuma'ninah, (6) Iktidal + tuma'ninah, (7) Sujud + tuma'ninah, (8) Duduk di antara dua sujud + tuma'ninah, (9) Duduk tasyahud akhir, (10) Membaca tasyahud akhir, (11) Selawat Nabi, (12) Salam pertama, (13) Tartib.",
            reference = "HR. Bukhari no. 631"
        ),
        PrayerGuideStep(
            id = "pembatal-salat",
            stepNumber = 4,
            section = "Dasar Hukum",
            title = "Perkara yang Membatalkan Salat",
            postureGuide = "Hal-hal yang harus dihindari selama berada di dalam salat",
            arabic = "إِنَّ هَذِهِ الصَّلَاةَ لَا يَصْلُحُ فِيهَا شَيْءٌ مِنْ كَلَامِ النَّاسِ",
            latin = "Inna hāżihiṣ-ṣalāta lā yaṣluḥu fīhā syai'un min kalāmin-nās.",
            translation = "Sesungguhnya di dalam salat ini tidak pantas ada sedikit pun ucapan manusia.",
            explanation = "Salat batal apabila: berhadas (buang angin/kecil), terkena najis yang tidak dimaafkan, berbicara sengaja di luar bacaan salat, makan/minum, tertawa terbahak-bahak, terbuka aurat dengan sengaja, membelakangi kiblat, atau bergerak 3 kali berturut-turut di luar gerakan salat.",
            reference = "HR. Muslim no. 537"
        ),
        PrayerGuideStep(
            id = "wudu",
            stepNumber = 5,
            section = "Wudu",
            title = "Tata Cara Wudu",
            postureGuide = "Niat, basuh wajah, tangan hingga siku, usap kepala & telinga, basuh kaki hingga mata kaki",
            arabic = "نَوَيْتُ الْوُضُوءَ لِرَفْعِ الْحَدَثِ الْأَصْغَرِ فَرْضًا لِلَّهِ تَعَالَى",
            latin = "Nawaitul-wuḍū'a liraf‘il-ḥadaṡil-aṣgari farḍan lillāhi ta‘ālā.",
            translation = "Aku niat berwudu untuk menghilangkan hadas kecil, fardu karena Allah Ta'ala.",
            explanation = "Urutan wudu: (1) Niat & Bismillah, (2) Cuci telapak tangan 3x, (3) Berkumur & hirup air ke hidung 3x, (4) Basuh seluruh wajah 3x, (5) Basuh kedua tangan sampai siku 3x, (6) Usap kepala & telinga, (7) Basuh kedua kaki hingga mata kaki 3x, (8) Tertib lalu berdoa setelah wudu.",
            reference = "QS. Al-Ma'idah: 6 & HR. Bukhari no. 159"
        ),
        PrayerGuideStep(
            id = "niat-salat",
            stepNumber = 6,
            section = "Gerakan & Bacaan Salat",
            title = "Niat Salat (Contoh Subuh)",
            postureGuide = "Berdiri tegak menghadap kiblat, pandangan ke tempat sujud",
            arabic = "أُصَلِّي فَرْضَ الصُّبْحِ رَكْعَتَيْنِ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            latin = "Uṣallī farḍaṣ-ṣubḥi rak‘ataini mustaqbilal-qiblati adā'an lillāhi ta‘ālā.",
            translation = "Aku niat salat fardu Subuh dua rakaat menghadap kiblat karena Allah Ta'ala.",
            explanation = "Niat dilakukan di dalam hati bersamaan dengan takbiratul ihram. Untuk Zuhur, Asar, dan Isya jumlah rakaatnya 4 rakaat; Magrib 3 rakaat; Subuh 2 rakaat.",
            reference = "HR. Bukhari no. 1 (Innamal a'malu binniyat)"
        ),
        PrayerGuideStep(
            id = "takbiratul-ihram",
            stepNumber = 7,
            section = "Gerakan & Bacaan Salat",
            title = "Takbiratul Ihram",
            postureGuide = "Angkat kedua tangan sejajar bahu atau daun telinga, telapak tangan menghadap kiblat, lalu bersedekap di dada",
            arabic = "اللَّهُ أَكْبَرُ",
            latin = "Allāhu Akbar.",
            translation = "Allah Mahabesar.",
            explanation = "Ucapkan 'Allahu Akbar' dengan jelas dan khusyuk sambil meletakkan tangan kanan di atas tangan kiri di dada/perut bagian atas.",
            reference = "HR. Bukhari no. 735 & Muslim no. 390"
        ),
        PrayerGuideStep(
            id = "doa-iftitah",
            stepNumber = 8,
            section = "Gerakan & Bacaan Salat",
            title = "Doa Iftitah",
            postureGuide = "Berdiri tegak bersedekap setelah takbiratul ihram pada rakaat pertama",
            arabic = "اللَّهُمَّ بَاعِدْ بَيْنِي وَبَيْنَ خَطَايَايَ كَمَا بَاعَدْتَ بَيْنَ الْمَشْرِقِ وَالْمَغْرِبِ، اللَّهُمَّ نَقِّنِي مِنْ خَطَايَايَ كَمَا يُنَقَّى الثَّوْبُ الْأَبْيَضُ مِنَ الدَّنَسِ",
            latin = "Allāhumma bā‘id bainī wa baina khaṭāyāya kamā bā‘adta bainal-masyriqi wal-magrib. Allāhumma naqqinī min khaṭāyāya kamā yunaqqaṡ-ṡaubul-abyaḍu minad-danas.",
            translation = "Ya Allah, jauhkanlah aku dari kesalahan-kesalahanku sebagaimana Engkau menjauhkan timur dan barat. Ya Allah, bersihkanlah aku dari kesalahan sebagaimana kain putih dibersihkan dari kotoran.",
            explanation = "Membaca doa iftitah hukumnya sunah muakkad pada rakaat pertama sebelum membaca Surah Al-Fatihah. Boleh pula membaca versi 'Allahu Akbar kabira...'.",
            reference = "HR. Bukhari no. 744 & Muslim no. 598"
        ),
        PrayerGuideStep(
            id = "alfatihah",
            stepNumber = 9,
            section = "Gerakan & Bacaan Salat",
            title = "Membaca Surah Al-Fatihah",
            postureGuide = "Tetap berdiri tegak bersedekap, baca dengan tartil di setiap rakaat",
            arabic = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ ۝ اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَ",
            latin = "Bismillāhir-raḥmānir-raḥīm. Al-ḥamdu lillāhi rabbil-‘ālamīn...",
            translation = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah, Tuhan seluruh alam...",
            explanation = "Al-Fatihah adalah rukun salat yang wajib dibaca pada setiap rakaat. Tutup dengan mengucapkan 'Āmīn' setelah ayat ketujuh.",
            reference = "HR. Bukhari no. 756 & Muslim no. 394"
        ),
        PrayerGuideStep(
            id = "surah-pendek",
            stepNumber = 10,
            section = "Gerakan & Bacaan Salat",
            title = "Membaca Surah Pendek",
            postureGuide = "Berdiri tegak pada rakaat ke-1 dan ke-2 setelah membaca Al-Fatihah",
            arabic = "قُلْ هُوَ اللّٰهُ اَحَدٌ ۝ اَللّٰهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُوْلَدْ ۝ وَلَمْ يَكُنْ لَّهٗ كُفُوًا اَحَدٌ",
            latin = "Qul huwallāhu aḥad. Allāhuṣ-ṣamad. Lam yalid wa lam yūlad. Wa lam yakul lahū kufuwan aḥad.",
            translation = "Katakanlah (Muhammad), Dialah Allah Yang Maha Esa. Allah tempat meminta segala sesuatu. Dia tidak beranak dan tidak pula diperanakkan. Dan tidak ada sesuatu yang setara dengan Dia.",
            explanation = "Membaca surah atau ayat Al-Qur'an setelah Al-Fatihah hukumnya sunah pada rakaat pertama dan kedua.",
            reference = "QS. Al-Ikhlas: 1–4 & HR. Bukhari"
        ),
        PrayerGuideStep(
            id = "rukuk",
            stepNumber = 11,
            section = "Gerakan & Bacaan Salat",
            title = "Rukuk dengan Tuma'ninah",
            postureGuide = "Membungkuk 90° hingga punggung lurus rata, kedua tangan memegang lutut, pandangan ke bawah",
            arabic = "سُبْحَانَ رَبِّيَ الْعَظِيمِ وَبِحَمْدِهِ",
            latin = "Subḥāna rabbiyal-‘aẓīmi wa biḥamdih (3x).",
            translation = "Mahasuci Tuhanku Yang Maha Agung dan segala puji bagi-Nya.",
            explanation = "Pastikan punggung rata dan diam sejenak (tuma'ninah) sambil membaca tasbih rukuk minimal 1–3 kali.",
            reference = "HR. Abu Dawud no. 870 & Muslim no. 772"
        ),
        PrayerGuideStep(
            id = "iktidal",
            stepNumber = 12,
            section = "Gerakan & Bacaan Salat",
            title = "Iktidal (Bangkit dari Rukuk)",
            postureGuide = "Bangkit berdiri tegak kembali sambil mengangkat kedua tangan, lalu luruskan ke samping",
            arabic = "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ ۝ رَبَّنَا وَلَكَ الْحَمْدُ",
            latin = "Sami‘allāhu liman ḥamidah. Rabbanā wa lakal-ḥamd.",
            translation = "Allah mendengar orang yang memuji-Nya. Ya Tuhan kami, bagi-Mu segala puji.",
            explanation = "Berdirilah tegak dengan tenang (tuma'ninah) sebelum turun menuju sujud.",
            reference = "HR. Bukhari no. 789 & Muslim no. 411"
        ),
        PrayerGuideStep(
            id = "sujud",
            stepNumber = 13,
            section = "Gerakan & Bacaan Salat",
            title = "Sujud dengan Tuma'ninah",
            postureGuide = "Tempelkan 7 anggota sujud: dahi+hidung, 2 telapak tangan, 2 lutut, dan ujung jari 2 kaki ke lantai",
            arabic = "سُبْحَانَ رَبِّيَ الْأَعْلَى وَبِحَمْدِهِ",
            latin = "Subḥāna rabbiyal-a‘lā wa biḥamdih (3x).",
            translation = "Mahasuci Tuhanku Yang Maha Tinggi dan segala puji bagi-Nya.",
            explanation = "Sujud adalah saat hamba paling dekat dengan Allah. Renggangkan lengan dari lambung dan arahkan jari kaki ke kiblat.",
            reference = "HR. Muslim no. 482 & Bukhari no. 812"
        ),
        PrayerGuideStep(
            id = "duduk-antara-dua-sujud",
            stepNumber = 14,
            section = "Gerakan & Bacaan Salat",
            title = "Duduk di Antara Dua Sujud",
            postureGuide = "Duduk iftirasy: telapak kaki kiri diduduki, telapak kaki kanan ditegakkan, tangan di atas paha",
            arabic = "رَبِّ اغْفِرْ لِي وَارْحَمْنِي وَاجْبُرْنِي وَارْفَعْنِي وَارْزُقْنِي وَاهْدِنِي وَعَافِنِي وَاعْفُ عَنِّي",
            latin = "Rabbigfir lī warḥamnī wajburnī warfa‘nī warzuqnī wahdinī wa ‘āfinī wa‘fu ‘annī.",
            translation = "Ya Tuhanku, ampunilah aku, rahmatilah aku, cukupilah kekuranganku, angkatlah derajatku, berilah aku rezeki, berilah aku petunjuk, sehatkanlah aku, dan maafkanlah aku.",
            explanation = "Dilakukan dengan tenang di antara sujud pertama dan sujud kedua pada setiap rakaat.",
            reference = "HR. Abu Dawud no. 850 & At-Tirmidzi no. 284"
        ),
        PrayerGuideStep(
            id = "tahiyat-awal",
            stepNumber = 15,
            section = "Gerakan & Bacaan Salat",
            title = "Tahiyat (Tasyahud) Awal",
            postureGuide = "Duduk iftirasy pada rakaat ke-2 (untuk salat 3 atau 4 rakaat), jari telunjuk kanan menunjuk",
            arabic = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            latin = "At-taḥiyyātu lillāhi waṣ-ṣalawātu waṭ-ṭayyibāt. As-salāmu ‘alaika ayyuhan-nabiyyu wa raḥmatullāhi wa barakātuh. As-salāmu ‘alainā wa ‘alā ‘ibādillāhiṣ-ṣāliḥīn. Asyhadu allā ilāha illallāh wa asyhadu anna Muḥammadan ‘abduhū wa rasūluh.",
            translation = "Segala kehormatan, keberkahan, dan kebaikan adalah milik Allah. Semoga keselamatan, rahmat Allah, dan berkah-Nya tercurah kepadamu wahai Nabi. Keselamatan semoga tercurah kepada kami dan hamba-hamba Allah yang saleh. Aku bersaksi tiada Tuhan selain Allah dan Muhammad adalah hamba serta utusan-Nya.",
            explanation = "Setelah syahadat pada tahiyat awal, membaca selawat Nabi singkat lalu berdiri kembali untuk rakaat ketiga.",
            reference = "HR. Bukhari no. 831 & Muslim no. 402"
        ),
        PrayerGuideStep(
            id = "tahiyat-akhir",
            stepNumber = 16,
            section = "Gerakan & Bacaan Salat",
            title = "Tahiyat Akhir & Selawat Ibrahimiyah",
            postureGuide = "Duduk tawarruk: kaki kiri diselipkan di bawah kaki kanan, pinggul menempel di lantai",
            arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            latin = "Allāhumma ṣalli ‘alā Muḥammad wa ‘alā āli Muḥammad, kamā ṣallaita ‘alā Ibrāhīm wa ‘alā āli Ibrāhīm, innaka ḥamīdum-majīd...",
            translation = "Ya Allah, limpahkanlah rahmat kepada Muhammad dan keluarga Muhammad sebagaimana Engkau limpahkan rahmat kepada Ibrahim dan keluarga Ibrahim. Sesungguhnya Engkau Maha Terpuji lagi Maha Mulia.",
            explanation = "Membaca tasyahud lengkap dilanjutkan selawat Ibrahimiyah serta doa perlindungan dari fitnah Dajjal dan azab kubur sebelum salam.",
            reference = "HR. Bukhari no. 3370 & Muslim no. 406"
        ),
        PrayerGuideStep(
            id = "salam",
            stepNumber = 17,
            section = "Gerakan & Bacaan Salat",
            title = "Salam",
            postureGuide = "Menoleh ke kanan hingga pipi kanan terlihat dari belakang, lalu menoleh ke kiri",
            arabic = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
            latin = "As-salāmu ‘alaikum wa raḥmatullāh.",
            translation = "Semoga keselamatan dan rahmat Allah tercurah kepada kalian.",
            explanation = "Salam pertama ke arah kanan merupakan rukun penutup salat, dan salam kedua ke arah kiri hukumnya sunah.",
            reference = "HR. Muslim no. 582 & Abu Dawud no. 996"
        ),
        PrayerGuideStep(
            id = "zikir-setelah-salat",
            stepNumber = 18,
            section = "Zikir",
            title = "Zikir Setelah Salat Fardu",
            postureGuide = "Duduk tenang setelah salam, memperbanyak istighfar, tasbih, tahmid, dan takbir",
            arabic = "أَسْتَغْفِرُ اللَّهَ (٣×) اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            latin = "Astaghfirullāh (3x). Allāhumma antas-salām wa minkas-salām tabārakta yā żal-jalāli wal-ikrām.",
            translation = "Aku memohon ampun kepada Allah (3x). Ya Allah, Engkaulah Maha Sejahtera dan dari-Mu kesejahteraan, Mahaberkah Engkau wahai Pemilik keagungan dan kemuliaan.",
            explanation = "Dilanjutkan membaca Ayat Kursi (QS. 2:255), serta membaca Subhanallah 33x, Alhamdulillah 33x, Allahu Akbar 33x, dan ditutup Lā ilāha illallāh waḥdahū lā syarīka lah.",
            reference = "HR. Muslim no. 591 & 597"
        )
    )
}
