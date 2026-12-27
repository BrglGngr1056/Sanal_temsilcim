# Görev 2 · Resource veritabanı

13 tablo. [ER diyagramı](diagrams/ER.svg) · [Veritabanı şeması](../../database/complete_schema.sql)

## SQL nesneleri

- `CREATE INDEX idx_dokuman_ders_onay`
- `CREATE INDEX idx_dokuman_indirme_tarih`
- `CREATE INDEX idx_sinav_ders_tarih`
- `CREATE INDEX idx_yayin_zamanlama_bekleyen`
- `CREATE INDEX idx_bildirim_alici_okundu`
- `CREATE OR REPLACE PROCEDURE sp_zamanlanmis_cevap_anahtarlarini_yayinla`
- `CREATE OR REPLACE VIEW vw_ders_iptal_ozeti`
- `CREATE MATERIALIZED VIEW mv_ders_aktivite_ozeti`
- `CREATE UNIQUE INDEX IF`

### `bildirim`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `bildirim_id` | `bigint` | Hayır |
| `alici_kullanici_id` | `bigint` | Hayır |
| `bildirim_tipi` | `varchar` | Hayır |
| `referans_tipi` | `varchar` | Evet |
| `referans_id` | `bigint` | Evet |
| `mesaj` | `text` | Hayır |
| `okundu_mu` | `boolean` | Hayır |
| `olusturma_tarihi` | `timestamptz` | Hayır |

- `bildirim_alici_kullanici_id_fkey` · `FOREIGN KEY (alici_kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE CASCADE`
- `bildirim_alici_kullanici_id_not_null` · `NOT NULL alici_kullanici_id`
- `bildirim_bildirim_id_not_null` · `NOT NULL bildirim_id`
- `bildirim_bildirim_tipi_not_null` · `NOT NULL bildirim_tipi`
- `bildirim_mesaj_not_null` · `NOT NULL mesaj`
- `bildirim_okundu_mu_not_null` · `NOT NULL okundu_mu`
- `bildirim_olusturma_tarihi_not_null` · `NOT NULL olusturma_tarihi`
- `bildirim_pkey` · `PRIMARY KEY (bildirim_id)`

### `bildirim_tercih`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `tercih_id` | `bigint` | Hayır |
| `kullanici_id` | `bigint` | Hayır |
| `bildirim_tipi` | `varchar` | Hayır |
| `push_aktif` | `boolean` | Hayır |
| `eposta_aktif` | `boolean` | Hayır |

- `bildirim_tercih_bildirim_tipi_not_null` · `NOT NULL bildirim_tipi`
- `bildirim_tercih_eposta_aktif_not_null` · `NOT NULL eposta_aktif`
- `bildirim_tercih_kullanici_id_bildirim_tipi_key` · `UNIQUE (kullanici_id, bildirim_tipi)`
- `bildirim_tercih_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE CASCADE`
- `bildirim_tercih_kullanici_id_not_null` · `NOT NULL kullanici_id`
- `bildirim_tercih_pkey` · `PRIMARY KEY (tercih_id)`
- `bildirim_tercih_push_aktif_not_null` · `NOT NULL push_aktif`
- `bildirim_tercih_tercih_id_not_null` · `NOT NULL tercih_id`

### `cevap_anahtari`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `anahtar_id` | `bigint` | Hayır |
| `sinav_id` | `bigint` | Hayır |
| `yukleyen_akademisyen_id` | `bigint` | Hayır |
| `dosya_yolu` | `text` | Hayır |
| `aciklama` | `text` | Evet |

- `cevap_anahtari_anahtar_id_not_null` · `NOT NULL anahtar_id`
- `cevap_anahtari_dosya_yolu_not_null` · `NOT NULL dosya_yolu`
- `cevap_anahtari_pkey` · `PRIMARY KEY (anahtar_id)`
- `cevap_anahtari_sinav_id_fkey` · `FOREIGN KEY (sinav_id) REFERENCES sinav(sinav_id) ON DELETE CASCADE`
- `cevap_anahtari_sinav_id_not_null` · `NOT NULL sinav_id`
- `cevap_anahtari_yukleyen_akademisyen_id_fkey` · `FOREIGN KEY (yukleyen_akademisyen_id) REFERENCES akademisyen_profil(kullanici_id) ON DELETE RESTRICT`
- `cevap_anahtari_yukleyen_akademisyen_id_not_null` · `NOT NULL yukleyen_akademisyen_id`

