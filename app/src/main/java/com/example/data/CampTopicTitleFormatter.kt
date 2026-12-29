package com.example.data

import java.text.Normalizer
import java.util.Locale

/**
 * Formats noisy YouTube camp video titles into crisp, study-friendly topic names:
 * - Strips camp titles ("49 Günde TYT...", "39 Günde Ayrıntılı...", "12 Günde Kritik..."),
 *   teacher/channel names, years, day/episode numbers, and "Konu Anlatımı / Soru Çözümü" tags.
 * - Uses full Turkish-aware case classes ([iıİI], [uüUÜ], [oöOÖ], [cçCÇ], [sşSŞ], [gğGĞ]) so
 *   uppercase Turkish words like "SORU ÇÖZÜMÜ" and "RAMAZAN YETGİN" are stripped cleanly.
 * - When a topic has multiple videos in the same camp box, appends sequential numbers:
 *   e.g. "Temel Kavramlar 1", "Temel Kavramlar 2", "Temel Kavramlar 3", "Temel Kavramlar 4", "Temel Kavramlar 5".
 * - When a topic has only 1 video in the box, shows only the clean topic name without a trailing number.
 */
object CampTopicTitleFormatter {

    private val trLocale = Locale.forLanguageTag("tr-TR")

    private val parentheticalDayTopicRegex = Regex(
        """\(\s*[gğGĞ][uüUÜ][nN]\s*[-–—.:]?\s*\d+\s*[-–—.:]?\s*([^)]+)\s*\)"""
    )
    private val trailingDayTopicRegex = Regex(
        """[gğGĞ][uüUÜ][nN]\s*[-–—.:]?\s*\d+\s*[-–—.:]?\s*([^|)]+)\)?\s*$"""
    )
    private val leadingNumberingRegex = Regex("""^\s*\d+\s*[).:\-–—]+\s*""")
    private val dayTokenRegex = Regex(
        """\b\d+\s*\.?\s*[gğGĞ][uüUÜ][nN]\b|\b[gğGĞ][uüUÜ][nN]\s*[-–—.]?\s*\d+\b"""
    )
    private val dersVideoPartRegex = Regex(
        """\b\d+\s*\.?\s*(?:ders|video|b[oöOÖ]l[uüUÜ]m|k[iıİI]s[iıİI]m|part|par[cçCÇ]a)\b|\b(?:part|b[oöOÖ]l[uüUÜ]m|ders|video)\s*[-–—.:]?\s*\d+\b""",
        RegexOption.IGNORE_CASE
    )
    private val inlineCampPhraseRegex = Regex(
        """(?:[-–—|/,]*\s*)?\b\d+\s*[gğGĞ][uüUÜ]nde\b.*$|\b(?:tyt|ayt|yks)\s+(?:fizik|kimya|biyoloji|co[gğGĞ]rafya|tarih|matematik|t[uüUÜ]rk[cçCÇ]e)\s+kamp[iıİI]?.*$""",
        RegexOption.IGNORE_CASE
    )
    private val yearRegex = Regex("""\b20\d{2}(?:\s*[-–—/]\s*(?:20)?\d{2})?\b""")
    private val pureNumberRegex = Regex("""^\s*\d+(?:\s*[-–—/&,ve\s]+\d+)*\s*$""", RegexOption.IGNORE_CASE)
    private val trailingRomanOrNumberRegex = Regex(
        """(?:\s*[-–—:,/]*\s*(?:\(\s*[-–—]?\s*(?:[ivxıİIVX]{1,4}|\d+)\s*[-–—]?\s*\)|[-–—]\s*(?:\d+(?:\s*ve\s*\d+)?|[ivxıİIVX]{1,4})|\s+(?:\d+(?:\s*ve\s*\d+)?|[ivxıİIVX]{1,4}))\s*)+$"""
    )
    private val inlineRomanBeforeDashRegex = Regex("""\s+(?:II|III|IV|Iı|IIı)\s*(?=[-–—])""")
    private val dateRangeParensRegex = Regex("""\(\s*\d{3,4}\s*[-–—]\s*\d{3,4}\s*\)""")
    private val zeduvaCapitalIPipeRegex = Regex(
        """\s+I\s+(?=\d+\s*[gğGĞ][uüUÜ]nde|\d+\s*\.?\s*[gğGĞ][uüUÜ]n|[uüUÜ]nite\s+tekrar|madde\s+ve\s+[oöOÖ]zellik|hareket\s+ve|[iıİI][sşSŞ]\s+[gğGĞ][uüUÜ][cçCÇ]|elektrik\s+ve|bas[iıİI]n[cçCÇ]\s+ve|dalgalar|optik|fizik\s+bilimine|39\s*[gğGĞ][uüUÜ]nde)""",
        RegexOption.IGNORE_CASE
    )
    private val campBoilerplateSegmentRegex = Regex(
        """(?:\d+\s*[gğGĞ][uüUÜ]nde|ayr[iıİI]nt[iıİI]l[iıİI]|kr[iıİI]t[iıİI]k\s+konular|kr[iıİI]t[iıİI]k\s+sorular|kamp[iıİI]?|3d\s+tyt|\bvdd\b|video\s+ders\s+defteri|ben[iıİI]m\s+hocam|zeduva|soner\s+ard[iıİI][cçCÇ]|ard[iıİI][cçCÇ]\s+tar[iıİI]h|retro(?:\s+yay[iıİI]nc[iıİI]l[iıİI]k)?|n[iıİI]hal\s+den[iıİI]z(?:\s+yal[cçCÇ][iıİI]n)?|s[uüUÜ]meyra\s+bay[iıİI]r|rehber\s+matemat[iıİI]k|mert\s+hoca|ey[uüUÜ]p\s*b|b[iıİI]y[iıİI]kl[iıİI]|sel[iıİI]m\s+y[uüUÜ]ksel|soner\s+ak[iıİI]nc[iıİI]|tun[cçCÇ]\s+kurt|g[uüUÜ]ler\s+y[uüUÜ]z|r[uüUÜ][sşSŞ]t[uüUÜ]|den[iıİI]z\s+hoca|aker\s+kartal|ramazan\s+yetg[iıİI]n|f[iıİI]z[iıİI]kf[iıİI]n[iıİI]to|meschemy|b[iıİI]osem|co[gğGĞ]rafyan[iıİI]n\s+kodlar[iıİI]|ef[iıİI][sşSŞ][iıİI]nado|b[iıİI]reb[iıİI]r\s+[oöOÖ]sym|becer[iıİI]\s+temell[iıİI]|[uüUÜ]n[iıİI]te\s+tekrar\s+test[iıİI])""",
        RegexOption.IGNORE_CASE
    )
    private val examPrefixRegex = Regex(
        """^(?:(?:tyt|ayt|yks|kpss|ags|ms[uüUÜ])\s*[-–—/]?\s*)+(?:matemat[iıİI]k|t[uüUÜ]rk[cçCÇ]e|f[iıİI]z[iıİI]k|k[iıİI]mya|b[iıİI]yoloj[iıİI]|co[gğGĞ]rafya|tar[iıİI]h|felsefe|d[iıİI]n\s+k[uüUÜ]lt[uüUÜ]r[uüUÜ](?:\s+ve\s+ahlak\s+b[iıİI]lg[iıİI]s[iıİI])?)?\s*[-–—:/|]*\s*""",
        RegexOption.IGNORE_CASE
    )
    private val inkilapPrefixRegex = Regex(
        """^[iıİI]nk[iıİI]lap\s+tar[iıİI]h[iıİI]\s*[-–—:/|]*\s*""",
        RegexOption.IGNORE_CASE
    )
    private val genelTekrarPrefixRegex = Regex(
        """^genel\s+tekrar\s*\d*\s*[-–—:/|]*\s*""",
        RegexOption.IGNORE_CASE
    )
    private val lessonTypeSuffixRegex = Regex(
        """(?:konu\s+anlat[iıİI]m[iıİI]?\s*(?:ve|\+|&)?\s*soru\s+[cçCÇ][oöOÖ]z[uüUÜ]m[uüUÜ]?|konu\s*\+\s*soru\s*[cçCÇ][oöOÖ]z[uüUÜ]m[uüUÜ]?|konu\s*\+\s*soru|konu\s+anlat[iıİI]m[iıİI]?|soru\s+[cçCÇ][oöOÖ]z[uüUÜ]m[uüUÜ]?|soru\s+bankas[iıİI]|genel\s+tekrar\s*[-–—]?\s*full\s+tekrar|full\s+tekrar|genel\s+tekrar|[uüUÜ]n[iıİI]te\s+tekrar\s+test[iıİI]|ef[iıİI][sşSŞ][iıİI]nado\s+test[iıİI]|b[iıİI]reb[iıİI]r\s+[oöOÖ]sym|becer[iıİI]\s+temell[iıİI]\s+sorular?|yen[iıİI]\s+nes[iıİI]l\s+sorular?|sorularla\s+tekrar|[oöOÖ]sym\s+tarz[iıİI]|\bpdf\b)""",
        RegexOption.IGNORE_CASE
    )
    private val teacherTrailingRegex = Regex(
        """[-–—|/,]*\s*(?:soner\s+ard[iıİI][cçCÇ]|ard[iıİI][cçCÇ]\s+tar[iıİI]h|ramazan\s+yetg[iıİI]n|mert\s+hoca|rehber\s+matemat[iıİI]k|ey[uüUÜ]p\s*b\.?|b[iıİI]y[iıİI]kl[iıİI]\s+matemat[iıİI]k|sel[iıİI]m\s+y[uüUÜ]ksel|soner\s+ak[iıİI]nc[iıİI]|tun[cçCÇ]\s+kurt|g[uüUÜ]ler\s+y[uüUÜ]z|r[uüUÜ][sşSŞ]t[uüUÜ]\s+hoca|den[iıİI]z\s+hoca|aker\s+kartal|f[iıİI]z[iıİI]kf[iıİI]n[iıİI]to|meschemy(?:\s+k[iıİI]mya)?|b[iıİI]osem(?:\s+b[iıİI]yoloj[iıİI])?|co[gğGĞ]rafyan[iıİI]n\s+kodlar[iıİI]|ben[iıİI]m\s+hocam|zeduva|retro(?:\s+yay[iıİI]nc[iıİI]l[iıİI]k)?|n[iıİI]hal\s+den[iıİI]z(?:\s+yal[cçCÇ][iıİI]n)?|s[uüUÜ]meyra\s+bay[iıİI]r)\s*$""",
        RegexOption.IGNORE_CASE
    )
    private val oranWordRegex = Regex("""\boran\b""")
    private val veriWordRegex = Regex("""\bveri\b""")
    private val multiSpaceRegex = Regex("""\s+""")
    private val trimPunctRegex = Regex("""^[\s\-–—:|/,+•·]+|[\s\-–—:|/,+•·]+$""")

