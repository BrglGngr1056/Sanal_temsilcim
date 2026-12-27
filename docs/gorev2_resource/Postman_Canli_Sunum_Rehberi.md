# Görev 2 — Resource Postman canlı sunumu

Yerel örnek SQL yüklendikten sonra [Postman kullanım rehberindeki](../../postman/Postman_Kullanim_Rehberi.md) ortamı seçin. URL’lerde `{{...}}` Postman değişkenidir. Örnek cevaplarda kimlikler ve saatler temsilidir. Hata örneklerinde sunucunun ekleyebileceği zaman damgası gibi alanlar atlanabilir. `{{baseUrl}}` varsayılanı `http://localhost:8080`.

## Hazırlık

### Admin girişi

- **Amaç** Admin girişi.
- **İstek** `POST http://localhost:8080/api/auth/login`. Postman karşılığı `{{baseUrl}}/api/auth/login`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "eposta": "{{adminEmail}}",
  "parola": "{{demoPassword}}"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "accessToken": "<oturuma özgü JWT>",
  "tokenType": "Bearer",
  "expiresAt": "2026-12-13T12:02:00Z",
  "kullanici": {
    "kullanici_id": 1,
    "roller": [
      "ADMIN"
    ]
  }
}
```
- **Olumsuz deneme** Parolayı geçersiz bir değerle değiştir. HTTP 401.

```json
{
  "error": "Giriş bilgileri geçersiz veya hesap pasif."
}
```
- **Java** `AccountController.login` → AccountService.login → AcademicUserRepository.findByEposta, BCrypt, JwtService.issue.
- **SQL ve kayıt etkisi** giris_gecmisi ve kullanici_oturum. Mevcut profil ve roller okunur.
- **Sonraki adım için** `adminToken` ← `accessToken`, `adminId` ← `kullanici.kullanici_id`.

### Akademisyen girişi

- **Amaç** Akademisyen girişi.
- **İstek** `POST http://localhost:8080/api/auth/login`. Postman karşılığı `{{baseUrl}}/api/auth/login`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "eposta": "{{teacherEmail}}",
  "parola": "{{demoPassword}}"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "accessToken": "<oturuma özgü JWT>",
  "tokenType": "Bearer",
  "expiresAt": "2026-12-13T12:02:00Z",
  "kullanici": {
    "kullanici_id": 2,
    "roller": [
      "AKADEMISYEN"
    ]
  }
}
```
- **Olumsuz deneme** Parolayı geçersiz bir değerle değiştir. HTTP 401.

```json
{
  "error": "Giriş bilgileri geçersiz veya hesap pasif."
}
```
- **Java** `AccountController.login` → AccountService.login → AcademicUserRepository.findByEposta, BCrypt, JwtService.issue.
- **SQL ve kayıt etkisi** giris_gecmisi ve kullanici_oturum. Mevcut profil ve roller okunur.
- **Sonraki adım için** `teacherToken` ← `accessToken`, `akademisyenId` ← `kullanici.kullanici_id`.

### Öğrenci girişi

- **Amaç** Öğrenci girişi.
- **İstek** `POST http://localhost:8080/api/auth/login`. Postman karşılığı `{{baseUrl}}/api/auth/login`.
- **Rol ve yetki** No Auth. JWT eklemeyin.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "eposta": "{{studentEmail}}",
  "parola": "{{demoPassword}}"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "accessToken": "<oturuma özgü JWT>",
  "tokenType": "Bearer",
  "expiresAt": "2026-12-13T12:02:00Z",
  "kullanici": {
    "kullanici_id": 4,
    "roller": [
      "OGRENCI"
    ]
  }
}
```
- **Olumsuz deneme** Parolayı geçersiz bir değerle değiştir. HTTP 401.

```json
{
  "error": "Giriş bilgileri geçersiz veya hesap pasif."
}
```
- **Java** `AccountController.login` → AccountService.login → AcademicUserRepository.findByEposta, BCrypt, JwtService.issue.
- **SQL ve kayıt etkisi** giris_gecmisi ve kullanici_oturum. Mevcut profil ve roller okunur.
- **Sonraki adım için** `studentToken` ← `accessToken`, `ogrenciId` ← `kullanici.kullanici_id`.

### Öğrencinin ders ve grup kimliğini al

- **Amaç** Öğrencinin ders ve grup kimliğini al.
- **İstek** `GET http://localhost:8080/api/academic/me/offerings`. Postman karşılığı `{{baseUrl}}/api/academic/me/offerings`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "acilan_ders_id": 1,
    "ders_id": 1,
    "donem_id": 1,
    "akademisyen_id": 2,
    "sube_kodu": "01",
    "kontenjan": 30,
    "sinif_id": 1,
    "aktif_mi": true,
    "grup_id": 1,
    "ders_kodu": "YZM305",
    "ders_adi": "Yazılım Tasarımı ve Mimarisi"
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/academic/me/offerings"
}
```
- **Java** `CourseController.myCourses` → CatalogRepository.rows; JWT kimliği ve ders/grup eşlemesi.
- **SQL ve kayıt etkisi** fn_aktif_ders_kaydi, acilan_ders, ders ve ders_grubu. Salt okuma.
- **Sonraki adım için** `acilanDersId` ← `0.acilan_ders_id`, `grupId` ← `0.grup_id`, `seedDonemId` ← `0.donem_id`.

## Görev işlemleri

### Doküman yükle

- **Amaç** Doküman yükle.
- **İstek** `POST http://localhost:8080/api/documents`. Postman karşılığı `{{baseUrl}}/api/documents`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`. `Content-Type` sınırını Postman üretir.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** form-data. `metadata` Text türünde ve kendi Content-Type değeri `application/json`. `file` File türünde ve yerel örnek TXT seçilir.

