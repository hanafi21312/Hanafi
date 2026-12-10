package com.example.data.content

data class HadithBookInfo(
    val id: String,
    val name: String,
    val compiler: String,
    val description: String
)

data class HadithItem(
    val id: String,
    val bookId: String,
    val bookName: String,
    val number: Int,
    val narrator: String,
    val grade: String,
    val category: String,
    val arabic: String,
    val translationId: String
)

object HadithSeedData {
    val sixBooks: List<HadithBookInfo> = listOf(
        HadithBookInfo("bukhari", "Sahih Bukhari", "Imam Muhammad bin Ismail Al-Bukhari", "Kitab hadis paling sahih setelah Al-Qur'an."),
        HadithBookInfo("muslim", "Sahih Muslim", "Imam Muslim bin Al-Hajjaj An-Naisaburi", "Kitab hadis sahih rujukan utama umat Islam."),
        HadithBookInfo("abu-daud", "Sunan Abu Dawud", "Imam Sulaiman bin Al-Asy'ats As-Sijistani", "Kitab sunan utama dalam hadis-hadis hukum fikih."),
        HadithBookInfo("tirmidzi", "Jami' At-Tirmidzi", "Imam Muhammad bin Isa At-Tirmidzi", "Kitab hadis lengkap dengan keterangan derajat hadis."),
        HadithBookInfo("nasai", "Sunan An-Nasa'i", "Imam Ahmad bin Syu'aib An-Nasa'i", "Kitab sunan dengan seleksi sanad yang sangat ketat."),
        HadithBookInfo("ibnu-majah", "Sunan Ibnu Majah", "Imam Muhammad bin Yazid Ibnu Majah", "Salah satu kitab Kutubus Sittah yang kaya bab akhlak & ibadah.")
    )

