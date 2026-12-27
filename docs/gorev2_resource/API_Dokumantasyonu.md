# Görev 2 · Resource REST API

Uçların gövde ve sorgu parametreleri çalışan uygulamada Swagger UI üzerinden görülebilir. Kimlik doğrulama gereken uçlara Bearer token gönderilir.

| Yöntem | Yol | Controller |
| --- | --- | --- |
| POST | `/api/documents` | `DocumentController` |
| GET | `/api/documents/{documentId}` | `DocumentController` |
| GET | `/api/documents/course-offerings/{acilanDersId}` | `DocumentController` |
| GET | `/api/documents/{documentId}/download` | `DocumentController` |
| PATCH | `/api/documents/{documentId}/approval` | `DocumentController` |
| PATCH | `/api/documents/{documentId}/publish` | `DocumentController` |
| DELETE | `/api/documents/{documentId}` | `DocumentController` |
| POST | `/api/notifications/announcements` | `NotificationController` |
| GET | `/api/notifications/announcements/course-offerings/{acilanDersId}` | `NotificationController` |
| GET | `/api/notifications` | `NotificationController` |
| GET | `/api/notifications/unread-count` | `NotificationController` |
| PATCH | `/api/notifications/{notificationId}/read` | `NotificationController` |
| PATCH | `/api/notifications/read-all` | `NotificationController` |
| PUT | `/api/notifications/preferences` | `NotificationController` |
| GET | `/api/notifications/preferences` | `NotificationController` |

## Multipart yükleme ve kişisel bildirimler

`POST /api/documents` bir `application/json` tipli `metadata` parçası ve bir `file` parçası alır. Meta veri için `acilanDersId`, `baslik` ve `documentType` yeterlidir. Cevap anahtarı için `documentType=ANSWER_KEY` ve `planlananYayinZamani` eklenir. Yayından önce `PATCH /api/documents/{id}/approval?status=ONAYLANDI` ile onay verilir.

Bildirim listeleme ve tercih uçları oturumun sahibi adına çalışır. Uçlara ayrıca kullanıcı kimliği verilmesi gerekmez.