```json
{
  "acilanDersId": {{acilanDersId}},
  "baslik": "Hafta 1 sunum notu",
  "documentType": "NORMAL"
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "id": 18,
  "acilanDersId": 1,
  "yukleyenId": 2,
  "kategoriId": 1,
  "baslik": "Hafta 1 sunum notu",
  "aciklama": null,
  "onayDurumu": "BEKLIYOR",
  "yuklenmeTarihi": "2026-12-13T12:00:00Z",
  "documentType": "NORMAL",
  "planlananYayinZamani": null,
  "yayinlandiMi": true,
  "originalFileName": "not.txt",
  "checksum": "<SHA-256>"
}
```
- **Olumsuz deneme** Desteklenmeyen bir uzantıyla dosya yükle (Resource hata zarfında status ve timestamp de bulunur). HTTP 400.

```json
{
  "error": "Dosya içeriği desteklenen uzantıyla eşleşmiyor."
}
```
- **Java** `DocumentController.upload` → DocumentService.uploadDocument → FileStorageService.store → DocumentRepository.saveAndFlush.
- **SQL ve kayıt etkisi** dokuman ve dokuman_versiyon INSERT. Kategori ada göre bulunur.
- **Sonraki adım için** `dokumanId` ← `id`.

### Dokümanı onayla

- **Amaç** Dokümanı onayla.
- **İstek** `PATCH http://localhost:8080/api/documents/{{dokumanId}}/approval?status=ONAYLANDI`. Postman karşılığı `{{baseUrl}}/api/documents/{{dokumanId}}/approval?status=ONAYLANDI`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `dokumanId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** `status=ONAYLANDI`.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "id": 18,
  "acilanDersId": 1,
  "yukleyenId": 2,
  "kategoriId": 1,
  "baslik": "Hafta 1 sunum notu",
  "aciklama": null,
  "onayDurumu": "ONAYLANDI",
  "yuklenmeTarihi": "2026-12-13T12:00:00Z",
  "documentType": "NORMAL",
  "planlananYayinZamani": null,
  "yayinlandiMi": true,
  "originalFileName": "not.txt",
  "checksum": "<SHA-256>"
}
```
- **Olumsuz deneme** Öğrenci JWT’siyle onay isteği gönder. HTTP 403.

