# Görev 1 · Communication veritabanı

8 tablo. [ER diyagramı](diagrams/ER.svg) · [Veritabanı şeması](../../database/complete_schema.sql)

## SQL nesneleri

- `CREATE INDEX idx_duyuru_yayin_bekleyen`
- `CREATE INDEX idx_soru_ders_tarih`
- `CREATE INDEX idx_soru_yazar`
- `CREATE INDEX idx_cevap_soru_tarih`
- `CREATE INDEX idx_benzer_soru_kaynak_skor`
- `CREATE INDEX idx_duyuru_ders_tarih`
- `CREATE OR REPLACE FUNCTION fn_resmi_cevap_soru_durumu_guncelle`
- `CREATE TRIGGER trg_cevap_soru_durumu`
- `CREATE OR REPLACE FUNCTION fn_anonim_soru_takma_ad_ata`
- `CREATE TRIGGER trg_soru_anonim_takma_ad`
- `CREATE OR REPLACE FUNCTION fn_soru_net_oy`
- `CREATE OR REPLACE VIEW vw_ders_soru_ozeti`

### `benzer_soru_eslesme`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `eslesme_id` | `bigint` | Hayır |
| `kaynak_soru_id` | `bigint` | Hayır |
| `hedef_soru_id` | `bigint` | Hayır |
| `benzerlik_skoru` | `numeric` | Hayır |
| `algoritma_versiyonu` | `varchar` | Hayır |
| `kullanici_onayladi_mi` | `boolean` | Evet |

- `benzer_soru_eslesme_algoritma_versiyonu_not_null` · `NOT NULL algoritma_versiyonu`
- `benzer_soru_eslesme_benzerlik_skoru_check` · `CHECK (((benzerlik_skoru >= 0.0000) AND (benzerlik_skoru <= 1.0000)))`
- `benzer_soru_eslesme_benzerlik_skoru_not_null` · `NOT NULL benzerlik_skoru`
- `benzer_soru_eslesme_check` · `CHECK ((kaynak_soru_id <> hedef_soru_id))`
- `benzer_soru_eslesme_eslesme_id_not_null` · `NOT NULL eslesme_id`
- `benzer_soru_eslesme_hedef_soru_id_fkey` · `FOREIGN KEY (hedef_soru_id) REFERENCES soru(soru_id) ON DELETE CASCADE`
- `benzer_soru_eslesme_hedef_soru_id_not_null` · `NOT NULL hedef_soru_id`
- `benzer_soru_eslesme_kaynak_soru_id_fkey` · `FOREIGN KEY (kaynak_soru_id) REFERENCES soru(soru_id) ON DELETE CASCADE`
- `benzer_soru_eslesme_kaynak_soru_id_hedef_soru_id_key` · `UNIQUE (kaynak_soru_id, hedef_soru_id)`
- `benzer_soru_eslesme_kaynak_soru_id_not_null` · `NOT NULL kaynak_soru_id`
- `benzer_soru_eslesme_pkey` · `PRIMARY KEY (eslesme_id)`

### `cevap`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `cevap_id` | `bigint` | Hayır |
| `soru_id` | `bigint` | Hayır |
| `yazar_kullanici_id` | `bigint` | Hayır |
| `icerik` | `text` | Hayır |
| `resmi_cevap_mi` | `boolean` | Hayır |
| `onaylandi_mi` | `boolean` | Hayır |
| `olusturma_tarihi` | `timestamptz` | Hayır |

- `cevap_cevap_id_not_null` · `NOT NULL cevap_id`
- `cevap_icerik_not_null` · `NOT NULL icerik`
- `cevap_olusturma_tarihi_not_null` · `NOT NULL olusturma_tarihi`
- `cevap_onaylandi_mi_not_null` · `NOT NULL onaylandi_mi`
- `cevap_pkey` · `PRIMARY KEY (cevap_id)`
- `cevap_resmi_cevap_mi_not_null` · `NOT NULL resmi_cevap_mi`
- `cevap_soru_id_fkey` · `FOREIGN KEY (soru_id) REFERENCES soru(soru_id) ON DELETE CASCADE`
- `cevap_soru_id_not_null` · `NOT NULL soru_id`
- `cevap_yazar_kullanici_id_fkey` · `FOREIGN KEY (yazar_kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE RESTRICT`
- `cevap_yazar_kullanici_id_not_null` · `NOT NULL yazar_kullanici_id`

