package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.BlockAmber
import com.example.ui.theme.BlockBlue
import com.example.ui.theme.BlockCrimson
import com.example.ui.theme.BlockGreen
import com.example.ui.theme.BlockPurple
import com.example.ui.theme.BlockYellow

data class PlanTaskItem(
    val id: String,
    val timeRange: String,
    val title: String,
    val durationLabel: String,
    val isBreak: Boolean = false
)

data class StudyBlock(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeRange: String,
    val headerColor: Color,
    val darkHeaderText: Boolean = false,
    val tasks: List<PlanTaskItem>,
    val guidelines: List<String>
)

enum class SubjectArtwork {
    MATH, TURKISH, GEOMETRY, PHYSICS, CHEMISTRY, BIOLOGY, HISTORY, GEOGRAPHY, PHILOSOPHY, RELIGION
}

data class TytSubject(
    val id: String,
    val name: String,
    val cardSubLabel: String,
    val category: String,
    val accentColor: Color,
    val artwork: SubjectArtwork,
    val topics: List<String>
)

enum class CampTrackGroup {
    MATEMATIK,
    TURKCE,
    FEN_SOSYAL
}

enum class TeacherBackdropStyle {
    SUNBURST,
    STUDIO_NEON_BLUE,
    NEON_ORANGE_WAVE,
    TEAL_BEAMS,
    SPLIT_AMBER,
    SOFT_STUDIO_GLOW,
    MATH_CHALK,
    ROYAL_RADIAL
}

data class TeacherProfile(
    val id: String,
    val name: String,
    val subjectId: String,
    val secondarySubjectIds: List<String> = emptyList(),
    val subjectName: String,
    val campaignTitle: String,
    val focusTag: String,
    @DrawableRes val imageRes: Int,
    val youtubeQuery: String,
    val youtubeChannelPlaylistsUrl: String = "",
    val channelMatchTokens: List<String> = emptyList(),
    val trackGroup: CampTrackGroup,
    val backdropColors: List<Color>,
    val backdropAccent: Color,
    val backdropStyle: TeacherBackdropStyle = TeacherBackdropStyle.SOFT_STUDIO_GLOW,
    val darkBackdropText: Boolean = false
)

data class CampVideoItem(
    val id: String,
    val episodeNumber: Int,
    val title: String,
    val channelName: String,
    val durationLabel: String,
    val youtubeVideoId: String?,
    val playlistId: String? = null,
    val thumbnailUrl: String?,
    val searchQuery: String
)

data class TeacherCampCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val accentColor: Color,
    val youtubeQuerySuffix: String,
    val playlistId: String? = null,
    val fallbackVideos: List<CampVideoItem>
)

data class ExamResourceCard(
    val id: String,
    val group: String, // "OSYM" or "MEB"
    val shortCode: String,
    val title: String,
    val description: String,
    val officialUrl: String,
    val neonColor: Color = Color(0xFF2B56B8)
)

data class PastExamYearItem(
    val id: String,
    val yearLabel: String,
    val title: String,
    val subtitle: String,
    val metaBadge: String,
    val officialUrl: String,
    val pdfUrl: String? = null,
    val pdfFileName: String? = null
)

object StudyCatalog {

    val dailyBlocks: List<StudyBlock> = listOf(
        StudyBlock(
            id = "block_1",
            title = "1. Paragraf ve problem",
            subtitle = "Güne soru çözerek başla · 09:30 – 10:45",
            timeRange = "09:30 – 10:55",
            headerColor = BlockBlue,
            tasks = listOf(
                PlanTaskItem("b1_t1", "09:30–10:00", "20 paragraf sorusu", "30 dk"),
                PlanTaskItem("b1_t2", "10:00–10:45", "20 problem sorusu · 1 kağıt sayfası", "45 dk"),
                PlanTaskItem("b1_t3", "10:45–10:55", "Mola", "10 dk", isBreak = true)
            ),
            guidelines = listOf(
                "20 paragraf sorusu çözmek",
                "20 problem sorusu çözmek (1 kağıt sayfası)",
                "Süre tutarak çözmek",
                "Mola sonrası Türkçe dersine geçmek"
            )
        ),
        StudyBlock(
            id = "block_2",
            title = "2. Türkçe",
            subtitle = "2 saat konu · 1 saat soru · 10:55 – 13:45",
            timeRange = "10:55 – 13:45",
            headerColor = BlockYellow,
            darkHeaderText = true,
            tasks = listOf(
                PlanTaskItem("b2_t1", "10:55–11:55", "Türkçe konu çalışması", "60 dk"),
                PlanTaskItem("b2_t2", "11:55–12:05", "Mola", "10 dk", isBreak = true),
                PlanTaskItem("b2_t3", "12:05–13:05", "Türkçe konu çalışması", "60 dk"),
                PlanTaskItem("b2_t4", "13:05–13:15", "Mola", "10 dk", isBreak = true),
                PlanTaskItem("b2_t5", "13:15–13:45", "Türkçe soru çözümü", "30 dk")
            ),
            guidelines = listOf(
                "Toplam 2 saat konu çalışması",
                "Her 1 saatte 10 dk mola",
                "Son 30 dakikada soru çözümü",
                "Kesintisiz sadece Türkçe çalışmak"
            )
        ),
        StudyBlock(
            id = "block_lunch",
            title = "Yemek + Dinlenme Molası",
            subtitle = "Yemek, dinlenme, telefon kontrolü (sınırlı)",
            timeRange = "13:45 – 14:35",
            headerColor = BlockAmber,
            darkHeaderText = true,
            tasks = listOf(
                PlanTaskItem("b_lunch", "13:45–14:35", "Yemek + Dinlenme Molası (50 dk)", "50 dk", isBreak = true)
            ),
            guidelines = listOf(
                "Yemek ve zihinsel yenilenme",
                "Telefon kontrolünü sınırlı tut"
            )
        ),
        StudyBlock(
            id = "block_3",
            title = "3. Matematik (Video + Soru)",
            subtitle = "Önce video sonra soru · 14:35 – 17:05",
            timeRange = "14:35 – 17:05",
            headerColor = BlockGreen,
            tasks = listOf(
                PlanTaskItem("b3_t1", "14:35–15:35", "Matematik konu anlatımı / video izleme", "60 dk"),
                PlanTaskItem("b3_t2", "15:35–15:45", "Mola", "10 dk", isBreak = true),
                PlanTaskItem("b3_t3", "15:45–16:45", "Matematik konu anlatımı / video izleme (devam)", "60 dk"),
                PlanTaskItem("b3_t4", "16:45–16:55", "Mola", "10 dk", isBreak = true),
                PlanTaskItem("b3_t5", "16:55–17:05", "Matematik soru çözümü (45 soru)", "10 dk")
            ),
            guidelines = listOf(
                "Önce konu anlatımı / video izlemek",
                "Aralarda 10 dk mola",
                "Son kısımda 45 soru çözmek",
                "Kesintisiz sadece matematik çalışmak"
            )
        ),
        StudyBlock(
            id = "block_4",
            title = "4. Yoğun soru çözümü",
            subtitle = "Farklı türde testler ve kendi soruların · 17:05 – 18:00",
            timeRange = "17:05 – 18:00",
            headerColor = BlockPurple,
            tasks = listOf(
                PlanTaskItem("b4_t1", "17:05–17:20", "1. test çözümü", "15 dk"),
                PlanTaskItem("b4_t2", "17:20–17:35", "2. test çözümü", "15 dk"),
                PlanTaskItem("b4_t3", "17:35–17:50", "3. test çözümü", "15 dk"),
                PlanTaskItem("b4_t4", "17:50–18:00", "Kendi ham sorular", "10 dk")
            ),
            guidelines = listOf(
                "3 farklı test çözmek",
                "Son kısımda kendi ham sorularını çözmek",
                "Bu blokta sadece 1 kez mola verilebilir (isteğe bağlı)"
            )
        )
    )