```json
{
  "error": "Bu işlem için yetkiniz yok."
}
```
- **Java** `DocumentController.updateApproval` → DocumentService.approveDocument → DocumentRepository.save. Ders yetkisi.
- **SQL ve kayıt etkisi** dokuman.onay_durumu UPDATE.

### Ders belgelerini listele

- **Amaç** Ders belgelerini listele.
- **İstek** `GET http://localhost:8080/api/documents/course-offerings/{{acilanDersId}}`. Postman karşılığı `{{baseUrl}}/api/documents/course-offerings/{{acilanDersId}}`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `acilanDersId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "id": 18,
    "acilanDersId": 1,
    "yukleyenId": 2,
    "kategoriId": 1,
    "baslik": "Hafta 1 sunum notu",
    "aciklama": null,
    "onayDurumu": "ONAYLANDI",
    "yuklenmeTarihi": "2026-12-13T12:00:00Z",
    "documentType": "NORMAL",
    "planlananYayinZamani": null,
    "yayinlandiMi": true,
    "originalFileName": "not.txt",
    "checksum": "<SHA-256>"
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/documents/course-offerings/{{acilanDersId}}"
}
```
- **Java** `DocumentController.listByCourseOffering` → DocumentService.listByCourseOffering → DocumentRepository.findByAcilanDersId. Available filtresi.
- **SQL ve kayıt etkisi** dokuman salt okuma. Öğrencide ONAYLANDI ve yayın koşulları.

### Onaylı dosyayı indir

- **Amaç** Onaylı dosyayı indir.
- **İstek** `GET http://localhost:8080/api/documents/{{dokumanId}}/download`. Postman karşılığı `{{baseUrl}}/api/documents/{{dokumanId}}/download`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/octet-stream`.
- **Path değişkenleri** `dokumanId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. application/octet-stream · dosya.
- **Olumsuz deneme** Onaylanmamış veya yayın zamanı gelmemiş cevap anahtarını iste. HTTP 404.

```json
{
  "error": "Kayıt bulunamadı."
}
```
- **Java** `DocumentController.download` → readable → DocumentService.downloadDocument → AnswerKeyProxy → RealDocumentAccess → FileStorageService.
- **SQL ve kayıt etkisi** dokuman okunur, dokuman_indirme_log INSERT.

### Planlı cevap anahtarı yükle

- **Amaç** Planlı cevap anahtarı yükle.
- **İstek** `POST http://localhost:8080/api/documents`. Postman karşılığı `{{baseUrl}}/api/documents`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`. `Content-Type` sınırını Postman üretir.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** form-data. `metadata` Text türünde ve kendi Content-Type değeri `application/json`. `file` File türünde ve yerel örnek TXT seçilir.

```json
{
  "acilanDersId": {{acilanDersId}},
  "baslik": "Canlı sınav anahtarı",
  "documentType": "ANSWER_KEY",
  "planlananYayinZamani": "{{publicationUtc}}"
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "id": 19,
  "acilanDersId": 1,
  "yukleyenId": 2,
  "kategoriId": 3,
  "baslik": "Canlı sınav anahtarı",
  "aciklama": null,
  "onayDurumu": "BEKLIYOR",
  "yuklenmeTarihi": "2026-12-13T12:00:00Z",
  "documentType": "ANSWER_KEY",
  "planlananYayinZamani": "2026-12-13T12:02:00Z",
  "yayinlandiMi": false,
  "originalFileName": "not.txt",
  "checksum": "<SHA-256>"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/documents"
}
```
- **Java** `DocumentController.upload` → DocumentService.uploadDocument ve publishScheduledAnswerKeys. İndirmede Proxy.
- **SQL ve kayıt etkisi** dokuman ve dokuman_versiyon INSERT. yayınlanma bayrağı başlangıçta false.
- **Sonraki adım için** `cevapAnahtariId` ← `id`.

### Cevap anahtarını onayla

- **Amaç** Cevap anahtarını onayla.
- **İstek** `PATCH http://localhost:8080/api/documents/{{cevapAnahtariId}}/approval?status=ONAYLANDI`. Postman karşılığı `{{baseUrl}}/api/documents/{{cevapAnahtariId}}/approval?status=ONAYLANDI`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `cevapAnahtariId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** `status=ONAYLANDI`.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "id": 19,
  "acilanDersId": 1,
  "yukleyenId": 2,
  "kategoriId": 3,
  "baslik": "Canlı sınav anahtarı",
  "aciklama": null,
  "onayDurumu": "ONAYLANDI",
  "yuklenmeTarihi": "2026-12-13T12:00:00Z",
  "documentType": "ANSWER_KEY",
  "planlananYayinZamani": "2026-12-13T12:02:00Z",
  "yayinlandiMi": false,
  "originalFileName": "not.txt",
  "checksum": "<SHA-256>"
}
```
- **Olumsuz deneme** Öğrenci JWT’siyle onay isteği gönder. HTTP 403.

```json
{
  "error": "Bu işlem için yetkiniz yok."
}
```
- **Java** `DocumentController.updateApproval` → DocumentService.approveDocument → DocumentRepository.save. Ders yetkisi.
- **SQL ve kayıt etkisi** dokuman.onay_durumu UPDATE.

### Vade öncesi indirme reddi

- **Amaç** Vade öncesi indirme reddi.
- **İstek** `GET http://localhost:8080/api/documents/{{cevapAnahtariId}}/download`. Postman karşılığı `{{baseUrl}}/api/documents/{{cevapAnahtariId}}/download`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `cevapAnahtariId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 404. Aşağıdaki değerler örnektir.

