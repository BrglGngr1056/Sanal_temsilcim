package com.sanaltemsilcim.gorev4_academic.user;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.time.Instant;
import java.util.List;

public final class AccountResponse {
    private AccountResponse() {}

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public static class Profile {
        private long kullaniciId;
        private String okulNoVeyaSicil;
        private String ad;
        private String soyad;
        private String kurumsalEposta;
        private boolean aktifMi;
        private Long bolumId;
        private Long danismanId;
        private Integer sinifDuzeyi;
        private Integer girisYili;
        private String unvan;
        private String ofisNo;
        private List<String> roller;

        public Profile() {}

        public Profile(
                long kullaniciId,
                String okulNoVeyaSicil,
                String ad,
                String soyad,
                String kurumsalEposta,
                boolean aktifMi,
                Long bolumId,
                Long danismanId,
                Integer sinifDuzeyi,
                Integer girisYili,
                String unvan,
                String ofisNo,
                List<String> roller) {
            this.kullaniciId = kullaniciId;
            this.okulNoVeyaSicil = okulNoVeyaSicil;
            this.ad = ad;
            this.soyad = soyad;
            this.kurumsalEposta = kurumsalEposta;
            this.aktifMi = aktifMi;
            this.bolumId = bolumId;
            this.danismanId = danismanId;
            this.sinifDuzeyi = sinifDuzeyi;
            this.girisYili = girisYili;
            this.unvan = unvan;
            this.ofisNo = ofisNo;
            this.roller = roller;
        }

        public long getKullaniciId() {
            return kullaniciId;
        }

        public void setKullaniciId(long kullaniciId) {
            this.kullaniciId = kullaniciId;
        }

        public String getOkulNoVeyaSicil() {
            return okulNoVeyaSicil;
        }

        public void setOkulNoVeyaSicil(String okulNoVeyaSicil) {
            this.okulNoVeyaSicil = okulNoVeyaSicil;
        }

        public String getAd() {
            return ad;
        }

        public void setAd(String ad) {
            this.ad = ad;
        }

        public String getSoyad() {
            return soyad;
        }

        public void setSoyad(String soyad) {
            this.soyad = soyad;
        }

        public String getKurumsalEposta() {
            return kurumsalEposta;
        }

        public void setKurumsalEposta(String kurumsalEposta) {
            this.kurumsalEposta = kurumsalEposta;
        }

        public boolean isAktifMi() {
            return aktifMi;
        }

        public void setAktifMi(boolean aktifMi) {
            this.aktifMi = aktifMi;
        }

        public Long getBolumId() {
            return bolumId;
        }

        public void setBolumId(Long bolumId) {
            this.bolumId = bolumId;
        }

        public Long getDanismanId() {
            return danismanId;
        }

        public void setDanismanId(Long danismanId) {
            this.danismanId = danismanId;
        }

        public Integer getSinifDuzeyi() {
            return sinifDuzeyi;
        }

        public void setSinifDuzeyi(Integer sinifDuzeyi) {
            this.sinifDuzeyi = sinifDuzeyi;
        }

        public Integer getGirisYili() {
            return girisYili;
        }

        public void setGirisYili(Integer girisYili) {
            this.girisYili = girisYili;
        }

        public String getUnvan() {
            return unvan;
        }

        public void setUnvan(String unvan) {
            this.unvan = unvan;
        }

        public String getOfisNo() {
            return ofisNo;
        }

        public void setOfisNo(String ofisNo) {
            this.ofisNo = ofisNo;
        }

        public List<String> getRoller() {
            return roller;
        }

        public void setRoller(List<String> roller) {
            this.roller = roller;
        }
    }

    public static class Login {
        private String accessToken;
        private String tokenType;
        private Instant expiresAt;
        private Profile kullanici;

        public Login() {}

        public Login(String accessToken, String tokenType, Instant expiresAt, Profile kullanici) {
            this.accessToken = accessToken;
            this.tokenType = tokenType;
            this.expiresAt = expiresAt;
            this.kullanici = kullanici;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }

        public String getTokenType() {
            return tokenType;
        }

        public void setTokenType(String tokenType) {
            this.tokenType = tokenType;
        }

        public Instant getExpiresAt() {
            return expiresAt;
        }

        public void setExpiresAt(Instant expiresAt) {
            this.expiresAt = expiresAt;
        }

        public Profile getKullanici() {
            return kullanici;
        }

        public void setKullanici(Profile kullanici) {
            this.kullanici = kullanici;
        }
    }
}
