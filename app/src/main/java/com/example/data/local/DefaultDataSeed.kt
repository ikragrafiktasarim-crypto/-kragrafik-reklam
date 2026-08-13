package com.example.data.local

import com.example.data.model.*

object DefaultDataSeed {

    val categories = listOf(
        ServiceCategory("cat_1", "Açık Hava Reklamcılığı", "Bina giydirme, billboard, raket pano ve açık hava mecraları", iconName = "ic_outdoor", sortOrder = 1),
        ServiceCategory("cat_2", "Tabela", "Işıklı, ışıksız, pleksi, kutu harf ve totemi tabelalar", iconName = "ic_signboard", sortOrder = 2),
        ServiceCategory("cat_3", "Folyo / Cam Giydirme", "One way vision, delikli folyo, kumlu folyo ve araç giydirme", iconName = "ic_window", sortOrder = 3),
        ServiceCategory("cat_4", "Branda / Vinil Baskı", "Avrupa branda, mesh, sahne arkası ve pankart baskıları", iconName = "ic_banner", sortOrder = 4),
        ServiceCategory("cat_5", "Kartvizit", "Mat/parlak selefonlu, laklı, tual ve şeffaf kartvizitler", iconName = "ic_card", sortOrder = 5),
        ServiceCategory("cat_6", "Broşür / El İlanı", "Tek kırım, cepli, kırımlı broşür ve tanıtım föyleri", iconName = "ic_flyer", sortOrder = 6),
        ServiceCategory("cat_7", "Afiş", "A3, A2, 50x70, 70x100 ebatlarında kaliteli afiş baskıları", iconName = "ic_poster", sortOrder = 7),
        ServiceCategory("cat_8", "Katalog", "Tel dikiş, Amerikan cilt ve sert kapak kurumsal kataloglar", iconName = "ic_catalog", sortOrder = 8),
        ServiceCategory("cat_9", "Fiş / Fatura / İrsaliye", "Otocopy kağıtlı resmi evraklar, irsaliye ve makbuzlar", iconName = "ic_invoice", sortOrder = 9),
        ServiceCategory("cat_10", "Defter", "Sipariş bloknot, küp bloknot, spiralli ve tarihli defterler", iconName = "ic_notebook", sortOrder = 10),
        ServiceCategory("cat_11", "Promosyon Ürünleri", "Kalem, çakmak, anahtarlık, oto kokusu, takvim, kupa", iconName = "ic_promo", sortOrder = 11),
        ServiceCategory("cat_12", "Diğer Matbaa Hizmetleri", "Cepli dosya, etiket, cepli klasör ve özel baskılı kutular", iconName = "ic_print", sortOrder = 12)
    )

    val services = listOf(
        // Tabela Services
        ServiceItem("srv_tabela_kutu", "cat_2", "Işıklı Pleksi Kutu Harf Tabela", "Yüksek kaliteli LED aydınlatmalı, dayanıklı pleksi kutu harf imalatı."),
        ServiceItem("srv_tabela_kompozit", "cat_2", "Kompozit Oyma Tabela", "Şık ve modern alüminyum kompozit üzeri oymalı aydınlatmalı tabela."),
        ServiceItem("srv_tabela_totem", "cat_2", "Totem Tabela", "Yol kenarları ve büyük tesisler için yüksek konstrüksiyonlu totem tabela."),

        // Branda Services
        ServiceItem("srv_branda_avrupa", "cat_4", "440gr Avrupa Branda Baskı", "Güneşe ve yağmura dayanıklı net dijital baskılı vinil branda."),
        ServiceItem("srv_branda_mesh", "cat_4", "Delikli Mesh Branda Baskı", "Rüzgar geçiren binalar ve iskeleler için gözenekli mesh vinil."),

        // Folyo Services
        ServiceItem("srv_folyo_oneway", "cat_3", "One Way Vision (Delikli Cam Folyosu)", "Dışarıdan resmi gösteren, içeriden dışarısının görünmesini sağlayan cam kaplaması."),
        ServiceItem("srv_folyo_kumlu", "cat_3", "Kumlu / Buzlu Cam Folyosu", "Ofis bölme camları için şık gizlilik sağlayan dekoratif folyo."),

        // Kartvizit Services
        ServiceItem("srv_kartvizit_standart", "cat_5", "350gr Mat Selefonlu Kartvizit", "Çift yön baskılı, koruyucu mat selefon kaplamalı kurumsal kartvizit."),
        ServiceItem("srv_kartvizit_kabartma", "cat_5", "Lokal / Kabartma Laklı Kartvizit", "Logosu kabartmalı ve parlayan özel tasarım prestij kartvizit."),

        // Broşür Services
        ServiceItem("srv_brosur_a4", "cat_6", "A4 Kırımlı Broşür", "170gr kuşe kağıda basılan Z kırım veya A kırım tanıtım broşürleri."),

        // Afiş Services
        ServiceItem("srv_afis_5070", "cat_7", "50x70 cm Kuşe Afiş", "Etkinlik, konser ve kampanya duyuruları için yüksek çözünürlüklü afiş."),

        // Promosyon Services
        ServiceItem("srv_promo_kalem", "cat_11", "Baskılı Metal / Plastik Kalem", "Firma logolu lazer kazımalı veya tampon baskılı promosyon kalemler.")
    )

