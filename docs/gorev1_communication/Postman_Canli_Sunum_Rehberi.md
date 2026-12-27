# Görev 1 — Communication Postman canlı sunumu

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

### Normal soru oluştur

- **Amaç** Normal soru oluştur.
- **İstek** `POST http://localhost:8080/api/v1/questions?onay=false`. Postman karşılığı `{{baseUrl}}/api/v1/questions?onay=false`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** `onay=false`.
- **Body** raw JSON.

```json
{
  "groupId": {{grupId}},
  "title": "{{questionTitle}}",
  "content": "Spring container başına kaç JwtService örneği yönetilir?",
  "anonymous": false
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "id": 21,
  "groupId": 1,
  "title": "Singleton kapsamı",
  "content": "Spring container başına kaç JwtService örneği yönetilir?",
  "anonymous": false,
  "createdAt": "2026-12-13T12:00:00Z",
  "userId": 4
}
```
- **Olumsuz deneme** Aynı metni onay=false ile yeniden gönder. HTTP 409.

```json
{
  "error": "Benzer sorular bulundu. Önce benzerlik sonuçlarını inceleyin."
}
```
- **Java** `QuestionController.createQuestion` → CommunicationFacade → QuestionService.createQuestion → QuestionRepository.save; Strategy benzerliği.
- **SQL ve kayıt etkisi** soru INSERT. Trg_soru_anonim_takma_ad.
- **Sonraki adım için** `soruId` ← `id`.

### Benzer soru kontrolü

- **Amaç** Benzer soru kontrolü.
- **İstek** `POST http://localhost:8080/api/v1/questions/similarity-check`. Postman karşılığı `{{baseUrl}}/api/v1/questions/similarity-check`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "groupId": {{grupId}},
  "content": "{{questionTitle}} Spring container başına kaç JwtService örneği yönetilir?"
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "id": 21,
    "groupId": 1,
    "title": "Singleton kapsamı",
    "content": "Spring container başına kaç JwtService örneği yönetilir?",
    "anonymous": false,
    "createdAt": "2026-12-13T12:00:00Z",
    "userId": 4
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/questions/similarity-check"
}
```
- **Java** `QuestionController.checkSimilar` → QuestionService.checkSimilarQuestions → QuestionRepository.findByGroupId → TextSimilarityStrategy.
- **SQL ve kayıt etkisi** soru ve ders_grubu okunur; SQL fonksiyonu yerine Java Jaccard.

### Benzer soru onayı reddi

- **Amaç** Benzer soru onayı reddi.
- **İstek** `POST http://localhost:8080/api/v1/questions?onay=false`. Postman karşılığı `{{baseUrl}}/api/v1/questions?onay=false`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** `onay=false`.
- **Body** raw JSON.

```json
{
  "groupId": {{grupId}},
  "title": "{{questionTitle}}",
  "content": "Spring container başına kaç JwtService örneği yönetilir?",
  "anonymous": false
}
```
- **Beklenen sonuç** HTTP 409. Aşağıdaki değerler örnektir.

```json
{
  "error": "Benzer sorular bulundu. Önce benzerlik sonuçlarını inceleyin."
}
```
- **Olumsuz deneme** Bu istek olumsuz senaryo olarak ayarlanmıştır. HTTP 409.

```json
{
  "error": "Benzer sorular bulundu. Önce benzerlik sonuçlarını inceleyin."
}
```
- **Java** `QuestionController.createQuestion` → CommunicationFacade → QuestionService.createQuestion → Strategy.
- **SQL ve kayıt etkisi** Benzerlik eşiği sağlanır; INSERT yapılmaz.

### Anonim soru oluştur

- **Amaç** Anonim soru oluştur.
- **İstek** `POST http://localhost:8080/api/v1/questions?onay=true`. Postman karşılığı `{{baseUrl}}/api/v1/questions?onay=true`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** `onay=true`.
- **Body** raw JSON.

```json
{
  "groupId": {{grupId}},
  "title": "Transaksiyon geri alma",
  "content": "PostgreSQL geri alma ne zaman gerçekleşir?",
  "anonymous": true
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "id": 22,
  "groupId": 1,
  "title": "Transaksiyon geri alma",
  "content": "PostgreSQL geri alma ne zaman gerçekleşir?",
  "anonymous": true,
  "createdAt": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/questions"
}
```
- **Java** `QuestionController.createQuestion` → CommunicationFacade → QuestionService.createQuestion ve toResponse.
- **SQL ve kayıt etkisi** soru INSERT. Anonim takma ad trigger ile yazılır, API userId alanını atlar.
- **Sonraki adım için** `anonimSoruId` ← `id`.