```json
{
  "error": "Kayıt bulunamadı."
}
```
- **Olumsuz deneme** Bu istek olumsuz senaryo olarak ayarlanmıştır. HTTP 404.

```json
{
  "error": "Kayıt bulunamadı."
}
```
- **Java** `DocumentController.download` → readable. Mevcut içerik için ayrıca AnswerKeyProxy erişim sınırı.
- **SQL ve kayıt etkisi** Vade öncesinde indirme günlüğü yazılmaz.
- **Sunum notu** Planlanan UTC zamanından önce gönder.

### Vade sonrası cevap anahtarını indir

- **Amaç** Vade sonrası cevap anahtarını indir.
- **İstek** `GET http://localhost:8080/api/documents/{{cevapAnahtariId}}/download`. Postman karşılığı `{{baseUrl}}/api/documents/{{cevapAnahtariId}}/download`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/octet-stream`.
- **Path değişkenleri** `cevapAnahtariId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. application/octet-stream · dosya.
- **Olumsuz deneme** Onaylanmamış veya yayın zamanı gelmemiş cevap anahtarını iste. HTTP 404.

```json
{
  "error": "Kayıt bulunamadı."
}
```
- **Java** `DocumentController.download` → readable → DocumentService.downloadDocument → AnswerKeyProxy → RealDocumentAccess → FileStorageService.
- **SQL ve kayıt etkisi** dokuman okunur, dokuman_indirme_log INSERT.

### Duyuru üreterek bildirim gönder