### `cihaz_token`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `token_id` | `bigint` | Hayır |
| `kullanici_id` | `bigint` | Hayır |
| `fcm_token` | `text` | Hayır |
| `platform` | `varchar` | Hayır |
| `son_guncelleme` | `timestamptz` | Hayır |

- `cihaz_token_fcm_token_key` · `UNIQUE (fcm_token)`
- `cihaz_token_fcm_token_not_null` · `NOT NULL fcm_token`
- `cihaz_token_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE CASCADE`
- `cihaz_token_kullanici_id_not_null` · `NOT NULL kullanici_id`
- `cihaz_token_pkey` · `PRIMARY KEY (token_id)`
- `cihaz_token_platform_check` · `CHECK (((platform)::text = ANY ((ARRAY['ANDROID'::character varying, 'IOS'::character varying, 'WEB'::character varying])::text[])))`
- `cihaz_token_platform_not_null` · `NOT NULL platform`
- `cihaz_token_son_guncelleme_not_null` · `NOT NULL son_guncelleme`
- `cihaz_token_token_id_not_null` · `NOT NULL token_id`

### `ders_iptal_detay`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `iptal_id` | `bigint` | Hayır |
| `duyuru_id` | `bigint` | Hayır |
| `iptal_edilen_tarih` | `timestamptz` | Hayır |
| `iptal_nedeni` | `text` | Evet |
| `telafi_tarihi` | `timestamptz` | Evet |
| `telafi_derslik_id` | `bigint` | Evet |

- `ders_iptal_detay_duyuru_id_fkey` · `FOREIGN KEY (duyuru_id) REFERENCES ders_duyuru(duyuru_id) ON DELETE CASCADE`
- `ders_iptal_detay_duyuru_id_key` · `UNIQUE (duyuru_id)`
- `ders_iptal_detay_duyuru_id_not_null` · `NOT NULL duyuru_id`
- `ders_iptal_detay_iptal_edilen_tarih_not_null` · `NOT NULL iptal_edilen_tarih`
- `ders_iptal_detay_iptal_id_not_null` · `NOT NULL iptal_id`
- `ders_iptal_detay_pkey` · `PRIMARY KEY (iptal_id)`
- `ders_iptal_detay_telafi_derslik_id_fkey` · `FOREIGN KEY (telafi_derslik_id) REFERENCES derslik(derslik_id) ON DELETE SET NULL`

### `dokuman`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `dokuman_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `yukleyen_id` | `bigint` | Hayır |
| `kategori_id` | `bigint` | Hayır |
| `baslik` | `varchar` | Hayır |
| `aciklama` | `text` | Evet |
| `onay_durumu` | `varchar` | Hayır |
| `yuklenme_tarihi` | `timestamptz` | Hayır |
| `dokuman_tipi` | `varchar` | Hayır |
| `planlanan_yayin_zamani` | `timestamptz` | Evet |
| `yayinlandi_mi` | `boolean` | Hayır |
| `depolanan_dosya_adi` | `varchar` | Evet |
| `orijinal_dosya_adi` | `varchar` | Evet |
| `sha256_ozet` | `varchar` | Evet |