    val totalDailyTasks: Int = dailyBlocks.sumOf { it.tasks.size } // 18 görev

    val planRules: List<String> = listOf(
        "Sadece 4 blok var — araya başka ders sıkıştırma",
        "Türkçe bittikten sonra Matematik bloğuna geç",
        "Mola sürelerini plana uygun uygula",
        "3. blokta video izleme önce, soru çözümü sonra",
        "4. blokta sadece 1 kez mola (isteğe bağlı)",
        "18:00'de mutlaka bitir · Günlük toplam 8 saat 30 dakika"
    )

    val planGoals: List<String> = listOf(
        "Düzenli uygulamak",
        "Soru çözme hızını artırmak",
        "Yanlış sayısını azaltmak",
        "Konuları sağlamlaştırmak",
        "Planı her gün aynı şekilde takip etmek"
    )

    val subjects: List<TytSubject> = listOf(
        TytSubject(
            id = "mat",
            name = "Matematik",
            cardSubLabel = "Matematik",
            category = "Sayısal",
            accentColor = BlockBlue,
            artwork = SubjectArtwork.MATH,
            topics = listOf(
                "Temel Kavramlar", "Sayı Basamakları", "Bölme ve Bölünebilme", "EBOB - EKOK",
                "Rasyonel Sayılar", "Basit Eşitsizlikler", "Mutlak Değer", "Üslü Sayılar",
                "Köklü Sayılar", "Çarpanlara Ayırma", "Oran - Orantı", "Denklem Çözme",
                "Sayı - Kesir Problemleri", "Yaş, Hareket ve Yüzde Problemleri",
                "Kümeler", "Fonksiyonlar", "Polinomlar", "Permütasyon - Kombinasyon - Olasılık"
            )
        ),
        TytSubject(
            id = "turkce",
            name = "Türkçe",
            cardSubLabel = "Türk Dili ve Edebiyatı",
            category = "Sözel",
            accentColor = BlockCrimson,
            artwork = SubjectArtwork.TURKISH,
            topics = listOf(
                "Sözcükte Anlam", "Cümlede Anlam", "Paragrafta Anlam ve Yapı",
                "Ses Bilgisi", "Yazım Kuralları", "Noktalama İşaretleri",
                "Sözcükte Yapı ve Ekler", "İsimler, Sıfatlar, Zamirler",
                "Zarflar, Edat-Bağlaç-Ünlem", "Fiiller ve Fiilimsiler",
                "Cümlenin Ögeleri", "Cümle Türleri", "Anlatım Bozuklukları"
            )
        ),
        TytSubject(
            id = "fizik",
            name = "Fizik",
            cardSubLabel = "Fizik",
            category = "Fen",
            accentColor = Color(0xFF0284C7),
            artwork = SubjectArtwork.PHYSICS,
            topics = listOf(
                "Fizik Bilimine Giriş", "Madde ve Özellikleri", "Hareket ve Kuvvet",
                "İş, Güç ve Enerji", "Isı, Sıcaklık ve Genleşme", "Basınç ve Kaldırma Kuvveti",
                "Elektrostatik", "Elektrik Akımı ve Devreler", "Manyetizma", "Dalgalar", "Optik"
            )
        ),
        TytSubject(
            id = "kimya",
            name = "Kimya",
            cardSubLabel = "Kimya",
            category = "Fen",
            accentColor = Color(0xFF7C3AED),
            artwork = SubjectArtwork.CHEMISTRY,
            topics = listOf(
                "Kimya Bilimi", "Atom ve Periyodik Sistem", "Kimyasal Türler Arası Etkileşimler",
                "Maddenin Halleri", "Doğa ve Kimya", "Kimyanın Temel Kanunları ve Mol",
                "Kimyasal Hesaplamalar", "Karışımlar", "Asitler, Bazlar ve Tuzlar", "Kimya Her Yerde"
            )
        ),
        TytSubject(
            id = "biyoloji",
            name = "Biyoloji",
            cardSubLabel = "Biyoloji",
            category = "Fen",
            accentColor = Color(0xFF0D9488),
            artwork = SubjectArtwork.BIOLOGY,
            topics = listOf(
                "Canlıların Ortak Özellikleri", "Canlıların Temel Bileşenleri",
                "Hücre ve Organeller", "Hücre Zarından Madde Geçişleri",
                "Canlıların Sınıflandırılması", "Mitoz ve Eşeysiz Üreme",
                "Mayoz ve Eşeyli Üreme", "Kalıtım", "Ekosistem Ekolojisi"
            )
        ),
        TytSubject(
            id = "geometri",
            name = "Geometri",
            cardSubLabel = "Geometri",
            category = "Sayısal",
            accentColor = Color(0xFFEA580C),
            artwork = SubjectArtwork.GEOMETRY,
            topics = listOf(
                "Doğruda ve Üçgende Açılar", "Dik ve Özel Üçgenler", "Açıortay ve Kenarortay",
                "Üçgende Benzerlik ve Alan", "Çokgenler ve Dörtgenler",
                "Çember ve Daire", "Katı Cisimler", "Analitik Geometri Temelleri"
            )
        ),
        TytSubject(
            id = "tarih",
            name = "Tarih",
            cardSubLabel = "Tarih",
            category = "Sosyal",
            accentColor = Color(0xFFB45309),
            artwork = SubjectArtwork.HISTORY,
            topics = listOf(
                "Tarih ve Zaman", "İnsanlığın İlk Dönemleri", "İlk ve Orta Çağlarda Türk Dünyası",
                "İslam Medeniyetinin Doğuşu", "Türklerin İslamiyet'i Kabulü ve Selçuklular",
                "Osmanlı Devleti Kuruluş ve Yükselme", "Osmanlı Kültür ve Medeniyeti",
                "Milli Mücadele ve İnkılap Tarihi", "Atatürk İlkeleri"
            )
        ),
        TytSubject(
            id = "cografya",
            name = "Coğrafya",
            cardSubLabel = "Coğrafya",
            category = "Sosyal",
            accentColor = Color(0xFF1D4ED8),
            artwork = SubjectArtwork.GEOGRAPHY,
            topics = listOf(
                "Doğa ve İnsan", "Dünya'nın Şekli ve Hareketleri", "Coğrafi Konum ve Harita Bilgisi",
                "Atmosfer, İklim Elemanları ve İklim Tipleri", "İç ve Dış Kuvvetler",
                "Nüfus ve Yerleşme", "Bölgeler ve Ulaşım Yolları", "Doğal Afetler"
            )
        ),
        TytSubject(
            id = "felsefe",
            name = "Felsefe",
            cardSubLabel = "Felsefe",
            category = "Sosyal",
            accentColor = Color(0xFFDB2777),
            artwork = SubjectArtwork.PHILOSOPHY,
            topics = listOf(
                "Felsefeyi Tanıma", "Bilgi Felsefesi", "Varlık Felsefesi",
                "Ahlak Felsefesi", "Sanat Felsefesi", "Din ve Siyaset Felsefesi",
                "Bilim Felsefesi", "MÖ 6. yy – MS 20. yy Felsefe Tarihi"
            )
        ),
        TytSubject(
            id = "din",
            name = "Din Kültürü",
            cardSubLabel = "Din Kültürü ve Ahlak",
            category = "Sosyal",
            accentColor = Color(0xFF15803D),
            artwork = SubjectArtwork.RELIGION,
            topics = listOf(
                "Bilgi ve İnanç", "İslam ve İbadet", "Ahlak ve Değerler",
                "Allah İnsan İlişkisi", "Hz. Muhammed ve Gençlik",
                "Din ve Hayat", "Dünya ve Ahiret", "İslam Düşüncesinde Yorumlar"
            )
        )
    )

