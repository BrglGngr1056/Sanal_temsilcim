-- pgAdmin Query Tool. Görünen örnek kimlikleri Postman yanıtlarıyla değiştirin.
-- İlgili SELECT'i aynı kimlikle API öncesinde ve sonrasında çalıştırın.

-- Önce örnek şubenin grup kimliği ile eşleşmesini göster.
SELECT grup_id, acilan_ders_id, ad FROM ders_grubu ORDER BY grup_id;

-- 21 değerini Postman soruId ile değiştir. INSERT öncesi satır yoktur.
SELECT soru_id, acilan_ders_id, baslik, anonim_mi, takma_ad, durum
FROM soru WHERE soru_id=21;

-- Cevap isteklerinden önce ve sonra aynı filtre.
SELECT soru_id, cevap_id, resmi_cevap_mi, icerik, olusturma_tarihi
FROM cevap WHERE soru_id=21 ORDER BY cevap_id;
SELECT soru_id, soru_sahibi, durum, net_oy, cevap_sayisi
FROM vw_ders_soru_ozeti WHERE soru_id=21;
SELECT fn_soru_net_oy(21) AS net_oy;

-- 32 yerine planliDuyuruId. Vade öncesi false, teslim sonrası true.
SELECT duyuru_id, baslik, yayin_zamani, bildirim_gonderildi
FROM ders_duyuru WHERE duyuru_id=32;
SELECT alici_kullanici_id, referans_id, bildirim_tipi, okundu_mu
FROM bildirim WHERE referans_tipi='DERS_DUYURU' AND referans_id=32 ORDER BY bildirim_id;

-- Trigger bağlantısını ve fonksiyon gövdelerini aç.
SELECT pg_get_triggerdef(oid,true) FROM pg_trigger
WHERE tgname IN ('trg_soru_anonim_takma_ad','trg_cevap_soru_durumu');
SELECT pg_get_functiondef('fn_soru_net_oy(bigint)'::regprocedure);