### `cevap_oylama`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `oy_id` | `bigint` | Hayır |
| `cevap_id` | `bigint` | Hayır |
| `kullanici_id` | `bigint` | Hayır |
| `faydali_mi` | `boolean` | Hayır |

- `cevap_oylama_cevap_id_fkey` · `FOREIGN KEY (cevap_id) REFERENCES cevap(cevap_id) ON DELETE CASCADE`
- `cevap_oylama_cevap_id_kullanici_id_key` · `UNIQUE (cevap_id, kullanici_id)`
- `cevap_oylama_cevap_id_not_null` · `NOT NULL cevap_id`
- `cevap_oylama_faydali_mi_not_null` · `NOT NULL faydali_mi`
- `cevap_oylama_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE CASCADE`
- `cevap_oylama_kullanici_id_not_null` · `NOT NULL kullanici_id`
- `cevap_oylama_oy_id_not_null` · `NOT NULL oy_id`
- `cevap_oylama_pkey` · `PRIMARY KEY (oy_id)`

### `ders_duyuru`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `duyuru_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `olusturan_id` | `bigint` | Hayır |
| `duyuru_tipi` | `varchar` | Hayır |
| `baslik` | `varchar` | Hayır |
| `icerik` | `text` | Hayır |
| `olusturma_tarihi` | `timestamptz` | Hayır |
| `yayin_zamani` | `timestamptz` | Hayır |
| `bildirim_gonderildi` | `boolean` | Hayır |

