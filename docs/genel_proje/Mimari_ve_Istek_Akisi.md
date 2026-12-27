# Sanal Temsilcim — uçtan uca teknik anlatım

# 4 — Akademik altyapı

## Kullanıcı kayıt olurken
`POST /api/auth/register` → `AccountController.register` → `AccountService.create`. Controller `UserInput` nesnesini alır ve rolü `OGRENCI` olarak belirler. Service e-posta ve sicil bilgilerini hazırlar, `BCryptPasswordEncoder` ile parolayı hash'ler ve `AcademicUserRepository.saveAndFlush` ile kullanıcı kimliğini oluşturur. `createProfile` uygun `ProfileCreator` uygulamasını seçerek role özel profili yazar; rol ve denetim kayıtları aynı işlemde tamamlanır. Öğrenci yönetici tarafından etkinleştirilmeden giriş yapamaz.

## Giriş ve sonraki HTTP istekleri
`POST /api/auth/login` → `AccountController.login` → `AccountService.login` → `JwtService.issue`. Service kullanıcıyı bulur, BCrypt ile parolayı karşılaştırır, giriş geçmişini ve sunucu oturumunu kaydeder. JWT kullanıcı kimliği ve oturum kimliği taşır. İstemci sonraki isteklerde `Authorization: Bearer TOKEN` gönderir. `SecurityConfig.apiSecurity` içindeki filtre `JwtService.authenticate` çağırır. Geçerli token ve aktif oturum doğrulanınca kimlik SecurityContext'e konur. Diğer modüllerde `AcademicAccess.userId`, `requireRead`, `requireStudent` ve `requireManage` bu kimliği kullanarak ders erişimini kontrol eder. Çıkışta `AccountService.logout` sunucu oturumunu iptal eder.

## Akademik katalog ve ders şubesi
Fakülte oluşturma örneği: `POST /api/academic/faculties` → `CatalogController.createFaculty` → `CatalogService.createFaculty` → `CatalogRepository`. Service yönetici yetkisini denetler; repository parametreli SQL ile fakülte kaydını ekler. Bölüm, derslik, ders, dönem ve akademik sınıf için benzer controller/service/repository ayrımı vardır.

`POST /api/academic/offerings` → `CourseController.open` → `CourseService.open`. Service aktif dönem ve akademisyen bilgisini denetler; `CatalogRepository` ile açılan ders kaydını ekler. SQL trigger ders grubunu oluşturur. Burada ders kataloğundaki ders, açılan şube ve ders grubu ayrı kimliklerdir. İletişim modülü grup kimliğini `AcademicAccess.course` ile şube kimliğine çevirir.

## Öğrencinin derse kaydı
`PUT /api/academic/offerings/{ders}/students/{ogrenci}` → `CourseController` → `CourseService.enrollment`. Service yönetim yetkisini kontrol eder ve `sp_ogrenci_ders_kaydi` prosedürünü çağırır. Prosedür kontenjan ve mevcut kayıt kurallarını uygular. Bundan sonra diğer modüller kullanıcının dersle ilişkisini bu kayıtlardan öğrenebilir.

## Ders programı ve oturum değişikliği
`CourseController.schedule` veya `updateSchedule` → `CourseService.schedule` → `CourseTimePolicy`: haftalık ders saatlerinin çakışması denetlenir ve program kaydedilir. Tarihli ders için `CourseController.createSession` → `CourseService.createSession` çalışır.

`PATCH /api/academic/offerings/{ders}/sessions/{id}` → `CourseController.changeSession` → `CourseService.changeSession`. Service yeni durum, zaman, gerekçe ve gerekli çakışma kontrollerini uygular. Oturum güncellenir, SQL trigger geçmişi yazar. `CourseService.publish` bildirim olayını kaydeder ve `CourseEvent` yayınlar. Görev 2'deki `AcademicNotificationRelay` olayı commit sonrasında alarak öğrencilerin bildirimlerini üretir.

## Diğer sınıfların görevi
- `AccountService`: kullanıcı, profil, rol, parola ve oturum işlemlerinin ortak giriş noktasıdır (Facade yaklaşımı).
- `ProfileCreator`: `profileWriter()` üzerinden StudentProfileWriter veya InstructorProfileWriter oluşturur (Factory Method); `AccountService` role uygun profil davranışını seçer (Strategy yaklaşımı).
- `JwtService`: token üretme ve doğrulama servisi. Spring varsayılan singleton kapsamındadır; klasik static Singleton uygulaması değildir.
- `AcademicAccess`: ortak yetkilendirme ve ders üyeliği sorguları; diğer üç modül bu sınıftan yararlanır.
- `CatalogRepository`: JdbcTemplate ile katalog ve ders sorgularını çalıştırır. `CourseTimePolicy`: program/oturum çakışmalarını denetler. `ReportController`: rapor sorgularını HTTP üzerinden sunar.
- `CourseEvent` ve Resource dinleyicisi: Observer ilişkisi; ders değişikliğini bildirim üretiminden ayırır.


# 1 — İletişim