- `dokuman_acilan_ders_id_fkey` · `FOREIGN KEY (acilan_ders_id) REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE`
- `dokuman_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `dokuman_baslik_not_null` · `NOT NULL baslik`
- `dokuman_dokuman_id_not_null` · `NOT NULL dokuman_id`
- `dokuman_dokuman_tipi_check` · `CHECK (((dokuman_tipi)::text = ANY ((ARRAY['NORMAL'::character varying, 'ANSWER_KEY'::character varying])::text[])))`
- `dokuman_dokuman_tipi_not_null` · `NOT NULL dokuman_tipi`
- `dokuman_kategori_id_fkey` · `FOREIGN KEY (kategori_id) REFERENCES dokuman_kategori(kategori_id) ON DELETE RESTRICT`
- `dokuman_kategori_id_not_null` · `NOT NULL kategori_id`
- `dokuman_onay_durumu_check` · `CHECK (((onay_durumu)::text = ANY ((ARRAY['BEKLIYOR'::character varying, 'ONAYLANDI'::character varying, 'REDDEDILDI'::character varying])::text[])))`
- `dokuman_onay_durumu_not_null` · `NOT NULL onay_durumu`
- `dokuman_pkey` · `PRIMARY KEY (dokuman_id)`
- `dokuman_yayinlandi_mi_not_null` · `NOT NULL yayinlandi_mi`
- `dokuman_yuklenme_tarihi_not_null` · `NOT NULL yuklenme_tarihi`
- `dokuman_yukleyen_id_fkey` · `FOREIGN KEY (yukleyen_id) REFERENCES kullanici(kullanici_id) ON DELETE RESTRICT`
- `dokuman_yukleyen_id_not_null` · `NOT NULL yukleyen_id`

### `dokuman_indirme_log`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `log_id` | `bigint` | Hayır |
| `dokuman_id` | `bigint` | Hayır |
| `kullanici_id` | `bigint` | Hayır |
| `indirme_tarihi` | `timestamptz` | Hayır |

- `dokuman_indirme_log_dokuman_id_fkey` · `FOREIGN KEY (dokuman_id) REFERENCES dokuman(dokuman_id) ON DELETE CASCADE`
- `dokuman_indirme_log_dokuman_id_not_null` · `NOT NULL dokuman_id`
- `dokuman_indirme_log_indirme_tarihi_not_null` · `NOT NULL indirme_tarihi`
- `dokuman_indirme_log_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE CASCADE`
- `dokuman_indirme_log_kullanici_id_not_null` · `NOT NULL kullanici_id`
- `dokuman_indirme_log_log_id_not_null` · `NOT NULL log_id`
- `dokuman_indirme_log_pkey` · `PRIMARY KEY (log_id)`

### `dokuman_kategori`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `kategori_id` | `bigint` | Hayır |
| `ad` | `varchar` | Hayır |

- `dokuman_kategori_ad_key` · `UNIQUE (ad)`
- `dokuman_kategori_ad_not_null` · `NOT NULL ad`
- `dokuman_kategori_kategori_id_not_null` · `NOT NULL kategori_id`
- `dokuman_kategori_pkey` · `PRIMARY KEY (kategori_id)`

### `dokuman_raporlama`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `rapor_id` | `bigint` | Hayır |
| `dokuman_id` | `bigint` | Hayır |
| `raporlayan_id` | `bigint` | Hayır |
| `sebep` | `text` | Hayır |
| `durum` | `varchar` | Hayır |

- `dokuman_raporlama_dokuman_id_fkey` · `FOREIGN KEY (dokuman_id) REFERENCES dokuman(dokuman_id) ON DELETE CASCADE`
- `dokuman_raporlama_dokuman_id_not_null` · `NOT NULL dokuman_id`
- `dokuman_raporlama_durum_check` · `CHECK (((durum)::text = ANY ((ARRAY['ACIK'::character varying, 'INCELENIYOR'::character varying, 'COZULDU'::character varying, 'REDDEDILDI'::character varying])::text[])))`
- `dokuman_raporlama_durum_not_null` · `NOT NULL durum`
- `dokuman_raporlama_pkey` · `PRIMARY KEY (rapor_id)`
- `dokuman_raporlama_rapor_id_not_null` · `NOT NULL rapor_id`
- `dokuman_raporlama_raporlayan_id_fkey` · `FOREIGN KEY (raporlayan_id) REFERENCES kullanici(kullanici_id) ON DELETE CASCADE`
- `dokuman_raporlama_raporlayan_id_not_null` · `NOT NULL raporlayan_id`
- `dokuman_raporlama_sebep_not_null` · `NOT NULL sebep`

### `dokuman_versiyon`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `versiyon_id` | `bigint` | Hayır |
| `dokuman_id` | `bigint` | Hayır |
| `versiyon_no` | `integer` | Hayır |
| `dosya_yolu` | `text` | Hayır |
| `dosya_boyutu` | `bigint` | Hayır |
| `mime_tipi` | `varchar` | Hayır |
| `checksum` | `varchar` | Hayır |

- `dokuman_versiyon_checksum_not_null` · `NOT NULL checksum`
- `dokuman_versiyon_dokuman_id_fkey` · `FOREIGN KEY (dokuman_id) REFERENCES dokuman(dokuman_id) ON DELETE CASCADE`
- `dokuman_versiyon_dokuman_id_not_null` · `NOT NULL dokuman_id`
- `dokuman_versiyon_dokuman_id_versiyon_no_key` · `UNIQUE (dokuman_id, versiyon_no)`
- `dokuman_versiyon_dosya_boyutu_check` · `CHECK ((dosya_boyutu > 0))`
- `dokuman_versiyon_dosya_boyutu_not_null` · `NOT NULL dosya_boyutu`
- `dokuman_versiyon_dosya_yolu_not_null` · `NOT NULL dosya_yolu`
- `dokuman_versiyon_mime_tipi_not_null` · `NOT NULL mime_tipi`
- `dokuman_versiyon_pkey` · `PRIMARY KEY (versiyon_id)`
- `dokuman_versiyon_versiyon_id_not_null` · `NOT NULL versiyon_id`
- `dokuman_versiyon_versiyon_no_check` · `CHECK ((versiyon_no > 0))`
- `dokuman_versiyon_versiyon_no_not_null` · `NOT NULL versiyon_no`

### `sinav`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `sinav_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `sinav_turu` | `varchar` | Hayır |
| `sinav_tarihi` | `timestamptz` | Hayır |
| `derslik_id` | `bigint` | Evet |

