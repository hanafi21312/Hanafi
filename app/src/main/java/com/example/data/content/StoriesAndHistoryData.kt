package com.example.data.content

data class IslamicStoryItem(
    val id: String,
    val category: String,
    val title: String,
    val eraOrSubtitle: String,
    val summary: String,
    val fullStory: String,
    val lessons: List<String>,
    val reference: String
)

object StoriesAndHistoryData {
    val categories = listOf(
        "Semua",
        "25 Nabi & Rasul",
        "Nabi Muhammad SAW",
        "Sahabat & Khulafaur Rasyidin",
        "Sejarah Islam",
        "Ulama & Inspiratif",
        "Peristiwa Penting"
    )

    val allStories: List<IslamicStoryItem> = listOf(
        IslamicStoryItem(
            id = "nabi-adam",
            category = "25 Nabi & Rasul",
            title = "1. Nabi Adam AS — Manusia Pertama & Bapak Umat Manusia",
            eraOrSubtitle = "Awal Penciptaan Manusia",
            summary = "Allah menciptakan Nabi Adam AS dari tanah, mengajarkannya nama-nama segala benda, dan memuliakannya sebagai khalifah di bumi.",
            fullStory = "Nabi Adam AS adalah manusia pertama yang Allah ciptakan dengan kekuasaan-Nya langsung. Allah memerintahkan malaikat untuk bersujud penghormatan kepada Adam AS, namun Iblis menolak karena kesombongannya. Setelah diuji di surga dengan larangan mendekati sebuah pohon, Adam AS dan Hawa bertaubat dengan tulus ('Rabbana zhalamna anfusana') dan Allah menerima taubat mereka serta menurunkan mereka ke bumi untuk memakmurkannya.",
            lessons = listOf(
                "Kesombongan adalah sifat tercela yang menjerumuskan Iblis.",
                "Bertaubat dan mengakui kesalahan segera mengundang ampunan Allah SWT."
            ),
            reference = "QS. Al-Baqarah: 30–37, QS. Al-A'raf: 11–25"
        ),
        IslamicStoryItem(
            id = "nabi-idris",
            category = "25 Nabi & Rasul",
            title = "2. Nabi Idris AS — Pecinta Ilmu & Tulisan",
            eraOrSubtitle = "Ulul 'Ilmi Pertama",
            summary = "Nabi Idris AS dikenal sangat cerdas, tekun beribadah, dan menjadi manusia pertama yang menulis dengan pena.",
            fullStory = "Nabi Idris AS diangkat Allah pada martabat yang tinggi karena ketekunan ibadah dan dakwahnya. Dalam berbagai riwayat sejarah Islam, beliau berdakwah menyeru keturunan Qabil kembali ke jalan tauhid dan mengajarkan keterampilan menjahit serta berhitung kepada masyarakatnya.",
            lessons = listOf("Menuntut ilmu dan bekerja keras adalah bagian dari ibadah."),
            reference = "QS. Maryam: 56–57, QS. Al-Anbiya': 85"
        ),
        IslamicStoryItem(
            id = "nabi-nuh",
            category = "25 Nabi & Rasul",
            title = "3. Nabi Nuh AS — Kesabaran Dakwah 950 Tahun",
            eraOrSubtitle = "Rasul Ulul Azmi Pertama",
            summary = "Nabi Nuh AS berdakwah siang dan malam selama 950 tahun dengan sabar sebelum banjir besar melanda kaum yang membangkang.",
            fullStory = "Meskipun dicemooh saat membangun bahtera raksasa di daratan atas perintah Allah, Nabi Nuh AS tetap teguh menaati wahyu. Ketika banjir besar datang, hanya orang-orang beriman dan sepasang makhluk yang menaiki bahtera yang selamat, termasuk pelajaran berat ketika putra beliau Kan'an menolak ajakan beriman.",
            lessons = listOf(
                "Ketaatan kepada Allah di atas ikatan emosional yang menentang iman.",
                "Kesabaran dalam berdakwah tidak mengenal batas waktu."
            ),
            reference = "QS. Hud: 25–48, QS. Nuh: 1–28"
        ),
        IslamicStoryItem(
            id = "nabi-hud-saleh",
            category = "25 Nabi & Rasul",
            title = "4–5. Nabi Hud AS & Nabi Saleh AS",
            eraOrSubtitle = "Kaum 'Ad & Kaum Tsamud",
            summary = "Nabi Hud AS diutus kepada kaum 'Ad yang perkasa, dan Nabi Saleh AS diutus kepada kaum Tsamud dengan mukjizat unta betina.",
            fullStory = "Kaum 'Ad membangun istana-istana megah namun menyombongkan diri di hadapan Allah hingga dibinasakan oleh angin kencang yang sangat dingin selama tujuh malam delapan hari. Adapun kaum Tsamud yang pandai memahat gunung diberi mukjizat unta betina sebagai ujian; ketika mereka menyembelihnya karena angkuh, azab suara mengguntur menimpa mereka sementara Nabi Saleh AS dan pengikutnya diselamatkan.",
            lessons = listOf("Kemajuan fisik dan teknologi tanpa keimanan membawa kehancuran moral."),
            reference = "QS. Al-A'raf: 65–79, QS. Hud: 50–68"
        ),
        IslamicStoryItem(
            id = "nabi-ibrahim",
            category = "25 Nabi & Rasul",
            title = "6. Nabi Ibrahim AS — Bapak Para Nabi & Kekasih Allah",
            eraOrSubtitle = "Ulul Azmi • Pembangun Ka'bah",
            summary = "Keteguhan tauhid Nabi Ibrahim AS menghadapi Raja Namrud, ujian api yang menjadi dingin, hingga pengorbanan bersama Nabi Ismail AS.",
            fullStory = "Sejak muda Nabi Ibrahim AS mencari kebenaran dengan akal jernih hingga membuktikan bahwa berhala tidak mampu berbuat apa-apa. Saat dibakar Raja Namrud, Allah memerintahkan api menjadi dingin dan menyelamatkannya. Di usia senja, Allah mengaruniakan putra bernama Ismail dan Ishaq, lalu memerintahkan Ibrahim AS dan Ismail AS meninggikan fondasi Ka'bah di Makkah serta mewariskan syariat ibadah haji dan kurban.",
            lessons = listOf(
                "Tauhid yang kokoh melahirkan keberanian luar biasa.",
                "Ketaatan keluarga Ibrahim AS menjadi teladan abadi dalam berkurban."
            ),
            reference = "QS. Al-Anbiya': 51–71, QS. As-Saffat: 99–111"
        ),
        IslamicStoryItem(
            id = "nabi-luth-ismail-ishaq-yaqub",
            category = "25 Nabi & Rasul",
            title = "7–10. Nabi Luth, Ismail, Ishaq & Ya'qub AS",
            eraOrSubtitle = "Mata Rantai Kenabian Bani Ibrahim",
            summary = "Nabi Luth AS menegakkan kesucian moral, Nabi Ismail AS sabar menjalani perintah kurban, dan Nabi Ya'qub AS menjaga wasiat tauhid.",
            fullStory = "Nabi Luth AS berdakwah di negeri Sodom menentang penyimpangan moral. Nabi Ismail AS tumbuh di lembah Makkah bersama ibunya Siti Hajar dan menunjukkan ketaatan penuh saat diuji perintah penyembelihan sebelum digantikan sembelihan agung. Nabi Ishaq AS dan putranya Nabi Ya'qub AS (Israil) meneruskan risalah tauhid kepada anak-cucunya.",
            lessons = listOf("Menjaga kehormatan moral dan mewariskan iman kepada generasi penerus."),
            reference = "QS. Al-Baqarah: 132–133, QS. Hud: 77–83"
        ),
        IslamicStoryItem(
            id = "nabi-yusuf",
            category = "25 Nabi & Rasul",
            title = "11. Nabi Yusuf AS — Kesabaran dari Sumur hingga Istana",
            eraOrSubtitle = "Kisah Terbaik (Ahsanal Qasas)",
            summary = "Dibuang saudara-saudaranya, difitnah hingga dipenjara, Nabi Yusuf AS akhirnya menjadi menteri Mesir yang pemaaf.",
            fullStory = "Kisah Nabi Yusuf AS diabadikan Allah dalam satu surah utuh penuh hikmah. Meski mengalami pengkhianatan saudara dan godaan berat di istana Mesir, beliau memilih penjara daripada bermaksiat kepada Allah. Berkat keikhlasan dan ilmu takwil mimpi, Allah mengangkatnya menyelamatkan Mesir dari tujuh tahun paceklik dan memaafkan saudara-saudaranya tanpa dendam.",
            lessons = listOf(
                "Menjaga kehormatan diri saat sendiri adalah bukti takut kepada Allah.",
                "Memaafkan saat berkuasa adalah kemuliaan akhlak sejati."
            ),
            reference = "QS. Yusuf: 1–111"
        ),
        IslamicStoryItem(
            id = "nabi-ayyub-syuaib",
            category = "25 Nabi & Rasul",
            title = "12–13. Nabi Ayyub AS & Nabi Syu'aib AS",
            eraOrSubtitle = "Teladan Kesabaran & Kejujuran Niaga",
            summary = "Nabi Ayyub AS sabar atas ujian sakit bertahun-tahun, sedangkan Nabi Syu'aib AS membela keadilan timbangan dan ekonomi.",
            fullStory = "Nabi Ayyub AS kehilangan harta, anak-anak, dan kesehatannya selama bertahun-tahun, tetapi lisannya tak pernah berhenti berzikir. Ketika beliau berdoa dengan penuh adab ('Anni massaniyadh-dhurru wa anta arhamur-rahimin'), Allah menyembuhkannya dan mengembalikan keluarganya berlipat ganda. Nabi Syu'aib AS menyeru penduduk Madyan agar menyempurnakan takaran dan timbangan serta tidak berbuat curang.",
            lessons = listOf("Kesabaran dalam musibah dan kejujuran dalam bermuamalah."),
            reference = "QS. Al-Anbiya': 83–84, QS. Hud: 84–95"
        ),
        IslamicStoryItem(
            id = "nabi-musa-harun",
            category = "25 Nabi & Rasul",
            title = "14–15. Nabi Musa AS & Nabi Harun AS",
            eraOrSubtitle = "Pembebasan Bani Israil dari Firaun",
            summary = "Didampingi saudaranya Nabi Harun AS, Nabi Musa AS menghadapi kezaliman Firaun hingga mukjizat terbelahnya Laut Merah.",
            fullStory = "Sejak bayi Allah menyelamatkan Musa AS dari kekejaman Firaun dan membesarkannya di istana Firaun sendiri. Setelah menerima wahyu di Bukit Tur, Nabi Musa AS dan Nabi Harun AS berdakwah dengan tutur kata lembut namun tegas menghadapi Firaun. Allah membelah Laut Merah untuk menyelamatkan Musa AS dan kaumnya serta menenggelamkan Firaun.",
            lessons = listOf("Kezaliman sekuat apa pun pasti runtuh di hadapan pertolongan Allah."),
            reference = "QS. Taha: 9–98, QS. Asy-Syu'ara': 10–68"
        ),
        IslamicStoryItem(
            id = "nabi-zulkifli-daud-sulaiman",
            category = "25 Nabi & Rasul",
            title = "16–18. Nabi Zulkifli, Daud & Sulaiman AS",
            eraOrSubtitle = "Kepemimpinan Adil & Syukur",
            summary = "Nabi Zulkifli AS amanah, Nabi Daud AS dikaruniai Kitab Zabur, dan Nabi Sulaiman AS memimpin kerajaan agung dengan penuh syukur.",
            fullStory = "Nabi Daud AS menundukkan Jalut dan dikenal dengan suara indahnya bertasbih bersama gunung-gunung serta puasa selang-seling yang dicintai Allah. Putranya, Nabi Sulaiman AS, dianugerahi kerajaan yang tak tertandingi—menundukkan angin, jin, serta memahami bahasa semut dan burung—namun tetap rendah hati dan berkata 'Ini termasuk karunia Tuhanku untuk mengujiku apakah aku bersyukur atau ingkar'.",
            lessons = listOf("Kekuasaan dan kekayaan adalah amanah untuk bersyukur, bukan berbangga diri."),
            reference = "QS. An-Naml: 15–44, QS. Saba': 10–14"
        ),
        IslamicStoryItem(
            id = "nabi-ilyas-ilyasa-yunus",
            category = "25 Nabi & Rasul",
            title = "19–21. Nabi Ilyas, Ilyasa & Yunus AS",
            eraOrSubtitle = "Keteguhan & Taubat di Perut Paus",
            summary = "Nabi Ilyas dan Ilyasa AS berdakwah di Ba'labak, sementara Nabi Yunus AS diselamatkan dari perut ikan paus berkat doa tasbihnya.",
            fullStory = "Nabi Yunus AS meninggalkan kaum Ninawa sebelum mendapat izin Allah hingga mengalami undian di atas kapal dan ditelan ikan besar. Di dalam tiga kegelapan (kegelapan malam, lautan, dan perut ikan), beliau memanjatkan doa 'La ilaha illa anta subhanaka inni kuntu minazh-zhalimin'. Allah mengeluarkannya dengan selamat dan kaumnya pun beriman.",
            lessons = listOf("Tasbih dan pengakuan diri di saat terjepit membuka pintu pertolongan Allah."),
            reference = "QS. As-Saffat: 123–148, QS. Al-Anbiya': 87–88"
        ),
        IslamicStoryItem(
            id = "nabi-zakariya-yahya-isa",
            category = "25 Nabi & Rasul",
            title = "22–24. Nabi Zakariya, Yahya & Isa AS",
            eraOrSubtitle = "Doa Tanpa Putus Asa & Kelahiran Suci",
            summary = "Nabi Zakariya AS dikaruniai Nabi Yahya AS di usia senja, dan Nabi Isa AS lahir tanpa ayah sebagai tanda kebesaran Allah.",
            fullStory = "Meski rambut telah memutih, Nabi Zakariya AS tidak pernah berputus asa berdoa agar diberi penerus saleh hingga Allah mengaruniakan Nabi Yahya AS. Maryam binti Imran menjaga kesucian dirinya hingga Allah meniupkan ruh-Nya dan lahirlah Nabi Isa AS yang berbicara sejak dalam buaian, menerima Kitab Injil, serta menyembuhkan orang sakit dengan izin Allah.",
            lessons = listOf("Jangan pernah berputus asa dari rahmat dan pengabulan doa Allah SWT."),
            reference = "QS. Maryam: 1–36, QS. Ali 'Imran: 38–55"
        ),
        IslamicStoryItem(
            id = "sirah-muhammad",
            category = "Nabi Muhammad SAW",
            title = "25. Nabi Muhammad SAW — Khatamul Anbiya & Rahmatan lil 'Alamin",
            eraOrSubtitle = "571 M – 632 M • Makkah & Madinah",
            summary = "Perjalanan hidup Rasulullah SAW dari lahir di Tahun Gajah, menerima wahyu di Gua Hira, hijrah ke Madinah, hingga Fathu Makkah.",
            fullStory = "Nabi Muhammad bin Abdullah SAW lahir di Makkah pada Tahun Gajah dalam keadaan yatim. Sejak muda beliau dijuluki Al-Amin karena kejujurannya. Pada usia 40 tahun di Gua Hira, Malaikat Jibril menyampaikan wahyu pertama (QS. Al-'Alaq: 1–5). Selama 13 tahun di Makkah dan 10 tahun di Madinah, beliau membangun masyarakat berkeadilan berlandaskan Piagam Madinah, memaafkan penduduk Makkah saat Fathu Makkah, dan meninggalkan Al-Qur'an serta Sunnah sebagai pedoman abadi.",
            lessons = listOf(
                "Akhlak mulia, kasih sayang, dan pemaaf adalah kunci keberhasilan dakwah.",
                "Berpegang teguh pada Al-Qur'an dan Sunnah menjamin keselamatan dunia akhirat."
            ),
            reference = "Sirah Nabawiyah Ibnu Hisyam & Ar-Rahiqul Makhtum"
        ),
        IslamicStoryItem(
            id = "khulafaur-rasyidin",
            category = "Sahabat & Khulafaur Rasyidin",
            title = "Khulafaur Rasyidin: Abu Bakar, Umar, Utsman & Ali RA",
            eraOrSubtitle = "11 H – 40 H (632 – 661 M)",
            summary = "Empat khalifah penerus kepemimpinan umat Islam yang menjaga keutuhan Al-Qur'an, keadilan pemerintahan, dan penyebaran Islam.",
            fullStory = "Abu Bakar Ash-Shiddiq RA meneguhkan persatuan umat dan memulai pengumpulan mushaf Al-Qur'an. Umar bin Khattab RA membangun sistem peradilan, kalender Hijriah, dan perluasan dakwah hingga Syam, Mesir, dan Persia. Utsman bin Affan RA membakukan mushaf standar (Mushaf Utsmani) untuk menjaga kemurnian bacaan Al-Qur'an. Ali bin Abi Thalib RA dikenal dengan kedalaman ilmu, keberanian, dan keteguhan menegakkan kebenaran.",
            lessons = listOf("Kepemimpinan dalam Islam adalah amanah pelayanan dan keadilan, bukan kemewahan."),
            reference = "Al-Bidayah wan-Nihayah (Ibnu Katsir) & Tarikh Khulafa (As-Suyuthi)"
        ),
        IslamicStoryItem(
            id = "sejarah-islam",
            category = "Sejarah Islam",
            title = "Perkembangan Peradaban Islam & Masuknya Islam ke Nusantara",
            eraOrSubtitle = "Abad ke-7 hingga Kejayaan Ilmu Pengetahuan",
            summary = "Bagaimana Islam berkembang menjadi mercusuar ilmu pengetahuan dunia dan masuk ke Nusantara secara damai.",
            fullStory = "Pada era keemasan peradaban Islam, Baitul Hikmah di Baghdad dan pusat ilmu di Cordoba melahirkan ilmuwan Muslim seperti Al-Khawarizmi (aljabar), Ibnu Sina (kedokteran), Al-Biruni (astronomi), dan Al-Zahrawi. Sementara itu, Islam masuk ke Nusantara melalui jalur perdagangan, perkawinan, pendidikan pesantren, serta dakwah kultural yang santun oleh para ulama dan Wali Songo.",
            lessons = listOf("Islam mendorong riset ilmiah, keterbukaan ilmu, dan dakwah yang damai."),
            reference = "Sejarah Peradaban Islam & Sejarah Masuknya Islam di Indonesia"
        ),
        IslamicStoryItem(
            id = "kisah-ulama",
            category = "Ulama & Inspiratif",
            title = "Empat Imam Mazhab & Imam Al-Bukhari",
            eraOrSubtitle = "Warisan Keilmuan Islam",
            summary = "Ketekunan Imam Abu Hanifah, Imam Malik, Imam Syafi'i, Imam Ahmad bin Hanbal, dan Imam Al-Bukhari dalam menjaga ilmu agama.",
            fullStory = "Para imam mazhab mencurahkan seluruh hidupnya untuk mengkaji Al-Qur'an dan Sunnah dengan adab saling menghormati yang tinggi. Imam Syafi'i hafal Al-Qur'an di usia 7 tahun dan kitab Al-Muwatta di usia muda. Imam Al-Bukhari menempuh perjalanan ribuan kilometer melintasi berbagai negeri demi memverifikasi setiap hadis dengan syarat sanad dan akhlak perawi yang sangat ketat.",
            lessons = listOf("Menghormati perbedaan pendapat ulama dengan adab dan keilmuan."),
            reference = "Siyar A'lam an-Nubala (Adz-Dzahabi)"
        ),
        IslamicStoryItem(
            id = "peristiwa-penting",
            category = "Peristiwa Penting",
            title = "Peristiwa Agung: Hijrah, Perang Badar, Fathu Makkah & Haji Wada'",
            eraOrSubtitle = "Tonggak Sejarah Islam",
            summary = "Memahami makna strategis peristiwa-peristiwa besar dalam sejarah perjuangan Nabi Muhammad SAW.",
            fullStory = "Hijrah ke Madinah (622 M) menandai lahirnya tatanan masyarakat berdaulat yang kemudian menjadi awal kalender Hijriah. Perang Badar (2 H) membuktikan pertolongan Allah bagi kaum mukminin yang sedikit namun ikhlas. Fathu Makkah (8 H) terjadi hampir tanpa pertumpahan darah dengan pengampunan massal. Haji Wada' (10 H) mengukuhkan kesetaraan manusia dan kehormatan jiwa serta harta setiap insan.",
            lessons = listOf("Kemenangan sejati adalah menaklukkan dendam dengan kasih sayang dan keadilan."),
            reference = "Sahih Bukhari & Sirah Nabawiyah"
        )
    )
}