## Öğrenci soru gönderdiğinde
**İstek:** `POST /api/v1/questions?onay=false`. JSON içindeki `groupId`, `title`, `content` ve `anonymous` alanları `CreateQuestionRequest` nesnesine dönüştürülür.

1. `QuestionController.createQuestion(request, onay)` isteği karşılar. Soru kaydetmez; `CommunicationFacade.createQuestion` metodunu çağırır.
2. Facade aynı parametreleri `QuestionService.createQuestion` metoduna geçirir. Facade burada yalnızca giriş kapısıdır.
3. Service, `AcademicAccess.course(groupId)` ile grup kimliğini açılan ders kimliğine dönüştürür. `requireStudent(ders)` oturum sahibinin bu dersin öğrencisi olduğunu kontrol eder.
4. Service kendi `checkSimilarQuestions` metodunu çağırır. `QuestionRepository.findByGroupId(ders)` eski soruları getirir. Her eski sorunun başlığı ve içeriği `QuestionSimilarityStrategy.calculateSimilarity` metoduna gönderilir.
5. `TextSimilarityStrategy` metinleri küçük harfe çevirir, noktalama işaretlerini ayırır ve benzersiz kelime kümeleri oluşturur. Ortak kelime sayısını birleşim kümesinin büyüklüğüne böler. Örneğin “java sınav tarihi” ve “java sınav saati” için 2/4 = 0,5. Service 0,4 ve üzerindeki sonuçları sıralar, en fazla beşini seçer.
6. Benzer soru varsa ve `onay=false` ise kayıt yapılmaz, HTTP 409 döner. Kullanıcı yine de göndermek isterse `onay=true` kullanır.
7. Service `Question` nesnesini oluşturur. `groupId` alanına iç sistemdeki ders kimliğini, `userId` alanına JWT ile belirlenen kullanıcıyı yazar. `QuestionRepository.save(question)` veritabanına kaydeder. `toResponse` sonucu DTO'ya çevirir; anonimse kullanıcı kimliği dışarı verilmez. Controller HTTP 201 döndürür.

## Akademisyen cevap verdiğinde
`POST /api/v1/questions/{id}/answers` → `QuestionController.answerQuestion` → `CommunicationFacade.answerQuestion` → `QuestionService.answerQuestion`. Service önce `findQuestion` ile soruyu bulur, `AcademicAccess.requireManage` ile yetkiyi denetler. `QuestionAnswer` nesnesine soru kimliği, oturum sahibinin kimliği ve cevap metni yazılır. `QuestionAnswerRepository.save` cevabı kaydeder. Sonuç `QuestionAnswerResponse` olarak geri döner.

## Duyuru gönderildiğinde
`POST /api/v1/announcements` → `AnnouncementController.create` → `CommunicationFacade.publishAnnouncement` → `AnnouncementService.createAnnouncement` → `createForCourse`. Duyuru ilgili ders ve yayın zamanı ile kaydedilir. `publishScheduledAnnouncements` zamanı gelen kayıtları bulur ve `AnnouncementReady` olayı yayınlar. Buradan itibaren görev 2 devreye girer: `AnnouncementEventListener.announce` alıcıları bulur ve bildirim göndericilerini çalıştırır.

## Sınıfların birbirinden farkı
- `QuestionController` HTTP ile ilgilenir; `QuestionService` soru kurallarını uygular; `QuestionRepository` veriyi getirir ve yazar.
- `QuestionAnswerRepository` cevapları soru kimliğiyle bulur. `Question` ve `QuestionAnswer` veritabanı kayıtlarını temsil eder; request/response DTO'ları ise API verisini taşır.
- `AnnouncementController`, `AnnouncementService`, `AnnouncementRepository` duyurular için aynı sorumluluk ayrımını sağlar.
- `CommunicationFacade`: Facade kalıbı; soru ve duyuru yazma işlemlerini tek girişte toplar. Okumalar doğrudan ilgili service'e gidebilir.
- `QuestionSimilarityStrategy`: algoritmanın sözleşmesi; `TextSimilarityStrategy`: Jaccard hesabını yapan gerçek uygulama. Strategy sayesinde hesaplama yöntemi soru kayıt akışından ayrıdır.


# 2 — Kaynak ve bildirim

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


# 3 — Etkileşim

## Anket oluşturma ve oy verme
`POST /api/v1/polls` → `PollController.create` → `PollService.createPoll`. Service seçenekleri ve ders yetkisini doğrular, anket ve seçenek nesnelerini oluşturur ve repository üzerinden kaydeder.

`POST /api/v1/polls/{id}/votes` isteğinde seçeneğin kimliği gönderilir. `PollController.vote` ders üyeliğini kontrol eder, `VoteRequest` nesnesini oturumdaki gerçek kullanıcı kimliğiyle yeniden oluşturur. `PollService.vote` anket satırını `lockPoll` üzerinden kilitler ve `VoteContext` oluşturur. Bu nesne `PollEligibilityChain.verify` metoduna gider.