- `sinav_acilan_ders_id_fkey` · `FOREIGN KEY (acilan_ders_id) REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE`
- `sinav_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `sinav_derslik_id_fkey` · `FOREIGN KEY (derslik_id) REFERENCES derslik(derslik_id) ON DELETE SET NULL`
- `sinav_pkey` · `PRIMARY KEY (sinav_id)`
- `sinav_sinav_id_not_null` · `NOT NULL sinav_id`
- `sinav_sinav_tarihi_not_null` · `NOT NULL sinav_tarihi`
- `sinav_sinav_turu_check` · `CHECK (((sinav_turu)::text = ANY ((ARRAY['Vize'::character varying, 'Final'::character varying, 'Butunleme'::character varying, 'Quiz'::character varying])::text[])))`
- `sinav_sinav_turu_not_null` · `NOT NULL sinav_turu`

### `sinav_itiraz_talebi`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `itiraz_id` | `bigint` | Hayır |
| `sinav_id` | `bigint` | Hayır |
| `ogrenci_id` | `bigint` | Hayır |
| `soru_no` | `varchar` | Evet |
| `aciklama` | `text` | Hayır |
| `durum` | `varchar` | Hayır |

- `sinav_itiraz_talebi_aciklama_not_null` · `NOT NULL aciklama`
- `sinav_itiraz_talebi_durum_check` · `CHECK (((durum)::text = ANY ((ARRAY['BEKLIYOR'::character varying, 'KABUL'::character varying, 'RED'::character varying])::text[])))`
- `sinav_itiraz_talebi_durum_not_null` · `NOT NULL durum`
- `sinav_itiraz_talebi_itiraz_id_not_null` · `NOT NULL itiraz_id`
- `sinav_itiraz_talebi_ogrenci_id_fkey` · `FOREIGN KEY (ogrenci_id) REFERENCES ogrenci_profil(kullanici_id) ON DELETE CASCADE`
- `sinav_itiraz_talebi_ogrenci_id_not_null` · `NOT NULL ogrenci_id`
- `sinav_itiraz_talebi_pkey` · `PRIMARY KEY (itiraz_id)`
- `sinav_itiraz_talebi_sinav_id_fkey` · `FOREIGN KEY (sinav_id) REFERENCES sinav(sinav_id) ON DELETE CASCADE`
- `sinav_itiraz_talebi_sinav_id_not_null` · `NOT NULL sinav_id`

### `yayin_zamanlama`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `zamanlama_id` | `bigint` | Hayır |
| `anahtar_id` | `bigint` | Hayır |
| `planlanan_yayin_zamani` | `timestamptz` | Hayır |
| `yayinlandi_mi` | `boolean` | Hayır |
| `gerceklesen_yayin_zamani` | `timestamptz` | Evet |

- `yayin_zamanlama_anahtar_id_fkey` · `FOREIGN KEY (anahtar_id) REFERENCES cevap_anahtari(anahtar_id) ON DELETE CASCADE`
- `yayin_zamanlama_anahtar_id_key` · `UNIQUE (anahtar_id)`
- `yayin_zamanlama_anahtar_id_not_null` · `NOT NULL anahtar_id`
- `yayin_zamanlama_pkey` · `PRIMARY KEY (zamanlama_id)`
- `yayin_zamanlama_planlanan_yayin_zamani_not_null` · `NOT NULL planlanan_yayin_zamani`
- `yayin_zamanlama_yayinlandi_mi_not_null` · `NOT NULL yayinlandi_mi`
- `yayin_zamanlama_zamanlama_id_not_null` · `NOT NULL zamanlama_id`

## Nesnelerin uygulamadaki kullanımı

Yapı B’den gelen `sp_zamanlanmis_cevap_anahtarlarini_yayinla()`, SQL sınav ve yayın tablolarındakileri yayınlar. REST ile yüklenen `ANSWER_KEY` dokümanlarında yayın kontrolü `DocumentService.publishScheduledAnswerKeys` ve `AnswerKeyProxy` üzerinden yürür. `vw_ders_iptal_ozeti` Yapı B’nin duyuruya bağlı iptal ayrıntılarını gösterir. Çalışan REST uygulamasındaki tarihli oturumlar Academic geçmiş tablolarından okunur.

`mv_ders_aktivite_ozeti` tarihsel aktivite raporudur. Gerektiğinde pgAdmin’de `REFRESH MATERIALIZED VIEW CONCURRENTLY mv_ders_aktivite_ozeti;` ile yenilenir. Güncel admin istatistikleri ana tablolardan hesaplanır.

## Canlı SQL ile önce ve sonra

[pgAdmin sorguları](Canli_SQL_Sorgulari.sql). Sayısal örnekleri canlı istekten dönen kimliklerle değiştirin. Aynı SELECT’i yazma isteğinden önce ve sonra çalıştırın. Nesne tanımlarını PostgreSQL Object Browser veya dosyanın sonundaki pg_get_* sorgularıyla açın.

### `sp_zamanlanmis_cevap_anahtarlarini_yayinla`

Parametresiz Yapı B prosedürü. sinav, cevap_anahtari ve yayin_zamanlama üzerinden vadesi geçen satırları işler, kayıtlı öğrencilere bildirim yazar ve denetim ekler. Örnekte önce yayımlanma false ve gerçek tarih NULL, sonra true ve NOW() bulunur. Canlı Resource REST akışı dokuman tablosu ve DocumentService.publishScheduledAnswerKeys ile ilerler. Prosedür pgAdmin’de yalnızca Yapı B sınav verisiyle kullanılır.

```sql
CREATE OR REPLACE PROCEDURE sp_zamanlanmis_cevap_anahtarlarini_yayinla()
LANGUAGE plpgsql
AS $$
DECLARE
    v_kayit RECORD;
    v_etkilenen_sayi INT := 0;