- `ders_duyuru_acilan_ders_id_fkey` · `FOREIGN KEY (acilan_ders_id) REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE`
- `ders_duyuru_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `ders_duyuru_baslik_not_null` · `NOT NULL baslik`
- `ders_duyuru_bildirim_gonderildi_not_null` · `NOT NULL bildirim_gonderildi`
- `ders_duyuru_duyuru_id_not_null` · `NOT NULL duyuru_id`
- `ders_duyuru_duyuru_tipi_check` · `CHECK (((duyuru_tipi)::text = ANY ((ARRAY['Ders Iptali'::character varying, 'Telafi Dersi'::character varying, 'Genel'::character varying])::text[])))`
- `ders_duyuru_duyuru_tipi_not_null` · `NOT NULL duyuru_tipi`
- `ders_duyuru_icerik_not_null` · `NOT NULL icerik`
- `ders_duyuru_olusturan_id_fkey` · `FOREIGN KEY (olusturan_id) REFERENCES kullanici(kullanici_id) ON DELETE RESTRICT`
- `ders_duyuru_olusturan_id_not_null` · `NOT NULL olusturan_id`
- `ders_duyuru_olusturma_tarihi_not_null` · `NOT NULL olusturma_tarihi`
- `ders_duyuru_pkey` · `PRIMARY KEY (duyuru_id)`
- `ders_duyuru_yayin_zamani_not_null` · `NOT NULL yayin_zamani`

### `soru`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `soru_id` | `bigint` | Hayır |
| `acilan_ders_id` | `bigint` | Hayır |
| `yazar_ogrenci_id` | `bigint` | Hayır |
| `baslik` | `varchar` | Hayır |
| `icerik` | `text` | Hayır |
| `anonim_mi` | `boolean` | Hayır |
| `takma_ad` | `varchar` | Evet |
| `durum` | `varchar` | Hayır |
| `olusturma_tarihi` | `timestamptz` | Hayır |

- `soru_acilan_ders_id_fkey` · `FOREIGN KEY (acilan_ders_id) REFERENCES acilan_ders(acilan_ders_id) ON DELETE CASCADE`
- `soru_acilan_ders_id_not_null` · `NOT NULL acilan_ders_id`
- `soru_anonim_mi_not_null` · `NOT NULL anonim_mi`
- `soru_baslik_not_null` · `NOT NULL baslik`
- `soru_durum_check` · `CHECK (((durum)::text = ANY ((ARRAY['ACIK'::character varying, 'CEVAPLANDI'::character varying, 'KAPALI'::character varying, 'GIZLENDI'::character varying])::text[])))`
- `soru_durum_not_null` · `NOT NULL durum`
- `soru_icerik_not_null` · `NOT NULL icerik`
- `soru_olusturma_tarihi_not_null` · `NOT NULL olusturma_tarihi`
- `soru_pkey` · `PRIMARY KEY (soru_id)`
- `soru_soru_id_not_null` · `NOT NULL soru_id`
- `soru_yazar_ogrenci_id_fkey` · `FOREIGN KEY (yazar_ogrenci_id) REFERENCES ogrenci_profil(kullanici_id) ON DELETE RESTRICT`
- `soru_yazar_ogrenci_id_not_null` · `NOT NULL yazar_ogrenci_id`

### `soru_etiket`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `etiket_id` | `bigint` | Hayır |
| `etiket_adi` | `varchar` | Hayır |

- `soru_etiket_etiket_adi_key` · `UNIQUE (etiket_adi)`
- `soru_etiket_etiket_adi_not_null` · `NOT NULL etiket_adi`
- `soru_etiket_etiket_id_not_null` · `NOT NULL etiket_id`
- `soru_etiket_pkey` · `PRIMARY KEY (etiket_id)`

### `soru_etiket_iliski`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `soru_id` | `bigint` | Hayır |
| `etiket_id` | `bigint` | Hayır |

- `soru_etiket_iliski_etiket_id_fkey` · `FOREIGN KEY (etiket_id) REFERENCES soru_etiket(etiket_id) ON DELETE RESTRICT`
- `soru_etiket_iliski_etiket_id_not_null` · `NOT NULL etiket_id`
- `soru_etiket_iliski_pkey` · `PRIMARY KEY (soru_id, etiket_id)`
- `soru_etiket_iliski_soru_id_fkey` · `FOREIGN KEY (soru_id) REFERENCES soru(soru_id) ON DELETE CASCADE`
- `soru_etiket_iliski_soru_id_not_null` · `NOT NULL soru_id`

### `soru_oylama`

| Kolon | Tip | Boş değer |
| --- | --- | --- |
| `oy_id` | `bigint` | Hayır |
| `soru_id` | `bigint` | Hayır |
| `kullanici_id` | `bigint` | Hayır |
| `oy_tipi` | `smallint` | Hayır |

- `soru_oylama_kullanici_id_fkey` · `FOREIGN KEY (kullanici_id) REFERENCES kullanici(kullanici_id) ON DELETE CASCADE`
- `soru_oylama_kullanici_id_not_null` · `NOT NULL kullanici_id`
- `soru_oylama_oy_id_not_null` · `NOT NULL oy_id`
- `soru_oylama_oy_tipi_check` · `CHECK ((oy_tipi = ANY (ARRAY['-1'::integer, 1])))`
- `soru_oylama_oy_tipi_not_null` · `NOT NULL oy_tipi`
- `soru_oylama_pkey` · `PRIMARY KEY (oy_id)`
- `soru_oylama_soru_id_fkey` · `FOREIGN KEY (soru_id) REFERENCES soru(soru_id) ON DELETE CASCADE`
- `soru_oylama_soru_id_kullanici_id_key` · `UNIQUE (soru_id, kullanici_id)`
- `soru_oylama_soru_id_not_null` · `NOT NULL soru_id`

## Nesnelerin uygulamadaki kullanımı

`fn_soru_net_oy(1)` soru oylarını hesaplar. `vw_ders_soru_ozeti` görünümü anonim sorunun yazarını maskeler ve cevap sayısını verir. `trg_soru_anonim_takma_ad` soru eklenirken takma adı yazar. `trg_cevap_soru_durumu` resmî bir cevap gelince açık soruyu cevaplandı olarak işaretler. `idx_duyuru_yayin_bekleyen`, yayın görevinin bekleyen duyuruları bulmasını destekler.

## Canlı SQL ile önce ve sonra

[pgAdmin sorguları](Canli_SQL_Sorgulari.sql). Sayısal örnekleri canlı istekten dönen kimliklerle değiştirin. Aynı SELECT’i yazma isteğinden önce ve sonra çalıştırın. Nesne tanımlarını PostgreSQL Object Browser veya dosyanın sonundaki pg_get_* sorgularıyla açın.

### `fn_soru_net_oy`

BIGINT soru kimliği alır. soru_oylama içinde oy_tipi toplamını verir. Hiç oy yokken 0, artı oy eklenince 1 örneği görülebilir. Java soru okuması repository kullanır; bu fonksiyon doğrudan vw_ders_soru_ozeti tarafından çağrılır. Oyun cevap sayısına göre çoğalmasını önlemek için bağımsız SQL toplamı kullanılır.

```sql
CREATE OR REPLACE FUNCTION fn_soru_net_oy(p_soru_id BIGINT)
RETURNS BIGINT
LANGUAGE sql
STABLE
AS $$
    SELECT COALESCE(SUM(oy_tipi), 0)
    FROM soru_oylama
    WHERE soru_id = p_soru_id;
