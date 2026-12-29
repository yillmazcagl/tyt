package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

typealias DinPastQuestion = PastExamQuestion

/**
 * 2018–2026 TYT Din Kültürü ve Ahlak Bilgisi Çıkmış Sorular (42 Soru + Resmi Cevap Anahtarı).
 */
object DinPastQuestionsCatalog {

    val availableYears: List<Int> = listOf(2026, 2025, 2024, 2023, 2022, 2021, 2020, 2019, 2018)

    val questions: List<DinPastQuestion> = listOf(
        DinPastQuestion(
            number = 1,
            year = 2018,
            topic = "İslam’da Bilgi Kaynakları",
            stem = "“... insanlar arasında hiçbir bilgisi, yol göstericisi ve aydınlatıcı bir kitabı olmadan Allah hakkında tartışıp duranlar vardır. Kendilerine, ‘Allah’ın indirdiğine uyun!’ denildiği zaman, ‘Hayır, biz babalarımızı üzerinde bulduğumuz şeye uyarız.’ derler. Şeytan, kendilerini cehennem azabına çağırıyor olsa da mı?” (Lokman, 31:20-21)\n\nBu ayetlerde kınanan hususu en iyi ifade eden kavram aşağıdakilerden hangisidir?",
            options = listOf("Kibir", "Taassup", "Riya", "Gıybet", "Haset"),
            correctIndex = 1
        ),
        DinPastQuestion(
            number = 2,
            year = 2024,
            topic = "İslam’da Bilgi Kaynakları",
            stem = "Öğretmen, derste ahlaki davranışların neler olduğu ve bir davranışın ahlaki olup olmadığının nasıl anlaşılacağı konusunda bir tartışma başlatmıştır. Bu konuda öğrenciler şunları söylemiştir:\n\nFurkan: Allah Kur’an’da hangi davranışların doğru veya yanlış olduğuna dair açıklamalar yapmaktadır.\nZeynep: Bence bir davranışın iyi veya kötü olduğunu düşünerek bulabiliriz. Örneğin yalan söylemek herkes için kötü bir davranıştır. Topluma zarar veren bu davranışın iyi olduğunu kimse iddia edemez.\nEfe: Bir davranışın doğru olup olmadığını gözlemleyerek de karar verebiliriz. Örneğin hafta sonu ev işlerinde anneme yardım ettiğim için annem çok mutlu olmuştu. Bunu gören küçük kardeşim de aynı şekilde davranmak istedi.\n\nÖğrencilerin bu cevapları İslam’a göre bilgi edinme yollarından hangilerini örneklendirmiştir? (Furkan – Zeynep – Efe)",
            options = listOf(
                "Salim duyu – Selim akıl – Sadık haber",
                "Selim akıl – Sadık haber – Salim duyu",
                "Sadık haber – Selim akıl – Salim duyu",
                "Selim akıl – Salim duyu – Sadık haber",
                "Sadık haber – Salim duyu – Selim akıl"
            ),
            correctIndex = 2
        ),
        DinPastQuestion(
            number = 3,
            year = 2020,
            topic = "İslam İnancında İmanın Mahiyeti",
            stem = "İnsan, yaşamı boyunca karşılaştığı çeşitli sorulara anlamlı cevaplar üretmeye çalışır. Nereden gelmiştir ve nereye gidecektir? Bu dünya yalnızca kendisinden mi ibarettir? Ölüm geri dönüşü olmayan bir yok oluş mudur? Bu türden sorulara anlamlı cevaplar dinden gelir. Din; dünyayı geçici bir durak ve bir imtihan vesilesi olarak niteler, hayatın bu dünyadan ibaret olmadığının ve gerçek yaşam yerinin ahiret yurdu olduğunun altını çizer. Bu durum, insana kendi gerçekliğini aşan daha büyük bir varoluş zemini sunar. Böylelikle de geleceğe yönelik belirsizlikten kurtulmuş olur.\n\nBu parçada aşağıdakilerden hangisi vurgulanmaktadır?",
            options = listOf(
                "Ahireti kazanmanın yolunun bu dünyadan geçtiği",
                "İnançsızlığın, insanı derin bir bunalıma sürükleyeceği",
                "Ölümün, inananlar için sevinilecek bir şey olduğu",
                "Dinin, insana hayatı anlamlandırma imkânı sunduğu",
                "İnsanın, her şeyi aklıyla çözüme kavuşturamayacağı"
            ),
            correctIndex = 3
        ),
        DinPastQuestion(
            number = 4,
            year = 2022,
            topic = "İslam İnancında İmanın Mahiyeti",
            stem = "Tahkiki iman delillere, bilgiye, araştırma ve kavramaya dayalı imandır; evreni ve yaratılışı incelediği, din hakkında ayrıntılı bilgi sahibi olduğu için güçlüdür. Bu tür bir iman da Kur’an-ı Kerim’de tavsiye edilmektedir.\n\nAşağıdaki ayetlerden hangisi bu parçada açıklanan görüşü desteklemektedir?",
            options = listOf(
                "“İbrahim, Güneş’i doğarken görünce de ‘İşte benim Rabbim! Bu daha büyük’ dedi. O da batınca (kavmine dönüp) ‘Ey kavmim! Ben sizin Allah’a ortak koştuğunuz şeylerden uzağım.’ dedi. ‘Ben, hakka yönelen birisi olarak yüzümü, gökleri ve yeri yaratana döndürdüm...’” (Enam, 6:78-79)",
                "“Allah’a ve ahiret gününe iman edenler, mallarıyla ve canlarıyla cihat etmekten muaf tutman için senden izin istemezler. Allah, kendine karşı gelmekten sakınanları çok iyi bilendir.” (Tevbe, 9:44)",
                "“İsrailoğullarını denizden geçirdik. Firavun da, askerleriyle birlikte zulmetmek ve saldırmak üzere, derhal onları takibe koyuldu. Nihayet boğulmak üzere iken ‘İsrailoğulları’nın iman ettiğinden başka hiçbir ilah olmadığına inandım. Ben de Müslümanlardanım.’ dedi.” (Yunus, 10:90)",
                "“Allah’ın, göğsünü İslam’a açtığı, böylece Rabbinden bir nur üzere bulunan kimse, kalbi imana kapalı kimse gibi midir? Allah’ın zikrine karşı kalpleri katı olanların vay hâline! İşte onlar açık bir sapıklık içindedirler.” (Zümer, 39:22)",
                "“... Onlar o gün, imandan çok küfre yakın idiler. Ağızlarıyla kalplerinde olmayanı söylüyorlardı. Oysa Allah, içlerinde gizledikleri şeyi çok iyi bilmektedir.” (Al-i İmran, 3:167)"
            ),
            correctIndex = 0
        ),
        DinPastQuestion(
            number = 5,
            year = 2025,
            topic = "İslam İnancında İmanın Mahiyeti",
            stem = "2018 yılında yayımlanan Meleklerin Koruyucusu belgeseli, eğitim için Amerika’ya giden Libya asıllı Muhammed Bzeek’in oradaki yaşamını konu edinir. Bzeek’in dikkat çeken yönü; birçoğu yeni doğmuş, doktorların çok az yaşar dediği, engelinden dolayı tedavi edilemeyen, bu sebeplerle ailelerin kabul etmediği 80’den fazla çocuğu hastaneden alarak onların bakımını üstlenmesi olmuştur. Bir röportajında kimsenin Allah’ın belirlediği vakitten önce ölmeyeceğini, bu sebeple de o çocukların ihtiyaç duyduğu sevgi ve şefkatin hayatlarının bu zor döneminde onlara verilmesi gerektiğini söyleyerek “Müslüman, bir iyilik yapılması gerektiğini gördüğünde yapmalıdır.” şeklinde ifade etmiş, dinde doğru bildiğimiz şeyleri sadece bilmekle yetinmeyip aynı zamanda yapmamız gerektiğinin üzerinde durmuştur.\n\nBu parçada vurgulanan husus aşağıdakilerden hangisidir?",
            options = listOf(
                "Müslümanın iyiliği, niyet ve bilgi düzeyinde bırakmaması gerektiği",
                "İyiliğin toplumu dönüştürücü bir rolünün bulunduğu",
                "İhtiyacı olan kişiye destek olmanın iyileştirici bir yönünün olduğu",
                "Davranışlarla niyetin tutarlı olması gerektiği",
                "Müslümanın davranışını bilgiyle desteklemesi gerektiği"
            ),
            correctIndex = 0
        ),
        DinPastQuestion(
            number = 6,
            year = 2026,
            topic = "İslam İnancında İmanın Mahiyeti",
            stem = "Gerçekten inanmadığı hâlde dille inandığını söylemesi kişinin mümin olduğu anlamına gelmediği gibi Müslüman bir kişiye İslam’ı reddettiğinin zorla söyletilmesi de o kişinin dinden çıktığı anlamına gelmemektedir. Nitekim Ammar b. Yasir, müşriklerin ağır işkencelerine dayanamayarak Müslüman olmadığını söylemiştir. Ancak bu durum Kur’an’da “Kalbi imanla dolu olduğu hâlde zorlanan kimse hariç, inandıktan sonra Allah’ı inkâr eden ve böylece göğsünü küfre açanlara Allah’tan gazap iner ve onlar için büyük bir azap vardır.” (Nahl, 16:106) şeklinde belirtilmiş ve Ammar b. Yasir’in mümin bir kişi olduğuna işaret edilmiştir.\n\nBu parçadan hareketle aşağıdakilerden hangisine ulaşılamaz?",
            options = listOf(
                "İslam, inancın özgürce alınmış bir karar olmasını dikkate alır.",
                "İnancından dolayı zulüm gören sahabe bulunmaktadır.",
                "Bazı kişiler İslam inancını kabul etmeye zorlanmıştır.",
                "Münafıklık kabul görmeyen bir inanç durumudur.",
                "İmanın geçerli olması kalp ile tasdik edilmesine bağlıdır."
            ),
            correctIndex = 2
        ),
        DinPastQuestion(
            number = 7,
            year = 2026,
            topic = "Kur’an’dan Mesajlar: İsrâ 36 ve Mülk 23",
            stem = "• “Hakkında kesin bilgi sahibi olmadığın şeyin peşine düşme. Çünkü kulak, göz ve kalp bunların hepsi ondan sorumludur.” (İsra, 17:36)\n• “Ey iman edenler! Eğer bir fasık size bir haber getirirse onun doğruluğunu araştırın. Yoksa bilmeden bir topluluğa kötülük edersiniz de sonra yaptığınıza pişman olursunuz.” (Hucurat, 49:6)\n• “Kitap’ı okuyup durduğunuz hâlde kendinizi unutur da başkalarına mı iyiliği emredersiniz?..” (Bakara, 2:44)\n\nBu ayetlerden aşağıdaki yargıların hangisi çıkarılamaz?",
            options = listOf(
                "Doğruluğu sınanmamış bilgi, bireyler arasında huzursuzluklara sebebiyet verebilir.",
                "İslam, bilgi kaynağının güvenilir olmasına önem vermiştir.",
                "Bilgiyi başkalarına aktarırken insanın kendisi de bilginin gereğini yapmalıdır.",
                "Bilgi sahibi olmak hâl ve hareketlerden sorumlu olmayı gerektirir.",
                "Akıl, insanı doğru bilgiye götüren güvenilir bir kaynaktır."
            ),
            correctIndex = 4
        ),
        DinPastQuestion(
            number = 8,
            year = 2021,
            topic = "İnsan Doğası ve Din",
            stem = "• “Allah’ın göklerde ve yerdeki (nice varlık ve imkânları) sizin emrinize verdiğini, nimetlerini açık ve gizli olarak size bolca ihsan ettiğini görmediniz mi?” (Lokman, 31:20)\n• “Biz, hakikaten insanoğlunu şan ve şeref sahibi kıldık. Onları (çeşitli nakil vasıtaları ile) karada ve denizde taşıdık. Kendilerine güzel güzel rızıklar verdik. Yine onları, yarattıklarımızın birçoğundan üstün kıldık.” (İsra, 17:70)\n\nBu ayetlerde aşağıdakilerden hangisi vurgulanmaktadır?",
            options = listOf(
                "Varlıklar içerisinde insanın özel bir yeri olduğu",
                "Verilenlere karşı insanın şükretmesi gerektiği",
                "İnsanın Allah’a ibadet etmek amacıyla yaratıldığı",
                "İnsanın doğadaki imkânları dilediği gibi kullanabileceği",
                "Davranışlarından dolayı insanın hesaba çekileceği"
            ),
            correctIndex = 0
        ),
        DinPastQuestion(
            number = 9,
            year = 2022,
            topic = "İnsan Doğası ve Din",
            stem = "Hayat, ölüme doğru akıp giden bir yolculuktur. Bu yolculukta çeşitli duraklar ve bizi bekleyen çok yönlü sınavlar vardır. Benlik emanetini yüklenmiş olan insanın Allah tarafından bildirilenleri yerine getirme ve yasaklananlardan kaçınma gibi bir görevi vardır. Dünyada oyun ve eğlencenin yeri ve zamanı olsa da insanoğlu dünyaya bunlar için gönderilmemiştir; kulluk görev ve bilinci her şeyden daha önemlidir.\n\nBu parçada insanın hangi özelliğine vurgu yapılmıştır?",
            options = listOf(
                "Akıllı olmasına",
                "Sınırlı bir varlık olmasına",
                "Gelişen bir varlık olmasına",
                "Sorumluluk sahibi olmasına",
                "Özgür bir varlık olmasına"
            ),
            correctIndex = 3
        ),
        DinPastQuestion(
            number = 10,
            year = 2024,
            topic = "İnsan Doğası ve Din",
            stem = "Kur’an-ı Kerim akla vurgu yaparak akıllı insanları muhatap aldığını ve bilenle bilmeyenin bir olmayacağını belirtir. Ayrıca insanın; davranış, tutum ve inançlarına ilişkin seçimlerinde özgür bırakıldığına dikkat çeker. Bununla birlikte İslam dini her insanın Allah’a yönelerek ibadet ve dualarıyla doğrudan O’na yalvarmasını ve O’ndan af dilemesini öğütler.\n\nBu parçada İslam inanç esaslarının\nI. hür iradeyi temel alması,\nII. sade ve yalın olması,\nIII. korku ile ümit arasında yaşamayı tavsiye etmesi\nözelliklerinden hangilerine değinilmiştir?",
            options = listOf("Yalnız I", "Yalnız II", "I ve II", "I ve III", "II ve III"),
            correctIndex = 0
        ),
        DinPastQuestion(
            number = 11,
            year = 2023,
            topic = "İslam İnanç Esaslarının Özellikleri",
            stem = "“Şüphesiz, Allah’ı ve peygamberlerini inkâr edenler, Allah’a inanıp peygamberlerine inanmayarak ayrım yapmak isteyenler, ‘(peygamberlerin) kimine inanırız, kimini inkâr ederiz.’ diyenler ve böylece bu ikisinin (iman ile küfrün) arasında bir yol tutmak isteyenler var ya; işte onlar gerçekten kâfirlerdir. Biz de kâfirlere alçaltıcı bir azap hazırlamışızdır. Allah’a ve peygamberlerine iman edenler ve onlardan hiçbirini diğerlerinden ayırmayanlara gelince işte onlara Allah mükâfatlarını verecektir. Allah çok bağışlayıcıdır ve esirgeyicidir.” (Nisa, 4:150-152)\n\nBu ayetlerden aşağıdakilerin hangisine ulaşılabilir?",
            options = listOf(
                "İnanç, ibadet ve ahlakın birbiriyle ilişkili olduğuna",
                "İnanç esaslarının bir bütün olduğuna",
                "Allah’ın her topluma bir peygamber gönderdiğine",
                "İnancın dil ile ikrar edilmesinin önemine",
                "Allah ile kul arasında aracıların bulunmaması gerektiğine"
            ),
            correctIndex = 1
        ),
        DinPastQuestion(
            number = 12,
            year = 2022,
            topic = "İslam’da İbadet ve Kapsamı",
            stem = "İslam dini, Allah-insan ilişkisini yalnızca birtakım inanç esaslarıyla sınırlı tutmayıp insanı Allah’a daha çok yaklaştıran bazı somut davranışlar önerir. Dinin inanç boyutunda kalmayıp gözlemlenebilir ve yaşanabilir hayat tarzı hâline gelmesini sağlayan bu davranışlar çeşitli ibadet ve dualardır. İbadet ve dualar, sadece Allah’a ulaşmak için yapılan bazı sembolik davranış ve hareketlerle sınırlı tutulmamıştır. Dünya hayatının her yönüyle ibadet hâline dönüştürebilmesi için her davranışa sevap-günah gibi uhrevi bir hüküm bağlanmıştır. “Onlar ayaktayken, otururken ve yanları üzerine yatarken Allah’ı anarlar...” (Al-i İmran, 3:191) ayeti de bu düşünceyi desteklemektedir. Sonuç olarak Müslümanların dünya hayatındaki nihai amaçlarının Allah’a ve O’nun rızasına kavuşmak olduğu söylenebilir.\n\nBu parçadan aşağıdakilerden hangisi çıkarılamaz?",
            options = listOf(
                "İbadetlerin kapsamının geniş olduğu",
                "Dinin ibadet boyutunun inanç boyutunu tamamladığı",
                "Her davranışın ibadet yönünün olabileceği",
                "İbadetlerin amacının şükretmek olduğu",
                "Dinin, insan ve toplum hayatına yansıyan boyutlarının olduğu"
            ),
            correctIndex = 3
        ),
        DinPastQuestion(
            number = 13,
            year = 2019,
            topic = "İslam’da İbadetin Amacı ve Önemi",
            stem = "Osmanlı Dönemi’nde esnafın alacaklarını kaydettiği defterlere zimem defteri denirdi. Bu defterlerde halkın daha sonra ödemek üzere satın aldığı ürünler kaydedilir ve ödendikçe silinirdi. Bu defterler yoluyla çevrede kimin fakir hatta zor durumda olduğu kolaylıkla tespit edilebilirdi. Zenginler bu sayede esnafa gelerek borcu biriken ve ödeme zorluğu çeken kimselerin borcunu öderdi. Bu şekilde zengin, herhangi bir karşılık beklemeden sırf Allah rızası için yardımını gerçekleştirmiş, fakir de kendini minnet altında hissetmemiş olurdu.\n\nBu uygulamanın öncelikle aşağıdaki olumsuz davranışlardan hangisini engellediği söylenebilir?",
            options = listOf("İsraf", "Nankörlük", "Haset", "Hırs", "Gösteriş"),
            correctIndex = 4
        ),
        DinPastQuestion(
            number = 14,
            year = 2021,
            topic = "İslam’da İbadetin Amacı ve Önemi",
            stem = "İbadet, insanın Allah’a bağlılığının bir göstergesidir. İbadetin, gösterişten uzak bir biçimde, yalnız Allah’ın emrini yerine getirmek ve O’nun rızasını kazanmak için yapılması gerekir. Böylece ibadet; insanın Allah’a olan inancını pekiştirir, O’na olan sevgisini arttırır, ahlakın olgunlaşmasına ve kötü huyların terk edilmesine yardımcı olur. İnsanın çeşitli sıkıntılarla karşılaşıp ümitsizliğe düştüğü durumlarda kişiye tahammül gücü kazandırır. Ayrıca ibadet eden kişi, ahirette hesaba çekileceğini bildiği için davranışlarını buna göre düzenler.\n\nBu parçaya göre ibadetlerle ilgili aşağıdakilerden hangisi söylenemez?",
            options = listOf(
                "İnsanda fıtri bir şekilde bulunur.",
                "Samimi olarak yerine getirilmesi gerekir.",
                "İnsana manevi yönden katkı sağlar.",
                "İnsanın sabır ve direnç kapasitesini arttırır.",
                "İnsanda sorumluluk bilincinin oluşumuna yardımcı olur."
            ),
            correctIndex = 0
        ),
        DinPastQuestion(
            number = 15,
            year = 2024,
            topic = "Temel Değerler",
            stem = "“Bildiklerini anlat ama akıl vermeye kalkma.\nAnlatılanları iyi dinle ama hepsini doğru sanma.\nSessiz kalmak, bir şey bilmediğin anlamına gelmez.\nÇok konuşmak da çok şey bildiğini göstermez.\nHerkesi kendine eşit gör.\nHer kim olursa olsun bir insanı küçümsemek akılsızlık, çok büyük görmek de korkaklıktır.\nCesaret akıldan gelirse cesarettir, bilgisizlikten gelirse cehalettir.”\n\nHz. Mevlana’nın bu öğütlerinden aşağıdaki ahlaki değerlerin hangisine ulaşılamaz?",
            options = listOf("İtidal", "Tevazu", "Şecaat", "Hikmet", "Gıpta"),
            correctIndex = 4
        ),
        DinPastQuestion(
            number = 16,
            year = 2022,
            topic = "İslam Medeniyetinin Farklı Coğrafyalardaki İzleri",
            stem = "Haritada belirtilen yerleri (Bosna Hersek, Edirne, Medine, Hindistan) gezen birinin İslam sanatına ait aşağıdaki eserlerden hangisini görmesi beklenemez?",
            options = listOf(
                "Mostar Köprüsü",
                "Elhamra Sarayı",
                "Mescid-i Nebi",
                "Selimiye Camii",
                "Tac Mahal"
            ),
            correctIndex = 1,
            imageRes = R.drawable.din_q16_map
        ),
        DinPastQuestion(
            number = 17,
            year = 2026,
            topic = "Allah İnancı ve İnsan",
            stem = "Kur’an-ı Kerim’de şöyle buyurulmaktadır: “Allah; gökleri ve yeri yaratan, gökten yağmur indiren ve onunla size rızık olarak türlü meyveler çıkaran, emri gereğince denizde yüzmek üzere gemileri emrinize veren, nehirleri de hizmetinize sunandır. O, sürekli olarak yörüngelerinde hareket eden Güneş’i ve Ay’ı sizin hizmetinize sunan, geceyi ve gündüzü sizin emrinize verendir. O, istediğiniz şeylerin hepsinden size verdi. Eğer Allah’ın nimetlerini saymaya kalkışsanız sayamazsınız...” (İbrahim, 14:32-34)\n\nBu ayetlerde aşağıdaki hususlardan hangisi öne çıkmaktadır?",
            options = listOf(
                "Yaşam koşullarının insan için uygun hâle getirildiği",
                "Gece ve gündüzün nasıl yaratıldığı",
                "Yağmur ile çeşitli nimetlerin yetiştiği",
                "Nehirlerin insan yaşamına katkıda bulunduğu",
                "Gemilerin denizde yüzmesinin bir lütuf olduğu"
            ),
            correctIndex = 0
        ),
        DinPastQuestion(
            number = 18,
            year = 2025,
            topic = "Allah’ın Varlığı ve Birliği",
            stem = "Gaye ve nizam delili, Allah’ın varlığını ispatlamak için kullanılan delillerden biridir. Bu delilde, evrende bir düzenin bulunduğu ve bu düzende her varlığın belirli bir gayeye göre yaratıldığı düşüncesi merkezdedir.\n\nParçaya göre aşağıdaki ayetlerden hangisi bu delil için doğrudan örnek oluşturmaz?",
            options = listOf(
                "“(Ey inkârcılar) Şimdi, sizi yaratmak mı daha zor yoksa göğü yaratmak mı? Onu Allah yaptı. Onu yükseltip kusursuz olarak şekillendirdi.” (Naziat, 79:27-28)",
                "“Şüphesiz gece ve gündüzün art arda değişmesinde, Allah’ın göklerde ve yeryüzünde yarattığı şeylerde, Allah’a karşı gelmekten sakınan bir toplum için pek çok deliller vardır.” (Yunus, 10:6)",
                "“Güneş de kendi yörüngesinde akıp gitmektedir. Bu, mutlak güç sahibi, hakkıyla bilen Allah’ın takdiridir.” (Yasin, 36:38)",
                "“... Sen yeryüzünü boynu bükük (kupkuru) görürsün. Onun üzerine yağmuru yağdırdığımız zaman kıpırdar kabarır...” (Fussilet, 41:39)",
                "“... Şuayb ‘Ey kavmim! Allah’a kulluk edin. Ahiret gününe ümit besleyin ve yeryüzünde bozgunculuk yaparak karışıklık çıkarmayın.’ dedi.” (Ankebut, 29:36)"
            ),
            correctIndex = 4
        ),
        DinPastQuestion(
            number = 19,
            year = 2019,
            topic = "Allah’ın İsim ve Sıfatları",
            stem = "“... O gaybı da, görünen âlemi de bilendir. O, Rahman’dır, Rahîm’dir. O, kendisinden başka hiçbir ilah bulunmayan Allah’tır. O, mülkün gerçek sahibi, kutsal (her türlü eksiklikten uzak), barış ve esenliğin kaynağı, güvenlik veren, gözetip koruyan, mutlak güç sahibi, düzeltip ıslah eden ve dilediğini yaptıran ve büyüklükte eşsiz olan Allah’tır. Allah, onların ortak koştuklarından uzaktır. O, yaratan, yoktan var eden, şekil veren Allah’tır. Güzel isimler O’nundur. Göklerdeki ve yerdeki her şey O’nu tesbih eder. O, mutlak güç sahibidir, hüküm ve hikmet sahibidir.” (Haşr, 59:22-24)\n\nBu ayetlerde Allah’ın sıfatlarından hangisine değinilmemiştir?",
            options = listOf("Kudret", "İlim", "Tekvin", "Beka", "Vahdaniyet"),
            correctIndex = 3
        ),
        DinPastQuestion(
            number = 20,
            year = 2022,
            topic = "Allah’ın İsim ve Sıfatları",
            stem = "Allah’ın zatı zaman ve mekânın ötesindedir. Hiçbir varlığa benzemez ve duyu organlarıyla kavranamaz. Bu nedenle insan, O’nu ancak kendi bildirdiği sıfatlarıyla tanıyabilir. Bunların bir kısmı sadece Allah’ın zatına has olan ve başka varlıklarda bulunmayan zatî sıfatlardır.\n\nAşağıdakilerden hangisi Allah’ın zatî sıfatlarının geçtiği ayetlerden biri değildir?",
            options = listOf(
                "“De ki: O, Allah birdir. Allah sameddir. O, doğmamış ve doğrulmamıştır...” (İhlas, 112:1-3)",
                "“...O’nun benzeri hiçbir şey yoktur...” (Şura, 42:11)",
                "“...O’nun zatından başka her şey yok olacaktır...” (Kasas, 28:88)",
                "“O, ilktir, sondur, zahirdir, batındır...” (Hadid, 57:3)",
                "“...O karada ve denizde ne varsa bilir...” (Enam, 6:59)"
            ),
            correctIndex = 4
        ),
        DinPastQuestion(
            number = 21,
            year = 2021,
            topic = "İnsanın Allah ile İrtibatı",
            stem = "Dua, insanın Rabbi ile olan irtibatı anlamına gelmektedir. Allah Kur’an-ı Kerim’de “... Bana dua edin kabul edeyim ...” (Mümin, 40:60) buyurmak suretiyle bu irtibatın sürekli olarak canlı tutulmasını istemekte ve sadece kendisine dua edilmesi gerektiğini vurgulamaktadır. Adabına riayet edilerek ve gönülden yapılan dualar karşılıksız kalmayacaktır. Duanın sonucunu beklerken acele etmemek, sadece zor zamanlarda değil bir nimete ulaşıldığında da dua etmek ve yapılan duaların hayırlı işlere yönelik olmasına da dikkat etmek gerekmektedir.\n\nBu parçada dua adabına dair aşağıdakilerden hangisine değinilmemiştir?",
            options = listOf(
                "İhlas ve samimiyet ile dua etmeye",
                "Sabırla duaya devam etmeye",
                "İyi ve güzel şeyleri talep etmeye",
                "Belirli durumlarda dua etmeye",
                "Yalnızca Allah’tan istemeye"
            ),
            correctIndex = 3
        ),
        DinPastQuestion(
            number = 22,
            year = 2023,
            topic = "İnsanın Allah ile İrtibatı",
            stem = "Gazali “İnsan bir kötülük işlediğinde günahı peşin alırken tövbeyi veresiye bırakır.” der. Çoğu insan, kötü olduğuna kanaat getirmesine rağmen düşüncesiz ve aceleci bir şekilde bu davranışları işlemeye devam eder; kötülükleriyle hesaplaşmasını, iyiliğe yönelişini hep sonraya atar. İslam, tövbe kavramı ile ifade edilen bu hesaplaşmanın yapılan kötülüğün hemen akabinde gerçekleşmesine yönelik bir bilinç oluşturmaya çalışır. Bu bilinçten hareketle kişi, hatalarını anladığı anda vazgeçerek bunları telafi etmeye ve iyiliğe yönelmeye çaba sarf etmelidir. Gerçek kulluk da bunu gerektirir.\n\nBu parçada asıl anlatılmak istenen aşağıdakilerden hangisidir?",
            options = listOf(
                "İnsan bazı davranışları kötü olduğunu bildiği hâlde yapar.",
                "Kötü davranışların günahı insana hemen yüklenir.",
                "İnsan, davranışlarıyla yüzleşme sorumluluğunu ertelemeden yerine getirmelidir.",
                "İnsanın yaptığı hataları iyiliklerle örtmesi gerekir.",
                "Tövbe etmek kulluğun temel göstergelerinden biridir."
            ),
            correctIndex = 2
        ),
        DinPastQuestion(
            number = 23,
            year = 2024,
            topic = "Kur’an’dan Mesajlar: Rum Suresi 18-27",
            stem = "Kur’an-ı Kerim’de şöyle buyurulmaktadır: “Göklerde ve yerde hamd O’na mahsustur. Gündüzün sonunda ve öğle vaktine girdiğinizde Allah’ı tesbih edin. Allah, diriyi ölüden ölüyü de diriden çıkarır. Ölümünden sonra yeryüzünü diriltir. Siz de (mezarlarınızdan) işte böyle çıkarılacaksınız. Sizi topraktan yaratması, O’nun (varlığının ve kudretinin) delillerindendir. Sonra bir de gördünüz ki siz beşer olmuş (çoğalıp) yayılıyorsunuz.” (Rum, 30:18-20)\n\nBu ayetlerden hareketle aşağıdakilerin hangisine ulaşılamaz?",
            options = listOf(
                "İnsanı ölümden sonra başka bir hayat beklemektedir.",
                "Allah’ı anmak ve hatırlamak gerekmektedir.",
                "İnsanın varlık bulması Allah’ın gücünü gösterir.",
                "İnsan yaptıklarından hesaba çekilecektir.",
                "Kâinatta var olan değişimler insanın ibret alacağı olaylardır."
            ),
            correctIndex = 3
        ),
        DinPastQuestion(
            number = 24,
            year = 2019,
            topic = "Bir Genç Olarak Hz. Muhammed",
            stem = "Hz. Muhammed bir gün kendisine gelen birinin görüşme sırasında aşırı derecede heyecanlandığını görünce “Kardeşim, korkma! Ben de senin gibi annesi kurutulmuş et yiyen bir insanım.” diyerek yanına gelen o kimseyi sakinleştirmiştir.\n\nHz. Muhammed’in bu davranışı aşağıdaki ahlaki kavramlardan hangisine örnek gösterilebilir?",
            options = listOf("Yumuşak huyluluk", "Tevazu", "Fedakârlık", "Hoşgörü", "Adil olma"),
            correctIndex = 1
        ),
        DinPastQuestion(
            number = 25,
            year = 2020,
            topic = "Bir Genç Olarak Hz. Muhammed",
            stem = "Hz. Muhammed’e peygamberlik verildiğinde Mekkeli müşrikler ona hakaret ettiler, “Büyücü!” dediler, iftira attılar. Fakat hiçbir zaman onu yalancılıkla suçlamadılar. Hatta bir defasında içlerinden biri, diğerlerine “Siz akılsız mısınız? Küçüklüğünde aranızda en sevilen, en dürüst olan o idi. Şimdi daha olgun iken bunları nasıl söylersiniz?” diyerek onların bu haksızlıklarını yüzlerine vurmuştur.\n\nBu parçada Hz. Muhammed’in hangi özelliğine dikkat çekilmektedir?",
            options = listOf(
                "Akıllı ve zeki oluşuna",
                "Doğru ve güvenilir olduğuna",
                "Emanete riayet ettiğine",
                "Günah işlemekten kaçındığına",
                "Tebliğinde başarılı olduğuna"
            ),
            correctIndex = 1
        ),
        DinPastQuestion(
            number = 26,
            year = 2026,
            topic = "Bir Genç Olarak Hz. Muhammed",
            stem = "Bir gün başka bir şehirden Mekke’ye gelen tüccarın malları, şehrin ileri gelenlerinden biri tarafından satın alınmış ancak alıcı, malların bedelini ödemeye yanaşmamıştır. Tüccar çaresiz bir şekilde Mekkelilerden yardım istemiş, Mekkeliler bu yardım isteğini ciddiye almış ve ne yapılabileceği konusunda bir toplantı düzenlemişlerdir. Hz. Muhammed’in de katıldığı bu toplantıda zulme asla fırsat verilmeyeceği ve zayıf kişilerin hukukunun korunması için mücadele edileceği yönünde bir karar alınmıştır. Hz. Muhammed, yabancıların mallarına güçlü kişilerce el konulduğu, paralarının ödenmediği bir döneminde bu olumsuzlukları önlemek için “Hilfü’l-Füdul (Erdemliler Dayanışması)” adlı yardımlaşma derneğinin kurucularından biri olmuştur.\n\nBu parçada Hz. Muhammed’in hangi yönüne vurgu yapılmaktadır?",
            options = listOf(
                "Güvenilir bir kimse olduğuna",
                "Hakkı ve adaleti gözettiğine",
                "Çevresindekiler tarafından örnek alındığına",
                "Sorunları yumuşak bir dille çözdüğüne",
                "İnanç farkı gözetmeksizin herkese saygılı olduğuna"
            ),
            correctIndex = 1
        ),
        DinPastQuestion(
            number = 27,
            year = 2024,
            topic = "Hz. Muhammed ve Gençler",
            stem = "Hz. Muhammed, tebliğe başladığında kendisine daha çok gençler iman etmiştir. Anne babası müşrik olan bu gençlerin çoğuna aileleri karşı çıkmış ve onları Müslümanlıktan vazgeçirmeye çalışmışlardır. Anne babalarıyla ilişkilerini bozmak istemeyen bu gençler aileleri ile dinleri arasında kalmışlardır. Hz. Muhammed onlara anne babaya saygıyı elden bırakmamalarını ancak her durumda Allah’ı öncelemeleri gerektiğini bildirmiştir.\n\nBu parçada bahsedilen hususu en kapsamlı şekilde ifade eden ayet aşağıdakilerden hangisidir?",
            options = listOf(
                "“Eğer (anne ve baban), hakkında hiçbir bilgi sahibi olmadığın bir şeyi bana ortak koşman için seninle uğraşırlarsa, onlara itaat etme. Fakat dünyada onlarla iyi geçin...” (Lokman, 31:15)",
                "“Allah, sizi ancak, sizinle din konusunda savaşan, sizi yurtlarınızdan çıkaran ve çıkarılmanız için destek verenleri dost edinmekten men eder.” (Mümtehine, 60:9)",
                "“... Eğer onlardan biri, ya da her ikisi senin yanında ihtiyarlık çağına ulaşırsa, sakın onlara ‘öf!’ bile deme; onları azarlama; onlara tatlı ve güzel söz söyle.” (İsra, 17:23)",
                "“De ki: Gelin, Rabbinizin size haram kıldığı şeyleri okuyayım: O’na hiçbir şeyi ortak koşmayın. Anaya babaya iyi davranın...” (Enam, 6:151)",
                "“Onlara (anne ve babana) merhamet ederek tevazu kanadını indir ve de ki: ‘Rabbim! Tıpkı beni küçükken koruyup yetiştirdikleri gibi sen de onlara acı.’” (İsra, 17:24)"
            ),
            correctIndex = 0
        ),
        DinPastQuestion(
            number = 28,
            year = 2023,
            topic = "Din ve Sosyal Değişim",
            stem = "Hz. Muhammed yoksulluğun yaygın olduğu yıllarda kurban etlerinin üç günden fazla saklanmasını yasaklamış, fazlasının fakirlere verilmesini istemiştir. Refah düzeyinin arttığı yıllarda ise kurban sahiplerini bu konuda serbest bırakmıştır. Geçmişten günümüze Müslüman âlimler de toplumun değişen ihtiyaçlarını karşılayabilmek için Kur’an-ı Kerim ve Sünnet’i merkeze alarak ve toplumun yararını gözeterek çeşitli hükümler vermişlerdir.\n\nBu parçada asıl anlatılmak istenen aşağıdakilerden hangisidir?",
            options = listOf(
                "İslam’ın inançla ilgili temel kuralları zamanla değişebilir.",
                "Hüküm verebilmek için belirli yetkinliklere sahip olmak gerekir.",
                "İslam inancı insan fıtratına uygundur.",
                "Hz. Muhammed, sosyal adaleti sağlamaya çalışmıştır.",
                "İslam, toplumsal hayatın dinamik yapısını dikkate alan bir dindir."
            ),
            correctIndex = 4
        ),
        DinPastQuestion(
            number = 29,
            year = 2020,
            topic = "Din ve Sosyal Adalet",
            stem = "İslam öncesi Arap toplumunda yaygın olan asabiyet anlayışı, bir kimsenin her durumda kabilesini desteklemesi anlamına geliyordu. Öyle ki kabilesinden biri haksız bir şekilde başka kabileden birine saldırdığında dahi kişi kendi kabilesinin yanında yer almak zorundaydı. Ancak İslam; bu konuda haklının yanında olmayı merkeze almış, kişinin kabilesinden biri yanlış yaptığında diğerlerinin bu yanlışa ortak olmamalarını emretmiştir.\n\nBu parçada aşağıdakilerden hangisi vurgulanmaktadır?",
            options = listOf(
                "Toplumdaki yanlış kabullerin ortadan kaldırılması zordur.",
                "İslam, insan ilişkilerinin temeline adaleti koymuştur.",
                "Müslüman, her durumda yakınlarını desteklemelidir.",
                "İslam, toplumsal ve kültürel ögelere önem verir.",
                "İslam’a göre bireysel haklar toplumsal haklardan önce gelir."
            ),
            correctIndex = 1
        ),
        DinPastQuestion(
            number = 30,
            year = 2018,
            topic = "İslam Ahlakının Konusu ve Gayesi",
            stem = "İslam dini, insanların ahlaklı olmalarına önem verir ve bu konuda öğütlerde bulunur. Nitekim Hz. Muhammed’in “Ben güzel ahlakı tamamlamak için gönderildim.” sözü de bunu gösterir. Bu kapsamda İslam, bir olan Allah’a itaat temeline dayalı bir ahlaki ve dinî birlik sağlama vazifesini üstlenir. İnsanlar arasında bir üstünlüğün olmadığını, Allah katındaki üstünlüğün de ancak takva ile olabileceğini belirtir. Dolayısıyla İslam, yaratılmışlara karşı merhametli olmayı, güvenirliği, sevgiyi, fedakârlığı, iyi niyetli olmayı ve kötü davranışlardan uzak durmayı tavsiye eder.\n\nBu parçadan hareketle aşağıdakilerin hangisine ulaşılamaz?",
            options = listOf(
                "İslam dini, ahlaki duygu ve düşüncelerin yaşantıya dönüşmesini ister.",
                "İyi ahlaklı bir kişi kendisi dışındaki insanların durumlarını da önemser.",
                "İslam ahlakı, temel motivasyonunu Allah inancından alır.",
                "İslam dini ahlakı, kurtuluşun yegâne yolu olarak öngörür.",
                "İslamın ahlak anlayışı bütün canlıları önemseyen kuşatıcı bir niteliğe sahiptir."
            ),
            correctIndex = 3
        ),
        DinPastQuestion(
            number = 31,
            year = 2020,
            topic = "İslam Ahlakında Yerilen Bazı Davranışlar",
            stem = "Özel yaşam, kişinin sadece kendisine ve izin verdiği yakınlarına ait olan, yabancılarla paylaşmak istemediği hayat alanıdır. Özel yaşamın gizliliği, temel insan haklarındandır. Bu alanın korunmasına İslam dini de ayrı bir önem vermiş, pek çok ayet ve hadiste özel yaşamın korunmasına dair hususlar vurgulanmıştır.\n\nAşağıdakilerden hangisi bu ayet ve hadislere örnek verilemez?",
            options = listOf(
                "“Ey iman edenler! Zannın birçoğundan sakının... Birbirinizin kusurlarını ve mahremiyetini araştırmayın. Birbirinizin gıybetini yapmayın...” (Hucurat, 49:12)",
                "“Ey iman edenler! Evlerinizden başka evlere izin almadan, seslenip selam vermeden girmeyin. Eğer düşünürseniz böyle hareket etmeniz sizin için hayırlıdır...” (Nur, 24:27)",
                "“Ey iman edenler! Size bir fasık haber getirirse bilmeyerek bir topluluğa zarar verip yaptığınıza pişman olmamak için o haberin doğruluğunu araştırın.” (Hucurat, 49:6)",
                "“Kıyamet gününde insanların Allah nezdinde derecesi en kötü olanı, karı koca sırrını yayan kimsedir.” (hadis-i şerif)",
                "“Bir kimsenin evinin içine bakmak hiç kimseye helal değildir.” (hadis-i şerif)"
            ),
            correctIndex = 2
        ),
        DinPastQuestion(
            number = 32,
            year = 2021,
            topic = "Kur’an’dan Mesajlar: Hucurat Suresi 11-12",
            stem = "“Ey iman edenler! Bir topluluk bir diğerini alaya almasın. Belki onlar kendilerinden daha iyidirler. ... Birbirinizi karalamayın, birbirinizi (kötü) lakaplarla çağırmayın. İmandan sonra fasıklık ne kötü bir namdır! Kim de tövbe etmezse işte onlar zalimlerin ta kendileridir. Ey iman edenler! Zannın birçoğundan sakının. Çünkü zannın bir kısmı günahtır. Birbirinizin ayıplarını ve mahremiyetlerini araştırmayın. Birbirinizin gıybetini yapmayın. Herhangi biriniz ölü kardeşinin etini yemekten hoşlanır mı? İşte bundan tiksindiniz! Allah’a karşı gelmekten sakının. Şüphesiz Allah tövbeyi çok kabul edendir, çok merhamet edendir.” (Hucurat, 49:11-12)\n\nBu ayetlerde aşağıdaki kötü davranışların hangisinden bahsedilmemiştir?",
            options = listOf(
                "Dedikodu yapmak",
                "Küçümsemek",
                "Kusur aramak",
                "İsyan etmek",
                "Hile yapmak"
            ),
            correctIndex = 4
        ),
        DinPastQuestion(
            number = 33,
            year = 2023,
            topic = "Dinî Yorum Farklılıklarının Sebepleri",
            stem = "Aşağıdakilerden hangisinin İslam mezheplerinin ortaya çıkışında etkili olduğu söylenemez?",
            options = listOf(
                "İslam dininin Arap Yarımadası dışında da çeşitli bölgeler ve toplumlar arasında hızla yayılması",
                "Hz. Muhammed’in vefatı sebebiyle dinî konularda ortaya çıkan otorite eksikliği",
                "İlk dönemlerde Kur’an-ı Kerim nüshalarının sınırlı sayıda çoğaltılması",
                "Müslümanlar arasında ortaya çıkan çeşitli siyasi ve dinî sorunlara çözüm arama çabası",
                "İnsanların dini anlama ve açıklamalarının farklılaşması"
            ),
            correctIndex = 2
        ),
        DinPastQuestion(
            number = 34,
            year = 2026,
            topic = "Dinî Yorum Farklılıklarının Sebepleri",
            stem = "Bir öğretmen, DKAB dersinde öğrencilerinden İslam dininde yorum farklılıklarının sebeplerine dair örnekler vermelerini ister. Öğrencilerin derste verdikleri örneklerden bazıları şunlardır:\n\nÖzge: Herkes doğuştan farklı özelliklere sahiptir öğretmenim. Dolayısıyla her birey bir resme baktığında birbirinden farklı noktalara odaklanabilir ve onu öne çıkarabilir. Bu durum din için de böyle olabilir.\nSerdar: Örneğin yaşadığımız toplumdaki savaş, afet, kıtlık gibi durumlar dine bakışımızı etkileyebilir.\nAhmet: Bence kutuplarda yaşayan bir Müslüman ile çölde yaşayan Müslümanın ihtiyaçları ve uygulamaları din anlayışlarına yansıyabilir.\nMerve: Farklı dinlere, inanışlara sahip insanlarla bir arada yaşamak da birbirinden etkilenmeye ve dolayısıyla farklı bir din anlayışının benimsenmesine yol açabilir.\n\nÖğrencilerin verdiği örnekler aşağıdakilerden hangisi kapsamında değerlendirilemez?",
            options = listOf(
                "Coğrafi sebepler",
                "Kültürel sebepler",
                "Sosyal sebepler",
                "Dinî metinlerden kaynaklanan sebepler",
                "İnsanın kişiliğinden kaynaklanan sebepler"
            ),
            correctIndex = 3
        ),
        DinPastQuestion(
            number = 35,
            year = 2018,
            topic = "Varoluşun ve Hayatın Anlamı",
            stem = "“İş bitirilince Şeytan da diyecek ki: ‘Şüphesiz Allah, size gerçek olanı söz verdi. Ben de size söz verdim ama yalancı çıktım. Zaten benim sizi zorlayacak bir gücüm yoktu. Ben sadece sizi çağırdım, siz de hemen bana geliverdiniz. O hâlde beni kınamayın, kendinizi kınayın. Artık ben sizi kurtaramam, siz de beni kurtaramazsınız. Şüphesiz ben, daha önce sizin, beni Allah’a ortak koşmanızı kabul etmemiştim. Şüphesiz, zalimlere elem dolu bir azap vardır.’” (İbrahim, 14:22)\n\nBu ayette vurgulanan husus aşağıdakilerden hangisidir?",
            options = listOf(
                "Sorumluluğun bireyselliği",
                "Hak ve özgürlük dengesi",
                "İlahi cezanın gerekliliği",
                "Öz eleştirinin önemi",
                "Kötülüğün göreceliliği"
            ),
            correctIndex = 0
        ),
        DinPastQuestion(
            number = 36,
            year = 2018,
            topic = "Hz. Muhammed’in Şahsiyeti",
            stem = "• “Senden önce gönderdiğimiz bütün peygamberler de hiç şüphesiz yemek yer, çarşıda dolaşırlardı. (...)” (Furkan, 25:20)\n• “De ki: Ben size ‘Allah’ın hazineleri benim yanımdadır.’ demiyorum. Ben gaybı da bilmem. Size ‘Ben bir meleğim.’ de demiyorum. Ben sadece bana gönderilen vahye uyuyorum. (...)” (Enam, 6:50)\n\nMekkeli müşriklerin Hz. Muhammed’le ilgili hangi itirazı, bu ayetlerin inişinin temel sebebidir?",
            options = listOf(
                "Önceki peygamberlere benzer şekilde davranması",
                "Güçsüz bir kabileye mensup olması",
                "Allah tarafından zenginlik verilmemiş olması",
                "Kendileri gibi bir insan olması",
                "Yetim ve öksüz olarak yetişmesi"
            ),
            correctIndex = 3
        ),
        DinPastQuestion(
            number = 37,
            year = 2023,
            topic = "Hz. Muhammed’in Şahsiyeti",
            stem = "“Allah’ın elçisinde sizin için güzel bir örneklik vardır...” (Ahzab, 33:21) ayetinde taklit değil de örnek kelimesinin kullanılmış olması dikkat çekicidir. Çünkü örnek alan kişi, örnek aldığı kişiyi ve davranışı niçin örnek alması gerektiğini bilir. Taklit eden de çoğu kez bu davranışı neden yaptığını bilmez. Nitekim Hz. Muhammed ashabıyla kıldığı bir namaz esnasında terliklerini çıkarmış, cemaat de ona bakarak aynısını yapmıştı. Hz. Muhammed, neden böyle yaptıklarını sorduğunda sırf kendisi yaptığı için böyle davrandıklarını öğrenince “Ben terliklerimde pislik olduğunu fark ettiğim için çıkardım.” diyerek onların bu davranışını uygun bulmadığını göstermiştir.\n\nBu parçada asıl anlatılmak istenen aşağıdakilerden hangisidir?",
            options = listOf(
                "Hz. Muhammed’e uymada bilincin ön planda olması gerektiği",
                "Hz. Muhammed’i örnek almada ahlaki özelliklerin ön planda tutulduğu",
                "Hz. Muhammed’in ibadetleri uygularken çeşitli şartları yerine getirdiği",
                "Hz. Muhammed’e uymanın Kur’an-ı Kerim’e uyma anlamına geldiği",
                "Hz. Muhammed’in ahlaki özelliklerinin Kur’an-ı Kerim’e uygun olduğu"
            ),
            correctIndex = 0
        ),
        DinPastQuestion(
            number = 38,
            year = 2025,
            topic = "Hz. Muhammed’in Şahsiyeti",
            stem = "“Her kim büluğ çağına ulaşıncaya kadar iki kız çocuğunun bakımını, geçimini, terbiye ve eğitimini üstlenip gereğini yerine getirirse kıyamet gününde benimle şöyle (iki parmağını yan yana getirerek) beraber olacaktır.” hadisi hem evrensel bir öğüdü hem de bir müjdeyi içermektedir. Bu davranış günümüzde kolay gibi görülebilir. Ancak kız çocuklarının diri diri toprağa gömüldüğü, doğumu müjdelendiğinde öfkesinden yüzü simsiyah kesilen insanların bulunduğu toplumda söylenmiş olması bu hadisin önemi ve etkisini daha anlamlı hâle getirmektedir.\n\nBu parçadan Hz. Muhammed’e ait aşağıdaki özelliklerden hangisi çıkarılamaz?",
            options = listOf(
                "Yaşadığı toplumun ilerisinde bir yaklaşıma sahip olduğu",
                "Yaşadığı toplumun uygulamalarından bağımsız olarak doğru olanı öğütlediği",
                "Sözlerinin gerçek değerinin, yaşadığı toplumun şartları göz önünde bulundurularak anlaşılacağı",
                "Toplumun değer yargılarını ahlaki ilkeler çerçevesinde düzenlediği",
                "Öğütlediği davranışları bizzat uygulayarak gösterdiği"
            ),
            correctIndex = 4
        ),
        DinPastQuestion(
            number = 39,
            year = 2019,
            topic = "Hz. Muhammed’in Peygamberlik Yönü",
            stem = "Peygamberler, Allah’ın insanlara iletmek istediği mesajları bildirmek üzere görevlendirilen elçilerdir. Onların görevi Allah’tan aldıkları vahyi insanlara ileterek onları kötülük ve haksızlık gibi davranışlardan uzaklaştırmak, adalet ve eşitlik gibi güzel hasletlerin yaygınlaşmasını sağlamaktır. Bunu da önce kendileri en güzel şekilde uygulayarak insanlara rehberlik etmişlerdir.\n\nBu parçadan hareketle peygamberler hakkında aşağıdakilerin hangisine ulaşılamaz?",
            options = listOf(
                "Tebliğ yapmakla sorumludurlar.",
                "Vahyi pratiğe dökerler.",
                "Allah tarafından seçilmişlerdir.",
                "Toplumun ıslahına hizmet ederler.",
                "Hata yapmaktan korunmuşlardır."
            ),
            correctIndex = 4
        ),
        DinPastQuestion(
            number = 40,
            year = 2025,
            topic = "Dinî Meselelerin Çözümünde Temel İlke ve Yöntemler",
            stem = "Kudüs yakınlarındaki Eyle’nin teslim alınmasından sonra Hz. Ömer’in halka emanında “Rahman ve Rahim olan Allah’ın adıyla. Bu sözleşme, Müminlerin emîri ve Allah’ın kulu Ömer tarafından Eyle halkına verilen bir emandır. Onların canlarına, mallarına, kiliselerine, haçlarına, hastalarına ve bütün fertlerine verilen bir teminattır. Onların kiliseleri mesken yapılmayacak ve yıkılmayacaktır. İçindeki kutsal eşyaya dokunulmayacaktır. Kimse dinî inanışından dolayı zorlanmayacak, bu sebeple kimse zarar görmeyecektir.” güvencesi verilmiştir.\n\nHz. Ömer’in bu emanında, İslam dininin korunmasını istediği temel insan haklarından hangisi öne çıkmaktadır?",
            options = listOf(
                "Can dokunulmazlığı",
                "Mal dokunulmazlığı",
                "Aklın korunması",
                "İnanç ve ibadet hürriyeti",
                "Neslin korunması"
            ),
            correctIndex = 3
        ),
        DinPastQuestion(
            number = 41,
            year = 2021,
            topic = "Milletimizin İslam Anlayışının Oluşmasında Etkili Olan Bazı Şahsiyetler",
            stem = "Türklerin İslam’ı benimsemesinde bazı şahsiyetlerin önemli katkıları olmuştur. Bunlardan biri Osmanlı Devleti Dönemi’nde esnaf arasında saygın bir yer edinerek esnafın piri olarak şöhret bulmuştur. Onun sayesinde demircilik, marangozluk ve deri işlemeciliği gibi meslekler gelişmiştir. Kuruluşunda öncülük ettiği teşkilat aracılığıyla ilim ve bilgiyi insanların hizmetine sunmuş, yetimlerin ve yoksulların sosyal ihtiyaçlarının karşılanmasını sağlamıştır.\n\nBu parçada sözü edilen şahsiyet aşağıdakilerden hangisidir?",
            options = listOf("Hacı Bayram Veli", "Hacı Bektaş Veli", "Mevlana", "Yunus Emre", "Ahi Evran"),
            correctIndex = 4
        ),
        DinPastQuestion(
            number = 42,
            year = 2025,
            topic = "Kültürümüzde Etkin Olan Tasavvufi Yorumlar",
            stem = "Mevleviliğe ait sema töreninin çeşitli kuralları ve sembolleri vardır. Öncelikle Meydancı Dede “Buyurun Ya Hu!” der, dervişler de baş eğip selam vermek suretiyle eşikten geçer, sağ ve sol kolları bağlı şekilde şeyhi bekler. Şeyh gelir, vakit namazı kılınır, Mesnevi’den ders yapılır, Kur’an-ı Kerim kıraatinden sonra da şeyhin duasıyla ilk aşama tamamlanır. Sonrasında semazenler ellerini “Allah!” diye yere vurarak ayağa kalkar ve sağdan sola doğru dönmeye başlar. Kolların açık, sağ elin dua edercesine göklere, sol elin ise yere dönük olması Allah’tan alınan manevi ihsanın ve güzelliğin insanlara ulaştırılmasını temsil eder.\n\nBu parçadan hareketle sema töreni hakkında aşağıdakilerin hangisine ulaşılamaz?",
            options = listOf(
                "Allah’a yakınlaşma vasıtası olduğuna",
                "Hareketlerin bir amaç ve anlam doğrultusunda yapıldığına",
                "Tören süresinin insan ömrünü temsil ettiğine",
                "Semazenin duruş şeklinin Allah-insan iletişiminin göstergesi olduğuna",
                "Farklı ibadetlerin bir arada eda edildiği bir tören olduğuna"
            ),
            correctIndex = 2
        )
    )
}