    private val preserveUppercaseWords = setOf(
        "EBOB", "EKOK", "TBMM", "DNA", "RNA", "ATP", "TYT", "AYT", "YKS", "ÖSYM", "PKBO",
        "I.", "II.", "III.", "IV.", "XIX.", "XX.", "X", "Y"
    )
    private val lowercaseConjunctions = setOf("ve", "ile", "veya", "ya", "da", "de", "için")

    private fun normalizeTrLower(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFC)
            .lowercase(trLocale)
            .replace('\u2019', '\'')
            .replace('\u2018', '\'')

    /**
     * Converts a list of camp videos so every video's `title` is ONLY its clean topic name,
     * with sequential `1, 2, 3, ...` appended when the same topic appears more than once.
     */
    fun formatCampVideoTitles(
        videos: List<CampVideoItem>,
        subjectId: String
    ): List<CampVideoItem> {
        if (videos.isEmpty()) return emptyList()

        val rawExtracted = videos.map { video ->
            extractTopicName(video.title, subjectId)
        }

        val groupKeys = rawExtracted.map { normalizeGroupKey(it) }
        val totalCounts = mutableMapOf<String, Int>()
        val canonicalLabelByKey = mutableMapOf<String, String>()

        for (i in rawExtracted.indices) {
            val key = groupKeys[i]
            totalCounts[key] = (totalCounts[key] ?: 0) + 1
            if (!canonicalLabelByKey.containsKey(key)) {
                canonicalLabelByKey[key] = rawExtracted[i]
            }
        }

        val runningIndex = mutableMapOf<String, Int>()
        return videos.mapIndexed { idx, video ->
            val key = groupKeys[idx]
            val displayBase = canonicalLabelByKey[key] ?: rawExtracted[idx]
            val total = totalCounts[key] ?: 1
            val finalTitle = if (total > 1) {
                val seq = (runningIndex[key] ?: 0) + 1
                runningIndex[key] = seq
                "$displayBase $seq"
            } else {
                displayBase
            }
            video.copy(
                episodeNumber = idx + 1,
                title = finalTitle
            )
        }
    }