    val teachers: List<TeacherProfile> = listOf(
        // ==================== TÜRKÇE (3 Hoca) ====================
        TeacherProfile(
            id = "hoca_rustu",
            name = "Rüştü Hoca",
            subjectId = "turkce",
            subjectName = "Türkçe",
            campaignTitle = "Dil Bilgisi & Paragraf Kampı",
            focusTag = "Paragraf & Taktikler",
            imageRes = R.drawable.img_hoca_01,
            youtubeQuery = "Rüştü Hoca TYT Türkçe",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@rustuhocaileturkce/playlists",
            channelMatchTokens = listOf("rüştü", "rustu"),
            trackGroup = CampTrackGroup.TURKCE,
            backdropColors = listOf(Color(0xFF231F16), Color(0xFF7D5900), Color(0xFFD99A00)),
            backdropAccent = Color(0xFFFFCA28),
            backdropStyle = TeacherBackdropStyle.SUNBURST
        ),
        TeacherProfile(
            id = "hoca_deniz",
            name = "Deniz Hoca",
            subjectId = "turkce",
            subjectName = "Türkçe",
            campaignTitle = "TYT Türkçe Dil Bilgisi & Paragraf",
            focusTag = "Net & Akıcı Anlatım",
            imageRes = R.drawable.img_hoca_02,
            youtubeQuery = "Deniz Hoca TYT Türkçe",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@DenizHoca/playlists",
            channelMatchTokens = listOf("deniz hoca", "deniz"),
            trackGroup = CampTrackGroup.TURKCE,
            backdropColors = listOf(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFFBBF24)),
            backdropAccent = Color(0xFFFFF3C4),
            backdropStyle = TeacherBackdropStyle.SUNBURST,
            darkBackdropText = true
        ),
        TeacherProfile(
            id = "hoca_aker",
            name = "Aker Hoca",
            subjectId = "turkce",
            subjectName = "Türkçe",
            campaignTitle = "Aker Kartal · TYT Türkçe Kampı",
            focusTag = "Eğlenceli Dil Bilgisi",
            imageRes = R.drawable.img_hoca_new_07,
            youtubeQuery = "Aker Kartal TYT Türkçe",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@akerkartal/playlists",
            channelMatchTokens = listOf("aker", "kartal"),
            trackGroup = CampTrackGroup.TURKCE,
            backdropColors = listOf(Color(0xFF031B26), Color(0xFF073B4E), Color(0xFF042636)),
            backdropAccent = Color(0xFF38BDF8),
            backdropStyle = TeacherBackdropStyle.TEAL_BEAMS
        ),

        // ==================== MATEMATİK (7 Hoca) ====================
        TeacherProfile(
            id = "hoca_rehber",
            name = "Rehber Matematik",
            subjectId = "mat",
            subjectName = "Matematik",
            campaignTitle = "49 Günde TYT Matematik · İlk 12, Problemler, Diğer",
            focusTag = "3 Blok Kamp",
            imageRes = R.drawable.img_hoca_07,
            youtubeQuery = "Rehber Matematik TYT",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@rehbermatematik/playlists",
            channelMatchTokens = listOf("rehber matematik", "rehber"),
            trackGroup = CampTrackGroup.MATEMATIK,
            backdropColors = listOf(Color(0xFF09144E), Color(0xFF1435E0), Color(0xFF1E0B2D)),
            backdropAccent = Color(0xFF60A5FA),
            backdropStyle = TeacherBackdropStyle.STUDIO_NEON_BLUE
        ),
        TeacherProfile(
            id = "hoca_selim",
            name = "Selim Hoca",
            subjectId = "mat",
            subjectName = "Matematik",
            campaignTitle = "Bıyıklı Matematik · 55 Günde TYT Kampı",
            focusTag = "Disiplinli Kamp",
            imageRes = R.drawable.img_hoca_03,
            youtubeQuery = "Bıyıklı Matematik Selim Hoca TYT",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@BiyikliMatematik/playlists",
            channelMatchTokens = listOf("bıyıklı", "biyikli", "selim"),
            trackGroup = CampTrackGroup.MATEMATIK,
            backdropColors = listOf(Color(0xFFE5A100), Color(0xFFFACC15), Color(0xFFD98E04)),
            backdropAccent = Color(0xFF1F2937),
            backdropStyle = TeacherBackdropStyle.MATH_CHALK,
            darkBackdropText = true
        ),
        TeacherProfile(
            id = "hoca_mert",
            name = "Mert Hoca",
            subjectId = "mat",
            subjectName = "Matematik",
            campaignTitle = "70 Günde TYT Matematik Kampı",
            focusTag = "Kapsamlı Kamp",
            imageRes = R.drawable.img_hoca_10,
            youtubeQuery = "Mert Hoca TYT Matematik",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@merthoca/playlists",
            channelMatchTokens = listOf("mert hoca", "mert"),
            trackGroup = CampTrackGroup.MATEMATIK,
            backdropColors = listOf(Color(0xFF2B1B19), Color(0xFF7D4B45), Color(0xFFC9877E)),
            backdropAccent = Color(0xFFFED7AA),
            backdropStyle = TeacherBackdropStyle.SOFT_STUDIO_GLOW
        ),
        TeacherProfile(
            id = "hoca_guler_yuz",
            name = "Matematiğin Güler Yüzü",
            subjectId = "mat",
            subjectName = "Matematik",
            campaignTitle = "Mustafa Güler · TYT Matematik Kampı",
            focusTag = "Pratik Çözümler",
            imageRes = R.drawable.img_hoca_06,
            youtubeQuery = "Matematiğin Güler Yüzü TYT",
            channelMatchTokens = listOf("güler yüz", "guler yuz", "mustafa güler"),
            trackGroup = CampTrackGroup.MATEMATIK,
            backdropColors = listOf(Color(0xFF161618), Color(0xFF2A2111), Color(0xFFD98600)),
            backdropAccent = Color(0xFFFBBF24),
            backdropStyle = TeacherBackdropStyle.SPLIT_AMBER
        ),
        TeacherProfile(
            id = "hoca_soner",
            name = "Soner Hoca",
            subjectId = "mat",
            subjectName = "Matematik",
            campaignTitle = "Soner Akıncı · TYT Matematik Kampı",
            focusTag = "Yeni Nesil Soru",
            imageRes = R.drawable.img_hoca_09,
            youtubeQuery = "Soner Akıncı TYT Matematik",
            channelMatchTokens = listOf("soner", "akıncı", "akinci"),
            trackGroup = CampTrackGroup.MATEMATIK,
            backdropColors = listOf(Color(0xFF121010), Color(0xFF271810), Color(0xFF191312)),
            backdropAccent = Color(0xFFFF8826),
            backdropStyle = TeacherBackdropStyle.NEON_ORANGE_WAVE
        ),
        TeacherProfile(
            id = "hoca_tunc",
            name = "Tunç Hoca",
            subjectId = "mat",
            subjectName = "Matematik",
            campaignTitle = "Tunç Kurt · Matematik Mantığı & Kamp",
            focusTag = "Derin Mantık",
            imageRes = R.drawable.img_hoca_new_08,
            youtubeQuery = "Tunç Kurt TYT Matematik",
            channelMatchTokens = listOf("tunç", "tunc", "kurt"),
            trackGroup = CampTrackGroup.MATEMATIK,
            backdropColors = listOf(Color(0xFF005FA8), Color(0xFF0E76C7), Color(0xFF1B3B6F)),
            backdropAccent = Color(0xFFBAE6FD),
            backdropStyle = TeacherBackdropStyle.TEAL_BEAMS
        ),
        TeacherProfile(
            id = "hoca_eyupb",
            name = "Eyüp B.",
            subjectId = "mat",
            subjectName = "Matematik",
            campaignTitle = "3D Video Ders Defteri · TYT Matematik",
            focusTag = "Derece Hedefi",
            imageRes = R.drawable.img_hoca_11,
            youtubeQuery = "Eyüp B TYT Matematik",
            channelMatchTokens = listOf("eyüp", "eyup"),
            trackGroup = CampTrackGroup.MATEMATIK,
            backdropColors = listOf(Color(0xFF211D1A), Color(0xFF3A342E), Color(0xFF181512)),
            backdropAccent = Color(0xFFE0B46A),
            backdropStyle = TeacherBackdropStyle.SPLIT_AMBER
        ),

