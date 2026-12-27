# Görev 1 — Communication teknik sorular ve cevaplar

## Aynı soruyu ikinci kez göndermek neden 409?

QuestionService.createQuestion her yazımda checkSimilarQuestions çağırır. 0,4 eşiğini aşan eşleşme varsa onay=false ile yazım durur. Ayrı endpoint sonuçları gösterir. Kasıtlı yeni soru için onay=true seçilir.

## Strategy’nin bağlandığı yer neresi?

QuestionSimilarityStrategy constructor üzerinden QuestionService’e gelir. TextSimilarityStrategy sadece iki metnin puanını üretir. Servis eşiği, sıralamayı ve en fazla beş sonucu belirler.

## Normal ve anonim sorunun JSON farkı nedir?

QuestionService.toResponse, anonim kayıtta userId değerini null seçer. QuestionResponse üzerindeki JsonInclude bu alanı göndermez. SQL’de yazar FK’si tutulur ve takma ad trigger ile eklenir.

## Grup ve ders kimliği neden ayrı?

grup_id iletişim yüzeyini, acilan_ders_id dönem ve şubeyi gösterir. AcademicAccess.course eşlemeyi SQL tablosundan çözer. Grup ID’si aynı sayıya denk gelse de sözleşme ayrıdır.

## Yayın planına kim bakıyor?

AnnouncementService okuma sırasında publishAt filtresi uygular. publishScheduledAnnouncements ise vadesi gelen satırları kilitleyip AnnouncementReady olayı üretir. Resource bildirimi aynı transaction’a katılır.

## Çift duyuru bildirimi nasıl önlenir?

SQL hazır satırı FOR UPDATE SKIP LOCKED ile alır ve bildirim_gonderildi true yapar. Teslim yazısı başarısızsa aynı transaction’da işaret geri alınır.

## Facade ve Controller neden ayrı?

HTTP kodları ve gövde doğrulaması Controller’da kalır. CommunicationFacade birden fazla alt servis için ortak yazma yüzeyidir. Service tasarım kalıplarını ve iş kurallarını yürütür.

## Bir soru birden fazla resmi cevap alınca rapor ne yapar?

Her cevap ayrı cevap satırıdır. vw_ders_soru_ozeti, fn_soru_net_oy ile net oyu ayrı hesaplar ve cevapları ayrı COUNT eder. Bir oy iki cevap nedeniyle iki kez sayılmaz.

[Java kaynak izleri](Sinif_ve_Metotlar.md) · [SQL ve gösterim](Veritabani_Dokumantasyonu.md)
