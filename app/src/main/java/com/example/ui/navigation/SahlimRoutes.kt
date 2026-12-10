package com.example.ui.navigation

object SahlimRoutes {
    // 5 Main Bottom Tabs
    const val HOME = "home"
    const val QURAN = "quran"
    const val IBADAH = "ibadah"
    const val AI = "sahlim_ai"
    const val PROFILE = "profile"

    // Detail & Feature Screens
    const val SURAH_DETAIL = "surah_detail/{surahNumber}/{initialAyah}"
    const val PRAYER_TIMES = "prayer_times"
    const val STREAK_DETAIL = "streak_detail"
    const val QIBLA = "qibla"
    const val PRAYER_GUIDE = "prayer_guide"
    const val DUAS = "duas"
    const val TASBIH = "tasbih"
    const val HADITH = "hadith"
    const val STORIES = "stories"
    const val CALENDAR = "calendar"
    const val EDUCATION = "education"
    const val SUNNAH = "sunnah"
    const val ZAKAT = "zakat"
    const val TRACKER = "worship_tracker"
    const val ARTICLES = "articles"
    const val GLOBAL_SEARCH = "global_search"
    const val THEME_STORE = "theme_store"

    fun surahDetail(surahNumber: Int, initialAyah: Int = 1): String =
        "surah_detail/$surahNumber/$initialAyah"
}