        // ==================== FEN BİLİMLERİ (3 Hoca) ====================
        TeacherProfile(
            id = "hoca_fizik",
            name = "Fizikfinito",
            subjectId = "fizik",
            subjectName = "Fizik",
            campaignTitle = "Kritik Konular · Önemli Konular · Tüm Kamp",
            focusTag = "3'lü Kamp",
            imageRes = R.drawable.img_hoca_new_02,
            youtubeQuery = "Fizikfinito TYT Fizik",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@Fizikfinito/playlists",
            channelMatchTokens = listOf("fizikfinito"),
            trackGroup = CampTrackGroup.FEN_SOSYAL,
            backdropColors = listOf(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFB45309)),
            backdropAccent = Color(0xFFFFF7D6),
            backdropStyle = TeacherBackdropStyle.ROYAL_RADIAL
        ),
        TeacherProfile(
            id = "hoca_kimya",
            name = "Meschemy Kimya",
            subjectId = "kimya",
            subjectName = "Kimya",
            campaignTitle = "Kritik Konular · Önemli Konular · Tüm Kamp",
            focusTag = "3'lü Kamp",
            imageRes = R.drawable.img_hoca_new_01,
            youtubeQuery = "Meschemy Kimya TYT Kimya",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@MeschemyKimya/playlists",
            channelMatchTokens = listOf("meschemy"),
            trackGroup = CampTrackGroup.FEN_SOSYAL,
            backdropColors = listOf(Color(0xFF3B0764), Color(0xFF6B21A8), Color(0xFF2E0854)),
            backdropAccent = Color(0xFFD8B4FE),
            backdropStyle = TeacherBackdropStyle.ROYAL_RADIAL
        ),
        TeacherProfile(
            id = "hoca_biyoloji",
            name = "Biosem Biyoloji",
            subjectId = "biyoloji",
            subjectName = "Biyoloji",
            campaignTitle = "Kritik Konular · Önemli Konular · Tüm Kamp",
            focusTag = "3'lü Kamp",
            imageRes = R.drawable.img_hoca_new_06,
            youtubeQuery = "Biosem Biyoloji TYT Biyoloji",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@Biosem/playlists",
            channelMatchTokens = listOf("biosem"),
            trackGroup = CampTrackGroup.FEN_SOSYAL,
            backdropColors = listOf(Color(0xFF065F63), Color(0xFF0E9AA0), Color(0xFF04464A)),
            backdropAccent = Color(0xFF99F6E4),
            backdropStyle = TeacherBackdropStyle.ROYAL_RADIAL
        ),

        // ==================== SOSYAL BİLİMLER (4 Hoca) ====================
        TeacherProfile(
            id = "hoca_cografya",
            name = "Coğrafyanın Kodları",
            subjectId = "cografya",
            subjectName = "Coğrafya",
            campaignTitle = "Kritik Konular · Önemli Konular · Tüm Kamp",
            focusTag = "3'lü Kamp",
            imageRes = R.drawable.img_hoca_new_03,
            youtubeQuery = "Coğrafyanın Kodları TYT Coğrafya",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@cografyaninkodlari/playlists",
            channelMatchTokens = listOf("coğrafyanın kodları", "cografyanin kodlari"),
            trackGroup = CampTrackGroup.FEN_SOSYAL,
            backdropColors = listOf(Color(0xFF06127A), Color(0xFF142CC7), Color(0xFF050D54)),
            backdropAccent = Color(0xFF93C5FD),
            backdropStyle = TeacherBackdropStyle.ROYAL_RADIAL
        ),
        TeacherProfile(
            id = "hoca_felsefe",
            name = "Nihal Deniz Yalçın",
            subjectId = "felsefe",
            subjectName = "Felsefe",
            campaignTitle = "Retro Yayıncılık · TYT Felsefe Kampı",
            focusTag = "Retro · 3'lü Kamp",
            imageRes = R.drawable.img_hoca_new_05,
            youtubeQuery = "Retro Yayıncılık TYT Felsefe Nihal Deniz Yalçın",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@retrokitap/playlists",
            channelMatchTokens = listOf("retro", "nihal deniz"),
            trackGroup = CampTrackGroup.FEN_SOSYAL,
            backdropColors = listOf(Color(0xFF14070E), Color(0xFF3A0E24), Color(0xFF1A0913)),
            backdropAccent = Color(0xFFF472B6),
            backdropStyle = TeacherBackdropStyle.SOFT_STUDIO_GLOW
        ),
        TeacherProfile(
            id = "hoca_din",
            name = "Sümeyra Bayır",
            subjectId = "din",
            subjectName = "Din Kültürü",
            campaignTitle = "Retro Yayıncılık · TYT Din Kültürü Kampı",
            focusTag = "Retro · 3'lü Kamp",
            imageRes = R.drawable.img_hoca_new_04,
            youtubeQuery = "Retro Yayıncılık TYT AYT Din Kültürü Sümeyra Bayır",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@retrokitap/playlists",
            channelMatchTokens = listOf("retro", "sümeyra", "sumeyra"),
            trackGroup = CampTrackGroup.FEN_SOSYAL,
            backdropColors = listOf(Color(0xFF071612), Color(0xFF0D2E24), Color(0xFF05100D)),
            backdropAccent = Color(0xFF34D399),
            backdropStyle = TeacherBackdropStyle.SOFT_STUDIO_GLOW
        ),
        TeacherProfile(
            id = "hoca_tarih",
            name = "Soner Ardıç",
            subjectId = "tarih",
            subjectName = "Tarih",
            campaignTitle = "Zeduva · 39 Günde TYT Tarih Kampı",
            focusTag = "Zeduva · 3'lü Kamp",
            imageRes = R.drawable.img_hoca_tarih,
            youtubeQuery = "Soner Ardıç Zeduva TYT Tarih",
            youtubeChannelPlaylistsUrl = "https://www.youtube.com/@sonerardictarih/playlists",
            channelMatchTokens = listOf("soner ardıç", "soner ardic", "ardıç tarih", "ardic tarih", "zeduva"),
            trackGroup = CampTrackGroup.FEN_SOSYAL,
            backdropColors = listOf(Color(0xFF141518), Color(0xFF2D3138), Color(0xFF101114)),
            backdropAccent = Color(0xFFE5E7EB),
            backdropStyle = TeacherBackdropStyle.SOFT_STUDIO_GLOW
        )
    )

    private fun teacherCampPlaylistId(teacherId: String): String? = when (teacherId) {
        // User-provided exact Türkçe camp playlists
        "hoca_aker" -> "PL5w_hbb3voMkxc2sU0JxNY88-kZ8bVmxq"
        "hoca_rustu" -> "PLL4Uzg_MGO2J74Fma5G2VblIJV21t5s9W"
        "hoca_deniz" -> "PL8_9wYRykg9JQHMXe-vbThEiXCwlr_RUi"

        // User-provided exact Matematik camp playlists
        "hoca_rehber" -> "PLVoSZ0D0CB3qkytIGl01_CAPZuKgaMbxw"
        "hoca_mert" -> "PLxSXQclq3muD0--rArSoslBCR0hqWa0MQ"
        "hoca_eyupb" -> "PLyiXTl2rW_wrvZYVh9-A5pHeVhF4xdeO4"
        "hoca_selim" -> "PL2wqvRc1FjTlt-yzGniaw8APzbPI4fTxm"

        // Other Matematik teachers' own official camp playlists
        "hoca_guler_yuz" -> "PLLRrLVgBGTtv2BPM_t9_ht7Vrqfk3MSe8"
        "hoca_soner" -> "PLSKqG1c0berffxBqSRTcHohZ6GBfbJEjO"
        "hoca_tunc" -> "PLqleg5Gi54f6G3z-qCcE-pTuhK8bDXaAZ"
        else -> null
    }

    fun campCategoriesForTeacher(teacher: TeacherProfile): List<TeacherCampCategory> {
        val assignedPlaylistId = teacherCampPlaylistId(teacher.id)
        return when (teacher.trackGroup) {
            CampTrackGroup.MATEMATIK -> listOf(
                TeacherCampCategory(
                    id = "ilk_12_konu",
                    title = "İlk 12 Konu",
                    subtitle = "Temel Kavramlar · Sayılar · Üslü · Köklü",
                    badgeText = "12 Ders",
                    accentColor = BlockBlue,
                    youtubeQuerySuffix = "TYT Matematik kampı",
                    playlistId = assignedPlaylistId,
                    fallbackVideos = buildFallbackEpisodes(
                        teacher = teacher,
                        categoryId = "ilk_12_konu",
                        topics = listOf(
                            "Temel Kavramlar · 1. Ders",
                            "Sayı Basamakları ve Çözümleme",
                            "Bölme ve Bölünebilme Kuralları",
                            "Asal Çarpanlar ve EBOB - EKOK",
                            "Rasyonel Sayılar ve Ondalık",
                            "Basit Eşitsizlikler",
                            "Mutlak Değer Kampı",
                            "Üslü Sayılar Full Tekrar",
                            "Köklü Sayılar Taktikleri",
                            "Çarpanlara Ayırma",
                            "Oran - Orantı Temelleri",
                            "1. Dereceden Denklem Çözme"
                        )
                    )
                ),
                TeacherCampCategory(
                    id = "problemler",
                    title = "Problemler",
                    subtitle = "Sayı-Kesir · Yaş · Hareket · Yüzde",
                    badgeText = "8 Ders",
                    accentColor = BlockGreen,
                    youtubeQuerySuffix = "TYT Problemler kampı",
                    playlistId = assignedPlaylistId,
                    fallbackVideos = buildFallbackEpisodes(
                        teacher = teacher,
                        categoryId = "problemler",
                        topics = listOf(
                            "Oran - Orantı Problemleri",
                            "Sayı Problemleri · Yeni Nesil",
                            "Kesir Problemleri Kampı",
                            "Yaş Problemleri Taktikleri",
                            "Yüzde ve Kâr - Zarar Problemleri",
                            "Karışım ve İşçi Problemleri",
                            "Hız - Hareket Problemleri",
                            "Grafik ve Rutin Olmayan Problemler"
                        )
                    )
                ),
                TeacherCampCategory(
                    id = "diger_konular",
                    title = "Diğer Konular",
                    subtitle = "Mantık · Kümeler · Fonksiyon · Polinom · PKBO · Veri",
                    badgeText = "7 Konu",
                    accentColor = BlockPurple,
                    youtubeQuerySuffix = "TYT Matematik kampı",
                    playlistId = if (teacher.id == "hoca_guler_yuz") {
                        "PLlbGhtomEKThwj_PYXJbzjpVfnrMzZ9SP"
                    } else {
                        assignedPlaylistId
                    },
                    fallbackVideos = buildFallbackEpisodes(
                        teacher = teacher,
                        categoryId = "diger_konular",
                        topics = listOf(
                            "Mantık ve Önermeler",
                            "Kümeler ve Kartezyen Çarpım",
                            "Fonksiyonlar · Temel ve Grafikler",
                            "Polinomlar TYT Kampı",
                            "2. Dereceden Denklemler",
                            "Permütasyon ve Kombinasyon",
                            "Olasılık ve Veri - İstatistik"
                        )
                    )
                ),
                TeacherCampCategory(
                    id = "cikmis_sorular",
                    title = "Çıkmış Sorular",
                    subtitle = "2018–2026 TYT Matematik (359 Soru)",
                    badgeText = "359 Soru",
                    accentColor = BlockPurple,
                    youtubeQuerySuffix = "",
                    playlistId = null,
                    fallbackVideos = emptyList()
                )
            )

            CampTrackGroup.TURKCE -> listOf(
                TeacherCampCategory(
                    id = "dil_bilgisi",
                    title = "Dil Bilgisi",
                    subtitle = "Ses · Yazım · Noktalama · Sözcük · Cümle",
                    badgeText = "10 Ders",
                    accentColor = BlockCrimson,
                    youtubeQuerySuffix = "TYT Dil Bilgisi kampı",
                    playlistId = assignedPlaylistId,
                    fallbackVideos = buildFallbackEpisodes(
                        teacher = teacher,
                        categoryId = "dil_bilgisi",
                        topics = listOf(
                            "Ses Bilgisi Full Kamp",
                            "Yazım Kuralları · ÖSYM Nokta Atışı",
                            "Noktalama İşaretleri",
                            "Sözcükte Yapı ve Ekler",
                            "İsimler ve Sıfatlar",
                            "Zamirler ve Zarflar",
                            "Edat, Bağlaç ve Ünlem",
                            "Fiiller, Fiilimsiler ve Ek Fiil",
                            "Cümlenin Ögeleri",
                            "Cümle Türleri ve Anlatım Bozukluğu"
                        )
                    )
                ),
                TeacherCampCategory(
                    id = "paragraf",
                    title = "Paragraf",
                    subtitle = "Hız Taktikleri · Ana Düşünce · Yapı",
                    badgeText = "8 Ders",
                    accentColor = BlockBlue,
                    youtubeQuerySuffix = "TYT Paragraf kampı",
                    playlistId = assignedPlaylistId,
                    fallbackVideos = buildFallbackEpisodes(
                        teacher = teacher,
                        categoryId = "paragraf",
                        topics = listOf(
                            "Sözcükte ve Cümlede Anlam",
                            "Paragrafta Ana Düşünce Taktikleri",
                            "Paragrafta Yardımcı Düşünce",
                            "Paragrafın Yapısı ve İkiye Bölme",
                            "Akışı Bozan Cümle ve Yer Değiştirme",
                            "Boşluk Doldurma Soruları",
                            "Anlatım Biçimleri ve Düşünceyi Geliştirme",
                            "20 Soruda Hız & Deneme Çözümü"
                        )
                    )
                ),
                TeacherCampCategory(
                    id = "cikmis_sorular",
                    title = "Çıkmış Sorular",
                    subtitle = "2018–2026 TYT Türkçe (360 Soru)",
                    badgeText = "360 Soru",
                    accentColor = BlockPurple,
                    youtubeQuerySuffix = "",
                    playlistId = null,
                    fallbackVideos = emptyList()
                )
            )

            CampTrackGroup.FEN_SOSYAL -> {
                val criticalTopics = criticalTopicsForSubject(teacher.subjectId)
                val guaranteedTopics = guaranteedTopicsForSubject(teacher.subjectId)
                val fullTopics = subjects.firstOrNull { it.id == teacher.subjectId }?.topics
                    ?: criticalTopics

                val kritikPlaylistId = when (teacher.id) {
                    "hoca_fizik" -> "PLwyfvkhKMmwoFWrn9afhH3nUVPPlKBY3O"
                    "hoca_kimya" -> "PLBals97P4r_aoqiY8GPHE3M3eJb4qhE80"
                    "hoca_biyoloji" -> "PLqLwBmByktJV_bGw_3YwmJ4YUBoJzG4Yk"
                    "hoca_cografya" -> "PLnBnugScc-7KM_UNFc2spd__cT435H0aJ"
                    else -> assignedPlaylistId
                }
                val fullCampPlaylistId = when (teacher.id) {
                    "hoca_fizik" -> "PLwyfvkhKMmwqWbRHpDnhpBCRxiyNkZgq0"
                    "hoca_kimya" -> "PLBals97P4r_ZfnhNcNTUhF36t17ynwZho"
                    "hoca_biyoloji" -> "PLqLwBmByktJWEP58XKgI5LE1BeMTOkhjJ"
                    "hoca_cografya" -> "PLnBnugScc-7KcrXtNky40u84f0AkVPykG"
                    else -> assignedPlaylistId
                }

                val kritikSubtitle = when (teacher.id) {
                    "hoca_fizik" -> "12 Günde TYT Fizik Kritik Konular Kampı"
                    "hoca_kimya" -> "12 Günde TYT Kimya Kritik Konular Kampı"
                    "hoca_biyoloji" -> "12 Günde TYT Biyoloji Kritik Konular Kampı"
                    "hoca_cografya" -> "12 Günde TYT Coğrafya Kritik Konular Kampı"
                    "hoca_tarih" -> "12 Günde TYT Tarih Kritik Konular Kampı"
                    "hoca_felsefe" -> "Retro · Nihal Deniz Yalçın Kritik Felsefe Konuları"
                    "hoca_din" -> "Retro · Sümeyra Bayır Kritik Din Kültürü Konuları"
                    else -> "Yüksek ağırlıklı kilit konular"
                }
                val kritikBadge = when (teacher.id) {
                    "hoca_fizik", "hoca_kimya", "hoca_biyoloji", "hoca_cografya", "hoca_tarih" -> "12 Gün"
                    else -> "${criticalTopics.size} Kritik"
                }
                val onemliSubtitle = when (teacher.id) {
                    "hoca_fizik" -> "Optik · Elektrik · Basınç · Isı · Hareket · Dalgalar"
                    "hoca_kimya" -> "Kimya Bilimi · Atom · Etkileşim · Haller · Karışım · Asit-Baz"
                    "hoca_biyoloji" -> "Bileşenler · Hücre · Sınıflandırma · Bölünme · Kalıtım · Ekoloji"
                    "hoca_cografya" -> "İklim · Nüfus · Afet · Harita · Bölge · Kuvvetler"
                    "hoca_tarih" -> "Türk Dünyası · Türk-İslam · Osmanlı · Millî Mücadele · İnkılap"
                    "hoca_felsefe" -> "Retro · Bilgi · Varlık · Ahlak · Bilim · Felsefe Tarihi"
                    "hoca_din" -> "Retro · Bilgi ve İnanç · İbadet · Ahlak · İslam Düşüncesi"
                    else -> "ÖSYM'nin her yıl sorduğu garanti başlıklar"
                }
                val onemliBadge = when (teacher.id) {
                    "hoca_fizik", "hoca_kimya", "hoca_biyoloji", "hoca_cografya" -> "6 Konu"
                    "hoca_tarih" -> "5 Konu"
                    else -> "${guaranteedTopics.size} Konu"
                }
                val tumKampSubtitle = when (teacher.id) {
                    "hoca_fizik" -> "39 Günde Baştan Sona Eksiksiz TYT Fizik Kampı"
                    "hoca_kimya" -> "39 Günde Baştan Sona Eksiksiz TYT Kimya Kampı"
                    "hoca_biyoloji" -> "39 Günde Baştan Sona Eksiksiz TYT Biyoloji Kampı"
                    "hoca_cografya" -> "39 Günde Baştan Sona Eksiksiz TYT Coğrafya Kampı"
                    "hoca_tarih" -> "39 Günde Baştan Sona Eksiksiz TYT Tarih Kampı"
                    "hoca_felsefe" -> "Retro Yayıncılık · Nihal Deniz Yalçın Tüm TYT Felsefe"
                    "hoca_din" -> "Retro Yayıncılık · Sümeyra Bayır Tüm TYT Din Kültürü"
                    else -> "Baştan sona eksiksiz TYT ${teacher.subjectName} kampı"
                }

                buildList {
                    add(
                        TeacherCampCategory(
                            id = "kritik_konular",
                            title = "Kritik Konular",
                            subtitle = kritikSubtitle,
                            badgeText = kritikBadge,
                            accentColor = BlockCrimson,
                            youtubeQuerySuffix = "12 günde kritik konular kampı",
                            playlistId = kritikPlaylistId,
                            fallbackVideos = buildFallbackEpisodes(
                                teacher = teacher,
                                categoryId = "kritik_konular",
                                topics = criticalTopics
                            )
                        )
                    )
                    add(
                        TeacherCampCategory(
                            id = "onemli_konular",
                            title = "Önemli Konular",
                            subtitle = onemliSubtitle,
                            badgeText = onemliBadge,
                            accentColor = Color(0xFFFF9F1C),
                            youtubeQuerySuffix = "39 günde tyt kampı",
                            playlistId = fullCampPlaylistId,
                            fallbackVideos = buildFallbackEpisodes(
                                teacher = teacher,
                                categoryId = "onemli_konular",
                                topics = guaranteedTopics
                            )
                        )
                    )
                    add(
                        TeacherCampCategory(
                            id = "tum_kamp",
                            title = "Tüm Kamp",
                            subtitle = tumKampSubtitle,
                            badgeText = "Tüm Kamp",
                            accentColor = BlockGreen,
                            youtubeQuerySuffix = "39 günde ayrıntılı tyt kampı",
                            playlistId = fullCampPlaylistId,
                            fallbackVideos = buildFallbackEpisodes(
                                teacher = teacher,
                                categoryId = "tum_kamp",
                                topics = fullTopics
                            )
                        )
                    )
                    val pastCount = SubjectPastQuestionsCatalog.questionCountFor(teacher.subjectId)
                    if (pastCount > 0) {
                        add(
                            TeacherCampCategory(
                                id = "cikmis_sorular",
                                title = "Çıkmış Sorular",
                                subtitle = "2018–2026 TYT ${teacher.subjectName} ($pastCount Soru)",
                                badgeText = "$pastCount Soru",
                                accentColor = BlockPurple,
                                youtubeQuerySuffix = "",
                                playlistId = null,
                                fallbackVideos = emptyList()
                            )
                        )
                    }
                }
            }
        }
    }

    private fun criticalTopicsForSubject(subjectId: String): List<String> = when (subjectId) {
        "fizik" -> listOf(
            "Optik · Aynalar, Kırılma ve Mercekler",
            "Elektrik Akımı ve Devre Analizi",
            "Basınç ve Kaldırma Kuvveti",
            "Isı, Sıcaklık ve Genleşme",
            "Hareket, Kuvvet ve Newton Yasaları",
            "İş, Güç ve Enerji Korunumu"
        )
        "kimya" -> listOf(
            "Kimyasal Türler Arası Etkileşimler",
            "Atom Modelleri ve Periyodik Özellikler",
            "Asitler, Bazlar ve Tuzlar",
            "Karışımlar ve Ayırma Yöntemleri",
            "Mol Kavramı ve Kimyasal Hesaplamalar"
        )
        "biyoloji" -> listOf(
            "Hücre, Organeller ve Zar Geçişleri",
            "Canlıların Temel Bileşenleri (Karbonhidrat-Protein-Enzim)",
            "Kalıtım, Çaprazlamalar ve Soy Ağaçları",
            "Mitoz ve Mayoz Bölünme Karşılaştırması",
            "Ekosistem Ekolojisi ve Madde Döngüleri"
        )
        "cografya" -> listOf(
            "İklim Elemanları ve Büyük İklim Tipleri",
            "Harita Bilgisi, Ölçek ve İzohipsler",
            "Nüfus Piramitleri, Göçler ve Yerleşme",
            "İç ve Dış Kuvvetler (Yer Şekilleri)",
            "Bölgeler ve Küresel Ulaşım Hatları"
        )
        "felsefe" -> listOf(
            "Bilgi Felsefesi (Rasyonalizm - Empirizm - Kritisizm)",
            "Varlık Felsefesi Temel Akımlar",
            "Ahlak ve Siyaset Felsefesi Kavramları",
            "MÖ 6. yy – MS 2. yy İlk Çağ Felsefesi",
            "18.–19. yy Aydınlanma ve Modern Felsefe"
        )
        "din" -> listOf(
            "Bilgi, İnanç ve İslam'da Bilgi Kaynakları",
            "Allah - İnsan İlişkisi ve İbadet Bilinci",
            "Ahlak, Değerler ve İslam Medeniyeti",
            "İslam Düşüncesinde İtikadi ve Fıkhi Yorumlar",
            "Din, Kültür ve Dünya - Ahiret Kavramları"
        )
        else -> listOf(
            "İlk ve Orta Çağlarda Türk Dünyası",
            "Türklerin İslamiyet'i Kabulü ve Selçuklular",
            "Osmanlı Devleti Kültür ve Medeniyeti",
            "Milli Mücadele Hazırlık ve Cepheler",
            "Atatürk İlkeleri ve İnkılap Tarihi"
        )
    }

    private fun guaranteedTopicsForSubject(subjectId: String): List<String> = when (subjectId) {
        "fizik" -> listOf(
            "Optik (Gölge, Aynalar, Kırılma, Mercekler ve Renkler)",
            "Elektrik ve Manyetizma (Devreler, Lamba Parlaklığı ve Mıknatıslar)",
            "Madde ve Özellikleri / Basınç ve Kaldırma Kuvveti",
            "Isı, Sıcaklık ve Genleşme (Hâl Değişimi ve Isı İletimi)",
            "Hareket, Kuvvet ve İş-Güç-Enerji (Newton Yasaları ve Enerji)",
            "Dalgalar (Ses, Yay ve Su Dalgaları)"
        )
        "kimya" -> listOf(
            "Kimya Bilimi (Simya, Element Sembolleri, Güvenlik İşaretleri)",
            "Atom ve Periyodik Sistem (Atom Modelleri ve Periyodik Özellikler)",
            "Kimyasal Türler Arası Etkileşimler (Güçlü ve Zayıf Etkileşimler)",
            "Maddenin Hâlleri ve Doğa-Kimya (Katı, Sıvı, Gaz ve Çevre Kimyası)",
            "Karışımlar (Karışım Türleri ve Ayırma Yöntemleri)",
            "Asitler, Bazlar ve Tuzlar (pH, Nötralleşme ve Günlük Asit-Bazlar)"
        )
        "biyoloji" -> listOf(
            "Canlıların Ortak Özellikleri ve Temel Bileşenleri (Karbonhidrat, Yağ, Protein, Enzim, Vitamin)",
            "Hücre ve Madde Geçişleri (Organeller, Difüzyon, Osmoz, Aktif Taşıma)",
            "Canlıların Sınıflandırılması (Âlemlerin Genel Özellikleri)",
            "Hücre Bölünmeleri (Mitoz, Mayoz, Eşeyli ve Eşeysiz Üreme)",
            "Kalıtım (Soy Ağaçları, Çaprazlamalar ve Kan Grupları)",
            "Ekosistem Ekolojisi (Besin Piramidi, Madde Döngüleri, Çevre Sorunları)"
        )
        "cografya" -> listOf(
            "İklim Bilgisi ve Büyük İklim Tipleri (Sıcaklık, Basınç-Rüzgâr, Nem-Yağış)",
            "Nüfus ve Yerleşme (Nüfus Piramitleri, Dağılış ve Göçler)",
            "Doğal Afetler (Deprem, Heyelan, Sel, Çığ, Orman Yangınları)",
            "Harita Bilgisi ve İzohipsler (Vadi, Sırt, Falez, Delta)",
            "Bölge Kavramı ve Uluslararası Ulaşım Hatları (Boğazlar ve Kanallar)",
            "İç ve Dış Kuvvetler (Akarsular, Karstik Şekiller, Rüzgârlar, Kıyı Tipleri)"
        )
        "felsefe" -> listOf(
            "Felsefenin Temel Kavramları · ÖSYM Paragraf Okuma (Her Yıl 2 Soru)",
            "İlk Çağ Filozofları · Sokrates, Platon, Aristoteles (Her Yıl 1 Soru)",
            "Bilgi ve Bilim Felsefesi · Tümevarım - Tümdengelim (Her Yıl 1 Soru)",
            "Ahlak Felsefesi · Kant Ödev Ahlakı ve Faydacılık (Garanti)",
            "15.–17. yy Rönesans ve 18. yy Aydınlanma Felsefesi (Garanti)"
        )
        "din" -> listOf(
            "İslam'da İbadet ve İnanç Kavramları · Tevekkül, İhlas, Takva (Her Yıl 2 Soru)",
            "Allah'ın Sıfatları · Zati ve Subuti Sıfatlar (Her Yıl 1 Soru)",
            "Ahlak ve Değerler · Hikmet, İffet, Şecaat, Adalet (Her Yıl 1 Soru)",
            "İslam Düşüncesinde Yorumlar · Tasavvuf ve Mezhepler (Her Yıl 1 Soru)",
            "Vahiy, Akıl ve Bilgi Kaynakları (Garanti)"
        )
        else -> listOf(
            "İlk ve Orta Çağlarda Türk Dünyası (İslamiyet Öncesi · Kut, Kurultay)",
            "İlk Türk-İslam Devletleri ve Türkiye Tarihi (Karahanlı, Selçuklu)",
            "Osmanlı Devleti (Kültür-Medeniyet, Tımar, Devşirme, Tanzimat, Meşrutiyet)",
            "Millî Mücadele Dönemi (Mondros, Cemiyetler, Kongreler, TBMM, Cepheler, Lozan)",
            "Atatürk İlkeleri ve İnkılapları (İlke-İnkılap İlişkisi)"
        )
    }

    private fun buildFallbackEpisodes(
        teacher: TeacherProfile,
        categoryId: String,
        topics: List<String>
    ): List<CampVideoItem> {
        return topics.mapIndexed { idx, topic ->
            val durationMin = 24 + ((idx * 7) % 28)
            CampVideoItem(
                id = "${teacher.id}_${categoryId}_$idx",
                episodeNumber = idx + 1,
                title = "${idx + 1}. Ders · $topic",
                channelName = teacher.name,
                durationLabel = "$durationMin:00",
                youtubeVideoId = null,
                thumbnailUrl = null,
                searchQuery = "${teacher.youtubeQuery} $topic"
            )
        }
    }

    val osymResources: List<ExamResourceCard> = listOf(
        ExamResourceCard(
            id = "osym_tyt",
            group = "OSYM",
            shortCode = "TYT",
            title = "ÖSYM TYT Çıkmış Denemeler",
            description = "Son 5 yılın (2025–2021) resmi ÖSYM TYT çıkmış soru kitapçıkları ve cevap anahtarları.",
            officialUrl = "https://www.osym.gov.tr/TR,15071/yks-cikmis-sorular.html",
            neonColor = Color(0xFF2B56B8)
        ),
        ExamResourceCard(
            id = "osym_msu",
            group = "OSYM",
            shortCode = "MSÜ",
            title = "ÖSYM MSÜ Çıkmış Denemeler",
            description = "TYT'nin en yakın provası olan son 5 yılın resmi MSÜ sınav kitapçıkları.",
            officialUrl = "https://www.osym.gov.tr/TR,15069/msu-cikmis-sorular.html",
            neonColor = Color(0xFF3361C2)
        ),
        ExamResourceCard(
            id = "osym_kpss",
            group = "OSYM",
            shortCode = "KPSS",
            title = "ÖSYM KPSS Paragraf & Problem",
            description = "Son 5 yılın KPSS Genel Yetenek paragraf ve sayısal mantık PDF kitapçıkları.",
            officialUrl = "https://www.osym.gov.tr/TR,15065/kpss-cikmis-sorular.html",
            neonColor = Color(0xFF2652A8)
        ),
        ExamResourceCard(
            id = "osym_ales",
            group = "OSYM",
            shortCode = "ALES",
            title = "ÖSYM ALES Sözel & Sayısal Mantık",
            description = "TYT paragraf ve problem hızını üst seviyeye taşıyan son 5 yılın ALES denemeleri.",
            officialUrl = "https://www.osym.gov.tr/TR,15061/ales-cikmis-sorular.html",
            neonColor = Color(0xFF3B66C7)
        )
    )

    val mebResources: List<ExamResourceCard> = listOf(
        ExamResourceCard(
            id = "meb_tarama",
            group = "MEB",
            shortCode = "MEB\nTARAMA TESTLERİ",
            title = "MEB 3 Adım & Tarama Testleri",
            description = "OGM Materyal kazanım kavrama ve konu tarama testlerini PDF olarak indir.",
            officialUrl = "https://ogmmateryal.eba.gov.tr/yks-hazirlik",
            neonColor = Color(0xFF2F5BB8)
        ),
        ExamResourceCard(
            id = "meb_deneme",
            group = "MEB",
            shortCode = "MEB\nDENEMELERİ",
            title = "MEB YKS & TYT Denemeleri",
            description = "Milli Eğitim Bakanlığı tarafından hazırlanan son 5 yılın resmi TYT denemeleri.",
            officialUrl = "https://ogmmateryal.eba.gov.tr/yks-deneme",
            neonColor = Color(0xFF3A64C4)
        ),
        ExamResourceCard(
            id = "meb_video",
            group = "MEB",
            shortCode = "MEB'İN\nKONU VİDEOLARI",
            title = "MEB Ders Anlatım Videoları",
            description = "MEB müfredatına birebir uyumlu OGM Materyal konu anlatım videoları.",
            officialUrl = "https://ogmmateryal.eba.gov.tr/ders-anlatim-videolari",
            neonColor = Color(0xFF274FA3)
        ),
        ExamResourceCard(
            id = "meb_pekistirme",
            group = "MEB",
            shortCode = "MEB'İN\nPEKİŞTİRME\nSORULARI",
            title = "MEB Pekiştirme & Çalışma Soruları",
            description = "Konu çalıştıktan sonra bilgiyi kalıcı hale getiren pekiştirme soru PDF'leri.",
            officialUrl = "https://ogmmateryal.eba.gov.tr/soru-bankasi",
            neonColor = Color(0xFF345FB8)
        )
    )

    fun pastFiveYearsForResource(resource: ExamResourceCard): List<PastExamYearItem> {
        val years = listOf(2025, 2024, 2023, 2022, 2021)
        val tytPdfUrls = mapOf(
            2025 to "https://dokuman.osym.gov.tr/pdfdokuman/2025/YKS/TYT21062025.pdf",
            2024 to "https://dokuman.osym.gov.tr/pdfdokuman/2024/YKS/TYT08062024.pdf",
            2023 to "https://dokuman.osym.gov.tr/pdfdokuman/2023/YKS/TYT17062023.pdf",
            2022 to "https://dokuman.osym.gov.tr/pdfdokuman/2022/YKS/TYT18062022.pdf",
            2021 to "https://dokuman.osym.gov.tr/pdfdokuman/2021/YKS/TYT26062021.pdf"
        )
        val kpssPdfUrls = mapOf(
            2024 to "https://dokuman.osym.gov.tr/webdosyalar/dokumanlar/kpss/2024/GYS/2024-kpss-lisans-gy-gk.pdf",
            2023 to "https://dokuman.osym.gov.tr/webdosyalar/dokumanlar/kpss/2023/GYS/2023-kpss-lisans-gy-gk.pdf",
            2022 to "https://dokuman.osym.gov.tr/webdosyalar/dokumanlar/kpss/2022/GYS/2022-kpss-lisans-gy-gk.pdf",
            2021 to "https://dokuman.osym.gov.tr/webdosyalar/dokumanlar/kpss/2021/GYS/2021-kpss-lisans-gy-gk.pdf"
        )

        return when (resource.id) {
            "osym_tyt" -> years.map { year ->
                PastExamYearItem(
                    id = "tyt_$year",
                    yearLabel = "$year",
                    title = "$year TYT Çıkmış Sınav Denemesi",
                    subtitle = "Türkçe 40 · Sosyal 20 · Matematik 40 · Fen 20",
                    metaBadge = "120 Soru · 165 dk · Resmi PDF",
                    officialUrl = "https://www.osym.gov.tr/TR,15071/yks-cikmis-sorular.html",
                    pdfUrl = tytPdfUrls[year],
                    pdfFileName = "OSYM_TYT_${year}_Kitapcik.pdf"
                )
            }

            "osym_msu" -> years.map { year ->
                PastExamYearItem(
                    id = "msu_$year",
                    yearLabel = "$year",
                    title = "$year MSÜ Çıkmış Sınav Denemesi",
                    subtitle = "TYT'nin birebir provası · ÖSYM resmi kitapçığı",
                    metaBadge = "120 Soru · 165 dk · ÖSYM Arşiv",
                    officialUrl = "https://www.osym.gov.tr/TR,15069/msu-cikmis-sorular.html"
                )
            }

            "osym_kpss" -> years.map { year ->
                PastExamYearItem(
                    id = "kpss_$year",
                    yearLabel = "$year",
                    title = "$year KPSS Genel Yetenek Denemesi",
                    subtitle = "Paragraf hızı ve sayısal mantık pratiği",
                    metaBadge = "60 Soru · Sözel & Sayısal",
                    officialUrl = "https://www.osym.gov.tr/TR,15065/kpss-cikmis-sorular.html",
                    pdfUrl = kpssPdfUrls[year],
                    pdfFileName = "OSYM_KPSS_${year}_GYGK.pdf"
                )
            }

            "osym_ales" -> years.map { year ->
                PastExamYearItem(
                    id = "ales_$year",
                    yearLabel = "$year",
                    title = "$year ALES Mantık & Paragraf Denemesi",
                    subtitle = "İleri düzey sözel mantık ve problem hızlandırma",
                    metaBadge = "100 Soru · 150 dk · ÖSYM Arşiv",
                    officialUrl = "https://www.osym.gov.tr/TR,15061/ales-cikmis-sorular.html"
                )
            }

            "meb_deneme" -> years.mapIndexed { idx, year ->
                PastExamYearItem(
                    id = "meb_deneme_$year",
                    yearLabel = "$year",
                    title = "$year MEB YKS - TYT Türkiye Geneli Denemesi",
                    subtitle = "OGM Materyal resmi deneme kitapçığı · Seri ${idx + 1}",
                    metaBadge = "120 Soru · MEB Resmi",
                    officialUrl = "https://ogmmateryal.eba.gov.tr/yks-deneme"
                )
            }

            "meb_tarama" -> years.mapIndexed { idx, year ->
                PastExamYearItem(
                    id = "meb_tarama_$year",
                    yearLabel = "$year",
                    title = "$year MEB 3 Adım & Kazanım Tarama Seti",
                    subtitle = "Türkçe, Matematik, Fen ve Sosyal tarama paketleri",
                    metaBadge = "Paket ${idx + 1} · OGM",
                    officialUrl = "https://ogmmateryal.eba.gov.tr/yks-hazirlik"
                )
            }

            "meb_video" -> years.mapIndexed { idx, year ->
                PastExamYearItem(
                    id = "meb_video_$year",
                    yearLabel = "$year",
                    title = "$year MEB OGM TYT Konu Anlatım Serisi",
                    subtitle = "Müfredat uyumlu ders videoları ve özet notlar",
                    metaBadge = "Seri ${idx + 1} · Video",
                    officialUrl = "https://ogmmateryal.eba.gov.tr/ders-anlatim-videolari"
                )
            }

            else -> years.mapIndexed { idx, year ->
                PastExamYearItem(
                    id = "meb_pekistirme_$year",
                    yearLabel = "$year",
                    title = "$year MEB Pekiştirme & Çalışma Soruları",
                    subtitle = "Konu sonrası hızlı pekiştirme ve soru bankası seti",
                    metaBadge = "Set ${idx + 1} · OGM",
                    officialUrl = "https://ogmmateryal.eba.gov.tr/soru-bankasi"
                )
            }
        }
    }
}