BEGIN
    FOR v_kayit IN
        SELECT
            yz.zamanlama_id,
            yz.anahtar_id,
            sn.sinav_id,
            sn.sinav_turu,
            ad.acilan_ders_id,
            d.ders_kodu
        FROM yayin_zamanlama yz
        JOIN cevap_anahtari ca ON ca.anahtar_id = yz.anahtar_id
        JOIN sinav sn ON sn.sinav_id = ca.sinav_id
        JOIN acilan_ders ad ON ad.acilan_ders_id = sn.acilan_ders_id
        JOIN ders d ON d.ders_id = ad.ders_id
        WHERE yz.yayinlandi_mi = FALSE
          AND yz.planlanan_yayin_zamani <= NOW()
    LOOP
        UPDATE yayin_zamanlama
           SET yayinlandi_mi = TRUE,
               gerceklesen_yayin_zamani = NOW()
         WHERE zamanlama_id = v_kayit.zamanlama_id;

        INSERT INTO bildirim (
            alici_kullanici_id,
            bildirim_tipi,
            referans_tipi,
            referans_id,
            mesaj,
            okundu_mu
        )
        SELECT
            odk.ogrenci_id,
            'CEVAP_ANAHTARI_YAYINDA',
            'CEVAP_ANAHTARI',
            v_kayit.anahtar_id,
            v_kayit.ders_kodu || ' ' || v_kayit.sinav_turu || ' sinavinin cevap anahtari yayinlandi.',
            FALSE
        FROM ogrenci_ders_kayit odk
       WHERE odk.acilan_ders_id = v_kayit.acilan_ders_id
         AND odk.durum = 'AKTIF';

        v_etkilenen_sayi := v_etkilenen_sayi + 1;
    END LOOP;

    INSERT INTO denetim_kaydi (
        kullanici_id,
        islem_tipi,
        hedef_tablo,
        hedef_id,
        yeni_deger_json
    )
    VALUES (
        NULL,
        'CEVAP_ANAHTARI_TOPLU_YAYIN',
        'yayin_zamanlama',
        NULL,
        jsonb_build_object(
            'yayinlanan_kayit_sayisi', v_etkilenen_sayi,
            'calisma_zamani', NOW()
        )
    );
