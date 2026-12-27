package com.sanaltemsilcim.gorev4_academic.catalog;

import jakarta.validation.constraints.*;

public final class CatalogInput {
    private CatalogInput() {}

    public static class Faculty {
        @NotBlank
        @Size(max = 150)
        private String ad;

        public Faculty() {}

        public Faculty(String ad) {
            this.ad = ad;
        }

        public String getAd() {
            return ad;
        }

        public void setAd(String ad) {
            this.ad = ad;
        }
    }

    public static class Department {
        @Positive private long fakulteId;

        @NotBlank
        @Size(max = 150)
        private String ad;

        @NotBlank
        @Size(max = 20)
        private String kod;

        public Department() {}

        public Department(long fakulteId, String ad, String kod) {
            this.fakulteId = fakulteId;
            this.ad = ad;
            this.kod = kod;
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

        public String getKod() {
            return kod;
        }

        public void setKod(String kod) {
            this.kod = kod;
        }
    }

    public static class SchoolClass {
        @Positive private long bolumId;

        @NotBlank
        @Size(max = 100)
        private String ad;

        @Min(1)
        @Max(8)
        private int duzey;

        @Positive private Long danismanId;

        public SchoolClass() {}

        public SchoolClass(long bolumId, String ad, int duzey, Long danismanId) {
            this.bolumId = bolumId;
            this.ad = ad;
            this.duzey = duzey;
            this.danismanId = danismanId;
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

    public static class Room {
        @NotBlank
        @Size(max = 100)
        private String bina;

        @NotBlank
        @Size(max = 30)
        private String oda;

        @Positive private int kapasite;

        public Room() {}

        public Room(String bina, String oda, int kapasite) {
            this.bina = bina;
            this.oda = oda;
            this.kapasite = kapasite;
        }

        public String getBina() {
            return bina;
        }

        public void setBina(String bina) {
            this.bina = bina;
        }

        public String getOda() {
            return oda;
        }

        public void setOda(String oda) {
            this.oda = oda;
        }

        public int getKapasite() {
            return kapasite;
        }

        public void setKapasite(int kapasite) {
            this.kapasite = kapasite;
        }
    }

    public static class Course {
        @Positive private long bolumId;

        @NotBlank
        @Size(max = 25)
        private String kod;

        @NotBlank
        @Size(max = 150)
        private String ad;

        @Min(0)
        @Max(32767)
        private int kredi;

        @Min(0)
        @Max(32767)
        private int akts;

        public Course() {}

        public Course(long bolumId, String kod, String ad, int kredi, int akts) {
            this.bolumId = bolumId;
            this.kod = kod;
            this.ad = ad;
            this.kredi = kredi;
            this.akts = akts;
        }

        public long getBolumId() {
            return bolumId;
        }

        public void setBolumId(long bolumId) {
            this.bolumId = bolumId;
        }

        public String getKod() {
            return kod;
        }

        public void setKod(String kod) {
            this.kod = kod;
        }

        public String getAd() {
            return ad;
        }

        public void setAd(String ad) {
            this.ad = ad;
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

    public enum SemesterType {
        Guz,
        Bahar,
        Yaz
    }

    public static class Semester {
        @Min(2000)
        @Max(9999)
        private int yil;

        @NotNull private SemesterType tip;

        public Semester() {}

        public Semester(int yil, SemesterType tip) {
            this.yil = yil;
            this.tip = tip;
        }

        public int getYil() {
            return yil;
        }

        public void setYil(int yil) {
            this.yil = yil;
        }

        public SemesterType getTip() {
            return tip;
        }

        public void setTip(SemesterType tip) {
            this.tip = tip;
        }
    }
}