    internal fun extractTopicName(rawTitle: String, subjectId: String): String {
        val nfc = Normalizer.normalize(rawTitle, Normalizer.Form.NFC)
            .replace('\u2019', '\'')
            .replace('\u2018', '\'')
            .replace('\u200B', ' ')
            .trim()

        if (subjectId == "mat") {
            resolveCanonicalMatematikTopic(nfc)?.let { return it }
        }
        if (subjectId == "turkce") {
            resolveCanonicalTurkceTopic(nfc)?.let { return it }
        }
        if (subjectId == "kimya") {
            resolveCanonicalKimyaTopic(nfc)?.let { return it }
        }

        val cleaned = sanitizeGenericTopicTitle(nfc, subjectId)
        return cleaned.ifBlank { nfc.take(42).trim() }
    }

    private fun resolveCanonicalMatematikTopic(title: String): String? {
        val lower = normalizeTrLower(title)

        // Check major algebra / Diğer Konular first when their names overlap with "grafik" (e.g. "Fonksiyon Grafikleri")
        if (lower.contains("2. derece") || lower.contains("2.derece") || lower.contains("ikinci derece") ||
            lower.contains("ii. derece") || lower.contains("ii.derece") ||
            lower.contains("ıı. derece") || lower.contains("ıı.derece") ||
            lower.contains("kökleri verilen")
        ) {
            return "İkinci Dereceden Denklemler"
        }
        if (lower.contains("polinom")) return "Polinomlar"
        if (lower.contains("fonksiyon")) return "Fonksiyonlar"

        // Problemler (check specific types before generic Problemler)
        if (lower.contains("sayı-kesir") || lower.contains("sayı kesir") || lower.contains("sayı ve kesir")) {
            return "Sayı ve Kesir Problemleri"
        }
        if (lower.contains("sayı problem") || lower.contains("sayi problem") || lower.contains("denklem kurma")) {
            return "Sayı Problemleri"
        }
        if (lower.contains("kesir problem")) return "Kesir Problemleri"
        if (lower.contains("yaş problem") || lower.contains("yas problem")) return "Yaş Problemleri"
        if ((lower.contains("yüzde") || lower.contains("yuzde")) &&
            (lower.contains("kâr") || lower.contains("kar zarar") || lower.contains("kar-zarar") || lower.contains("zarar"))
        ) {
            return "Yüzde ve Kâr - Zarar Problemleri"
        }
        if (lower.contains("kâr") || lower.contains("kar zarar") || lower.contains("kar-zarar") || lower.contains("zarar")) {
            return "Kâr - Zarar Problemleri"
        }
        if (lower.contains("yüzde") || lower.contains("yuzde") || lower.contains("faiz")) {
            return "Yüzde Problemleri"
        }
        if (lower.contains("karışım") || lower.contains("karisim")) return "Karışım Problemleri"
        if (lower.contains("hareket") || lower.contains("hız") || lower.contains("hiz ")) {
            return "Hareket Problemleri"
        }
        if (lower.contains("işçi") || lower.contains("isci") || lower.contains("emek problem") || lower.contains("havuz problem")) {
            return "İşçi Problemleri"
        }
        if (lower.contains("grafik") || lower.contains("tablo")) return "Grafik ve Tablo Problemleri"
        if (lower.contains("rutin olmayan") || lower.contains("sıradışı") || lower.contains("siradisi") ||
            lower.contains("sayısal mantık") || lower.contains("sayisal mantik") ||
            lower.contains("mantık problem") || lower.contains("mantik problem")
        ) {
            return "Rutin Olmayan Problemler"
        }

        // Remaining Diğer Konular
        if (lower.contains("kartezyen") || lower.contains("bağıntı") || lower.contains("baginti")) {
            return "Kümeler ve Kartezyen Çarpım"
        }
        if ((lower.contains("küme") || lower.contains("kume")) &&
            !lower.contains("sayı küme") && !lower.contains("sayi kume")
        ) {
            return "Kümeler"
        }
        if ((lower.contains("mantık") || lower.contains("mantik")) &&
            !lower.contains("sayısal mantık") && !lower.contains("mantık problem")
        ) {
            return "Mantık"
        }
        if (lower.contains("binom") || lower.contains("pascal")) return "Binom"
        if (lower.contains("olasılık") || lower.contains("olasilik")) return "Olasılık"
        if (lower.contains("kombinasyon") || lower.contains("komb.")) return "Kombinasyon"
        if (lower.contains("permütasyon") || lower.contains("permutasyon") || lower.contains("perm.")) {
            return "Permütasyon"
        }
        if (lower.contains("sayma")) return "Sayma ve Olasılık"
        if (veriWordRegex.containsMatchIn(lower) || lower.contains("veri-") ||
            lower.contains("istatistik") || lower.contains("mod-medyan")
        ) {
            return "Veri ve İstatistik"
        }

        // İlk 12 Konu
        if (lower.contains("çarpanlara") || lower.contains("carpanlara") || lower.contains("özdeşlik") || lower.contains("ozdeslik")) {
            return "Çarpanlara Ayırma"
        }
        if (lower.contains("köklü") || lower.contains("koklu")) return "Köklü Sayılar"
        if (lower.contains("üslü") || lower.contains("uslu")) return "Üslü Sayılar"
        if (lower.contains("mutlak")) return "Mutlak Değer"
        if (lower.contains("eşitsizlik") || lower.contains("esitsizlik") || lower.contains("sıralama") || lower.contains("siralama")) {
            return "Basit Eşitsizlikler"
        }
        if (lower.contains("orantı") || lower.contains("oranti") || oranWordRegex.containsMatchIn(lower) || lower.contains("ortalama")) {
            return "Oran - Orantı"
        }
        if (lower.contains("denklem") || lower.contains("1. derece") || lower.contains("1.derece") ||
            lower.contains("birinci derece") || lower.contains("bilinmeyenli")
        ) {
            return "Denklem Çözme"
        }
        if (lower.contains("ondalık") || lower.contains("ondalik") || lower.contains("devirli")) {
            return "Rasyonel ve Ondalık Sayılar"
        }
        if (lower.contains("rasyonel")) return "Rasyonel Sayılar"
        if (lower.contains("ebob") || lower.contains("ekok") || lower.contains("obeb") || lower.contains("okek") ||
            lower.contains("periyodik")
        ) {
            return "EBOB - EKOK"
        }
        if (lower.contains("bölme") || lower.contains("bolme") || lower.contains("bölünebilme") || lower.contains("bolunebilme")) {
            return "Bölme ve Bölünebilme"
        }
        if (lower.contains("basamak") || lower.contains("çözümleme") || lower.contains("cozumleme")) {
            return "Sayı Basamakları"
        }
        if (lower.contains("faktöriyel") || lower.contains("faktoriyel")) return "Faktöriyel"
        if (lower.contains("asal") || lower.contains("bölen sayı") || lower.contains("pozitif bölen") || lower.contains("tam bölen")) {
            return "Asal Sayılar"
        }
        if (lower.contains("ardışık") || lower.contains("ardisik")) return "Ardışık Sayılar"
        if (lower.contains("tek çift") || lower.contains("tek-çift") || lower.contains("tek ve çift") || lower.contains("tek cift")) {
            return "Tek ve Çift Sayılar"
        }
        if (lower.contains("pozitif negatif") || lower.contains("pozitif-negatif") ||
            lower.contains("pozitif ve negatif") || lower.contains("pozitiflik") || lower.contains("negatiflik")
        ) {
            return "Pozitif ve Negatif Sayılar"
        }
        if (lower.contains("temel kavram") || lower.contains("sayı küme") || lower.contains("sayi kume") ||
            lower.contains("işlem yeteneği") || lower.contains("işlem aritmetiği") || lower.contains("işlem önceliği") ||
            lower.contains("doğal sayı") || lower.contains("tam sayı") || lower.contains("en büyük") || lower.contains("en küçük") ||
            lower.contains("özel sayı") || lower.contains("rakam")
        ) {
            return "Temel Kavramlar"
        }
        if (lower.contains("problem")) return "Problemler"

        return null
    }

