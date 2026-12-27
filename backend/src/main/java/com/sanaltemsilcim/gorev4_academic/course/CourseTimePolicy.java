package com.sanaltemsilcim.gorev4_academic.course;

import static com.sanaltemsilcim.common.ApiProblem.*;
import com.sanaltemsilcim.gorev4_academic.catalog.CatalogRepository;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Component;

/** Zaman aralıkları ve oda kapasitesi aynı işlem kilidinin altında denetlenir. */
@Component
public class CourseTimePolicy {
    private final CatalogRepository data;

    public CourseTimePolicy(CatalogRepository data) { this.data=data; }

    void checkSchedule(long ders,long id,long oda,String gun,LocalTime bas,LocalTime bit) {
        if (!bit.isAfter(bas)) throw invalid("Bitiş saati başlangıçtan sonra olmalıdır.");
        requireRoom(ders,oda);
        if (data.exists("""
                select 1 from ders_programi p join acilan_ders diger using(acilan_ders_id)
                join acilan_ders hedef on hedef.acilan_ders_id=? and hedef.donem_id=diger.donem_id
                where p.program_id<>? and p.gun=? and p.baslangic_saati<? and ?<p.bitis_saati
                    and diger.aktif_mi and (p.derslik_id=? or diger.akademisyen_id=hedef.akademisyen_id or exists(
                        select 1 from ogrenci_ders_kayit a join ogrenci_ders_kayit b using(ogrenci_id)
                        where a.acilan_ders_id=hedef.acilan_ders_id and b.acilan_ders_id=diger.acilan_ders_id
                            and a.durum='AKTIF' and b.durum='AKTIF'))
                """,ders,id,gun,bit,bas,oda)) throw conflict("Haftalık programda derslik, akademisyen veya öğrenci çakışması var.");
    }

    void checkSession(long ders,long id,long oda,OffsetDateTime bas,OffsetDateTime bit) {
        if (!bit.isAfter(bas)) throw invalid("Bitiş zamanı başlangıçtan sonra olmalıdır.");
        requireRoom(ders,oda);
        if (data.exists("""
                select 1 from ders_oturumu o join acilan_ders diger using(acilan_ders_id)
                join acilan_ders hedef on hedef.acilan_ders_id=?
                where diger.aktif_mi and o.oturum_id<>? and o.durum in ('PLANLANDI','YAPILACAK','ERTELENDI')
                    and o.baslangic<? and ?<o.bitis and (o.derslik_id=? or
                    diger.akademisyen_id=hedef.akademisyen_id or exists(
                      select 1 from ogrenci_ders_kayit a join ogrenci_ders_kayit b using(ogrenci_id)
                      where a.acilan_ders_id=hedef.acilan_ders_id and b.acilan_ders_id=diger.acilan_ders_id
                        and a.durum='AKTIF' and b.durum='AKTIF'))
                """,ders,id,bit,bas,oda)) throw conflict("Oturumda derslik, akademisyen veya öğrenci çakışması var.");
    }

    private void requireRoom(long ders,long oda) {
        if (!data.exists("select 1 from derslik l join acilan_ders d on d.acilan_ders_id=? where l.derslik_id=? and l.kapasite>=d.kontenjan",ders,oda)) {
            throw invalid("Derslik mevcut olmalı ve ders kontenjanını karşılamalıdır.");
        }
    }
}
