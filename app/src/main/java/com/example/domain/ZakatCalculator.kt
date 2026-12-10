package com.example.domain

import java.text.NumberFormat
import java.util.Locale

data class ZakatResult(
    val wajibZakat: Boolean,
    val zakatAmountIdr: Double,
    val nisabIdr: Double,
    val explanation: String
)

data class AsnafInfo(
    val number: Int,
    val name: String,
    val arabic: String,
    val description: String
)

object ZakatCalculator {
    // Referensi BAZNAS RI: Nisab Zakat Mal/Penghasilan = 85 gram emas per tahun.
    // Pengguna dapat menyesuaikan harga emas per gram & harga beras terbaru agar selalu akurat.
    const val DEFAULT_GOLD_PRICE_PER_GRAM = 1_450_000.0
    const val DEFAULT_SILVER_PRICE_PER_GRAM = 18_500.0
    const val DEFAULT_RICE_PRICE_PER_KG = 15_000.0
    const val NISAB_GOLD_GRAMS = 85.0
    const val NISAB_SILVER_GRAMS = 595.0

    fun formatRupiah(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }

    fun calculateZakatFitrah(
        personCount: Int,
        ricePricePerKg: Double = DEFAULT_RICE_PRICE_PER_KG,
        fixedMonetaryBaznas: Double? = null
    ): ZakatResult {
        val safeCount = personCount.coerceAtLeast(1)
        val perPerson = fixedMonetaryBaznas ?: (2.5 * ricePricePerKg)
        val total = safeCount * perPerson
        return ZakatResult(
            wajibZakat = true,
            zakatAmountIdr = total,
            nisabIdr = 0.0,
            explanation = "Zakat fitrah untuk $safeCount jiwa sebesar ${2.5 * safeCount} kg beras (atau setara ${formatRupiah(total)})."
        )
    }

    fun calculateZakatPenghasilan(
        monthlyIncomeIdr: Double,
        otherMonthlyIncomeIdr: Double,
        monthlyNeedsOrDebtIdr: Double,
        goldPricePerGram: Double = DEFAULT_GOLD_PRICE_PER_GRAM,
        isAnnualMode: Boolean = false
    ): ZakatResult {
        val annualNisab = NISAB_GOLD_GRAMS * goldPricePerGram
        val monthlyNisab = annualNisab / 12.0
        val netMonthly = (monthlyIncomeIdr + otherMonthlyIncomeIdr - monthlyNeedsOrDebtIdr).coerceAtLeast(0.0)
        return if (isAnnualMode) {
            val netAnnual = netMonthly * 12.0
            val wajib = netAnnual >= annualNisab
            ZakatResult(
                wajibZakat = wajib,
                zakatAmountIdr = if (wajib) netAnnual * 0.025 else 0.0,
                nisabIdr = annualNisab,
                explanation = if (wajib) {
                    "Penghasilan bersih tahunan mencapai nisab 85g emas (${formatRupiah(annualNisab)}). Wajib zakat 2,5% per tahun."
                } else {
                    "Penghasilan tahunan belum mencapai nisab (${formatRupiah(annualNisab)}). Dianjurkan memperbanyak infak/sedekah."
                }
            )
        } else {
            val wajib = netMonthly >= monthlyNisab
            ZakatResult(
                wajibZakat = wajib,
                zakatAmountIdr = if (wajib) netMonthly * 0.025 else 0.0,
                nisabIdr = monthlyNisab,
                explanation = if (wajib) {
                    "Penghasilan bulanan mencapai nisab bulanan (${formatRupiah(monthlyNisab)}). Zakat 2,5% per bulan."
                } else {
                    "Penghasilan bulanan belum mencapai nisab bulanan (${formatRupiah(monthlyNisab)}). Belum wajib zakat mal, tetap dianjurkan bersedekah."
                }
            )
        }
    }

    fun calculateZakatMal(
        savingsAndInvestmentsIdr: Double,
        shortTermDebtIdr: Double,
        goldPricePerGram: Double = DEFAULT_GOLD_PRICE_PER_GRAM,
        haulMet: Boolean = true
    ): ZakatResult {
        val nisab = NISAB_GOLD_GRAMS * goldPricePerGram
        val netWealth = (savingsAndInvestmentsIdr - shortTermDebtIdr).coerceAtLeast(0.0)
        val wajib = haulMet && netWealth >= nisab
        return ZakatResult(
            wajibZakat = wajib,
            zakatAmountIdr = if (wajib) netWealth * 0.025 else 0.0,
            nisabIdr = nisab,
            explanation = when {
                !haulMet -> "Harta belum mencapai haul (kepemilikan genap 1 tahun Hijriah), sehingga belum wajib zakat mal."
                wajib -> "Harta bersih mencapai nisab 85g emas dan telah genap 1 haul. Zakat wajib sebesar 2,5%."
                else -> "Harta bersih belum mencapai nisab (${formatRupiah(nisab)})."
            }
        )
    }

