# 2 — Kaynak ve bildirim | Canlı anlatım

Sunumda önce ilgili Postman isteğini çalıştır, sonra aşağıdaki akışı kaynak kodunda aynı sırayla aç. Başarılı sonuç kadar belirtilen hata koşullarını da göster.

## Belge yükleme
`POST /api/documents` isteği JSON metadata ve dosya olmak üzere iki multipart parçası taşır.

1. `DocumentController.upload` metadata'yı `DocumentUploadRequest` olarak alır, `AcademicAccess.requireManage` ile ders yönetme yetkisini denetler; dosya ve yükleyen kimliğini `DocumentService.uploadDocument` metoduna verir.
2. Service `FileStorageService.store` ile dosyayı diske yazar. Bu sınıf uzantı, içerik imzası ve güvenli depolama yoluyla ilgilenir. Dosya için SHA-256 özeti hesaplanır.
3. `DocumentService` bir `Document` nesnesi oluşturur. `DocumentRepository.saveAndFlush` belge kaydını ve kimliğini hazırlar. JDBC üzerinden sürüm bilgisi eklenir. Veritabanında dosyanın kendisi değil, dosyayla ilgili metadata ve depolama bilgisi tutulur.
4. Controller `DocumentResponse` döndürür. Belge başlangıçta onay bekler. `PATCH /api/documents/{documentId}/approval` → `DocumentController.updateApproval` → `DocumentService.approveDocument` onay durumunu değiştirir.

## Öğrenci cevap anahtarını indirmek istediğinde
`GET /api/documents/{documentId}/download` → `DocumentController.download` → `DocumentService.downloadDocument` → `AnswerKeyProxy.accessDocument` → `RealDocumentAccess.accessDocument` → `FileStorageService.readAllBytes`.

Controller önce ders üyeliğini ve belge görünürlüğünü kontrol eder. Service, `DocumentAccess` arayüzünü çağırır. Spring `@Primary` nedeniyle gerçek okuyucu yerine `AnswerKeyProxy` seçilir. Proxy belgeyi repository'den bulur. Yükleyen dışındaki kullanıcılar cevap anahtarını ancak onaylandıktan ve yayın koşulu sağlandıktan sonra indirebilir. Controller ve Proxy aynı canDownload metodunu kullanır. İzin verilirse `RealDocumentAccess` dosyayı okur. Service indirme kaydını oluşturur; Controller dosya içeriğini HTTP cevabına ekler. Böylece Proxy, erişim denetimini gerçek dosya okuma işleminden ayırır.

## Duyuru nasıl bildirime dönüşüyor?
Görev 1'deki `AnnouncementService.publishScheduledAnnouncements`, `AnnouncementReady` yayınlar. `AnnouncementEventListener.announce` bu olayı dinler, `AcademicAccess.recipients` ile alıcıları bulur ve `handleAnnouncementPublished` metoduna geçirir. Bu metot her alıcı için `NotificationPreferenceRepository` ile tercihleri okur. Ardından `NotificationSender` uygulamalarının `supportsChannel` ve `send` metotlarını çağırır.

`InAppNotificationSender` bildirimi veritabanına kaydeder ve commit sonrasında `SimpMessagingTemplate` ile kullanıcının `/user/queue/notifications` adresine mesaj gönderir. `NotificationController` bildirim listesi ve okundu işlemlerini `NotificationService` üzerinden yürütür. `markAsRead` bildirimin sahibini kontrol eder; `markAllAsRead` ilgili kullanıcının okunmamış kayıtlarını günceller.

Görev 4'te ders oturumu değişince `CourseEvent` yayınlanır. `AcademicNotificationRelay.academic` bunu commit sonrasında alır. `deliver` bekleyen olayın alıcılarını ve bildirimlerini işler; `retry` teslim edilemeyen olayları yeniden ele alır.

## Tasarım kalıpları ve sınıflar
- Proxy: `DocumentAccess` ortak arayüz, `AnswerKeyProxy` kontrol eden sınıf, `RealDocumentAccess` dosyayı gerçekten okuyan sınıf.
- Observer: duyuru ve ders olaylarını yayımlayan servisler, `AnnouncementEventListener` ve `AcademicNotificationRelay` dinleyicilerinden ayrı çalışır.
- Adapter: `EmailNotificationAdapter` ve `PushNotificationAdapter`, SMTP ve FCM gateway'lerini `NotificationSender` sözleşmesine uyarlar. Dış kanallar için yapılandırma gerekir; yerel sunumda uygulama içi kanal kullanılır.
- `WebSocketConfig` STOMP bağlantısını ve kişisel bildirim kanalını yapılandırır. `NotificationRepository` bildirimleri, `NotificationPreferenceRepository` tercihleri saklar.

[Postman istekleri](Postman_Canli_Sunum_Rehberi.md)