    private fun resolveCanonicalTurkceTopic(title: String): String? {
        val lower = normalizeTrLower(title)
        return when {
            lower.contains("ses bilgisi") -> "Ses Bilgisi"
            lower.contains("yazım kuralları") || lower.contains("yazim kurallari") -> "Yazım Kuralları"
            lower.contains("noktalama") -> "Noktalama İşaretleri"
            lower.contains("sözcükte yapı") || lower.contains("sozcukte yapi") -> "Sözcükte Yapı"
            lower.contains("sözcükte anlam") || lower.contains("sozcukte anlam") -> "Sözcükte Anlam"
            lower.contains("cümlede anlam") || lower.contains("cumlede anlam") -> "Cümlede Anlam"
            lower.contains("cümlenin öge") || lower.contains("cumlenin oge") -> "Cümlenin Ögeleri"
            lower.contains("cümle tür") || lower.contains("cumle tur") || lower.contains("cümle çeşit") -> "Cümle Türleri"
            lower.contains("anlatım bozuk") || lower.contains("anlatim bozuk") -> "Anlatım Bozukluğu"
            lower.contains("fiilimsi") || lower.contains("eylemsi") -> "Fiilimsiler"
            lower.contains("fiilde çatı") || lower.contains("eylemde çatı") || lower.contains("çatı") -> "Fiilde Çatı"
            lower.contains("ek fiil") || lower.contains("ek eylem") -> "Ek Fiil"
            lower.contains("fiiller") || lower.contains("eylemler") || lower.contains("fiil ") -> "Fiiller"
            lower.contains("tamlama") -> "Tamlamalar"
            lower.contains("isimler") || lower.contains("adlar") || Regex("""\bisim\b""").containsMatchIn(lower) -> "İsimler"
            lower.contains("sıfat") || lower.contains("sifat") -> "Sıfatlar"
            lower.contains("zamir") -> "Zamirler"
            lower.contains("zarf") -> "Zarflar"
            lower.contains("edat") || lower.contains("bağlaç") || lower.contains("ünlem") -> "Edat - Bağlaç - Ünlem"
            lower.contains("sözcük tür") -> "Sözcük Türleri"
            lower.contains("ana düşünce") || lower.contains("ana dusunce") -> "Paragrafta Ana Düşünce"
            lower.contains("yardımcı düşünce") || lower.contains("yardimci dusunce") -> "Paragrafta Yardımcı Düşünce"
            lower.contains("paragrafın yapı") || lower.contains("paragrafin yapi") || lower.contains("akışı bozan") -> "Paragrafın Yapısı"
            lower.contains("anlatım biçim") || lower.contains("düşünceyi geliştirme") -> "Anlatım Biçimleri"
            lower.contains("paragraf") -> "Paragraf"
            else -> null
        }
    }