    val serviceFields = listOf(
        // Fields for Işıklı Pleksi Kutu Harf Tabela
        ServiceField("fld_tabela_en", "srv_tabela_kutu", "Tabela Eni", FieldType.NUMBER, unit = "cm", isRequired = true, sortOrder = 1, helpText = "Santimetre cinsinden genişlik yazınız"),
        ServiceField("fld_tabela_boy", "srv_tabela_kutu", "Tabela Boyu / Yüksekliği", FieldType.NUMBER, unit = "cm", isRequired = true, sortOrder = 2, helpText = "Santimetre cinsinden yükseklik yazınız"),
        ServiceField("fld_tabela_malzeme", "srv_tabela_kutu", "Harf Yan Bant Malzemesi", FieldType.SELECT, optionsJson = "[\"Alüminyum Yan Bant\", \"Paslanmaz Krom\", \"Gold Aynalı Krom\", \"Pleksi Yanak\"]", sortOrder = 3),
        ServiceField("fld_tabela_isik", "srv_tabela_kutu", "Aydınlatma Tipi", FieldType.SELECT, optionsJson = "[\"Modül LED (Samsung Chip)\", \"RGB Renk Değiştiren LED\", \"İçten Direk Aydınlatma\"]", sortOrder = 4),
        ServiceField("fld_tabela_kasa", "srv_tabela_kutu", "Zemin Kasa Tipi", FieldType.SELECT, optionsJson = "[\"Siyah Kompozit Panel Kasa\", \"Ahşap Desen Kompozit\", \"Alüminyum Izgara Kasa\", \"Zeminsiz (Direk Duvara)\"]", sortOrder = 5),
        ServiceField("fld_tabela_montaj", "srv_tabela_kutu", "Montaj Durumu", FieldType.SELECT, optionsJson = "[\"Montaj İkra Reklam Tarafından Yapılsın (Samsun ve Çevre İller)\", \"Montaj Hariç (Atölyeden Teslim)\"]", sortOrder = 6),

        // Fields for Avrupa Branda
        ServiceField("fld_branda_en", "srv_branda_avrupa", "En (Genişlik)", FieldType.NUMBER, unit = "cm", isRequired = true, sortOrder = 1),
        ServiceField("fld_branda_boy", "srv_branda_avrupa", "Boy (Yükseklik)", FieldType.NUMBER, unit = "cm", isRequired = true, sortOrder = 2),
        ServiceField("fld_branda_adet", "srv_branda_avrupa", "Baskı Adedi", FieldType.NUMBER, unit = "adet", isRequired = true, sortOrder = 3),
        ServiceField("fld_branda_kusgozu", "srv_branda_avrupa", "Dikiş ve Kuşgözü İşçiliği", FieldType.SELECT, optionsJson = "[\"4 Kenar Kaynak + Kuşgözü (Halka) Çakımı\", \"Sadece Üst ve Alt Kuşgözü\", \"Kolon Dikimli Ağır Hizmet\", \"Dikişsiz Düz Kesim\"]", sortOrder = 4),

        // Fields for Kartvizit Standart
        ServiceField("fld_kv_olcu", "srv_kartvizit_standart", "Kartvizit Ölçüsü", FieldType.SELECT, optionsJson = "[\"8.5 x 5.4 cm (Standart)\", \"8.0 x 5.0 cm\", \"8.5 x 5.0 cm\"]", sortOrder = 1),
        ServiceField("fld_kv_kagit", "srv_kartvizit_standart", "Kağıt Türü ve Gramajı", FieldType.SELECT, optionsJson = "[\"350gr Mat Kuşe Kağıt\", \"300gr Tual Doku Desenli\", \"350gr Kraft Doğal Kağıt\"]", sortOrder = 2),
        ServiceField("fld_kv_yon", "srv_kartvizit_standart", "Baskı Yönü", FieldType.SELECT, optionsJson = "[\"Çift Yön Renkli Baskı\", \"Tek Yön Renkli Baskı\"]", sortOrder = 3),
        ServiceField("fld_kv_selefon", "srv_kartvizit_standart", "Selefon Kaplama", FieldType.SELECT, optionsJson = "[\"Çift Yön Mat Selefon\", \"Çift Yön Parlak Selefon\"]", sortOrder = 4),
        ServiceField("fld_kv_kose", "srv_kartvizit_standart", "Köşe Kesimi", FieldType.SELECT, optionsJson = "[\"Düz Köşe (Standart)\", \"Oval Köşe Kesim\"]", sortOrder = 5),
        ServiceField("fld_kv_adet", "srv_kartvizit_standart", "Sipariş Adedi", FieldType.SELECT, optionsJson = "[\"1.000 Adet\", \"2.000 Adet\", \"5.000 Adet\", \"10.000 Adet\"]", sortOrder = 6),

        // Fields for One Way Vision Cam Folyosu
        ServiceField("fld_owv_en", "srv_folyo_oneway", "Cam Eni", FieldType.NUMBER, unit = "cm", isRequired = true, sortOrder = 1),
        ServiceField("fld_owv_boy", "srv_folyo_oneway", "Cam Boyu", FieldType.NUMBER, unit = "cm", isRequired = true, sortOrder = 2),
        ServiceField("fld_owv_montaj", "srv_folyo_oneway", "Uygulama / Montaj", FieldType.SELECT, optionsJson = "[\"Montaj Dahil (Yerinde Uygulama)\", \"Sadece Baskı Teslim\"]", sortOrder = 3)
    )

