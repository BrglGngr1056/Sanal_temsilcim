-- pgAdmin Query Tool. Görünen örnek kimlikleri Postman yanıtlarıyla değiştirin.
-- İlgili SELECT'i aynı kimlikle API öncesinde ve sonrasında çalıştırın.

-- 41 yerine anketId. Oy vermeden önce ve sonra karşılaştır.
SELECT anket_id, soru_metni, bitis_zamani FROM anket WHERE anket_id=41;
SELECT anket_id, secenek_id, kullanici_id, oy_tarihi FROM anket_oy
WHERE anket_id=41 ORDER BY oy_id;
SELECT s.secenek_id, s.secenek_metni, count(o.oy_id) AS oy_sayisi
FROM anket_secenek s LEFT JOIN anket_oy o USING (anket_id,secenek_id)
WHERE s.anket_id=41 GROUP BY s.secenek_id,s.secenek_metni ORDER BY s.secenek_id;

-- 51 yerine talepId. Geçersiz geçişten sonra fazladan satır yoktur.
SELECT talep_id, durum FROM talep WHERE talep_id=51;
SELECT eski_durum, yeni_durum, degistiren_id, zaman_damgasi
FROM talep_durum_gecmis WHERE talep_id=51 ORDER BY gecmis_id;

-- 61 yerine ekipId. Lider, eklenen üye ve boş yer.
SELECT e.ekip_id, e.ad, e.kontenjan, count(u.uye_id) AS uyeler, e.kontenjan-count(u.uye_id) AS bos_yer
FROM proje_ekip e LEFT JOIN proje_ekip_uye u USING (ekip_id)
WHERE e.ekip_id=61 GROUP BY e.ekip_id;
SELECT ekip_id, ogrenci_id, ekip_rolu FROM proje_ekip_uye WHERE ekip_id=61 ORDER BY uye_id;

SELECT fn_aktif_ders_kaydi(1,4);
SELECT acilan_ders_id, ogrenci_id, talep_yetkisi FROM vw_aktif_ders_temsilcileri;
