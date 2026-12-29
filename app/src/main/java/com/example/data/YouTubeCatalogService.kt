package com.example.data

import android.util.Log
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "YouTubeCatalogService"
private const val EU_SOCS_COOKIE = "SOCS=CAESEwgDEgk0ODE3Nzk3MjQaAmVuIAEaBgiA_LyaBg"
private const val WEB_UA =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

/**
 * EU-safe, zero-API-key, strictly playlist-driven YouTube camp loader.
 *
 * Uses a 3-tier playlist fetch pipeline so EU/Europe consent walls never block videos:
 *  1) Official YouTube InnerTube JSON API (`youtubei/v1/browse`, browseId = "VL<playlistId>")
 *  2) Official Public YouTube Atom/XML Playlist Feed (`feeds/videos.xml?playlist_id=<playlistId>`)
 *  3) Playlist HTML with modern EU `SOCS` consent cookie
 *
 * When a teacher has a fixed `playlistId` (such as user-provided Rehber Matematik and Rüştü Hoca
 * playlists), ONLY videos inside that exact playlist are ever loaded — zero external videos.
 */
object YouTubeCatalogService {

    private val playlistCache = ConcurrentHashMap<String, List<CampVideoItem>>()
    private val discoveredPlaylistIdCache = ConcurrentHashMap<String, String>()

    suspend fun fetchCampVideos(
        teacher: TeacherProfile,
        category: TeacherCampCategory,
        forceRefresh: Boolean = false
    ): List<CampVideoItem> {
        val configuredPlaylistId = category.playlistId

        val fetched = withContext(Dispatchers.IO) {
            // 1) STRICT MODE: When an exact playlistId is assigned, NEVER fetch videos from anywhere else!
            if (!configuredPlaylistId.isNullOrBlank()) {
                val playlistVideos = loadPlaylistCached(
                    playlistId = configuredPlaylistId,
                    fallbackChannel = teacher.name,
                    forceRefresh = forceRefresh
                )
                return@withContext filterWithinPlaylistForCategory(
                    playlistVideos = playlistVideos,
                    categoryId = category.id,
                    subjectId = teacher.subjectId
                )
            }

            // 2) DISCOVERY MODE (e.g. Zeduva Soner Ardıç Tarih & Retro Yayıncılık Din/Felsefe):
            // Find strictly THAT teacher's own camp playlist via InnerTube!
            val discoveryKey = if (teacher.id == "hoca_tarih" && category.id == "kritik_konular") {
                "${teacher.id}_kritik"
            } else {
                teacher.id
            }
            val discoveredId = if (!forceRefresh && discoveredPlaylistIdCache.containsKey(discoveryKey)) {
                discoveredPlaylistIdCache[discoveryKey]
            } else {
                discoverTeacherCampPlaylistId(teacher, category)?.also { found ->
                    discoveredPlaylistIdCache[discoveryKey] = found
                }
            }

            if (!discoveredId.isNullOrBlank()) {
                val playlistVideos = loadPlaylistCached(
                    playlistId = discoveredId,
                    fallbackChannel = teacher.name,
                    forceRefresh = forceRefresh
                )
                if (playlistVideos.isNotEmpty()) {
                    return@withContext filterWithinPlaylistForCategory(
                        playlistVideos = playlistVideos,
                        categoryId = category.id,
                        subjectId = teacher.subjectId
                    )
                }
            }

            // 3) Strict teacher-channel InnerTube search fallback (only if playlist search returned nothing)
            val fallbackQueries = listOf(
                "${teacher.youtubeQuery} ${category.youtubeQuerySuffix}".trim(),
                "${teacher.youtubeQuery} kampı".trim()
            ).distinct()

            for (q in fallbackQueries) {
                val raw = runCatching { searchVideosViaInnerTube(query = q, maxResults = 24) }
                    .onFailure { Log.w(TAG, "InnerTube video search failed for '$q': ${it.message}") }
                    .getOrNull()
                    .orEmpty()
                val strictlyMatched = filterStrictTeacherVideos(raw, teacher)
                if (strictlyMatched.isNotEmpty()) {
                    return@withContext strictlyMatched
                }
            }
            emptyList()
        }

        return if (fetched.isNotEmpty()) {
            CampTopicTitleFormatter.formatCampVideoTitles(
                videos = fetched,
                subjectId = teacher.subjectId
            )
        } else {
            val withFallbackMeta = category.fallbackVideos.map { item ->
                item.copy(
                    playlistId = configuredPlaylistId,
                    searchQuery = "${teacher.youtubeQuery} ${item.title}"
                )
            }
            CampTopicTitleFormatter.formatCampVideoTitles(
                videos = withFallbackMeta,
                subjectId = teacher.subjectId
            )
        }
    }

    private fun loadPlaylistCached(
        playlistId: String,
        fallbackChannel: String,
        forceRefresh: Boolean
    ): List<CampVideoItem> {
        if (!forceRefresh) {
            playlistCache[playlistId]?.let { if (it.isNotEmpty()) return it }
        }

        // Tier 1: InnerTube JSON browse API (multi-page continuation up to 260 videos, bypasses EU consent screen)
        val fromInnerTube = runCatching {
            fetchPlaylistViaInnerTube(playlistId, fallbackChannel, maxResults = 260)
        }.onFailure {
            Log.w(TAG, "InnerTube browse failed for $playlistId: ${it.message}")
        }.getOrNull().orEmpty()

        if (fromInnerTube.isNotEmpty()) {
            playlistCache[playlistId] = fromInnerTube
            return fromInnerTube
        }

        // Tier 2: Official YouTube public XML/Atom playlist feed (always open worldwide, zero consent wall)
        val fromFeed = runCatching {
            fetchPlaylistViaAtomFeed(playlistId, fallbackChannel, maxResults = 50)
        }.onFailure {
            Log.w(TAG, "Atom feed failed for $playlistId: ${it.message}")
        }.getOrNull().orEmpty()

        if (fromFeed.isNotEmpty()) {
            playlistCache[playlistId] = fromFeed
            return fromFeed
        }

        // Tier 3: Playlist web page with modern EU SOCS cookie
        val fromHtml = runCatching {
            fetchPlaylistViaHtml(playlistId, fallbackChannel, maxResults = 100)
        }.onFailure {
            Log.w(TAG, "Playlist HTML failed for $playlistId: ${it.message}")
        }.getOrNull().orEmpty()

        if (fromHtml.isNotEmpty()) {
            playlistCache[playlistId] = fromHtml
        }
        return fromHtml
    }

    private fun fetchPlaylistViaInnerTube(
        playlistId: String,
        fallbackChannel: String,
        maxResults: Int
    ): List<CampVideoItem> {
        val endpoint = "https://www.youtube.com/youtubei/v1/browse?prettyPrint=false"
        val body = JSONObject().apply {
            put("context", innerTubeClientContext())
            put("browseId", "VL$playlistId")
        }
        val response = postJson(endpoint, body) ?: return emptyList()
        var root = JSONObject(response)
        val results = mutableListOf<CampVideoItem>()
        val seenIds = HashSet<String>()
        collectPlaylistRenderers(root, playlistId, fallbackChannel, results, seenIds, maxResults)

        // Follow playlist continuation pages (up to 3 total pages / 260 videos) so large camps
        // like Eyüp B., Mert Hoca, Selim Hoca, Soner Hoca, and Tunç Hoca never truncate at 100 videos.
        val seenTokens = HashSet<String>()
        var page = 1
        while (page < 3 && results.size < maxResults) {
            val token = extractContinuationToken(root) ?: break
            if (!seenTokens.add(token)) break
            val beforeCount = results.size
            val nextBody = JSONObject().apply {
                put("context", innerTubeClientContext())
                put("continuation", token)
            }
            val nextResponse = runCatching { postJson(endpoint, nextBody) }.getOrNull() ?: break
            root = runCatching { JSONObject(nextResponse) }.getOrNull() ?: break
            collectPlaylistRenderers(root, playlistId, fallbackChannel, results, seenIds, maxResults)
            if (results.size == beforeCount) break
            page++
        }

        return normalizeEpisodeOrder(results)
    }

