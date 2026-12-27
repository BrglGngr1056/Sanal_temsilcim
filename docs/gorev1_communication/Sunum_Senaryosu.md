# 1 — İletişim | Canlı anlatım

Sunumda önce ilgili Postman isteğini çalıştır, sonra aşağıdaki akışı kaynak kodunda aynı sırayla aç. Başarılı sonuç kadar belirtilen hata koşullarını da göster.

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

[Postman istekleri](Postman_Canli_Sunum_Rehberi.md)
