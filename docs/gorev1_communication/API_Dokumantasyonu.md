# Görev 1 · Communication REST API

Uçların gövde ve sorgu parametreleri çalışan uygulamada Swagger UI üzerinden görülebilir. Kimlik doğrulama gereken uçlara Bearer token gönderilir.

| Yöntem | Yol | Controller |
| --- | --- | --- |
| POST | `/api/v1/announcements` | `AnnouncementController` |
| GET | `/api/v1/groups/{groupId}/announcements` | `AnnouncementController` |
| GET | `/api/v1/announcements/{id}` | `AnnouncementController` |
| PUT | `/api/v1/announcements/{id}` | `AnnouncementController` |
| DELETE | `/api/v1/announcements/{id}` | `AnnouncementController` |
| POST | `/api/v1/questions` | `QuestionController` |
| GET | `/api/v1/groups/{groupId}/questions` | `QuestionController` |
| GET | `/api/v1/questions/{id}` | `QuestionController` |
| POST | `/api/v1/questions/{id}/answers` | `QuestionController` |
| POST | `/api/v1/questions/similarity-check` | `QuestionController` |
| DELETE | `/api/v1/questions/{id}` | `QuestionController` |

## İstek ayrıntıları

Soru için `groupId`, `title`, `content` ve `anonymous` alanları kullanılır. Benzerlik ucu `groupId` ile `content` alır. Kullanıcı bir benzerliği inceledikten sonra `POST /api/v1/questions?onay=true` isteğiyle yeni soruyu onaylayabilir.

Duyuru `groupId`, `title`, `content` ve isteğe bağlı UTC `publishAt` ile kaydedilir. Başlık en çok 200 karakter olmalıdır.