    val verifiedHadiths: List<HadithItem> = listOf(
        HadithItem(
            id = "bukhari-1",
            bookId = "bukhari",
            bookName = "Sahih Bukhari",
            number = 1,
            narrator = "Umar bin Khattab RA",
            grade = "Sahih",
            category = "Niat & Ibadah",
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            translationId = "Sesungguhnya setiap amal perbuatan tergantung pada niatnya, dan sesungguhnya setiap orang akan mendapatkan balasan sesuai dengan apa yang ia niatkan."
        ),
        HadithItem(
            id = "bukhari-8",
            bookId = "bukhari",
            bookName = "Sahih Bukhari",
            number = 8,
            narrator = "Ibnu Umar RA",
            grade = "Sahih",
            category = "Rukun Islam",
            arabic = "بُنِيَ الإِسْلاَمُ عَلَى خَمْسٍ: شَهَادَةِ أَنْ لاَ إِلَهَ إِلَّا اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَإِقَامِ الصَّلاَةِ، وَإِيتَاءِ الزَّكَاةِ، وَالحَجِّ، وَصَوْمِ رَمَضَانَ",
            translationId = "Islam dibangun di atas lima perkara: bersaksi bahwa tiada Tuhan selain Allah dan Muhammad adalah utusan Allah, mendirikan salat, menunaikan zakat, berhaji, dan berpuasa di bulan Ramadan."
        ),
        HadithItem(
            id = "bukhari-13",
            bookId = "bukhari",
            bookName = "Sahih Bukhari",
            number = 13,
            narrator = "Anas bin Malik RA",
            grade = "Sahih",
            category = "Akhlak & Iman",
            arabic = "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            translationId = "Tidak sempurna iman salah seorang di antara kalian hingga ia mencintai untuk saudaranya apa yang ia cintai untuk dirinya sendiri."
        ),
        HadithItem(
            id = "bukhari-5027",
            bookId = "bukhari",
            bookName = "Sahih Bukhari",
            number = 5027,
            narrator = "Utsman bin Affan RA",
            grade = "Sahih",
            category = "Al-Qur'an",
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            translationId = "Sebaik-baik kalian adalah orang yang mempelajari Al-Qur'an dan mengajarkannya."
        ),
        HadithItem(
            id = "muslim-2564",
            bookId = "muslim",
            bookName = "Sahih Muslim",
            number = 2564,
            narrator = "Abu Hurairah RA",
            grade = "Sahih",
            category = "Akhlak",
            arabic = "إِنَّ اللَّهَ لَا يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ",
            translationId = "Sesungguhnya Allah tidak melihat kepada rupa dan harta kalian, tetapi Dia melihat kepada hati dan amal perbuatan kalian."
        ),
        HadithItem(
            id = "muslim-223",
            bookId = "muslim",
            bookName = "Sahih Muslim",
            number = 223,
            narrator = "Abu Malik Al-Asy'ari RA",
            grade = "Sahih",
            category = "Taharah & Zikir",
            arabic = "الطُّهُورُ شَطْرُ الْإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلَأُ الْمِيزَانَ",
            translationId = "Kesucian itu adalah setengah dari keimanan, dan ucapan Alhamdulillah memenuhi timbangan amal."
        ),
        HadithItem(
            id = "muslim-2699",
            bookId = "muslim",
            bookName = "Sahih Muslim",
            number = 2699,
            narrator = "Abu Hurairah RA",
            grade = "Sahih",
            category = "Ilmu & Kepedulian",
            arabic = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا، سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
            translationId = "Barang siapa menempuh suatu jalan untuk mencari ilmu, niscaya Allah akan memudahkan baginya jalan menuju surga."
        ),
        HadithItem(
            id = "abudaud-1522",
            bookId = "abu-daud",
            bookName = "Sunan Abu Dawud",
            number = 1522,
            narrator = "Mu'adz bin Jabal RA",
            grade = "Sahih",
            category = "Zikir & Doa",
            arabic = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ",
            translationId = "Ya Allah, tolonglah aku untuk senantiasa mengingat-Mu, bersyukur kepada-Mu, dan memperbagus ibadah kepada-Mu."
        ),
        HadithItem(
            id = "abudaud-4941",
            bookId = "abu-daud",
            bookName = "Sunan Abu Dawud",
            number = 4941,
            narrator = "Abdullah bin Amr RA",
            grade = "Sahih",
            category = "Akhlak",
            arabic = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الْأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            translationId = "Orang-orang yang penyayang akan disayangi oleh Yang Maha Penyayang. Sayangilah makhluk yang ada di bumi, niscaya yang ada di langit akan menyayangi kalian."
        ),
        HadithItem(
            id = "tirmidzi-1987",
            bookId = "tirmidzi",
            bookName = "Jami' At-Tirmidzi",
            number = 1987,
            narrator = "Abu Dzar RA",
            grade = "Hasan Sahih",
            category = "Akhlak & Takwa",
            arabic = "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ",
            translationId = "Bertakwalah kepada Allah di mana saja engkau berada, ikutilah keburukan dengan kebaikan niscaya ia akan menghapusnya, dan pergaulilah manusia dengan akhlak yang baik."
        ),
        HadithItem(
            id = "tirmidzi-1956",
            bookId = "tirmidzi",
            bookName = "Jami' At-Tirmidzi",
            number = 1956,
            narrator = "Abu Dzar RA",
            grade = "Sahih",
            category = "Akhlak",
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            translationId = "Senyummu di hadapan saudaramu adalah sedekah bagimu."
        ),
        HadithItem(
            id = "nasai-3940",
            bookId = "nasai",
            bookName = "Sunan An-Nasa'i",
            number = 3940,
            narrator = "Anas bin Malik RA",
            grade = "Sahih",
            category = "Salat & Ibadah",
            arabic = "وَجُعِلَتْ قُرَّةُ عَيْنِي فِي الصَّلَاةِ",
            translationId = "Dan dijadikan penyejuk mataku (ketenangan hatiku) di dalam salat."
        ),
        HadithItem(
            id = "ibnumajah-224",
            bookId = "ibnu-majah",
            bookName = "Sunan Ibnu Majah",
            number = 224,
            narrator = "Anas bin Malik RA",
            grade = "Sahih",
            category = "Ilmu",
            arabic = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ",
            translationId = "Menuntut ilmu adalah kewajiban bagi setiap Muslim."
        ),
        HadithItem(
            id = "ibnumajah-4251",
            bookId = "ibnu-majah",
            bookName = "Sunan Ibnu Majah",
            number = 4251,
            narrator = "Anas bin Malik RA",
            grade = "Hasan",
            category = "Doa & Taubat",
            arabic = "كُلُّ بَنِي آدَمَ خَطَّاءٌ، وَخَيْرُ الْخَطَّائِينَ التَّوَّابُونَ",
            translationId = "Setiap anak Adam pasti pernah berbuat salah, dan sebaik-baik orang yang berbuat salah adalah mereka yang bertaubat."
        )
    )
}