### Grup sorularını listele

- **Amaç** Grup sorularını listele.
- **İstek** `GET http://localhost:8080/api/v1/groups/{{grupId}}/questions`. Postman karşılığı `{{baseUrl}}/api/v1/groups/{{grupId}}/questions`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `grupId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "id": 22,
    "groupId": 1,
    "title": "Transaksiyon geri alma",
    "content": "PostgreSQL geri alma ne zaman gerçekleşir?",
    "anonymous": true,
    "createdAt": "2026-12-13T12:00:00Z"
  },
  {
    "id": 21,
    "groupId": 1,
    "title": "Singleton kapsamı",
    "content": "Spring container başına kaç JwtService örneği yönetilir?",
    "anonymous": false,
    "createdAt": "2026-12-13T12:00:00Z",
    "userId": 4
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/groups/{{grupId}}/questions"
}
```
- **Java** `QuestionController.getQuestionsByGroup` → QuestionService.getQuestionsByGroup → QuestionRepository.findByGroupIdOrderByCreatedAtDesc.
- **SQL ve kayıt etkisi** fn_aktif_ders_kaydi. Soru ve ders_grubu salt okunur.

### Soruya resmî yanıt yaz

- **Amaç** Soruya resmî yanıt yaz.
- **İstek** `POST http://localhost:8080/api/v1/questions/{{soruId}}/answers`. Postman karşılığı `{{baseUrl}}/api/v1/questions/{{soruId}}/answers`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `soruId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "content": "Spring IoC kapsamı başına bir ortak bean."
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "id": 51,
  "questionId": 21,
  "content": "Spring IoC kapsamı başına bir ortak bean.",
  "createdAt": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Ders öğrencisinin JWT’siyle cevapla. HTTP 403.

```json
{
  "error": "Bu işlem için yetkiniz yok."
}
```
- **Java** `QuestionController.answerQuestion` → CommunicationFacade → QuestionService.answerQuestion → QuestionAnswerRepository.save.
- **SQL ve kayıt etkisi** cevap INSERT. Trg_cevap_soru_durumu soruyu CEVAPLANDI yapar.

### Soru ve yanıt ayrıntısı

- **Amaç** Soru ve yanıt ayrıntısı.
- **İstek** `GET http://localhost:8080/api/v1/questions/{{soruId}}`. Postman karşılığı `{{baseUrl}}/api/v1/questions/{{soruId}}`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `soruId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "question": {
    "id": 21,
    "groupId": 1,
    "title": "Singleton kapsamı",
    "content": "Spring container başına kaç JwtService örneği yönetilir?",
    "anonymous": false,
    "createdAt": "2026-12-13T12:00:00Z",
    "userId": 4
  },
  "answers": [
    {
      "id": 51,
      "questionId": 21,
      "content": "Spring IoC kapsamı başına bir ortak bean.",
      "createdAt": "2026-12-13T12:00:00Z"
    }
  ]
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/questions/{{soruId}}"
}
```
- **Java** `QuestionController.getQuestionById` → QuestionService.getQuestionById → QuestionRepository.findById / QuestionAnswerRepository.findByQuestionId.
- **SQL ve kayıt etkisi** Soru ve yanıt satırları okunur.

### Duyuru oluştur

- **Amaç** Duyuru oluştur.
- **İstek** `POST http://localhost:8080/api/v1/announcements`. Postman karşılığı `{{baseUrl}}/api/v1/announcements`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "groupId": {{grupId}},
  "title": "Sunum duyurusu",
  "content": "Sunum örnekleri hazır."
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "id": 31,
  "groupId": 1,
  "title": "Sunum duyurusu",
  "content": "Sunum örnekleri hazır.",
  "publishAt": "2026-12-13T12:00:00Z",
  "createdAt": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Öğrenci JWT’siyle POST gönder. HTTP 403.

```json
{
  "error": "Bu işlem için yetkiniz yok."
}
```
- **Java** `AnnouncementController.create` → CommunicationFacade.publishAnnouncement → AnnouncementService.createAnnouncement/createForCourse → AnnouncementRepository.saveAndFlush.
- **SQL ve kayıt etkisi** ders_duyuru INSERT. Zamanı gelince zamanlayıcı alır.
- **Sonraki adım için** `duyuruId` ← `id`.

### Zamanlanmış duyuru oluştur