Zincirin çalışma sırası:
1. `PollOpenHandler`: anket oy vermeye açık mı?
2. `ActiveStudentHandler`: kullanıcı derse aktif kayıtlı mı?
3. `OptionBelongsToPollHandler`: seçenek gerçekten bu ankete mi ait?
4. `DuplicateVoteHandler`: kullanıcı daha önce oy vermiş mi?

Bir koşul başarısızsa işlem durur. Hepsi başarılıysa `PollVoteRepository.saveAndFlush` oy kaydını oluşturur. Veritabanındaki benzersizlik kısıtı da ikinci oyu engeller. `PollService.getResults` oy sayıları ve yüzdeleri hesaplar; `closePoll` anketi kapatır.

Chain of Responsibility burada her kontrolün ayrı sınıfta bulunmasını sağlar. `PollEligibilityChain` zinciri kurar, `VoteContext` gerekli verileri taşır, handler sınıfları bir sonraki kontrole geçişi yönetir.


## Dört modülde 11 farklı tasarım kalıbı

| Modül | Kalıplar |
| --- | --- |
| İletişim | Strategy, Facade |
| Kaynak | Proxy, Observer, Adapter |
| Etkileşim | Chain of Responsibility, Template Method, State, Builder |
| Akademik | Factory Method, Strategy, Observer, Singleton (Spring kapsamında) |

Strategy ve Observer ikişer modülde kullanılıyor. Her birini bir kez sayıyoruz.
Spring aynı uygulama bağlamında aynı bean tanımı için tek bir `JwtService` örneği oluşturur.
Bu sayımda Spring'in yönettiği Singleton da yer alıyor.

### Anket oylamasında iki kalıp nasıl birlikte çalışıyor?

**Chain of Responsibility** kontrollerin hangi sırayla yapılacağını belirler.
`PollEligibilityChain` kontrol sınıflarını birbirine bağlar.

**Template Method** her kontrolün izleyeceği adımları belirler.
`AbstractPollEligibilityHandler` içindeki `final handle()` önce `check()` metodunu çağırır.
Kontrol başarılıysa sıradaki halkaya geçer. Kontrol hata fırlatırsa işlem orada durur.
Örneğin `PollOpenHandler` anketin açık olup olmadığını, `DuplicateVoteHandler` ise
öğrencinin daha önce oy kullanıp kullanmadığını denetler. İki sınıf da yalnızca
kendi kontrolünü yazar. Sonraki halkaya geçiş kodunu üst sınıftan alır.


## Öğrenci talebi ve durum değişikliği
`POST /api/v1/requests` → `StudentRequestController.create` → `StudentRequestService.create`. Service `AcademicLookup` ile dersin varlığını ve öğrenci kaydını kontrol eder. `StudentRequest` başlangıçta `SUBMITTED` durumundadır. `StudentRequestRepository.save` talebi, `RequestStatusHistoryRepository.save` ilk geçmiş kaydını yazar.

`PATCH /api/v1/requests/{id}/status` → `StudentRequestController.updateStatus` → `StudentRequestService.updateStatus` → `StudentRequest.changeStatus` → `RequestState.of`. Service talebi kilitler ve inceleyen kullanıcının yetkisini kontrol eder. `RequestState.of` mevcut duruma uygun `SubmittedState`, `InReviewState` veya `ResolvedState` nesnesini seçer. Geçerli ilerleme `SUBMITTED → IN_REVIEW → RESOLVED` şeklindedir. Doğrudan ilk durumdan son duruma geçilemez. Başarılı değişiklik eski ve yeni durumla geçmiş tablosuna eklenir. `getAllowedTransitions` mevcut state'in izin verdiği durumları, `getHistory` geçmişi döndürür.

State kalıbının amacı her durumun geçiş kurallarını kendisinin belirlemesidir; service durum kurallarını tekrar yazmaz.

## Proje takımı oluşturma
`POST /api/v1/teams` → `ProjectTeamController.create` → `ProjectTeamService.createTeam`. Service ders kontenjanını `AcademicLookup.findCourseQuota` ile öğrenir ve aynı adlı takım olup olmadığını repository ile kontrol eder. Kontenjan ve ilk üyeler verilmemişse `TeamDirector.buildStandardTeam`, aksi halde `buildCustomTeam` çalışır.

Director, `StandardTeamBuilder` üzerinde `course`, `name`, `leader`, `quota`, `courseQuota` ve gerekirse `addMember` adımlarını çalıştırır. `build` ile `ProjectTeam` üretilir. Service lider ve üyelerin aktif öğrenci olup olmadığını ve başka takımla çakışmayı kontrol eder. `ProjectTeamRepository.save` takımı kaydeder.

Sonradan üye ekleme `ProjectTeamController.addMember` → `ProjectTeamService.addMember` yolunu izler. Service takımı kilitler, tekrarlı üyeliği, kontenjanı ve öğrenci uygunluğunu denetler. Bu işlem Builder ile yeni takım oluşturmaz. `TeamMemberRepository` üyelik kayıtlarıyla ilgilenir.

Builder kalıbında `TeamBuilder` adımları tanımlar, `StandardTeamBuilder` nesneyi oluşturur, `TeamDirector` adımların sırasını belirler. `ProjectTeam` üretilen nesnedir.