    // Demo Sample Order
    val demoOrder = Order(
        id = "ord_demo_01",
        orderCode = "IKR-2026-0001",
        userId = "usr_demo",
        customerName = "Ahmet Yılmaz",
        customerPhone = "0532 111 22 33",
        customerEmail = "ahmet@ozeltasarim.com",
        companyName = "Yılmaz Mimarlık A.Ş.",
        address = "Canik Mahallesi Atatürk Cad. No:45 Samsun",
        status = OrderStatus.IN_PRODUCTION,
        customerNotes = "Cephe tabelasında LED modüller Samsung marka tercih edilmektedir. Tasarım dosyası ektedir.",
        adminNotes = "Tasarım müşteri tarafından onaylandı. CNC kesim tamamlandı, atölyede montaj aşamasında.",
        totalPrice = 14500.0,
        estimatedDeliveryDate = "18 Ağustos 2026",
        paymentStatus = "Ödendi",
        createdAt = System.currentTimeMillis() - (3600 * 1000 * 48)
    )

    val demoOrderItem = OrderItem(
        id = "itm_demo_01",
        orderId = "ord_demo_01",
        serviceId = "srv_tabela_kutu",
        serviceName = "Işıklı Pleksi Kutu Harf Tabela",
        categoryName = "Tabela",
        quantity = 1,
        dimensionsText = "En: 350 cm, Boy: 90 cm",
        configurationsJson = "{\"Harf Yan Bant Malzemesi\":\"Gold Aynalı Krom\",\"Aydınlatma Tipi\":\"Modül LED (Samsung Chip)\",\"Zemin Kasa Tipi\":\"Siyah Kompozit Panel Kasa\",\"Montaj Durumu\":\"Montaj İkra Reklam Tarafından Yapılsın\"}",
        itemNotes = "Işıklı tabela ön yüzey altın rengi krom yanaklı."
    )

    val demoOrderFiles = listOf(
        OrderFile("file_demo_1", "ord_demo_01", "ikra_tabela_vektor_v2.pdf", fileType = "pdf", fileSizeText = "4.8 MB"),
        OrderFile("file_demo_2", "ord_demo_01", "cephe_foto_olculler.jpg", fileType = "jpg", fileSizeText = "2.1 MB")
    )

    val demoStatusHistory = listOf(
        OrderStatusHistory("h1", "ord_demo_01", OrderStatus.RECEIVED, "Sipariş sistemimize ulaştı.", changedBy = "Sistem", createdAt = System.currentTimeMillis() - (3600 * 1000 * 48)),
        OrderStatusHistory("h2", "ord_demo_01", OrderStatus.QUOTING, "Teklif detayları inceleniyor ve fiyatlandırılıyor.", changedBy = "İKRA Admin", createdAt = System.currentTimeMillis() - (3600 * 1000 * 36)),
        OrderStatusHistory("h3", "ord_demo_01", OrderStatus.PENDING_APPROVAL, "Teklif 14.500 TL olarak müşteriye iletildi, onay bekleniyor.", changedBy = "İKRA Admin", createdAt = System.currentTimeMillis() - (3600 * 1000 * 28)),
        OrderStatusHistory("h4", "ord_demo_01", OrderStatus.DESIGNING, "Müşteri onayı alındı. 3D Dijital maket hazırlanıyor.", changedBy = "İKRA Admin", createdAt = System.currentTimeMillis() - (3600 * 1000 * 20)),
        OrderStatusHistory("h5", "ord_demo_01", OrderStatus.IN_PRODUCTION, "Pleksi kesimleri tamamlandı, LED montajı atölyede devam ediyor.", changedBy = "İKRA Admin", createdAt = System.currentTimeMillis() - (3600 * 1000 * 8))
    )
}
