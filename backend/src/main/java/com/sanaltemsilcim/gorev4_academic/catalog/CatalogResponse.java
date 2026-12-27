package com.sanaltemsilcim.gorev4_academic.catalog;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

public final class CatalogResponse {
    private CatalogResponse() {}

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class FacultyView {
        private long fakulteId;
        private String ad;

        public FacultyView() {}

        public FacultyView(long fakulteId, String ad) {
            this.fakulteId = fakulteId;
            this.ad = ad;
        }

        public long getFakulteId() {
            return fakulteId;
        }

        public void setFakulteId(long fakulteId) {
            this.fakulteId = fakulteId;
        }

        public String getAd() {
            return ad;
        }

        public void setAd(String ad) {
            this.ad = ad;
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class DepartmentView {
        private long bolumId;
        private long fakulteId;
        private String ad;
        private String bolumKodu;

        public DepartmentView() {}

        public DepartmentView(long bolumId, long fakulteId, String ad, String bolumKodu) {
            this.bolumId = bolumId;
            this.fakulteId = fakulteId;
            this.ad = ad;
            this.bolumKodu = bolumKodu;
        }

        public long getBolumId() {
            return bolumId;
        }

        public void setBolumId(long bolumId) {
            this.bolumId = bolumId;
        }

        public long getFakulteId() {
            return fakulteId;
        }

        public void setFakulteId(long fakulteId) {
            this.fakulteId = fakulteId;
        }

        public String getAd() {
            return ad;
        }

        public void setAd(String ad) {
            this.ad = ad;
        }

        public String getBolumKodu() {
            return bolumKodu;
        }

        public void setBolumKodu(String bolumKodu) {
            this.bolumKodu = bolumKodu;
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class RoomView {
        private long derslikId;
        private String binaAdi;
        private String odaKodu;
        private int kapasite;

        public RoomView() {}

        public RoomView(long derslikId, String binaAdi, String odaKodu, int kapasite) {
            this.derslikId = derslikId;
            this.binaAdi = binaAdi;
            this.odaKodu = odaKodu;
            this.kapasite = kapasite;
        }

        public long getDerslikId() {
            return derslikId;
        }

        public void setDerslikId(long derslikId) {
            this.derslikId = derslikId;
        }

        public String getBinaAdi() {
            return binaAdi;
        }

        public void setBinaAdi(String binaAdi) {
            this.binaAdi = binaAdi;
        }

        public String getOdaKodu() {
            return odaKodu;
        }

        public void setOdaKodu(String odaKodu) {
            this.odaKodu = odaKodu;
        }

        public int getKapasite() {
            return kapasite;
        }

        public void setKapasite(int kapasite) {
            this.kapasite = kapasite;
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class CourseView {
        private long dersId;
        private long bolumId;
        private String dersKodu;
        private String dersAdi;
        private int kredi;
        private int akts;

        public CourseView() {}

        public CourseView(
                long dersId, long bolumId, String dersKodu, String dersAdi, int kredi, int akts) {
            this.dersId = dersId;
            this.bolumId = bolumId;
            this.dersKodu = dersKodu;
            this.dersAdi = dersAdi;
            this.kredi = kredi;
            this.akts = akts;
        }

        public long getDersId() {
            return dersId;
        }

        public void setDersId(long dersId) {
            this.dersId = dersId;
        }

        public long getBolumId() {
            return bolumId;
        }

        public void setBolumId(long bolumId) {
            this.bolumId = bolumId;
        }

        public String getDersKodu() {
            return dersKodu;
        }

        public void setDersKodu(String dersKodu) {
            this.dersKodu = dersKodu;
        }

        public String getDersAdi() {
            return dersAdi;
        }

        public void setDersAdi(String dersAdi) {
            this.dersAdi = dersAdi;
        }

        public int getKredi() {
            return kredi;
        }

        public void setKredi(int kredi) {
            this.kredi = kredi;
        }

        public int getAkts() {
            return akts;
        }

        public void setAkts(int akts) {
            this.akts = akts;
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class SemesterView {
        private long donemId;
        private int yil;
        private String donemTipi;
        private boolean aktifMi;

        public SemesterView() {}

        public SemesterView(long donemId, int yil, String donemTipi, boolean aktifMi) {
            this.donemId = donemId;
            this.yil = yil;
            this.donemTipi = donemTipi;
            this.aktifMi = aktifMi;
        }

        public long getDonemId() {
            return donemId;
        }

        public void setDonemId(long donemId) {
            this.donemId = donemId;
        }

        public int getYil() {
            return yil;
        }

        public void setYil(int yil) {
            this.yil = yil;
        }

        public String getDonemTipi() {
            return donemTipi;
        }

        public void setDonemTipi(String donemTipi) {
            this.donemTipi = donemTipi;
        }

        public boolean isAktifMi() {
            return aktifMi;
        }

        public void setAktifMi(boolean aktifMi) {
            this.aktifMi = aktifMi;
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class ClassView {
        private long sinifId;
        private long bolumId;
        private String ad;
        private int duzey;
        private Long danismanId;

        public ClassView() {}

        public ClassView(long sinifId, long bolumId, String ad, int duzey, Long danismanId) {
            this.sinifId = sinifId;
            this.bolumId = bolumId;
            this.ad = ad;
            this.duzey = duzey;
            this.danismanId = danismanId;
        }

        public long getSinifId() {
            return sinifId;
        }

        public void setSinifId(long sinifId) {
            this.sinifId = sinifId;
        }

        public long getBolumId() {
            return bolumId;
        }

        public void setBolumId(long bolumId) {
            this.bolumId = bolumId;
        }

        public String getAd() {
            return ad;
        }

        public void setAd(String ad) {
            this.ad = ad;
        }

        public int getDuzey() {
            return duzey;
        }

        public void setDuzey(int duzey) {
            this.duzey = duzey;
        }

        public Long getDanismanId() {
            return danismanId;
        }

        public void setDanismanId(Long danismanId) {
            this.danismanId = danismanId;
        }
    }
}