    fun calculateZakatEmasPerak(
        goldGrams: Double,
        silverGrams: Double,
        goldPricePerGram: Double = DEFAULT_GOLD_PRICE_PER_GRAM,
        silverPricePerGram: Double = DEFAULT_SILVER_PRICE_PER_GRAM,
        haulMet: Boolean = true
    ): ZakatResult {
        val goldWajib = haulMet && goldGrams >= NISAB_GOLD_GRAMS
        val silverWajib = haulMet && silverGrams >= NISAB_SILVER_GRAMS
        val goldZakat = if (goldWajib) goldGrams * goldPricePerGram * 0.025 else 0.0
        val silverZakat = if (silverWajib) silverGrams * silverPricePerGram * 0.025 else 0.0
        val total = goldZakat + silverZakat
        val nisab = NISAB_GOLD_GRAMS * goldPricePerGram
        return ZakatResult(
            wajibZakat = goldWajib || silverWajib,
            zakatAmountIdr = total,
            nisabIdr = nisab,
            explanation = if (!haulMet) {
                "Kepemilikan emas/perak belum genap 1 tahun (haul)."
            } else if (goldWajib || silverWajib) {
                "Nisab emas 85g dan/atau perak 595g terpenuhi. Zakat 2,5% wajib ditunaikan."
            } else {
                "Emas (< 85g) dan perak (< 595g) belum mencapai batas nisab."
            }
        )
    }

    fun calculateZakatPerdagangan(
        currentAssetsAndStockIdr: Double,
        receivablesIdr: Double,
        shortTermPayablesIdr: Double,
        goldPricePerGram: Double = DEFAULT_GOLD_PRICE_PER_GRAM,
        haulMet: Boolean = true
    ): ZakatResult {
        val nisab = NISAB_GOLD_GRAMS * goldPricePerGram
        val netTradeCapital = (currentAssetsAndStockIdr + receivablesIdr - shortTermPayablesIdr).coerceAtLeast(0.0)
        val wajib = haulMet && netTradeCapital >= nisab
        return ZakatResult(
            wajibZakat = wajib,
            zakatAmountIdr = if (wajib) netTradeCapital * 0.025 else 0.0,
            nisabIdr = nisab,
            explanation = if (wajib) {
                "Modal berputar + stok dagang bersih mencapai nisab 85g emas dan 1 haul. Zakat perniagaan 2,5%."
            } else {
                "Belum memenuhi nisab (${formatRupiah(nisab)}) atau belum genap 1 haul."
            }
        )
    }

    val eightAsnaf: List<AsnafInfo> = listOf(
        AsnafInfo(1, "Fakir", "الفقراء", "Orang yang tidak memiliki harta dan penghasilan yang cukup untuk memenuhi kebutuhan pokok sehari-hari."),
        AsnafInfo(2, "Miskin", "المساكين", "Orang yang memiliki pekerjaan atau penghasilan, tetapi belum mencukupi kebutuhan dasar hidupnya."),
        AsnafInfo(3, "Amil", "العاملين عليها", "Petugas atau lembaga resmi yang mengumpulkan, mengelola, dan menyalurkan zakat."),
        AsnafInfo(4, "Mualaf", "المؤلفة قلوبهم", "Orang yang baru masuk Islam atau yang hatinya perlu dikuatkan dalam keislaman."),
        AsnafInfo(5, "Riqab", "في الرقاب", "Hamba sahaya atau pihak yang terbelenggu dalam perbudakan/penindasan untuk dimerdekakan."),
        AsnafInfo(6, "Gharimin", "الغارمين", "Orang yang terlilit utang untuk memenuhi kebutuhan dasar hidup atau kemaslahatan umat dan tidak mampu melunasinya."),
        AsnafInfo(7, "Fisabilillah", "في سبيل الله", "Pejuang di jalan Allah, termasuk dakwah, pendidikan Islam, dan kemaslahatan umat."),
        AsnafInfo(8, "Ibnu Sabil", "ابن السبيل", "Musafir yang kehabisan bekal dalam perjalanan ketaatan atau perjalanan yang dibenarkan syariat.")
    )
}
