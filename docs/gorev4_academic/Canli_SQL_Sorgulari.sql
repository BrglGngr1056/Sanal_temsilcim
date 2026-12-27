-- pgAdmin Query Tool. Görünen örnek kimlikleri Postman yanıtlarıyla değiştirin.
-- İlgili SELECT'i aynı kimlikle API öncesinde ve sonrasında çalıştırın.

-- 12 yerine kullaniciId. Parola hash ve token içeriği bu gösterimde sorgulanmaz.
SELECT k.kullanici_id, k.aktif_mi, r.rol_adi
FROM kullanici k JOIN kullanici_rol kr USING(kullanici_id) JOIN rol r USING(rol_id)
WHERE k.kullanici_id=12;
SELECT kullanici_id, basarili, zaman FROM giris_gecmisi WHERE kullanici_id=12 ORDER BY zaman;
SELECT islem_tipi, hedef_id, eski_deger_json, yeni_deger_json
FROM denetim_kaydi WHERE islem_tipi='ROL_DEGISTIR' AND hedef_id=12 ORDER BY zaman_damgasi;

-- 9 yerine sunumDersId. Şube işleminden sonra farklı grup kimliğiyle satır gelir.
SELECT d.acilan_ders_id, d.sube_kodu, g.grup_id, g.ad
FROM acilan_ders d JOIN ders_grubu g USING(acilan_ders_id) WHERE d.acilan_ders_id=9;

-- Kayıt öncesi ve sonrası. Aynı PUT sonrası geçmiş satır sayısı değişmemeli.
SELECT k.acilan_ders_id, k.ogrenci_id, k.durum, h.eski_durum, h.yeni_durum, h.zaman
FROM ogrenci_ders_kayit k LEFT JOIN ders_kayit_gecmisi h USING(kayit_id)
WHERE k.acilan_ders_id=9 AND k.ogrenci_id=12 ORDER BY h.gecmis_id;
SELECT * FROM vw_ders_kontenjan WHERE acilan_ders_id=9;
SELECT fn_aktif_ders_kaydi(9,12);
SELECT * FROM fn_ders_aktif_ogrencileri(9);
SELECT * FROM vw_ogrenci_ders_programi WHERE ogrenci_id=12;
SELECT * FROM vw_akademisyen_ders_programi WHERE acilan_ders_id=9;
SELECT * FROM vw_aktif_ders_temsilcileri WHERE acilan_ders_id=9;

-- 13 yerine oturumId. Önce PLANLANDI, sonra YAPILACAK/ERTELENDI/IPTAL_EDILDI.
SELECT oturum_id, durum, baslangic, bitis, neden FROM ders_oturumu WHERE oturum_id=13;
SELECT eski_durum, yeni_durum, eski_baslangic, yeni_baslangic, degistiren_id
FROM ders_durum_gecmisi WHERE oturum_id=13 ORDER BY gecmis_id;
SELECT tip, referans_id, teslim_zamani FROM akademik_bildirim_olayi WHERE acilan_ders_id=9 ORDER BY olay_id;
SELECT alici_kullanici_id, bildirim_tipi, referans_id, okundu_mu
FROM bildirim WHERE referans_id=13 AND referans_tipi IN ('DERS_YAPILACAK','DERS_IPTALI','DERS_ERTELEME');

SELECT pg_get_functiondef('sp_ogrenci_ders_kaydi(bigint,bigint,boolean)'::regprocedure);
SELECT pg_get_triggerdef(oid,true) FROM pg_trigger
WHERE tgname IN ('trg_ders_grubu','trg_ders_durum_gecmisi','trg_ders_kaydi_gecmis');
SELECT pg_get_viewdef('vw_ders_kontenjan'::regclass,true);