END;
$$;
```

### `vw_ders_iptal_ozeti`

Parametresiz rapor. Ders Iptali türündeki duyuruya ders_iptal_detay ve derslik bilgisi ekler. Duyuru öncesinde satır yokken uygun duyuru eklendiğinde rapora gelir. Academic oturum iptali API’si ders_oturumu/geçmiş tablolarını kullanır.

```sql
CREATE OR REPLACE VIEW vw_ders_iptal_ozeti AS
SELECT
    dd.duyuru_id,
    ad.acilan_ders_id,
    d.ders_kodu,
    ad.sube_kodu,
    dd.baslik,
    did.iptal_edilen_tarih,
    did.iptal_nedeni,
    did.telafi_tarihi,
    COALESCE(dl.bina_adi || ' - ' || dl.oda_kodu, 'Henuz Belirlenmedi') AS telafi_dersligi,
    dd.olusturma_tarihi
FROM ders_duyuru dd
JOIN acilan_ders ad ON ad.acilan_ders_id = dd.acilan_ders_id
JOIN ders d ON d.ders_id = ad.ders_id
LEFT JOIN ders_iptal_detay did ON did.duyuru_id = dd.duyuru_id
LEFT JOIN derslik dl ON dl.derslik_id = did.telafi_derslik_id
WHERE dd.duyuru_tipi = 'Ders Iptali';
```

### `mv_ders_aktivite_ozeti`

Ders, dönem, kayıt, soru, cevap ve onaylı doküman sayılarının alınmış kopyasıdır. Önce dahili değerler eski snapshot’ı gösterir. REFRESH MATERIALIZED VIEW CONCURRENTLY sonrasında yeni sayılar görünür. Güncel admin HTTP raporları doğrudan ilgili tablolardan hesaplandığı için bu nesne SQL raporu olarak gösterilir.

```sql
CREATE MATERIALIZED VIEW mv_ders_aktivite_ozeti AS
SELECT
    ad.acilan_ders_id,
    d.ders_kodu,
    d.ders_adi,
    adon.yil,
    adon.donem_tipi,
    (adon.yil::TEXT || ' ' || adon.donem_tipi) AS donem_etiketi,
    COUNT(DISTINCT odk.ogrenci_id) FILTER (WHERE odk.durum = 'AKTIF') AS aktif_ogrenci_sayisi,
    COUNT(DISTINCT s.soru_id) FILTER (WHERE s.durum <> 'GIZLENDI') AS toplam_soru_sayisi,
    COUNT(DISTINCT c.cevap_id) AS toplam_cevap_sayisi,
    COUNT(DISTINCT dok.dokuman_id) FILTER (WHERE dok.onay_durumu = 'ONAYLANDI') AS onayli_dokuman_sayisi,
    NOW() AS son_yenilenme_zamani
FROM acilan_ders ad
JOIN ders d ON d.ders_id = ad.ders_id
JOIN akademik_donem adon ON adon.donem_id = ad.donem_id
LEFT JOIN ogrenci_ders_kayit odk ON odk.acilan_ders_id = ad.acilan_ders_id
LEFT JOIN soru s ON s.acilan_ders_id = ad.acilan_ders_id
LEFT JOIN cevap c ON c.soru_id = s.soru_id
LEFT JOIN dokuman dok ON dok.acilan_ders_id = ad.acilan_ders_id
GROUP BY
    ad.acilan_ders_id,
    d.ders_kodu,
    d.ders_adi,
    adon.yil,
    adon.donem_tipi;
```