    private fun extractContinuationToken(node: Any?): String? {
        if (node == null) return null
        when (node) {
            is JSONObject -> {
                if (node.has("continuationCommand")) {
                    val token = node.optJSONObject("continuationCommand")?.optString("token")
                    if (!token.isNullOrBlank()) return token
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val found = extractContinuationToken(node.opt(k))
                    if (found != null) return found
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    val found = extractContinuationToken(node.opt(i))
                    if (found != null) return found
                }
            }
        }
        return null
    }

    private fun normalizeEpisodeOrder(items: List<CampVideoItem>): List<CampVideoItem> {
        if (items.size < 4) return items
        val dayRegex = Regex("""(\d+)\s*\.\s*g[uü]n""", RegexOption.IGNORE_CASE)
        val firstDay = dayRegex.find(items.first().title)?.groupValues?.get(1)?.toIntOrNull()
        val lastDay = dayRegex.find(items.last().title)?.groupValues?.get(1)?.toIntOrNull()
        return if (firstDay != null && lastDay != null && firstDay > lastDay + 5) {
            items.reversed().mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
        } else {
            items
        }
    }

    private fun fetchPlaylistViaAtomFeed(
        playlistId: String,
        fallbackChannel: String,
        maxResults: Int
    ): List<CampVideoItem> {
        val url = URL("https://www.youtube.com/feeds/videos.xml?playlist_id=$playlistId")
        val xml = fetchText(url) ?: return emptyList()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        val results = mutableListOf<CampVideoItem>()
        val seenIds = HashSet<String>()

        var inEntry = false
        var inAuthor = false
        var currentTag = ""
        var videoId: String? = null
        var title: String? = null
        var author: String? = null

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && results.size < maxResults) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name
                    if (currentTag == "entry") {
                        inEntry = true
                        videoId = null
                        title = null
                        author = null
                    } else if (inEntry && currentTag == "author") {
                        inAuthor = true
                    }
                }
                XmlPullParser.TEXT -> {
                    val text = parser.text?.trim().orEmpty()
                    if (inEntry && text.isNotEmpty()) {
                        when {
                            currentTag == "yt:videoId" -> videoId = text
                            currentTag == "title" && !inAuthor -> title = (title ?: "") + text
                            currentTag == "name" && inAuthor -> author = (author ?: "") + text
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val endName = parser.name
                    if (endName == "author") {
                        inAuthor = false
                    } else if (endName == "entry" && inEntry) {
                        val vid = videoId?.takeIf { it.length == 11 }
                        val ttl = title?.takeIf { it.isNotBlank() }
                        if (vid != null && ttl != null && seenIds.add(vid)) {
                            results.add(
                                CampVideoItem(
                                    id = "yt_feed_${playlistId}_$vid",
                                    episodeNumber = results.size + 1,
                                    title = ttl,
                                    channelName = author?.takeIf { it.isNotBlank() } ?: fallbackChannel,
                                    durationLabel = "Kamp",
                                    youtubeVideoId = vid,
                                    playlistId = playlistId,
                                    thumbnailUrl = "https://i.ytimg.com/vi/$vid/hqdefault.jpg",
                                    searchQuery = ttl
                                )
                            )
                        }
                        inEntry = false
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }
        return results
    }

    private fun fetchPlaylistViaHtml(
        playlistId: String,
        fallbackChannel: String,
        maxResults: Int
    ): List<CampVideoItem> {
        val url = URL("https://www.youtube.com/playlist?list=$playlistId&hl=tr&gl=TR")
        val html = fetchText(url) ?: return emptyList()
        val jsonText = extractYtInitialDataJson(html) ?: return emptyList()
        val root = JSONObject(jsonText)
        val results = mutableListOf<CampVideoItem>()
        val seenIds = HashSet<String>()
        collectPlaylistRenderers(root, playlistId, fallbackChannel, results, seenIds, maxResults)
        return results
    }

    private val trLocale = Locale("tr", "TR")
    private val oranWordRegex = Regex("""\boran\b""")
    private val dayZeroRegex = Regex("""(?:^|[^\d])0\s*\.\s*(?:g[uü]n|ders)\b""")
    private val multiDayCompilationRegex = Regex("""\d+\s*\.?\s*g[uü]n\s*-\s*\d+\s*\.\s*g[uü]n|\d+\s*-\s*\d+\s*\.\s*g[uü]n""")

    private fun normalizeTrLower(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFC)
            .lowercase(trLocale)
            .replace('\u2019', '\'')
            .replace('\u2018', '\'')

    /**
     * Filters out non-lesson promo/intro/rehberlik/shorts/deneme/olimpiyat/stitched-compilation videos
     * so every camp box contains strictly real topic lesson videos.
     */
    internal fun isNonLessonJunkVideo(title: String, durationLabel: String): Boolean {
        val lower = normalizeTrLower(title)

        // Reject YouTube Shorts and ultra-short clips (< 2 minutes)
        if (lower.contains("#shorts") || lower.contains("#short") || lower.contains("youtube shorts")) {
            return true
        }
        val durationParts = durationLabel.split(":").mapNotNull { it.toIntOrNull() }
        if (durationParts.size == 2 && durationParts[0] < 2) {
            return true
        }

        // Reject Day 0 intro episodes (strictly 0.Gün/0.Ders, NEVER 10.Gün/20.Gün/30.Gün!)
        if (dayZeroRegex.containsMatchIn(lower)) {
            return true
        }

        // Reject stitched multi-day full-unit duplicate re-uploads (e.g. "10.Gün-12.Gün", "1. Ünite - Tek Video", "Soru Bankası Çözümleri")
        if (multiDayCompilationRegex.containsMatchIn(lower) ||
            (lower.contains("tek video") && (lower.contains("ünite") || lower.contains("unite") || lower.contains("soru bankası"))) ||
            lower.contains("soru bankası çözüm")
        ) {
            return true
        }

        val junkTokens = listOf(
            "tanıtım", "tanitim",
            "başlıyor", "basliyor", "baslıyor",
            "yol haritası", "yol haritasi",
            "sözleşme", "sozlesme",
            "kamplarımız", "kamplarimiz",
            "tyt bitmeden",
            "ayt'ye başlanır", "aytye başlanır", "ayt'ye baslanir",
            "yanılgısı", "yanilgisi",
            "geç olmadan izle", "gec olmadan izle",
            "ilk 30 gün", "ilk 30 gun",
            "nasıl çalışılır", "nasil calisilir",
            "rehberlik",
            "değerlendirme noktası", "degerlendirme noktasi",
            "hakkında (dinleyin", "hakkinda (dinleyin",
            "duyuru",
            "deneme sınav", "deneme çöz", "tyt deneme", "denemesi", "denemeler", "deneme ",
            "olimpiyat",
            "kamp programı", "kamp programi", "ders programı", "ders programi",
            "çalışma programı", "calisma programi",
            "kitap tanıtım", "kitap tanitim", "kitap inceleme", "cep kitabı", "cep kitabi",
            "1 kitap 3 kamp", "zemin hazırla", "zemin hazirla",
            "msü biyoloji analizi", "msu biyoloji analizi", "ne sorarlar",
            "ayt kimya",
            "nasıl takip", "nasil takip",
            "başlamadan önce", "baslamadan once",
            "nasıl fullenir", "nasil fullenir",
            "çekiliş", "cekilis", "fragman", "motivasyon"
        )
        return junkTokens.any { lower.contains(it) }
    }

    /**
     * Strict matcher for the exact 12 TYT Math foundation topics:
     * 1. Temel Kavramlar (Sayı Kümeleri, Tek-Çift, Pozitif-Negatif, En Büyük/Küçük Değer, Ardışık, Asal, Faktöriyel, İşlem Aritmetiği/Yeteneği)
     * 2. Sayı Basamakları
     * 3. Bölme ve Bölünebilme
     * 4. EBOB - EKOK (Periyodik Durumlar/Problemler)
     * 5. Rasyonel Sayılar (Ondalık Sayılar)
     * 6. Basit Eşitsizlikler
     * 7. Mutlak Değer
     * 8. Üslü Sayılar
     * 9. Köklü Sayılar
     * 10. Çarpanlara Ayırma (Özdeşlikler)
     * 11. Oran - Orantı (Ortalamalar)
     * 12. Denklem Çözme / 1. Dereceden Denklemler (I ve II Bilinmeyenli Denklemler)
     */
    internal fun matchesIlk12Konu(title: String): Boolean {
        val lower = normalizeTrLower(title)

        // Strict exclusions: 2. dereceden, Diğer Konular, Geometri, AYT topics
        // Note: In tr_TR locale, uppercase Roman "II" lowercases to dotless "ıı"!
        val hardExclusions = listOf(
            "2. derece", "2.derece", "ikinci derece",
            "ii. derece", "ii.derece", "ıı. derece", "ıı.derece",
            "karmaşık", "karmasik",
            "fonksiyon", "polinom", "mantık", "mantik",
            "permütasyon", "permutasyon", "kombinasyon", "olasılık", "olasilik",
            "binom", "veri", "istatistik", "grafik", "sayma",
            "parabol", "logaritma", "trigonometri", "limit", "türev", "integral",
            "geometri", "üçgen", "açılar", "doğruda açı", "üçgende açı", "açıortay",
            "çember", "dörtgen", "çokgen", "prizma", "katı cisim",
            "hareket", "karışım", "karisim", "yüzde", "yuzde", "işçi", "isci",
            "yaş problem", "yas problem", "sayı problem", "sayi problem",
            "kesir problem", "sayı-kesir", "sayı kesir", "kâr", "kar zarar", "kar-zarar",
            "rutin olmayan", "denklem kurma", "hız problem", "hiz problem"
        )
        if (hardExclusions.any { lower.contains(it) }) return false

        // "Kümeler" is Diğer Konular, EXCEPT "Sayı Kümeleri" which is Temel Kavramlar
        if ((lower.contains("küme") || lower.contains("kume")) &&
            !lower.contains("sayı küme") && !lower.contains("sayi kume")
        ) {
            return false
        }

        // Exclude Problemler videos EXCEPT EBOB-EKOK / Periyodik / Oran-Orantı
        val isEbobPeriyodikOrOranti = lower.contains("ebob") || lower.contains("ekok") ||
            lower.contains("obeb") || lower.contains("okek") ||
            lower.contains("periyodik") || lower.contains("orantı") || lower.contains("oranti")
        if (lower.contains("problem") && !isEbobPeriyodikOrOranti) {
            return false
        }

        val topicKeywords = listOf(
            // 1. Temel Kavramlar
            "temel kavram", "sayı küme", "sayi kume",
            "tek çift", "tek-çift", "tek ve çift", "tek cift",
            "pozitif negatif", "pozitif-negatif", "pozitif ve negatif", "pozitiflik", "negatiflik",
            "en büyük", "en küçük", "en buyuk", "en kucuk",
            "ardışık", "ardisik", "asal", "faktöriyel", "faktoriyel",
            "işlem yeteneği", "islem yetenegi", "işlem aritmetiği", "islem aritmetigi",
            "işlem önceliği", "islem onceligi",
            "bölen sayı", "bolen sayi", "pozitif bölen", "tam bölen",
            "özel sayı", "ozel sayi", "doğal sayı", "tam sayı", "rakam",
            // 2. Sayı Basamakları
            "basamak", "çözümleme", "cozumleme",
            // 3. Bölme ve Bölünebilme
            "bölme", "bolme", "bölünebilme", "bolunebilme",
            // 4. EBOB - EKOK
            "ebob", "ekok", "obeb", "okek", "periyodik",
            // 5. Rasyonel Sayılar
            "rasyonel", "ondalık", "ondalik", "devirli",
            // 6. Basit Eşitsizlikler
            "eşitsizlik", "esitsizlik", "sıralama", "siralama",
            // 7. Mutlak Değer
            "mutlak değer", "mutlak deger", "mutlak",
            // 8. Üslü Sayılar
            "üslü", "uslu",
            // 9. Köklü Sayılar
            "köklü", "koklu",
            // 10. Çarpanlara Ayırma
            "çarpanlara", "carpanlara", "özdeşlik", "ozdeslik",
            // 11. Oran - Orantı
            "orantı", "oranti", "ortalama",
            // 12. Denklem Çözme / 1. Dereceden Denklemler
            "denklem", "1. derece", "1.derece", "i. derece", "i.derece",
            "ı. derece", "ı.derece", "birinci derece", "bilinmeyenli"
        )
        return topicKeywords.any { lower.contains(it) } || oranWordRegex.containsMatchIn(lower)
    }

    /**
     * Strict matcher for the exact 9 TYT Problemler topics:
     * 1. Sayı Problemleri (Denklem Kurma Problemleri)
     * 2. Kesir Problemleri
     * 3. Yaş Problemleri
     * 4. Yüzde, Kâr - Zarar Problemleri
     * 5. Karışım Problemleri
     * 6. Hareket (Hız) Problemleri
     * 7. İşçi Problemleri (İşçi - Emek)
     * 8. Grafik ve Tablo Problemleri (Grafik Analizi)
     * 9. Rutin Olmayan Problemler (Sıradışı / Sayısal Mantık / Yeni Nesil Kurgu Problemleri)
     */
    internal fun matchesProblemler(title: String): Boolean {
        val lower = normalizeTrLower(title)

        // Strict exclusions: İlk 12 Konu (incl. EBOB-EKOK, Periyodik, Oran-Orantı), Diğer Konular, Geometri
        val hardExclusions = listOf(
            "ebob", "ekok", "obeb", "okek", "periyodik",
            "orantı", "oranti",
            "temel kavram", "sayı basamak", "bölme", "bölünebilme",
            "rasyonel", "ondalık", "eşitsizlik", "mutlak değer",
            "üslü", "köklü", "çarpanlara", "özdeşlik",
            "küme", "kume", "fonksiyon", "polinom",
            "olasılık", "olasilik", "permütasyon", "permutasyon",
            "kombinasyon", "binom",
            "2. derece", "2.derece", "ikinci derece",
            "ii. derece", "ii.derece", "ıı. derece", "ıı.derece",
            "karmaşık", "karmasik",
            "geometri", "üçgen", "açılar", "doğruda açı", "üçgende açı", "açıortay",
            "çember", "dörtgen", "çokgen"
        )
        if (hardExclusions.any { lower.contains(it) }) return false

        // Exclude standalone Mantık (propositional logic) while keeping "Sayısal Mantık" & "Mantık Problemleri"
        val isLogicTopic = (lower.contains("mantık") || lower.contains("mantik")) &&
            !lower.contains("sayısal mantık") && !lower.contains("sayisal mantik") &&
            !lower.contains("mantık problem") && !lower.contains("mantik problem")
        if (isLogicTopic) return false

        val problemKeywords = listOf(
            "problem",
            "sayı-kesir", "sayı kesir", "sayı ve kesir", "denklem kurma",
            "yüzde", "yuzde", "kâr", "kar zarar", "kar-zarar", "faiz",
            "karışım", "karisim",
            "hareket", "hız", "hiz ",
            "işçi", "isci", "emek problem", "havuz problem",
            "grafik", "tablo",
            "rutin olmayan", "sıradışı", "siradisi", "sayısal mantık", "sayisal mantik"
        )
        return problemKeywords.any { lower.contains(it) }
    }

    private val veriWordRegex = Regex("""\bveri\b""")

    /**
     * Strict matcher for the exact 7 TYT Diğer Konular topics:
     * 1. Mantık (Önermeler, Bağlaçlar — NOT Sayısal Mantık / Mantık Problemleri)
     * 2. Kümeler ve Kartezyen Çarpım (NOT Sayı Kümeleri)
     * 3. Fonksiyonlar
     * 4. Polinomlar
     * 5. İkinci Dereceden Denklemler (NOT Karmaşık Sayılar)
     * 6. Permütasyon, Kombinasyon, Binom ve Olasılık (PKBO)
     * 7. Veri ve İstatistik
     */
    internal fun matchesDigerKonular(title: String): Boolean {
        val lower = normalizeTrLower(title)

        // Exclude Karmaşık Sayılar (not part of the requested 7 topics)
        if (lower.contains("karmaşık") || lower.contains("karmasik")) return false

        // Exclude Sayısal Mantık / Mantık Problemleri (those belong to Temel Kavramlar / Problemler)
        val isPropositionalLogic = (lower.contains("mantık") || lower.contains("mantik")) &&
            !lower.contains("sayısal mantık") && !lower.contains("sayisal mantik") &&
            !lower.contains("mantık problem") && !lower.contains("mantik problem")

        // Exclude "Sayı Kümeleri" (that belongs to Temel Kavramlar)
        val isKumeTopic = (lower.contains("küme") || lower.contains("kume")) &&
            !lower.contains("sayı küme") && !lower.contains("sayi kume")

        val isVeriIstatistik = veriWordRegex.containsMatchIn(lower) ||
            lower.contains("veri-") || lower.contains("istatistik") || lower.contains("mod-medyan")

        if (isPropositionalLogic || isKumeTopic || isVeriIstatistik) return true

        val otherKeywords = listOf(
            "kartezyen", "bağıntı", "baginti",
            "fonksiyon",
            "polinom",
            "2. derece", "2.derece", "ikinci derece",
            "ii. derece", "ii.derece", "ıı. derece", "ıı.derece",
            "kökleri verilen", "kokleri verilen",
            "permütasyon", "permutasyon", "perm.",
            "kombinasyon", "komb.",
            "binom", "multinom", "pascal üçgeni",
            "olasılık", "olasilik",
            "sayma", "kaç farklı şekilde", "kac farkli sekilde"
        )
        return otherKeywords.any { lower.contains(it) }
    }

    private val dayAndPartRegex = Regex("""(\d+)\s*\.\s*g[uü]n""", RegexOption.IGNORE_CASE)
    private val videoPartRegex = Regex("""(\d+)\s*\.\s*video""", RegexOption.IGNORE_CASE)

    private fun sortDayLabeledEpisodesIfUniform(items: List<CampVideoItem>): List<CampVideoItem> {
        if (items.size < 2) return items
        val extracted = items.mapIndexed { idx, item ->
            val day = dayAndPartRegex.find(item.title)?.groupValues?.get(1)?.toIntOrNull()
            val part = videoPartRegex.find(item.title)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            Triple(item, day, part * 1000 + idx)
        }
        // Only reorder when every video in this category carries an explicit "X.Gün" tag
        return if (extracted.all { it.second != null }) {
            extracted
                .sortedWith(compareBy<Triple<CampVideoItem, Int?, Int>> { it.second!! }.thenBy { it.third })
                .map { it.first }
        } else {
            items
        }
    }

    /**
     * Strict matcher for the exact 6 TYT Coğrafya Önemli Konular:
     * 1. İklim Bilgisi ve Büyük İklim Tipleri (Sıcaklık, basınç-rüzgârlar, nem-yağış, Dünya/Türkiye iklimleri)
     * 2. Nüfus ve Yerleşme (Nüfus piramitleri, nüfusun dağılışı, Türkiye'de nüfus, yerleşmeler, göçler)
     * 3. Doğal Afetler (Deprem, heyelan, sel, çığ, orman yangınları)
     * 4. Harita Bilgisi ve İzohipsler
     * 5. Bölge Kavramı ve Uluslararası Ulaşım Hatları
     * 6. İç ve Dış Kuvvetler (İç kuvvetler, akarsular, karstik şekiller, rüzgâr-buzul, dalga-kıyı tipleri)
     */
    internal fun matchesCografyaOnemli(title: String): Boolean {
        val lower = normalizeTrLower(title)

        val hardExclusions = listOf(
            "doğa ve insan", "doga ve insan",
            "coğrafyanın bölüm", "cografyanin bolum",
            "tarihi gelişim", "tarihi gelisim",
            "atmosfer",
            "dünya'nın şekli", "dünyanın şekli", "dunyanin sekli",
            "coğrafi konum", "cografi konum",
            "özel tarih", "ozel tarih",
            "tektonik", "jeolojik",
            "kayaç", "kayac",
            "türkiye'nin yer şekil", "türkiyenin yer şekil", "türkiye'de yer şekil",
            "dünya'da sular", "dünyada sular", "türkiye'de sular", "türkiyede sular",
            "toprak", "bitki",
            "ekonomik faaliyet",
            "çevre ve toplum", "cevre ve toplum"
        )
        if (hardExclusions.any { lower.contains(it) }) return false

        val topicKeywords = listOf(
            // 1. İklim Bilgisi ve Büyük İklim Tipleri
            "sıcaklık", "sicaklik",
            "basınç", "basinc",
            "rüzgar", "rüzgâr", "ruzgar",
            "nem", "yağış", "yagis",
            "iklim",
            // 2. Nüfus ve Yerleşme
            "nüfus", "nufus",
            "yerleşme", "yerlesme",
            "göç", "goc",
            // 3. Doğal Afetler
            "afet",
            // 4. Harita Bilgisi ve İzohipsler
            "harita", "izohips",
            // 5. Bölge Kavramı ve Uluslararası Ulaşım Hatları
            "bölge", "bolge",
            "ulaşım", "ulasim",
            "boğaz", "bogaz", "kanal",
            // 6. İç ve Dış Kuvvetler
            "iç kuvvet", "ic kuvvet",
            "dış kuvvet", "dis kuvvet",
            "akarsu", "karstik", "buzul",
            "dalga", "akıntı", "akinti",
            "kıyı tip", "kiyi tip"
        )
        return topicKeywords.any { lower.contains(it) }
    }

    /**
     * Strict matcher for Soner Ardıç (Zeduva) TYT Tarih Kritik Konular box
     * (keeps clean TYT-scope lessons; excludes AYT-only Çağdaş Türk ve Dünya Tarihi & other teachers).
     */
    internal fun matchesTarihKritik(title: String): Boolean {
        val lower = normalizeTrLower(title)
        val exclusions = listOf(
            "ramazan", "benim hocam", "günay", "gunay", "göktaş", "goktas",
            "çağdaş türk", "cagdas turk"
        )
        return exclusions.none { lower.contains(it) }
    }

    /**
     * Strict matcher for the exact 5 TYT Tarih Önemli Konular:
     * 1. İlk ve Orta Çağlarda Türk Dünyası (İslamiyet Öncesi)
     * 2. İlk Türk-İslam Devletleri ve Türkiye Tarihi
     * 3. Osmanlı Devleti (Kültür-Medeniyet ve Siyasi Tarih)
     * 4. Millî Mücadele Dönemi (Mondros, Cemiyetler, Kongreler, TBMM, Cepheler, Lozan)
     * 5. Atatürk İlkeleri ve İnkılapları
     */
    internal fun matchesTarihOnemli(title: String): Boolean {
        val lower = normalizeTrLower(title)

        val hardExclusions = listOf(
            "tarih ve zaman", "tarih bilimine giriş", "tarih öncesi",
            "insanlığın ilk", "insanligin ilk",
            "islamiyetin doğuşu", "islamiyet'in doğuşu", "islamiyetin dogusu",
            "ilk islam devlet",
            "orta çağ'da avrupa", "orta cag'da avrupa",
            "yakın çağ'da avrupa", "yakin cag'da avrupa",
            "devrimler çağında", "devrimler caginda",
            "çağdaş türk", "cagdas turk",
            "atatürk'ün hayatı", "ataturk'un hayati",
            "iç politika", "ic politika",
            "dış politika", "dis politika"
        )
        if (hardExclusions.any { lower.contains(it) }) return false

        val topicKeywords = listOf(
            // 1. İlk ve Orta Çağlarda Türk Dünyası (İslamiyet Öncesi)
            "türk dünyası", "turk dunyasi",
            "islamiyet öncesi", "islamiyet oncesi",
            "ilk türk devlet", "ilk turk devlet",
            // 2. İlk Türk-İslam Devletleri ve Türkiye Tarihi
            "türk islam", "turk islam", "türk-islam", "turk-islam",
            "müslüman türk", "musluman turk",
            "selçuklu", "selcuklu",
            "türkiye tarihi", "turkiye tarihi",
            // 3. Osmanlı Devleti (Kültür-Medeniyet ve Siyasi Tarih)
            "osmanlı", "osmanli",
            // 4. Millî Mücadele Dönemi
            "mondros", "cemiyet",
            "milli mücadele", "millî mücadele", "milli mucadele",
            "tbmm",
            "kurtuluş savaşı", "kurtulus savasi",
            "muharebeler",
            "lozan", "mudanya",
            // 5. Atatürk İlkeleri ve İnkılapları
            "atatürk inkılap", "ataturk inkilap",
            "atatürk ilke", "ataturk ilke",
            "atatürkçülük", "ataturkculuk",
            "türk inkılab", "turk inkilab"
        )
        return topicKeywords.any { lower.contains(it) }
    }

    /**
     * Matcher for Ramazan Yetgin's complete TYT Tarih camp (excludes AYT-only Çağdaş Türk ve Dünya Tarihi).
     */
    internal fun matchesTarihTumKamp(title: String): Boolean {
        val lower = normalizeTrLower(title)
        return !lower.contains("çağdaş türk") && !lower.contains("cagdas turk")
    }

    /**
     * Strict matcher for the exact 6 TYT Fizik Önemli Konular:
     * 1. Optik (gölge, aynalar, kırılma, renkler, mercekler, aydınlanma, prizma)
     * 2. Elektrik ve Manyetizma (devreler, lamba parlaklığı, elektrostatik, mıknatıslar, manyetizma)
     * 3. Madde ve Özellikleri / Basınç ve Kaldırma Kuvveti (özkütle, adezyon-kohezyon, katı-sıvı-gaz-akışkan basıncı, kaldırma kuvveti)
     * 4. Isı, Sıcaklık ve Genleşme (hâl değişimi, öz ısı, ısı iletimi, genleşme)
     * 5. Hareket, Kuvvet ve İş-Güç-Enerji (hareket, Newton yasaları, sürtünme, iş-güç-enerji)
     * 6. Dalgalar (ses, yay, su, deprem dalgaları)
     * Excludes Fizik Bilimine Giriş / Alt Dalları / Fiziksel Nicelikler.
     */
    internal fun matchesFizikOnemli(title: String): Boolean {
        val lower = normalizeTrLower(title)

        val hardExclusions = listOf(
            "fizik bilimine giriş", "fizik bilimine giris",
            "fizik biliminin alt dal",
            "fiziksel nicelik"
        )
        if (hardExclusions.any { lower.contains(it) }) return false

        val topicKeywords = listOf(
            // 1. Optik
            "optik", "aydınlanma", "aydinlanma", "gölge", "golge",
            "yansıma", "yansima", "ayna", "kırılma", "kirilma",
            "prizma", "renk", "mercek",
            // 2. Elektrik ve Manyetizma
            "elektrik", "elektrostatik", "elektroskop", "topraklama",
            "potansiyel fark", "akım şiddeti", "direnç", "direnc",
            "devre", "lamba", "manyetizma", "mıknatıs", "miknatis",
            // 3. Madde ve Özellikleri / Basınç ve Kaldırma Kuvveti
            "madde", "özkütle", "ozkutle", "dayanıklılık", "dayaniklilik",
            "adezyon", "kohezyon", "basınç", "basinc", "basıncı", "basinci",
            "kaldırma", "kaldirma",
            // 4. Isı, Sıcaklık ve Genleşme
            "ısı", "isi ", "sıcaklık", "sicaklik", "hal değişim", "hâl değişim",
            "genleşme", "genlesme", "enerji iletim",
            // 5. Hareket, Kuvvet ve İş-Güç-Enerji
            "hareket", "newton", "sürtünme", "surtunme",
            "iş güç enerji", "is guc enerji", "iş-güç-enerji", "mekanik enerji",
            "enerji korunumu", "verimlilik",
            // 6. Dalgalar
            "dalga"
        )
        return topicKeywords.any { lower.contains(it) }
    }

    /**
     * Strict matcher for the exact 6 TYT Kimya Önemli Konular:
     * 1. Kimya Bilimi (Simya, sembolik dil, elementler, iş güvenliği)
     * 2. Atom ve Periyodik Sistem
     * 3. Kimyasal Türler Arası Etkileşimler
     * 4. Maddenin Hâlleri ve Doğa-Kimya
     * 5. Karışımlar
     * 6. Asitler, Bazlar ve Tuzlar
     * Excludes Kimyanın Temel Kanunları, Mol Kavramı, Kimyasal Hesaplamalar, Kimya Her Yerde.
     */
    internal fun matchesKimyaOnemli(title: String): Boolean {
        val lower = normalizeTrLower(title)

        val hardExclusions = listOf(
            "temel kanun", "mol kavram", "kimyasal hesapla",
            "kimya her yerde"
        )
        if (hardExclusions.any { lower.contains(it) }) return false

        val topicKeywords = listOf(
            // 1. Kimya Bilimi
            "kimya bilimi", "simya", "sembolik dil", "iş güvenliği", "is guvenligi",
            // 2. Atom ve Periyodik Sistem
            "atom", "periyodik",
            // 3. Kimyasal Türler Arası Etkileşimler
            "kimyasal tür", "kimyasal tur", "etkileşim", "etkilesim",
            // 4. Maddenin Hâlleri ve Doğa-Kimya
            "maddenin hal", "maddenin hâl", "doğa ve kimya", "doga ve kimya",
            // 5. Karışımlar
            "karışım", "karisim",
            // 6. Asitler, Bazlar ve Tuzlar
            "asit", "baz", "tuz"
        )
        return topicKeywords.any { lower.contains(it) }
    }

    /**
     * Strict matcher for the exact 6 TYT Biyoloji Önemli Konular:
     * 1. Canlıların Ortak Özellikleri ve Temel Bileşenleri
     * 2. Hücre ve Madde Geçişleri
     * 3. Canlıların Sınıflandırılması
     * 4. Hücre Bölünmeleri (Mitoz ve Mayoz)
     * 5. Kalıtım
     * 6. Ekosistem Ekolojisi
     * Excludes standalone Bilimsel Yöntem lesson (keeps Bilimsel Yöntem + Organeller soru çözümü).
     */
    internal fun matchesBiyolojiOnemli(title: String): Boolean {
        val lower = normalizeTrLower(title)

        if ((lower.contains("bilimsel yöntem") || lower.contains("bilimsel yontem")) &&
            !lower.contains("organel")
        ) {
            return false
        }

        val topicKeywords = listOf(
            // 1. Canlıların Ortak Özellikleri ve Temel Bileşenleri
            "genel özellik", "ortak özellik", "temel bileşen",
            "inorganik", "karbohidrat", "karbonhidrat", "lipit", "yağlar",
            "protein", "hormon", "vitamin", "enzim",
            "nükleik", "nukleik", "dna", "rna", "atp", "metabolizma",
            // 2. Hücre ve Madde Geçişleri
            "hücre", "hucre", "pasif taşıma", "aktif taşıma", "endositoz", "ekzositoz",
            "madde geçiş", "madde gecis", "ribozom", "sentrozom", "organel", "çekirdek",
            // 3. Canlıların Sınıflandırılması
            "ikili adlandırma", "bakteri", "arke", "protista", "mantar",
            "omurgasız", "omurgalı", "virüs", "sınıflandırma", "siniflandirma",
            // 4. Hücre Bölünmeleri (Mitoz ve Mayoz)
            "bölünme", "bolunme", "mitoz", "mayoz", "eşeysiz", "eseysiz", "eşeyli", "eseyli",
            // 5. Kalıtım
            "kalıtım", "kalitim", "gamet", "çaprazlama", "caprazlama",
            "eş baskın", "çok alel", "kan grup", "otozomal", "x ve y", "soy ağaç", "soy agac",
            // 6. Ekosistem Ekolojisi
            "ekoloji", "ekosistem", "besin zincir", "besin piram",
            "madde döngü", "madde dongu", "çevre sorun", "cevre sorun"
        )
        return topicKeywords.any { lower.contains(it) }
    }

    /**
     * Strictly strips non-lesson junk videos from a playlist and narrows to the requested
     * topic box within that teacher's own playlist.
     */
    internal fun filterWithinPlaylistForCategory(
        playlistVideos: List<CampVideoItem>,
        categoryId: String,
        subjectId: String = ""
    ): List<CampVideoItem> {
        if (playlistVideos.isEmpty()) return emptyList()

        val cleanVideos = playlistVideos.filterNot { isNonLessonJunkVideo(it.title, it.durationLabel) }
        val pool = cleanVideos.ifEmpty { playlistVideos }

        if (categoryId == "ilk_12_konu") {
            val matched = pool.filter { matchesIlk12Konu(it.title) }
            return if (matched.isNotEmpty()) {
                matched.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
            } else {
                pool.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
            }
        }

        if (categoryId == "problemler") {
            val matched = sortDayLabeledEpisodesIfUniform(pool.filter { matchesProblemler(it.title) })
            return if (matched.isNotEmpty()) {
                matched.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
            } else {
                pool.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
            }
        }

        if (categoryId == "diger_konular") {
            val matched = pool.filter { matchesDigerKonular(it.title) }
            return if (matched.isNotEmpty()) {
                matched.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
            } else {
                pool.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
            }
        }

        if (subjectId == "fizik") {
            val matched = when (categoryId) {
                "onemli_konular" -> pool.filter { matchesFizikOnemli(it.title) }
                else -> pool
            }
            return matched.ifEmpty { pool }.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
        }

        if (subjectId == "kimya") {
            val matched = when (categoryId) {
                "onemli_konular" -> pool.filter { matchesKimyaOnemli(it.title) }
                else -> pool
            }
            return matched.ifEmpty { pool }.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
        }

        if (subjectId == "biyoloji") {
            val matched = when (categoryId) {
                "onemli_konular" -> pool.filter { matchesBiyolojiOnemli(it.title) }
                else -> pool
            }
            return matched.ifEmpty { pool }.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
        }

        if (subjectId == "cografya") {
            val matched = when (categoryId) {
                "onemli_konular" -> pool.filter { matchesCografyaOnemli(it.title) }
                else -> pool
            }
            return matched.ifEmpty { pool }.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
        }

        if (subjectId == "tarih") {
            val matched = when (categoryId) {
                "kritik_konular" -> pool.filter { matchesTarihKritik(it.title) }
                "onemli_konular" -> pool.filter { matchesTarihOnemli(it.title) }
                "tum_kamp" -> pool.filter { matchesTarihTumKamp(it.title) }
                else -> pool
            }
            return matched.ifEmpty { pool }.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
        }

        if (subjectId == "felsefe") {
            val matched = when (categoryId) {
                "kritik_konular" -> pool.filter { matchesFelsefeKritik(it.title) }
                "onemli_konular" -> pool.filter { matchesFelsefeOnemli(it.title) }
                else -> pool
            }
            return matched.ifEmpty { pool }.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
        }

        if (subjectId == "din") {
            val tytDinPool = pool.filterNot { isSchoolGradeDinVideo(it.title) }.ifEmpty { pool }
            val matched = when (categoryId) {
                "kritik_konular" -> tytDinPool.filter { matchesDinKritik(it.title) }
                "onemli_konular" -> tytDinPool.filter { matchesDinOnemli(it.title) }
                else -> tytDinPool
            }
            return matched.ifEmpty { tytDinPool }.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
        }

        val keywords = when (categoryId) {
            "dil_bilgisi" -> listOf(
                "ses", "yazım", "noktalama", "sözcükte yapı", "sözcük tür", "isim", "adlar",
                "sıfat", "zamir", "zarf", "edat", "bağlaç", "ünlem", "fiil", "eylem",
                "ek fiil", "ek", "cümle", "öge", "çatı", "dil bilgisi", "anlatım bozukluğu", "tamlama"
            )
            "paragraf" -> listOf(
                "paragraf", "sözcükte anlam", "cümlede anlam", "anlam", "ana düşünce",
                "yardımcı düşünce", "anlatım biçim", "düşünceyi geliştirme"
            )
            else -> emptyList()
        }
        if (keywords.isEmpty()) return pool.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }

        val matched = pool.filter { video ->
            val titleLower = video.title.lowercase(trLocale)
            keywords.any { kw -> titleLower.contains(kw) }
        }
        return if (matched.size >= 3) {
            matched.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
        } else {
            pool.mapIndexed { idx, item -> item.copy(episodeNumber = idx + 1) }
        }
    }

    private fun matchesFelsefeKritik(title: String): Boolean {
        val lower = normalizeTrLower(title)
        val keys = listOf(
            "bilgi", "epistemoloji", "varlık", "varlik", "ontoloji",
            "ahlak", "etik", "bilim", "ilk çağ", "ilk cag", "felsefeyi tanıma",
            "felsefenin doğası", "felsefenin dogasi", "düşünme", "dusunme"
        )
        return keys.any { lower.contains(it) }
    }

    private fun matchesFelsefeOnemli(title: String): Boolean {
        val lower = normalizeTrLower(title)
        val keys = listOf(
            "bilgi", "varlık", "varlik", "ahlak", "bilim", "din", "siyaset", "sanat",
            "yüzyıl", "yuzyil", "15.", "17.", "18.", "19.", "20.", "rönesans", "aydınlanma"
        )
        return keys.any { lower.contains(it) }
    }

    private fun matchesDinKritik(title: String): Boolean {
        val lower = normalizeTrLower(title)
        val keys = listOf(
            "bilgi ve inanç", "bilgi ve inanc", "din ve islam", "ibadet",
            "allah", "ahlak", "yorum", "kavram", "inanç", "inanc"
        )
        return keys.any { lower.contains(it) }
    }

    private fun matchesDinOnemli(title: String): Boolean {
        val lower = normalizeTrLower(title)
        val keys = listOf(
            "bilgi", "inanç", "inanc", "ibadet", "islam", "hz. muhammed", "muhammed",
            "yorum", "mezhep", "tasavvuf", "ahlak", "yahudilik", "hristiyanlık", "kavram", "ahiret"
        )
        return keys.any { lower.contains(it) }
    }

    private fun isSchoolGradeDinVideo(title: String): Boolean {
        val lower = normalizeTrLower(title)
        val schoolTokens = listOf(
            "9. sınıf", "9.sınıf", "9 sınıf", "9. sinif", "9.sinif",
            "10. sınıf", "10.sınıf", "10 sınıf", "10. sinif", "10.sinif",
            "11. sınıf", "11.sınıf", "11 sınıf", "11. sinif", "11.sinif",
            "12. sınıf", "12.sınıf", "12 sınıf", "12. sinif", "12.sinif",
            "5. sınıf", "5.sınıf", "6. sınıf", "6.sınıf",
            "7. sınıf", "7.sınıf", "8. sınıf", "8.sınıf",
            "yazılı", "yazili", "1. dönem", "2. dönem", "1.donem", "2.donem",
            "maarif", "lgs", "ortaokul"
        )
        return schoolTokens.any { lower.contains(it) }
    }

    private fun discoverTeacherCampPlaylistId(
        teacher: TeacherProfile,
        category: TeacherCampCategory
    ): String? {
        val queries = buildList {
            when (teacher.id) {
                "hoca_tarih" -> {
                    if (category.id == "kritik_konular") {
                        add("Soner Ardıç 12 Günde TYT Tarih Kritik Konular")
                        add("Ardıç Tarih 12 Günde TYT Tarih Kritik Konular Zeduva")
                        add("Soner Ardıç Zeduva TYT Tarih Kritik")
                    } else {
                        add("Soner Ardıç 39 Günde Ayrıntılı TYT Tarih Kampı")
                        add("Ardıç Tarih 39 Günde TYT Tarih Zeduva")
                        add("Soner Ardıç TYT Tarih Kampı Zeduva")
                    }
                }
                "hoca_felsefe" -> {
                    add(teacher.youtubeQuery.trim())
                    add("Retro Yayıncılık TYT Felsefe Nihal Deniz")
                    add("Retro Yayıncılık Felsefe")
                }
                "hoca_din" -> {
                    add("TYT/AYT Kampı Din Kültürü ve Ahlak Bilgisi Sümeyra Bayır Retro")
                    add("Retro Yayıncılık TYT AYT Kampı Din Kültürü Sümeyra Bayır")
                    add("Retro Yayıncılık TYT Din Kültürü Sümeyra Bayır")
                    add(teacher.youtubeQuery.trim())
                }
                else -> {
                    add(teacher.youtubeQuery.trim())
                }
            }
            add("${teacher.youtubeQuery} ${category.youtubeQuerySuffix}".trim())
            add("${teacher.youtubeQuery} kampı".trim())
        }.distinct()

        val tokens = teacher.channelMatchTokens.map { normalizeTrLower(it) }
        val nonTytExclusions = listOf(
            "5. sınıf", "5.sınıf", "6. sınıf", "6.sınıf", "7. sınıf", "7.sınıf", "8. sınıf", "8.sınıf",
            "9. sınıf", "9.sınıf", "9 sınıf", "10. sınıf", "10.sınıf", "10 sınıf",
            "11. sınıf", "11.sınıf", "11 sınıf", "12. sınıf", "12.sınıf", "12 sınıf",
            "yazılı", "yazili", "1. dönem", "2. dönem", "maarif", "lgs", "ortaokul"
        )

        for (q in queries) {
            val candidates = searchPlaylistsViaInnerTube(q, maxResults = 14)
                .ifEmpty { searchPlaylistsViaHtml(q, maxResults = 14) }
            if (candidates.isEmpty()) continue

            val filtered = candidates.filterNot { cand ->
                val titleLower = normalizeTrLower(cand.title)
                nonTytExclusions.any { titleLower.contains(it) }
            }
            val pool = filtered.ifEmpty { candidates }
            val prioritizedPool = if (teacher.id == "hoca_din") {
                val tytOnly = pool.filter { cand ->
                    val titleLower = normalizeTrLower(cand.title)
                    titleLower.contains("tyt")
                }
                tytOnly.ifEmpty { pool }
            } else {
                pool
            }

            val strictMatch = if (tokens.isNotEmpty()) {
                prioritizedPool.firstOrNull { cand ->
                    val haystack = normalizeTrLower("${cand.channelName} ${cand.title}")
                    tokens.all { token -> haystack.contains(token) }
                } ?: prioritizedPool.firstOrNull { cand ->
                    val haystack = normalizeTrLower("${cand.channelName} ${cand.title}")
                    tokens.any { token -> haystack.contains(token) }
                }
            } else {
                prioritizedPool.firstOrNull()
            }

            if (strictMatch != null) {
                return strictMatch.playlistId
            }
        }
        return null
    }

    private fun searchPlaylistsViaInnerTube(query: String, maxResults: Int): List<PlaylistCandidate> {
        val body = JSONObject().apply {
            put("context", innerTubeClientContext())
            put("query", query)
            // EgIQAw== is YouTube's official search filter for Playlists only
            put("params", "EgIQAw==")
        }
        val response = runCatching {
            postJson("https://www.youtube.com/youtubei/v1/search?prettyPrint=false", body)
        }.getOrNull() ?: return emptyList()

        val root = runCatching { JSONObject(response) }.getOrNull() ?: return emptyList()
        val out = mutableListOf<PlaylistCandidate>()
        collectPlaylistCandidates(root, out, maxResults)
        return out
    }

    private fun searchPlaylistsViaHtml(query: String, maxResults: Int): List<PlaylistCandidate> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = URL("https://www.youtube.com/results?search_query=$encoded&sp=EgIQAw%253D%253D&hl=tr&gl=TR")
        val html = runCatching { fetchText(url) }.getOrNull() ?: return emptyList()
        val jsonText = extractYtInitialDataJson(html) ?: return emptyList()
        val root = runCatching { JSONObject(jsonText) }.getOrNull() ?: return emptyList()
        val out = mutableListOf<PlaylistCandidate>()
        collectPlaylistCandidates(root, out, maxResults)
        return out
    }

    private fun searchVideosViaInnerTube(query: String, maxResults: Int): List<CampVideoItem> {
        val body = JSONObject().apply {
            put("context", innerTubeClientContext())
            put("query", query)
        }
        val response = postJson("https://www.youtube.com/youtubei/v1/search?prettyPrint=false", body)
            ?: return emptyList()
        val root = JSONObject(response)
        val results = mutableListOf<CampVideoItem>()
        val seenIds = HashSet<String>()
        collectVideoRenderers(root, results, seenIds, maxResults)
        return results
    }

    private fun innerTubeClientContext(): JSONObject = JSONObject().apply {
        put(
            "client",
            JSONObject().apply {
                put("clientName", "WEB")
                put("clientVersion", "2.20250101.00.00")
                put("hl", "tr")
                put("gl", "TR")
            }
        )
    }

    private data class PlaylistCandidate(
        val playlistId: String,
        val title: String,
        val channelName: String
    )

    private fun collectPlaylistCandidates(
        node: Any?,
        out: MutableList<PlaylistCandidate>,
        maxResults: Int
    ) {
        if (out.size >= maxResults || node == null) return
        when (node) {
            is JSONObject -> {
                if (node.has("playlistRenderer")) {
                    val pr = node.optJSONObject("playlistRenderer")
                    if (pr != null) {
                        val pid = pr.optString("playlistId")
                        val title = extractRunsText(pr.optJSONObject("title")).orEmpty()
                        val channel = extractRunsText(pr.optJSONObject("shortBylineText"))
                            ?: extractRunsText(pr.optJSONObject("longBylineText"))
                            ?: ""
                        if (pid.startsWith("PL") && pid.length >= 16) {
                            out.add(PlaylistCandidate(pid, title, channel))
                        }
                    }
                    if (out.size >= maxResults) return
                }
                if (node.has("lockupViewModel")) {
                    val lvm = node.optJSONObject("lockupViewModel")
                    if (lvm != null) {
                        val contentId = lvm.optString("contentId")
                        if (contentId.startsWith("PL") && contentId.length >= 16) {
                            val metaText = lvm.toString()
                            out.add(PlaylistCandidate(contentId, metaText.take(600), metaText.take(600)))
                        }
                    }
                    if (out.size >= maxResults) return
                }
                val keys = node.keys()
                while (keys.hasNext() && out.size < maxResults) {
                    val k = keys.next()
                    if (k == "playlistRenderer" || k == "lockupViewModel") continue
                    collectPlaylistCandidates(node.opt(k), out, maxResults)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    if (out.size >= maxResults) break
                    collectPlaylistCandidates(node.opt(i), out, maxResults)
                }
            }
        }
    }

    private fun filterStrictTeacherVideos(
        raw: List<CampVideoItem>,
        teacher: TeacherProfile
    ): List<CampVideoItem> {
        val fullLessons = raw.filter { isLessonLength(it.durationLabel) }
        val pool = if (fullLessons.size >= 4) fullLessons else raw
        val trLocale = Locale("tr", "TR")
        val tokens = teacher.channelMatchTokens.map { it.lowercase(trLocale) }

        val filtered = if (tokens.isNotEmpty()) {
            pool.filter { video ->
                val haystack = "${video.channelName} ${video.title}".lowercase(trLocale)
                tokens.any { token -> haystack.contains(token) } &&
                    (teacher.subjectId != "din" || !isSchoolGradeDinVideo(video.title))
            }
        } else {
            pool.filter { video ->
                teacher.subjectId != "din" || !isSchoolGradeDinVideo(video.title)
            }
        }

        return filtered.take(18).mapIndexed { index, item ->
            item.copy(episodeNumber = index + 1)
        }
    }

    private fun isLessonLength(duration: String): Boolean {
        val parts = duration.split(":").mapNotNull { it.toIntOrNull() }
        return when (parts.size) {
            3 -> true
            2 -> parts[0] >= 3
            else -> true
        }
    }

    private fun postJson(endpoint: String, payload: JSONObject): String? {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 9_000
            readTimeout = 10_000
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("User-Agent", WEB_UA)
            setRequestProperty("Origin", "https://www.youtube.com")
            setRequestProperty("Referer", "https://www.youtube.com/")
            setRequestProperty("X-YouTube-Client-Name", "1")
            setRequestProperty("X-YouTube-Client-Version", "2.20250101.00.00")
            setRequestProperty("Accept-Language", "tr-TR,tr;q=0.9,en;q=0.7")
            setRequestProperty("Cookie", EU_SOCS_COOKIE)
        }

        return try {
            conn.outputStream.use { os ->
                os.write(payload.toString().toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            if (code !in 200..299) return null
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun fetchText(url: URL): String? {
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 9_000
            readTimeout = 10_000
            setRequestProperty("User-Agent", WEB_UA)
            setRequestProperty("Accept-Language", "tr-TR,tr;q=0.9,en;q=0.7")
            setRequestProperty("Cookie", EU_SOCS_COOKIE)
        }

        return try {
            val code = conn.responseCode
            if (code !in 200..299) return null
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun extractYtInitialDataJson(html: String): String? {
        val markers = listOf(
            "var ytInitialData = ",
            "window[\"ytInitialData\"] = ",
            "ytInitialData = "
        )
        var startIdx = -1
        for (marker in markers) {
            val idx = html.indexOf(marker)
            if (idx >= 0) {
                startIdx = idx + marker.length
                break
            }
        }
        if (startIdx < 0) return null

        while (startIdx < html.length && html[startIdx] != '{') {
            startIdx++
        }
        if (startIdx >= html.length) return null

        var depth = 0
        var inString = false
        var escaped = false
        for (i in startIdx until html.length) {
            val c = html[i]
            if (inString) {
                if (escaped) {
                    escaped = false
                } else if (c == '\\') {
                    escaped = true
                } else if (c == '"') {
                    inString = false
                }
            } else {
                when (c) {
                    '"' -> inString = true
                    '{' -> depth++
                    '}' -> {
                        depth--
                        if (depth == 0) {
                            return html.substring(startIdx, i + 1)
                        }
                    }
                }
            }
        }
        return null
    }

    private fun collectPlaylistRenderers(
        node: Any?,
        playlistId: String,
        fallbackChannel: String,
        out: MutableList<CampVideoItem>,
        seenIds: MutableSet<String>,
        maxResults: Int
    ) {
        if (out.size >= maxResults || node == null) return
        when (node) {
            is JSONObject -> {
                // Modern 2025/2026 YouTube InnerTube format: lockupViewModel
                if (node.has("lockupViewModel")) {
                    val lvm = node.optJSONObject("lockupViewModel")
                    if (lvm != null) {
                        parseLockupViewModel(lvm, playlistId, fallbackChannel, out.size + 1)?.let { item ->
                            val vid = item.youtubeVideoId
                            if (vid != null && seenIds.add(vid)) {
                                out.add(item)
                            }
                        }
                    }
                    if (out.size >= maxResults) return
                }
                // Classic YouTube format: playlistVideoRenderer
                if (node.has("playlistVideoRenderer")) {
                    val pvr = node.optJSONObject("playlistVideoRenderer")
                    if (pvr != null) {
                        parsePlaylistVideoRenderer(pvr, playlistId, fallbackChannel, out.size + 1)?.let { item ->
                            val vid = item.youtubeVideoId
                            if (vid != null && seenIds.add(vid)) {
                                out.add(item)
                            }
                        }
                    }
                    if (out.size >= maxResults) return
                }
                val keys = node.keys()
                while (keys.hasNext() && out.size < maxResults) {
                    val k = keys.next()
                    if (k == "playlistVideoRenderer" || k == "lockupViewModel") continue
                    collectPlaylistRenderers(node.opt(k), playlistId, fallbackChannel, out, seenIds, maxResults)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    if (out.size >= maxResults) break
                    collectPlaylistRenderers(node.opt(i), playlistId, fallbackChannel, out, seenIds, maxResults)
                }
            }
        }
    }

    private fun parseLockupViewModel(
        lvm: JSONObject,
        playlistId: String,
        fallbackChannel: String,
        index: Int
    ): CampVideoItem? {
        val contentType = lvm.optString("contentType")
        if (contentType.isNotBlank() && contentType != "LOCKUP_CONTENT_TYPE_VIDEO") return null

        val videoId = lvm.optString("contentId").takeIf { it.length == 11 } ?: return null
        val meta = lvm.optJSONObject("metadata")?.optJSONObject("lockupMetadataViewModel")
        val title = meta?.optJSONObject("title")?.optString("content")
            ?.takeIf { it.isNotBlank() } ?: return null

        val rawA11yChannel = meta.optJSONObject("image")
            ?.optJSONObject("decoratedAvatarViewModel")
            ?.optString("a11yLabel")
            ?.takeIf { it.isNotBlank() }
        val channel = rawA11yChannel
            ?.removePrefix("Kanala git: ")
            ?.removePrefix("Go to channel ")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: fallbackChannel

        val duration = extractLockupDuration(lvm) ?: "Ders"

        return CampVideoItem(
            id = "yt_lvm_${playlistId}_$videoId",
            episodeNumber = index,
            title = title,
            channelName = channel,
            durationLabel = duration,
            youtubeVideoId = videoId,
            playlistId = playlistId,
            thumbnailUrl = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
            searchQuery = title
        )
    }

    private fun extractLockupDuration(lvm: JSONObject): String? {
        val overlays = lvm.optJSONObject("contentImage")
            ?.optJSONObject("thumbnailViewModel")
            ?.optJSONArray("overlays") ?: return null
        for (i in 0 until overlays.length()) {
            val badges = overlays.optJSONObject(i)
                ?.optJSONObject("thumbnailBottomOverlayViewModel")
                ?.optJSONArray("badges") ?: continue
            for (j in 0 until badges.length()) {
                val text = badges.optJSONObject(j)
                    ?.optJSONObject("thumbnailBadgeViewModel")
                    ?.optString("text")
                    ?.trim()
                if (!text.isNullOrBlank() && text.contains(":")) {
                    return text
                }
            }
        }
        return null
    }

    private fun parsePlaylistVideoRenderer(
        pvr: JSONObject,
        playlistId: String,
        fallbackChannel: String,
        index: Int
    ): CampVideoItem? {
        val videoId = pvr.optString("videoId").takeIf { it.length == 11 } ?: return null
        val title = extractRunsText(pvr.optJSONObject("title"))
            ?.takeIf { it.isNotBlank() } ?: return null
        val channel = extractRunsText(pvr.optJSONObject("shortBylineText"))
            ?: fallbackChannel
        val duration = pvr.optJSONObject("lengthText")?.optString("simpleText")
            ?.takeIf { it.isNotBlank() }
            ?: "Ders"
        return CampVideoItem(
            id = "yt_pl_${playlistId}_$videoId",
            episodeNumber = index,
            title = title,
            channelName = channel,
            durationLabel = duration,
            youtubeVideoId = videoId,
            playlistId = playlistId,
            thumbnailUrl = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
            searchQuery = title
        )
    }

    private fun collectVideoRenderers(
        node: Any?,
        out: MutableList<CampVideoItem>,
        seenIds: MutableSet<String>,
        maxResults: Int
    ) {
        if (out.size >= maxResults || node == null) return
        when (node) {
            is JSONObject -> {
                if (node.has("videoRenderer")) {
                    val vr = node.optJSONObject("videoRenderer")
                    if (vr != null) {
                        parseVideoRenderer(vr, out.size + 1)?.let { item ->
                            val vid = item.youtubeVideoId
                            if (vid != null && seenIds.add(vid)) {
                                out.add(item)
                            }
                        }
                    }
                    if (out.size >= maxResults) return
                }
                val keys = node.keys()
                while (keys.hasNext() && out.size < maxResults) {
                    val k = keys.next()
                    if (k == "videoRenderer") continue
                    collectVideoRenderers(node.opt(k), out, seenIds, maxResults)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    if (out.size >= maxResults) break
                    collectVideoRenderers(node.opt(i), out, seenIds, maxResults)
                }
            }
        }
    }

    private fun parseVideoRenderer(vr: JSONObject, index: Int): CampVideoItem? {
        val videoId = vr.optString("videoId").takeIf { it.length == 11 } ?: return null
        val title = extractRunsText(vr.optJSONObject("title"))
            ?.takeIf { it.isNotBlank() } ?: return null
        val channel = extractRunsText(vr.optJSONObject("ownerText"))
            ?: extractRunsText(vr.optJSONObject("longBylineText"))
            ?: "YouTube Ders"
        val duration = vr.optJSONObject("lengthText")?.optString("simpleText")
            ?.takeIf { it.isNotBlank() }
            ?: "Ders"

        return CampVideoItem(
            id = "yt_$videoId",
            episodeNumber = index,
            title = title,
            channelName = channel,
            durationLabel = duration,
            youtubeVideoId = videoId,
            playlistId = null,
            thumbnailUrl = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
            searchQuery = title
        )
    }

    private fun extractRunsText(obj: JSONObject?): String? {
        if (obj == null) return null
        val simple = obj.optString("simpleText")
        if (simple.isNotBlank()) return simple
        val runs = obj.optJSONArray("runs") ?: return null
        val sb = StringBuilder()
        for (i in 0 until runs.length()) {
            val text = runs.optJSONObject(i)?.optString("text").orEmpty()
            sb.append(text)
        }
        return sb.toString().trim().takeIf { it.isNotBlank() }
    }
}
