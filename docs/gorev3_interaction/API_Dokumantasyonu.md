# Görev 3 · Interaction REST API

Uçların gövde ve sorgu parametreleri çalışan uygulamada Swagger UI üzerinden görülebilir. Kimlik doğrulama gereken uçlara Bearer token gönderilir.

| Yöntem | Yol | Controller |
| --- | --- | --- |
| POST | `/api/v1/polls` | `PollController` |
| GET | `/api/v1/polls` | `PollController` |
| GET | `/api/v1/polls/{id}` | `PollController` |
| POST | `/api/v1/polls/{id}/votes` | `PollController` |
| GET | `/api/v1/polls/{id}/eligibility` | `PollController` |
| GET | `/api/v1/polls/{id}/results` | `PollController` |
| PATCH | `/api/v1/polls/{id}/close` | `PollController` |
| POST | `/api/v1/requests` | `StudentRequestController` |
| GET | `/api/v1/requests` | `StudentRequestController` |
| GET | `/api/v1/requests/me` | `StudentRequestController` |
| GET | `/api/v1/requests/summary` | `StudentRequestController` |
| GET | `/api/v1/requests/{id}` | `StudentRequestController` |
| GET | `/api/v1/requests/{id}/history` | `StudentRequestController` |
| GET | `/api/v1/requests/{id}/allowed-transitions` | `StudentRequestController` |
| PATCH | `/api/v1/requests/{id}/status` | `StudentRequestController` |
| GET | `/api/v1/courses/{acilanDersId}/requests` | `StudentRequestController` |
| POST | `/api/v1/teams` | `ProjectTeamController` |
| GET | `/api/v1/teams` | `ProjectTeamController` |
| GET | `/api/v1/teams/{id}` | `ProjectTeamController` |
| GET | `/api/v1/teams/{id}/quota` | `ProjectTeamController` |
| POST | `/api/v1/teams/{id}/members` | `ProjectTeamController` |
| DELETE | `/api/v1/teams/{id}/members/{studentId}` | `ProjectTeamController` |
| DELETE | `/api/v1/teams/{id}` | `ProjectTeamController` |

## İstek örnekleri

- Oy verme gövdesinde `optionId` kullanılır. API oy veren kullanıcıyı JWT ile belirler.
- Talep oluşturma gövdesinde `acilanDersId`, `type` olarak `REQUEST` veya `COMPLAINT`, `subject` ve `description` beklenir. Durum isteği `status` alanında `IN_REVIEW` veya `RESOLVED` kullanır ve State kurallarına tabidir.
- Ekip oluşturma gövdesinde `acilanDersId`, `name`, isteğe bağlı `quota` ve `memberIds` gönderilir. Oluşturan aktif öğrenci ekip lideri olur.
