package com.example.data.content

data class DuaItem(
    val id: String,
    val category: String,
    val title: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val source: String
)

data class TasbihPreset(
    val id: String,
    val title: String,
    val arabic: String,
    val latin: String,
    val meaning: String,
    val defaultTarget: Int
)

object DuasAndDhikrData {
    val tasbihPresets: List<TasbihPreset> = listOf(
        TasbihPreset("subhanallah", "Tasbih", "سُبْحَانَ اللَّهِ", "Subḥānallāh", "Mahasuci Allah", 33),
        TasbihPreset("alhamdulillah", "Tahmid", "الْحَمْدُ لِلَّهِ", "Alḥamdulillāh", "Segala puji bagi Allah", 33),
        TasbihPreset("allahuakbar", "Takbir", "اللَّهُ أَكْبَرُ", "Allāhu Akbar", "Allah Mahabesar", 33),
        TasbihPreset("istighfar", "Istighfar", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ", "Astaghfirullāhal-‘aẓīm", "Aku memohon ampun kepada Allah Yang Maha Agung", 100),
        TasbihPreset("tahlil", "Tahlil", "لَا إِلَهَ إِلَّا اللَّهُ", "Lā ilāha illallāh", "Tiada Tuhan yang berhak disembah selain Allah", 100),
        TasbihPreset("sholawat", "Selawat Nabi", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Allāhumma ṣalli ‘alā Muḥammad", "Ya Allah, limpahkanlah rahmat kepada Nabi Muhammad", 100),
        TasbihPreset("hawqalah", "Hauqalah", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "Lā ḥaula wa lā quwwata illā billāh", "Tiada daya dan upaya melainkan dengan pertolongan Allah", 33)
    )

    val allDuas: List<DuaItem> = listOf(
        DuaItem(
            id = "doa-tidur",
            category = "Sebelum Tidur",
            title = "Doa Sebelum Tidur",
            arabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            latin = "Bismikallāhumma amūtu wa aḥyā.",
            translation = "Dengan nama-Mu ya Allah, aku mati (tidur) dan aku hidup (bangun).",
            source = "HR. Bukhari no. 6324"
        ),
        DuaItem(
            id = "doa-bangun",
            category = "Bangun Tidur",
            title = "Doa Bangun Tidur",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            latin = "Alḥamdulillāhillażī aḥyānā ba‘da mā amātanā wa ilaihin-nusyūr.",
            translation = "Segala puji bagi Allah yang telah menghidupkan kami setelah mematikan kami, dan hanya kepada-Nya kami dikembalikan.",
            source = "HR. Bukhari no. 6312"
        ),
        DuaItem(
            id = "doa-sebelum-makan",
            category = "Makan & Minum",
            title = "Doa Sebelum Makan",
            arabic = "بِسْمِ اللَّهِ، اللَّهُمَّ بَارِكْ لَنَا فِيمَا رَزَقْتَنَا وَقِنَا عَذَابَ النَّارِ",
            latin = "Bismillāh, Allāhumma bārik lanā fīmā razaqtanā wa qinā ‘ażāban-nār.",
            translation = "Dengan menyebut nama Allah. Ya Allah, berkahilah kami pada rezeki yang telah Engkau berikan dan lindungilah kami dari siksa neraka.",
            source = "HR. Bukhari no. 5376 (Bismillah) & HR. Ibnus Sunni"
        ),
        DuaItem(
            id = "doa-sesudah-makan",
            category = "Makan & Minum",
            title = "Doa Sesudah Makan",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            latin = "Alḥamdulillāhillażī aṭ‘amanī hāżā wa razaqanīhi min gairi ḥaulin minnī wa lā quwwah.",
            translation = "Segala puji bagi Allah yang telah memberiku makanan ini dan merezekikannya kepadaku tanpa daya dan kekuatan dariku.",
            source = "HR. Abu Dawud no. 4023 & At-Tirmidzi no. 3458"
        ),
        DuaItem(
            id = "doa-safar",
            category = "Bepergian",
            title = "Doa Naik Kendaraan & Bepergian",
            arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            latin = "Subḥānallażī sakhkhara lanā hāżā wa mā kunnā lahū muqrinīn, wa innā ilā rabbinā lamunqalibūn.",
            translation = "Mahasuci Allah yang telah menundukkan semua ini bagi kami padahal kami sebelumnya tidak mampu menguasainya, dan sesungguhnya kami akan kembali kepada Tuhan kami.",
            source = "QS. Az-Zukhruf: 13–14 & HR. Muslim no. 1342"
        ),
        DuaItem(
            id = "doa-orang-tua",
            category = "Orang Tua",
            title = "Doa untuk Kedua Orang Tua",
            arabic = "رَبِّ اغْفِرْ لِي وَلِوَالِدَيَّ وَارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            latin = "Rabbigfir lī wa liwālidayya warḥamhumā kamā rabbayānī ṣagīrā.",
            translation = "Ya Tuhanku, ampunilah aku dan kedua orang tuaku, serta sayangilah mereka sebagaimana mereka menyayangiku di waktu kecil.",
            source = "QS. Al-Isra': 24 & QS. Nuh: 28"
        ),
        DuaItem(
            id = "doa-ampun",
            category = "Memohon Ampun",
            title = "Sayyidul Istighfar (Penghulu Istighfar)",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            latin = "Allāhumma anta rabbī lā ilāha illā anta, khalaqtanī wa ana ‘abduka, wa ana ‘alā ‘ahdika wa wa‘dika mastaṭa‘tu, a‘ūżu bika min syarri mā ṣana‘tu, abū'u laka bini‘matika ‘alayya wa abū'u biżanbī fagfir lī fa innahū lā yagfiruż-żunūba illā anta.",
            translation = "Ya Allah, Engkaulah Tuhanku, tiada Tuhan selain Engkau. Engkau telah menciptakanku dan aku hamba-Mu. Aku berlindung kepada-Mu dari keburukan yang kuperbuat, aku mengakui nikmat-Mu dan mengakui dosaku, maka ampunilah aku, karena tiada yang dapat mengampuni dosa kecuali Engkau.",
            source = "HR. Bukhari no. 6306"
        ),
        DuaItem(
            id = "doa-setelah-salat",
            category = "Setelah Salat",
            title = "Doa Kebaikan Dunia & Akhirat",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            latin = "Rabbanā ātinā fid-dunyā ḥasanatan wa fil-ākhirati ḥasanatan wa qinā ‘ażāban-nār.",
            translation = "Ya Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, serta peliharalah kami dari siksa neraka.",
            source = "QS. Al-Baqarah: 201 & HR. Bukhari no. 6389"
        ),
        DuaItem(
            id = "doa-pagi-petang",
            category = "Pagi & Petang",
            title = "Zikir Pagi dan Petang (Kecukupan)",
            arabic = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ، عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            latin = "Ḥasbiyallāhu lā ilāha illā huwa, ‘alaihi tawakkaltu wa huwa rabbul-‘arsyil-‘aẓīm.",
            translation = "Cukuplah Allah bagiku, tidak ada Tuhan selain Dia. Hanya kepada-Nya aku bertawakal, dan Dia adalah Tuhan yang memiliki ‘Arsy yang agung.",
            source = "QS. At-Taubah: 129 & HR. Abu Dawud no. 5081"
        ),
        DuaItem(
            id = "doa-rezeki",
            category = "Memohon Rezeki",
            title = "Doa Memohon Ilmu, Rezeki Halal & Amal",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            latin = "Allāhumma innī as'aluka ‘ilman nāfi‘an, wa rizqan ṭayyiban, wa ‘amalan mutaqabbalan.",
            translation = "Ya Allah, sesungguhnya aku memohon kepada-Mu ilmu yang bermanfaat, rezeki yang halal lagi baik, dan amal yang diterima.",
            source = "HR. Ibnu Majah no. 925 (dibaca usai Subuh)"
        ),
        DuaItem(
            id = "doa-perlindungan",
            category = "Perlindungan",
            title = "Doa Perlindungan dari Segala Keburukan",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            latin = "Bismillāhillażī lā yaḍurru ma‘asmihī syai'un fil-arḍi wa lā fis-samā'i wa huwas-samī‘ul-‘alīm.",
            translation = "Dengan nama Allah yang bersama nama-Nya tidak ada sesuatu pun di bumi maupun di langit yang dapat membahayakan, dan Dia Maha Mendengar lagi Maha Mengetahui.",
            source = "HR. Abu Dawud no. 5088 & At-Tirmidzi no. 3388"
        ),
        DuaItem(
            id = "doa-ilmu",
            category = "Memohon Ilmu",
            title = "Doa Tambahan Ilmu & Kelapangan Hati",
            arabic = "رَبِّ زِدْنِي عِلْمًا ۝ رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي",
            latin = "Rabbi zidnī ‘ilmā. Rabbisyraḥ lī ṣadrī wa yassir lī amrī.",
            translation = "Ya Tuhanku, tambahkanlah ilmu kepadaku. Ya Tuhanku, lapangkanlah dadaku dan mudahkanlah untukku urusanku.",
            source = "QS. Taha: 114 & QS. Taha: 25–26"
        ),
        DuaItem(
            id = "doa-sakit",
            category = "Ketika Sakit",
            title = "Doa Memohon Kesembuhan",
            arabic = "اللَّهُمَّ رَبَّ النَّاسِ، أَذْهِبِ الْبَأْسَ، اشْفِ أَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            latin = "Allāhumma rabban-nās, ażhibil-ba's, isyfi antasy-syāfī, lā syifā'a illā syifā'uka, syifā'an lā yugādiru saqaman.",
            translation = "Ya Allah, Tuhan manusia, hilangkanlah penyakit ini, sembuhkanlah, Engkaulah Yang Maha Menyembuhkan. Tiada kesembuhan selain kesembuhan dari-Mu, kesembuhan yang tidak meninggalkan rasa sakit.",
            source = "HR. Bukhari no. 5743 & Muslim no. 2191"
        ),
        DuaItem(
            id = "doa-kesulitan",
            category = "Ketika Kesulitan",
            title = "Doa Saat Menghadapi Kesulitan",
            arabic = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            latin = "Lā ilāha illā anta subḥānaka innī kuntu minaẓ-ẓālimīn.",
            translation = "Tidak ada Tuhan selain Engkau, Mahasuci Engkau, sesungguhnya aku termasuk orang-orang yang zalim.",
            source = "QS. Al-Anbiya': 87 & HR. At-Tirmidzi no. 3505"
        ),
        DuaItem(
            id = "doa-masuk-masjid",
            category = "Masjid",
            title = "Doa Masuk Masjid",
            arabic = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            latin = "Allāhummaftaḥ lī abwāba raḥmatik.",
            translation = "Ya Allah, bukakanlah untukku pintu-pintu rahmat-Mu.",
            source = "HR. Muslim no. 713"
        ),
        DuaItem(
            id = "doa-keluar-masjid",
            category = "Masjid",
            title = "Doa Keluar Masjid",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            latin = "Allāhumma innī as'aluka min faḍlik.",
            translation = "Ya Allah, sesungguhnya aku memohon sebagian karunia-Mu.",
            source = "HR. Muslim no. 713"
        ),
        DuaItem(
            id = "doa-istikharah",
            category = "Istikharah",
            title = "Doa Salat Istikharah (Ringkas)",
            arabic = "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ، وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ",
            latin = "Allāhumma innī astakhīruka bi‘ilmika, wa astaqdiruka biqudratika, wa as'aluka min faḍlikal-‘aẓīm.",
            translation = "Ya Allah, aku memohon pilihan yang terbaik kepada-Mu dengan ilmu-Mu, memohon kekuatan dengan kekuasaan-Mu, dan memohon karunia-Mu yang agung.",
            source = "HR. Bukhari no. 1162"
        ),
        DuaItem(
            id = "doa-tahajud",
            category = "Tahajud",
            title = "Doa Salat Tahajud",
            arabic = "اللَّهُمَّ لَكَ الْحَمْدُ أَنْتَ قَيِّمُ السَّمَاوَاتِ وَالْأَرْضِ وَمَنْ فِيهِنَّ، وَلَكَ الْحَمْدُ أَنْتَ نُورُ السَّمَاوَاتِ وَالْأَرْضِ",
            latin = "Allāhumma lakal-ḥamdu anta qayyimus-samāwāti wal-arḍi wa man fīhinna, wa lakal-ḥamdu anta nūrus-samāwāti wal-arḍ.",
            translation = "Ya Allah, bagi-Mu segala puji, Engkau penegak langit dan bumi beserta isinya, dan bagi-Mu segala puji, Engkau cahaya langit dan bumi.",
            source = "HR. Bukhari no. 1120 & Muslim no. 769"
        )
    )
}