- **Amaç** Zamanlanmış duyuru oluştur.
- **İstek** `POST http://localhost:8080/api/v1/announcements`. Postman karşılığı `{{baseUrl}}/api/v1/announcements`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** Yok.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "groupId": {{grupId}},
  "title": "Planlı sunum hatırlatması",
  "content": "Sunum örnekleri hazır.",
  "publishAt": "{{publicationUtc}}"
}
```
- **Beklenen sonuç** HTTP 201. Aşağıdaki değerler örnektir.

```json
{
  "id": 32,
  "groupId": 1,
  "title": "Planlı sunum hatırlatması",
  "content": "Sunum örnekleri hazır.",
  "publishAt": "2026-12-13T12:02:00Z",
  "createdAt": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/announcements"
}
```
- **Java** `AnnouncementController.create` → CommunicationFacade → AnnouncementService. PublishScheduledAnnouncements → AnnouncementReady → AnnouncementEventListener.
- **SQL ve kayıt etkisi** ders_duyuru INSERT. Vadesi gelince bildirim_gonderildi ve bildirim satırları aynı işlemde.
- **Sonraki adım için** `planliDuyuruId` ← `id`.

### Öğrenci duyurularını listele

- **Amaç** Öğrenci duyurularını listele.
- **İstek** `GET http://localhost:8080/api/v1/groups/{{grupId}}/announcements`. Postman karşılığı `{{baseUrl}}/api/v1/groups/{{grupId}}/announcements`.
- **Rol ve yetki** Derse kayıtlı demo öğrenci, `Authorization: Bearer {{studentToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `grupId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
[
  {
    "id": 31,
    "groupId": 1,
    "title": "Sunum duyurusu",
    "content": "Sunum örnekleri hazır.",
    "publishAt": "2026-12-13T12:00:00Z",
    "createdAt": "2026-12-13T12:00:00Z"
  }
]
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/groups/{{grupId}}/announcements"
}
```
- **Java** `AnnouncementController.listByGroup` → AnnouncementService.getAnnouncementsByGroup → listForCourse → AnnouncementRepository yayın zamanı filtresi.
- **SQL ve kayıt etkisi** Vadesi gelmemiş duyuru öğrenciye dönmez.
- **Sunum notu** Vade öncesinde planlı başlık yoktur. Süre dolduğunda gönderimi tekrarla.

### Duyuru güncelle

- **Amaç** Duyuru güncelle.
- **İstek** `PUT http://localhost:8080/api/v1/announcements/{{duyuruId}}`. Postman karşılığı `{{baseUrl}}/api/v1/announcements/{{duyuruId}}`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`, `Content-Type: application/json`.
- **Path değişkenleri** `duyuruId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** raw JSON.

```json
{
  "title": "Güncellenen sunum duyurusu",
  "content": "İkinci örnek eklendi."
}
```
- **Beklenen sonuç** HTTP 200. Aşağıdaki değerler örnektir.

```json
{
  "id": 31,
  "groupId": 1,
  "title": "Güncellenen sunum duyurusu",
  "content": "İkinci örnek eklendi.",
  "publishAt": "2026-12-13T12:00:00Z",
  "createdAt": "2026-12-13T12:00:00Z"
}
```
- **Olumsuz deneme** Authorization türünü geçici olarak No Auth yap. HTTP 401.

```json
{
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/v1/announcements/{{duyuruId}}"
}
```
- **Java** `AnnouncementController.update` → AnnouncementService.updateAnnouncement → AnnouncementRepository.save.
- **SQL ve kayıt etkisi** ders_duyuru başlık ve içerik güncellenir.

### Duyuru sil

- **Amaç** Duyuru sil.
- **İstek** `DELETE http://localhost:8080/api/v1/announcements/{{duyuruId}}`. Postman karşılığı `{{baseUrl}}/api/v1/announcements/{{duyuruId}}`.
- **Rol ve yetki** Dersin akademisyeni, `Authorization: Bearer {{teacherToken}}`.
- **Headers** `Accept: application/json`.
- **Path değişkenleri** `duyuruId` önceki yanıt veya ortamdan gelir.
- **Query parametreleri** Yok.
- **Body** none.
- **Beklenen sonuç** HTTP 204. Boş gövde.
- **Olumsuz deneme** Aynı silme isteğini ikinci kez gönder. HTTP 404.

```json
{
  "error": "Kayıt bulunamadı."
}
```
- **Java** `AnnouncementController.delete` → AnnouncementService.deleteAnnouncement → AnnouncementRepository.delete.
- **SQL ve kayıt etkisi** ders_duyuru DELETE. Önceden teslim edilen kişisel bildirim geriye dönük silinmez.
