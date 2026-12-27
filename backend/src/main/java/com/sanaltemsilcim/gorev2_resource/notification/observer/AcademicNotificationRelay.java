package com.sanaltemsilcim.gorev2_resource.notification.observer;

import com.sanaltemsilcim.common.CourseEvent;
import com.sanaltemsilcim.gorev2_resource.notification.adapter.InAppNotificationSender;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class AcademicNotificationRelay {
    private final JdbcTemplate jdbc;
    private final AcademicAccess access;
    private final InAppNotificationSender sender;

    public AcademicNotificationRelay(
            JdbcTemplate jdbc, AcademicAccess access, InAppNotificationSender sender) {
        this.jdbc = jdbc;
        this.access = access;
        this.sender = sender;
    }

    @Async
    // TASARIM KALIBI | Observer | CourseEvent olayını ders işlemi başarıyla tamamlandıktan sonra
    // alıp bildirim kaydını işler.
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void academic(CourseEvent event) {
        deliver(event.getOlayId());
    }

    @Scheduled(fixedDelayString = "${app.academic-notification.delay-ms:5000}")
    @Transactional
    public void retry() {
        deliver(null);
    }

    private void deliver(Long olayId) {
        var bekleyen =
                jdbc.query(
                        """
with hazir as (
    select olay_id from akademik_bildirim_olayi where teslim_zamani is null
        and (cast(? as bigint) is null or olay_id=?)
    order by olay_id limit 25 for update skip locked
)
update akademik_bildirim_olayi o set teslim_zamani=now() from hazir h where o.olay_id=h.olay_id
returning o.acilan_ders_id,o.referans_id,o.tip,o.baslik,o.mesaj
""",
                        (rs, i) ->
                                new Delivery(
                                        rs.getLong(1),
                                        rs.getLong(2),
                                        rs.getString(3),
                                        rs.getString(4),
                                        rs.getString(5)),
                        olayId,
                        olayId);
        for (Delivery olay : bekleyen) {
            for (Long alici : access.recipients(olay.getDers())) {
                sender.send(
                        alici,
                        olay.getBaslik(),
                        olay.getMesaj(),
                        olay.getTip(),
                        olay.getReferans());
            }
        }
    }

    private static class Delivery {
        private long ders;
        private long referans;
        private String tip;
        private String baslik;
        private String mesaj;

        public Delivery() {}

        public Delivery(long ders, long referans, String tip, String baslik, String mesaj) {
            this.ders = ders;
            this.referans = referans;
            this.tip = tip;
            this.baslik = baslik;
            this.mesaj = mesaj;
        }

        public long getDers() {
            return ders;
        }

        public void setDers(long ders) {
            this.ders = ders;
        }

        public long getReferans() {
            return referans;
        }

        public void setReferans(long referans) {
            this.referans = referans;
        }

        public String getTip() {
            return tip;
        }

        public void setTip(String tip) {
            this.tip = tip;
        }

        public String getBaslik() {
            return baslik;
        }

        public void setBaslik(String baslik) {
            this.baslik = baslik;
        }

        public String getMesaj() {
            return mesaj;
        }

        public void setMesaj(String mesaj) {
            this.mesaj = mesaj;
        }
    }
}