- **Amaç** Duyuru üreterek bildirim gönder.
- **İstek** `POST http://localhost:8080/api/notifications/announcements`. Postman karşılığı `{{baseUrl}}/api/notifications/announcements`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "acilanDersId": {{acilanDersId}},
  "duyuruTipi": "Genel",
  "baslik": "Resource canlı bildirim",
  "icerik": "Kişisel kuyruk örneği."
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "duyuruId": 31,
  "acilanDersId": 1,
  "olusturanId": 2,
  "duyuruTipi": "Genel",
  "baslik": "Resource canlı bildirim",
  "icerik": "Kişisel kuyruk örneği.",
  "olusturmaTarihi": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/notifications/announcements"
}
```
- **Java** `NotificationController.publishAnnouncement` → NotificationService.publishAnnouncement → ortak AnnouncementService → planlı yayın → AnnouncementEventListener → NotificationSender.
- **SQL ve kayıt etkisi** ders_duyuru INSERT. Zamanlayıcıdan sonra bildirim INSERT.
- **Sonraki adım için** `resourceDuyuruId` ← `duyuruId`.
- **Sunum notu** Önce kişisel STOMP kuyruğuna abone ol. Listede örnek kayıt yoksa zamanlayıcı döngüsünden sonra yeniden sorgula.

### Bildirimleri listele

- **Amaç** Bildirimleri listele.
- **İstek** `GET http://localhost:8080/api/notifications?unreadOnly=true`. Postman karşılığı `{{baseUrl}}/api/notifications?unreadOnly=true`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** `unreadOnly=true`.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "bildirimId": 24,
    "aliciKullaniciId": 4,
    "bildirimTipi": "DERS_DUYURU",
    "referansTipi": "DERS_DUYURU",
    "referansId": 31,
    "mesaj": "[Genel] Sunum duyurusu: Sunum örnekleri hazır.",
    "okunduMu": false,
    "olusturmaTarihi": "2026-12-13T12:00:00Z"
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/notifications"
}
```
- **Java** `NotificationController.getUserNotifications` → NotificationService.getUserNotifications → NotificationRepository.
- **SQL ve kayıt etkisi** bildirim, JWT alıcı kimliğine ve okunma durumuna göre filtrelenir.
- **Sonraki adım için** `bildirimId` ← `0.bildirimId`.

### Okunmamışların sayısını getir

- **Amaç** Okunmamışların sayısını getir.
- **İstek** `GET http://localhost:8080/api/notifications/unread-count`. Postman karşılığı `{{baseUrl}}/api/notifications/unread-count`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "unreadCount": 1
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/notifications/unread-count"
}
```
- **Java** `NotificationController.getUnreadCount` → NotificationService.getUnreadCount → NotificationRepository.countByAliciKullaniciIdAndOkunduMiFalse.
- **SQL ve kayıt etkisi** bildirim COUNT. Kayıt değişmez.

### Bildirimi okundu yap

- **Amaç** Bildirimi okundu yap.
- **İstek** `PATCH http://localhost:8080/api/notifications/{{bildirimId}}/read`. Postman karşılığı `{{baseUrl}}/api/notifications/{{bildirimId}}/read`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `bildirimId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 204. Boş gövde.
- **Olumsuz deneme** Başka bir öğrenci JWT’siyle aynı bildirimi değiştir. HTTP 403.

```json
{
  "error": "Bu işlem için yetkiniz yok."
}
```
- **Java** `NotificationController.markAsRead` → NotificationService.markAsRead → NotificationRepository.findById/save.
- **SQL ve kayıt etkisi** bildirim.okundu_mu true. Başka alıcının kaydı 403.

### Bildirim tercihini değiştir

- **Amaç** Bildirim tercihini değiştir.
- **İstek** `PUT http://localhost:8080/api/notifications/preferences`. Postman karşılığı `{{baseUrl}}/api/notifications/preferences`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "bildirimTipi": "Genel",
  "pushAktif": false,
  "epostaAktif": false
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "tercihId": 1,
  "kullaniciId": 4,
  "bildirimTipi": "Genel",
  "pushAktif": false,
  "epostaAktif": false
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/notifications/preferences"
}
```
- **Java** `NotificationController.updatePreferences` → NotificationService.updatePreferences → NotificationPreferenceRepository.findByKullaniciIdAndBildirimTipi/save.
- **SQL ve kayıt etkisi** bildirim_tercih INSERT veya UPDATE. Uygulama içi kanal açık kalır.

### Bildirim tercihlerini listele

- **Amaç** Bildirim tercihlerini listele.
- **İstek** `GET http://localhost:8080/api/notifications/preferences`. Postman karşılığı `{{baseUrl}}/api/notifications/preferences`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "tercihId": 1,
    "kullaniciId": 4,
    "bildirimTipi": "Genel",
    "pushAktif": false,
    "epostaAktif": false
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/notifications/preferences"
}
```
- **Java** `NotificationController.getPreferences` → NotificationService.getPreferences → NotificationPreferenceRepository.findByKullaniciId.
- **SQL ve kayıt etkisi** bildirim_tercih salt okuma.
