# Görev 4 — Academic teknik sorular ve cevaplar

## BCrypt ile JWT aynı işi yapar mı?

BCrypt kullanıcının parolasını doğrulamak için hash üretir. Başarılı girişten sonra JwtService kısa ömürlü, imzalı erişim token’ı üretir. Sunucu jti ile etkin oturum satırını doğrular.

## Spring singleton klasik Singleton mı?

JwtService bean tanımı Spring container başına tek örnek olarak yönetilir. Klasik desende sınıf statik örneğini kendisi tutar. Burada Spring dependency injection ile yaşam döngüsünü yönetir.

## Factory Method ve Strategy aynı sınıflarda nasıl ayırt edilir?

Factory Method profileWriter() ile öğrenci veya akademisyen yazıcısı üretir. Strategy, AccountService’in rol için hangi ProfileCreator davranışını seçtiğidir.

## Facade bir normal service’den nasıl ayrılıyor?

CourseService.open tek çağrıda erişim, dönem, şube yazımı, grup tetikleyicisi ve denetimi koordine eder. CourseTimePolicy daha dar bir uygunluk denetimidir.

## Rol değişirken neden profil satırı tümüyle silinmiyor?

Tarihsel soru, ders ve diğer referanslar eski profil kimliğine bağlı olabilir. AccountService aynı kullanıcıya yeni rol ve gerektiğinde yeni profil atar. Etkin ders ve sınıf bağlarını önce kontrol eder. Profil okuması etkin role göre eşlenir.

## Admin rol değişikliğinde eski JWT’ye ne olur?

changeRole kullanici_oturum satırlarını siler. JWT imzası doğru olsa da JwtService etkin oturum bulamadığı için sonraki HTTP isteğine 401 döner.

## İki öğrenci son koltuğu aynı anda isterse ne olur?

sp_ogrenci_ders_kaydi kapasite sayımı ve yazımı bir advisory transaction lock ve ders satırı kilidi altında yapar. Kayıt için UNIQUE öğrenci–şube tekrarını engeller.

## Aynı kayıt PUT isteği neden başarılı ama ikinci satır yok?

Prosedür fn_aktif_ders_kaydi ile etkin kaydı bulduğunda erken döner. API idempotent davranır. Yeni ders kayıt geçmişi doğmaz, yönetim denetimi ayrı kaydedilebilir.

## Kurs grubu neden trigger ile kuruluyor?

trg_ders_grubu, açılan şubenin INSERT’i ile aynı işlemde grup satırı açar. Hata olursa ikisi de geri alınır. Java groupDetail ikisini ortak cevapta döndürür.

## Haftalık planla ders oturumu farkı nedir?

ders_programi gün ve saat aralığı, ders_oturumu gerçek başlangıç/bitiş ve durum tutar. CourseTimePolicy iki aralık türünü ayrı sorgularla denetler.

## Ertelemede geçmiş niçin tek satır?

CourseService.changeSession zaman ve durum alanlarını tek UPDATE’te yazar. trg_ders_durum_gecmisi eski ve yeni değerleri aynı trigger çağrısında kaydeder.

## Bildirim başarısız olursa iptal geri alınır mı?

İptal ve bekleyen olay önce commit edilir. Resource teslimi ayrı transaction’dır. Başarısız teslim adımı bildirimi ve işareti geri alır, zamanlayıcı olayı tekrar dener.

## Her sonuç neden record olmadı?

Profile, Login, temel katalog ve kapasite cevapları sabit sözleşmeler olduğundan record olarak modellenir. Esnek rapor ve birleşik JDBC projeksiyonları mevcut JSON alanlarıyla korunur.

## SQL nesnesini pgAdmin’de nasıl gösteririm?

Canli_SQL_Sorgulari.sql dosyasındaki pg_get_functiondef/pg_get_triggerdef/pg_get_viewdef satırlarını kullan. Ardından aynı SELECT’i API öncesinde ve sonrasında çalıştır.

[Java kaynak izleri](Sinif_ve_Metotlar.md) · [SQL ve gösterim](Veritabani_Dokumantasyonu.md)
