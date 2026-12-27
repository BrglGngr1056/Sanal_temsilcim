-- pgAdmin Query Tool. Görünen örnek kimlikleri Postman yanıtlarıyla değiştirin.
-- İlgili SELECT'i aynı kimlikle API öncesinde ve sonrasında çalıştırın.

-- 18 yerine dokumanId. Başlangıçta yok; yükleme sonrası BEKLIYOR.
SELECT dokuman_id, baslik, onay_durumu, dokuman_tipi,
       planlanan_yayin_zamani, yayinlandi_mi
FROM dokuman WHERE dokuman_id=18;

SELECT dokuman_id, versiyon_no, dosya_boyutu, mime_tipi, checksum
FROM dokuman_versiyon WHERE dokuman_id=18 ORDER BY versiyon_no;
SELECT dokuman_id, kullanici_id, indirme_tarihi
FROM dokuman_indirme_log WHERE dokuman_id=18 ORDER BY indirme_tarihi;

-- 4 yerine ogrenciId. Okundu işaretleme öncesinde ve sonrasında karşılaştır.
SELECT bildirim_id, bildirim_tipi, referans_tipi, referans_id, okundu_mu
FROM bildirim WHERE alici_kullanici_id=4 ORDER BY bildirim_id DESC;
SELECT count(*) FROM bildirim WHERE alici_kullanici_id=4 AND NOT okundu_mu;
SELECT bildirim_tipi, push_aktif, eposta_aktif FROM bildirim_tercih WHERE kullanici_id=4;

-- İptal olayının Resource tarafından teslim edildiğini göster.
SELECT olay_id, tip, referans_id, olusturma_zamani, teslim_zamani
FROM akademik_bildirim_olayi ORDER BY olay_id DESC LIMIT 15;

-- Yapı B'den gelen SQL prosedürü ve raporları.
SELECT pg_get_functiondef('sp_zamanlanmis_cevap_anahtarlarini_yayinla()'::regprocedure);
SELECT pg_get_viewdef('vw_ders_iptal_ozeti'::regclass,true);
SELECT * FROM mv_ders_aktivite_ozeti ORDER BY acilan_ders_id;