    private fun resolveCanonicalKimyaTopic(title: String): String? {
        val lower = normalizeTrLower(title)
        return when {
            lower.contains("kimya her yerde") -> "Kimya Her Yerde"
            lower.contains("asit") || lower.contains("baz") || lower.contains("tuz") -> "Asitler, Bazlar ve Tuzlar"
            lower.contains("karışım") || lower.contains("karisim") -> "Karışımlar"
            lower.contains("mol kavram") -> "Mol Kavramı"
            lower.contains("kimyasal hesapla") -> "Kimyasal Hesaplamalar"
            lower.contains("temel kanun") || lower.contains("temel kimya kanun") -> "Kimyanın Temel Kanunları"
            lower.contains("doğa ve kimya") || lower.contains("doga ve kimya") -> "Doğa ve Kimya"
            lower.contains("maddenin hal") || lower.contains("maddenin hâl") -> "Maddenin Halleri"
            lower.contains("etkileşim") || lower.contains("etkilesim") -> "Kimyasal Türler Arası Etkileşimler"
            lower.contains("atom") || lower.contains("periyodik") -> "Atom ve Periyodik Sistem"
            lower.contains("kimya bilimi") || lower.contains("simya") || lower.contains("sembolik dil") || lower.contains("iş güvenliği") -> "Kimya Bilimi"
            else -> null
        }
    }

