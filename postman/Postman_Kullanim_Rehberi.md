# Sanal Temsilcim Postman kullanım rehberi

## İçe aktar ve başlat

1. Yerel kurulumu proje [README](../README.md) dosyasından yap. Boş sunum veri tabanına önce `complete_schema.sql`, sonra `seed_data.sql` uygula. API varsayılan olarak `http://localhost:8080` adresindedir.
2. Postman **Import** ekranında [ortam dosyasını](SanalTemsilcim_Local.postman_environment.json) ve [genel koleksiyonu](SanalTemsilcim.postman_collection.json) seç. Ayrı sunum için görev dosyalarından biri tek başına da yeterlidir.
3. Açılır menüden **SanalTemsilcim Local** ortamını seç. Uygulamanın portu farklıysa `baseUrl` değerini sonuna eğik çizgi eklemeden değiştir.
4. Kullanacağın koleksiyonun **Ortak hazırlık** klasöründe rol girişlerini ve **Öğrencinin ders ve grup kimliğini al** isteğini sırayla gönder. Interaction ekip örneği için ikinci ve üçüncü öğrenci girişlerini de gönder.
5. **Canlı sunum** klasöründeki istekleri tek tek gönder. Kırmızı beklenen durumlar olumsuz örnektir. Zamanlanmış anahtar vadesinden önce ve sonra aynı indirme yolunu kullanır. Bu yüzden ayrı Git veya CI adımı gerekmez.

| Görev | Koleksiyon | Canlı rehber |
| --- | --- | --- |
| Communication | [JSON](gorev1_communication.postman_collection.json) | [İstekler](../docs/gorev1_communication/Postman_Canli_Sunum_Rehberi.md) |
| Resource | [JSON](gorev2_resource.postman_collection.json) | [İstekler](../docs/gorev2_resource/Postman_Canli_Sunum_Rehberi.md) |
| Interaction | [JSON](gorev3_interaction.postman_collection.json) | [İstekler](../docs/gorev3_interaction/Postman_Canli_Sunum_Rehberi.md) |
| Academic | [JSON](gorev4_academic.postman_collection.json) | [İstekler](../docs/gorev4_academic/Postman_Canli_Sunum_Rehberi.md) |

## Token ve ID aktarımı

Giriş isteklerinin yanıt betiği yalnız 200 aldığında `accessToken` değerini ilgili role kaydeder. Örneğin öğrenci girişi `studentToken` ve `ogrenciId` doldurur. Kurulum dosyasında token alanları boştur.

```javascript
if (pm.response.code === 200) {
    const result = pm.response.json();
    pm.environment.set("studentToken", result.accessToken);
    pm.environment.set("ogrenciId", String(result.kullanici.kullanici_id));
}
```

Anket yanıtından `data.id` alanı `anketId`, `data.options[0].id` alanı `secenekId` olur. Sonraki oy isteği yolu ve JSON gövdesini bu değişkenlerle kurar. Benzer şekilde açılan ders şube ve grup için ayrı ID döndürür. `acilanDersId/grupId` tohum dersine, `sunumDersId/sunumGrupId` Academic canlı oturumunda açılan şubeye aittir.

Betiğin yaptığı işlem değer taşımaktır. JWT yenilemek için ilgili giriş isteğini yeniden gönder. Örnek parolanın tek kullanım yeri yerel sunum hesabıdır. Çalışan token’larla doldurulmuş ortamı dışarı aktarmadan önce token alanlarını boşalt.

Yeni denemede tekrar eden kayıtları önlemek için sunum veri tabanını ayrı tut. `runTag` değerini silmek yeni fakülte adı, öğrenci hesabı, takım adı ve ders kodu üretir. Önceden oluşturduğun takım ve ilişkiler veritabanında duruyorsa örnek temizleme adımlarını kullan veya ayrı boş sunum veritabanı seç. Academic demo etkin dönem kaydını değiştirir.

## Multipart ve zamanlama

`metadata` alanı Text türündedir ve parça Content-Type değeri application/json olmalıdır. `file` alanını File olarak bırakıp `backend/uploads` içindeki örnek TXT’yi seç. Dosya yolu Postman çalışma dizinine göre değişebilir. İstek seviyesinde boundary içeren Content-Type başlığını Postman üretir.

Planlı duyuru ve cevap anahtarı isteği gönderildiği anda `publicationUtc` iki dakika ileriye atanır. API vade öncesi indirmede 404, onay ve süre koşulu sağlandığında 200 verir. Anket oluşturma betiği `pollExpiryUtc` değerini beş dakika sonrasına ayarlar. Süre kontrolünü anketi kapatarak ya da süresini bekleyerek gösterebilirsin.

## WebSocket ve STOMP

- Ham endpoint `ws://localhost:8080/ws-notifications`. SockJS endpointi `/ws-notifications-sockjs`. Ham STOMP istemcisiyle ilk endpointi kullan.
- **CONNECT** çerçevesi `accept-version:1.2`, `host:localhost` ve `Authorization:Bearer <öğrenci JWT>` başlıklarını alır. Araya boş satır ve gerçek NUL karakteri gerekir.
- **CONNECTED** sonrasında **SUBSCRIBE** çerçevesinde `id:demo` ve `destination:/user/queue/notifications` gönder. Abonelik çerçevesini de gerçek NUL ile bitir.
- Postman WebSocket çalışma alanında ham çerçeve gönderilebilir. Metin girişine `\u0000` yazmak tek başına gerçek NUL üretmez. Bu karakteri doğru gönderemediğinde aynı makinede Swagger sayfasını açıp tarayıcı konsolunda aşağıdaki örneği çalıştır. Portu değiştirdiysen URL’yi güncelle.


```javascript
const jwt = prompt("Öğrenci accessToken değerini yapıştırın");
const socket = new WebSocket("ws://localhost:8080/ws-notifications");
const stomp = (...lines) => lines.join("\n") + "\n\n\u0000";
socket.onopen = () => socket.send(stomp(
  "CONNECT", "accept-version:1.2", "host:localhost", "Authorization:Bearer " + jwt
));
socket.onmessage = ({data}) => {
  console.log(data);
  if (data.startsWith("CONNECTED")) {
    socket.send(stomp("SUBSCRIBE", "id:demo", "destination:/user/queue/notifications"));
  }
};

```

CONNECTED ve SUBSCRIBE sonrasında Resource duyurusu ya da Academic ders iptali oluştur. MESSAGE gövdesini kişisel GET /api/notifications ile karşılaştır. İşin sonunda konsolda `socket.close()` çağır.

## pgAdmin ve Swagger

Swagger adresi `http://localhost:8080/swagger-ui/index.html`. Sağ üstte Authorize üzerinden o adımın rol token’ını seç ve Try it out ile aynı JSON’u gönder. Postman rehberindeki kimlikler, senin veritabanında dönen ID’lerle değiştirilir.

Her modülün `Canli_SQL_Sorgulari.sql` dosyasında örnek SELECT’ler vardır. Query Tool’da sayısal örnek kimliği Postman yanıtıyla değiştir. Önce ve sonra aynı SELECT çalışsın. `pg_get_functiondef`, `pg_get_triggerdef`, `pg_get_viewdef` nesnelerin gerçek SQL tanımını gösterir.