$$;
```

### `trg_soru_anonim_takma_ad`

Parametre almaz, trigger fonksiyonuna NEW satırı gelir. INSERT’ten hemen önce anonim soru varsa takma ad üretir. Örnek önce anonim_mi=true ve takma_ad=NULL, sonra takma_ad=AnonimOgrenci_21. Normal soruda boş kalır. QuestionService.createQuestion JPA yazımı dolaylı olarak çalıştırır.

```sql
CREATE TRIGGER trg_soru_anonim_takma_ad
BEFORE INSERT ON soru
FOR EACH ROW
EXECUTE FUNCTION fn_anonim_soru_takma_ad_ata();
```

### `fn_anonim_soru_takma_ad_ata`

Trigger’ın kullandığı satır fonksiyonu. NEW alanlarını aynı INSERT işleminde düzenler. API anonim kimlik DTO kontrolünü ayrıca uygular.

```sql
CREATE OR REPLACE FUNCTION fn_anonim_soru_takma_ad_ata()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF NEW.anonim_mi = TRUE THEN
        IF NEW.takma_ad IS NULL OR btrim(NEW.takma_ad) = '' THEN
            NEW.takma_ad := 'AnonimOgrenci_' || COALESCE(NEW.soru_id::TEXT, floor(random() * 9000 + 1000)::INT::TEXT);
        END IF;
    ELSE
        NEW.takma_ad := NULL;
    END IF;

    RETURN NEW;
END;
$$;
```

### `trg_cevap_soru_durumu`

Cevap INSERT sonrasında çalışır. QuestionService.answerQuestion üzerinden resmî yanıt gelince ACIK → CEVAPLANDI sonucu görülür. Trigger doğrudan PostgreSQL yazımında da aynı kuralı uygular.

```sql
CREATE TRIGGER trg_cevap_soru_durumu
AFTER INSERT ON cevap
FOR EACH ROW
EXECUTE FUNCTION fn_resmi_cevap_soru_durumu_guncelle();
```

### `fn_resmi_cevap_soru_durumu_guncelle`

Parametre yok, NEW cevabı taşır. Resmî veya onaylanmış cevabı algılar ve yalnızca ACIK soruyu günceller. Önce soru.durum ACIK, başarılı insert sonrası CEVAPLANDI.

```sql
CREATE OR REPLACE FUNCTION fn_resmi_cevap_soru_durumu_guncelle()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF NEW.resmi_cevap_mi = TRUE OR NEW.onaylandi_mi = TRUE THEN
        UPDATE soru
           SET durum = 'CEVAPLANDI'
         WHERE soru_id = NEW.soru_id
           AND durum = 'ACIK';
    END IF;

    RETURN NEW;
END;
$$;
```

### `vw_ders_soru_ozeti`

Parametre almaz, WHERE ile soru veya ders filtrelenir. soru, ders, kullanıcı ve cevap verisinden anonim yazar ve sayaçları üretir. Java DTO’dan ayrı bir pgAdmin raporudur. 1 net oya 2 cevap olduğunda net_oy=1 ve cevap_sayisi=2 görünür.

```sql
CREATE OR REPLACE VIEW vw_ders_soru_ozeti AS
SELECT
    s.soru_id,
    ad.acilan_ders_id,
    d.ders_kodu,
    d.ders_adi,
    s.baslik,
    CASE
        WHEN s.anonim_mi THEN COALESCE(s.takma_ad, 'Anonim Ogrenci')
        ELSE k.ad || ' ' || k.soyad
    END AS soru_sahibi,
    s.anonim_mi,
    s.durum,
    fn_soru_net_oy(s.soru_id) AS net_oy,
    (SELECT COUNT(*) FROM cevap c WHERE c.soru_id = s.soru_id) AS cevap_sayisi,
    s.olusturma_tarihi
FROM soru s
JOIN acilan_ders ad ON ad.acilan_ders_id = s.acilan_ders_id
JOIN ders d ON d.ders_id = ad.ders_id
JOIN kullanici k ON k.kullanici_id = s.yazar_ogrenci_id
WHERE s.durum <> 'GIZLENDI';
```

