# Görev 2 — Resource teknik sorular ve cevaplar

## Proxy nerede ve neyi koruyor?

DocumentService, DocumentAccess bekler. @Primary AnswerKeyProxy önce zaman koşulunu denetler, ardından @Qualifier ile gelen RealDocumentAccess’e delege eder. HTTP katmanı ayrıca ders üyeliğini ve onayı kontrol eder.

## Yüklemede iki multipart alanı neden var?

metadata JSON’u başlığı ve şubeyi taşır, file binary içeriği taşır. DocumentController bunları @RequestPart ile ayrı bağlar. Upload tamamlanınca dokuman ve dokuman_versiyon oluşur.

## Dosya yazılıp transaction geri alınırsa ne olur?

DocumentService yüklemeden sonra TransactionSynchronization bağlar. ROLLED_BACK anında yeni dosya temizlenir. İndirme günlüğü yalnızca gerçek erişim başarılı olduktan sonra yazılır.

## Neden sadece dosya uzantısına güvenilmiyor?

FileStorageService boyutun yanında PDF, PNG, JPEG, UTF-8 veya OOXML paketine uygun içerik kontrolü yapar. Diske kullanıcı adı yerine UUID tabanlı adla yazar.

## Observer ve Adapter farkı nedir?

AnnouncementEventListener bir olaya tepki verir. NotificationSender uygulamaları farklı notifikasyon kanallarının imzalarını ortak hale getirir. Observer hangi olayın işlendiğini, Adapter sağlayıcı arayüzünün nasıl birleştirildiğini çözer.

## WebSocket’te başkasının bildirimini dinleyebilir miyim?

WebSocketConfig CONNECT oturumunu doğrular ve yalnız /user/queue/notifications hedefini kabul eder. Broker Principal kullanıcı adıyla kişisel hedefi eşler. Outbound kanal oturumun hâlâ geçerli olduğunu kontrol eder.

## Kullanıcı offline ise bildirim kaybolur mu?

InAppNotificationSender bildirimi PostgreSQL’e kaydeder. STOMP teslimi anlık bağlantı içindir. Kullanıcı yeniden oturum açınca HTTP bildirim listesi kalıcı satırı gösterir.

## SMTP ve FCM sunumda neden alıcıya gitmiyor?

Bu dağıtımda adaptörler mevcut fakat ilgili kanallar etkin değil. Yerel gösterimde InAppNotificationSender gerçek kayıt ve WebSocket davranışını sağlar.

## Academic teslimi neden yeniden denenebilir?

akademik_bildirim_olayi satırı ders işleminde kalıcı olur. AcademicNotificationRelay.retry işaretsiz satırları alır. İşaret ve kişisel bildirim aynı teslim işlemindedir, hata ikisini birlikte geri alır.

[Java kaynak izleri](Sinif_ve_Metotlar.md) · [SQL ve gösterim](Veritabani_Dokumantasyonu.md)