    private fun sanitizeGenericTopicTitle(nfc: String, subjectId: String): String {
        // 1) Zeduva 12 Günde Kritik Konular parenthetical format: "... 12 GÜNDE (GÜN-4 Newton Hareket Yasaları Soru Çözümü)"
        val parenMatch = parentheticalDayTopicRegex.find(nfc)
        if (parenMatch != null) {
            val inner = cleanTopicFragment(parenMatch.groupValues[1], subjectId)
            if (inner.isNotBlank()) return polishTurkishTitle(inner)
        }
        // Zeduva variant without opening paren before GÜN: "... | GÜN 8 Türkiye'nin yer şekilleri Konu Anlatım)"
        if (normalizeTrLower(nfc).contains("kritik konular")) {
            val trailMatch = trailingDayTopicRegex.find(nfc)
            if (trailMatch != null) {
                val inner = cleanTopicFragment(trailMatch.groupValues[1], subjectId)
                if (inner.isNotBlank()) return polishTurkishTitle(inner)
            }
        }

        // 2) Normalize Zeduva capital " I " separators into pipes so we can split cleanly
        val pipeNormalized = zeduvaCapitalIPipeRegex.replace(nfc, " | ")
        val segments = pipeNormalized.split("|").map { it.trim() }.filter { it.isNotEmpty() }

        // Keep only non-boilerplate topic segments
        val topicSegments = segments.filterNot { seg ->
            val cleanSeg = seg.trim()
            pureNumberRegex.matches(cleanSeg) ||
                campBoilerplateSegmentRegex.containsMatchIn(cleanSeg) ||
                cleanSeg.matches(Regex("""^\s*(?:[gğGĞ][uüUÜ]n\s*[-–—.]?\s*\d+|\d+\s*\.?\s*[gğGĞ][uüUÜ]n|20\d{2}(?:\s*[-–—]\s*(?:20)?\d{2})?)\s*$"""))
        }

        val bestSegment = when {
            topicSegments.isNotEmpty() -> topicSegments.first()
            segments.isNotEmpty() -> segments.first()
            else -> nfc
        }

        val cleaned = cleanTopicFragment(bestSegment, subjectId)
        return polishTurkishTitle(cleaned)
    }

