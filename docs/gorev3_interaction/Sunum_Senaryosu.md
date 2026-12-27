# 3 — Etkileşim | Canlı anlatım

Sunumda önce ilgili Postman isteğini çalıştır, sonra aşağıdaki akışı kaynak kodunda aynı sırayla aç. Başarılı sonuç kadar belirtilen hata koşullarını da göster.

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

## Öğrenci talebi ve durum değişikliği
`POST /api/v1/requests` → `StudentRequestController.create` → `StudentRequestService.create`. Service `AcademicLookup` ile dersin varlığını ve öğrenci kaydını kontrol eder. `StudentRequest` başlangıçta `SUBMITTED` durumundadır. `StudentRequestRepository.save` talebi, `RequestStatusHistoryRepository.save` ilk geçmiş kaydını yazar.

`PATCH /api/v1/requests/{id}/status` → `StudentRequestController.updateStatus` → `StudentRequestService.updateStatus` → `StudentRequest.changeStatus` → `RequestState.of`. Service talebi kilitler ve inceleyen kullanıcının yetkisini kontrol eder. `RequestState.of` mevcut duruma uygun `SubmittedState`, `InReviewState` veya `ResolvedState` nesnesini seçer. Geçerli ilerleme `SUBMITTED → IN_REVIEW → RESOLVED` şeklindedir. Doğrudan ilk durumdan son duruma geçilemez. Başarılı değişiklik eski ve yeni durumla geçmiş tablosuna eklenir. `getAllowedTransitions` mevcut state'in izin verdiği durumları, `getHistory` geçmişi döndürür.

State kalıbının amacı her durumun geçiş kurallarını kendisinin belirlemesidir; service durum kurallarını tekrar yazmaz.

## Proje takımı oluşturma
`POST /api/v1/teams` → `ProjectTeamController.create` → `ProjectTeamService.createTeam`. Service ders kontenjanını `AcademicLookup.findCourseQuota` ile öğrenir ve aynı adlı takım olup olmadığını repository ile kontrol eder. Kontenjan ve ilk üyeler verilmemişse `TeamDirector.buildStandardTeam`, aksi halde `buildCustomTeam` çalışır.

Director, `StandardTeamBuilder` üzerinde `course`, `name`, `leader`, `quota`, `courseQuota` ve gerekirse `addMember` adımlarını çalıştırır. `build` ile `ProjectTeam` üretilir. Service lider ve üyelerin aktif öğrenci olup olmadığını ve başka takımla çakışmayı kontrol eder. `ProjectTeamRepository.save` takımı kaydeder.

Sonradan üye ekleme `ProjectTeamController.addMember` → `ProjectTeamService.addMember` yolunu izler. Service takımı kilitler, tekrarlı üyeliği, kontenjanı ve öğrenci uygunluğunu denetler. Bu işlem Builder ile yeni takım oluşturmaz. `TeamMemberRepository` üyelik kayıtlarıyla ilgilenir.

Builder kalıbında `TeamBuilder` adımları tanımlar, `StandardTeamBuilder` nesneyi oluşturur, `TeamDirector` adımların sırasını belirler. `ProjectTeam` üretilen nesnedir.

[Postman istekleri](Postman_Canli_Sunum_Rehberi.md)
