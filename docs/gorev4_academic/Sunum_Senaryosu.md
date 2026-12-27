# 4 — Akademik altyapı | Canlı anlatım

Sunumda önce ilgili Postman isteğini çalıştır, sonra aşağıdaki akışı kaynak kodunda aynı sırayla aç. Başarılı sonuç kadar belirtilen hata koşullarını da göster.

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

[Postman istekleri](Postman_Canli_Sunum_Rehberi.md)