    private fun cleanTopicFragment(fragment: String, subjectId: String): String {
        var s = fragment
        s = leadingNumberingRegex.replace(s, "")
        s = examPrefixRegex.replace(s, "")
        s = genelTekrarPrefixRegex.replace(s, "")
        s = inkilapPrefixRegex.replace(s, "")
        s = inlineCampPhraseRegex.replace(s, "")
        s = dateRangeParensRegex.replace(s, " ")
        s = yearRegex.replace(s, " ")
        s = dayTokenRegex.replace(s, " ")
        s = dersVideoPartRegex.replace(s, " ")
        s = lessonTypeSuffixRegex.replace(s, " ")
        s = trimPunctRegex.replace(s, "")
        s = teacherTrailingRegex.replace(s, "")
        s = trimPunctRegex.replace(s, "")
        s = trailingRomanOrNumberRegex.replace(s, "")
        s = inlineRomanBeforeDashRegex.replace(s, " ")
        s = trimPunctRegex.replace(s, "")
        // Clean dangling empty parens or repeated dashes
        s = s.replace(Regex("""\(\s*[-–—]*\s*\)"""), " ")
        s = s.replace(Regex("""\s*-\s*"""), " - ")
        s = s.replace(Regex("""\s+[-–—]\s+[-–—]\s+"""), " - ")
        s = multiSpaceRegex.replace(s, " ").trim()
        s = trimPunctRegex.replace(s, "")
        // Handle Fizikfinito "Madde I Maddenin Ortak Özellikleri" -> keep clean readable form
        s = s.replace(Regex("""\s+I\s+"""), " - ")
        // Clean Tarih "I.tbmm" -> "I. TBMM"
        s = s.replace(Regex("""\bI\.\s*tbmm\b""", RegexOption.IGNORE_CASE), "I. TBMM")
        s = s.replace(Regex("""^I\s+TBMM"""), "I. TBMM")

        // Strip duplicate unit echo like "Isı Sıcaklık İç Enerji - Isı Sıcaklık"
        val dashParts = s.split(Regex("""\s*[-–—]\s*""")).map { it.trim() }.filter { it.isNotEmpty() }
        if (dashParts.size == 2) {
            val a = normalizeTrLower(dashParts[0])
            val b = normalizeTrLower(dashParts[1])
            if (a.contains(b) && b.length >= 4) {
                s = dashParts[0]
            } else if (b.contains(a) && a.length >= 4) {
                s = dashParts[1]
            }
        }

        // Normalize minor singular/plural variants within Coğrafya ("Afet" / "Afetler" -> "Doğal Afetler")
        if (subjectId == "cografya") {
            val lower = normalizeTrLower(s)
            if (lower == "afet" || lower == "afetler" || lower == "doğal afet" || lower == "doğal afetler") {
                return "Doğal Afetler"
            }
        }

        return s.trim()
    }

    private fun polishTurkishTitle(text: String): String {
        val cleaned = multiSpaceRegex.replace(text, " ").trim()
        if (cleaned.isBlank()) return ""
        val words = cleaned.split(" ")
        return words.mapIndexed { idx, rawWord ->
            val upper = rawWord.uppercase(trLocale)
            when {
                preserveUppercaseWords.contains(upper) -> upper
                upper.startsWith("TBMM") -> "TBMM" + rawWord.substring(4).lowercase(trLocale)
                idx > 0 && lowercaseConjunctions.contains(rawWord.lowercase(trLocale)) -> rawWord.lowercase(trLocale)
                rawWord.any { it.isUpperCase() } && rawWord.any { it.isLowerCase() } -> rawWord
                else -> {
                    val lower = rawWord.lowercase(trLocale)
                    if (lower.isNotEmpty()) {
                        lower.substring(0, 1).uppercase(trLocale) + lower.substring(1)
                    } else {
                        lower
                    }
                }
            }
        }.joinToString(" ")
    }

    private fun normalizeGroupKey(topicName: String): String =
        normalizeTrLower(topicName)
            .replace(Regex("""[^\p{L}\p{N}]+"""), " ")
            .trim()
}
