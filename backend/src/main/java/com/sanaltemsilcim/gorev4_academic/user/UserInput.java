package com.sanaltemsilcim.gorev4_academic.user;

import jakarta.validation.constraints.*;

public class UserInput {
    @NotBlank
    @Size(max = 30)
    private String sicil;

    @NotBlank
    @Size(max = 80)
    private String ad;

    @NotBlank
    @Size(max = 80)
    private String soyad;

    @Email
    @NotBlank
    @Size(max = 150)
    private String eposta;

    @NotBlank
    @Size(min = 10, max = 72)
    private String parola;

    @Positive private Long bolumId;

    @Min(1)
    @Max(8)
    private Integer sinifDuzeyi;

    @Min(2000)
    @Max(9999)
    private Integer girisYili;

    @Size(max = 60)
    private String unvan;

    @Size(max = 30)
    private String ofisNo;

    public UserInput() {}

    public UserInput(
            String sicil,
            String ad,
            String soyad,
            String eposta,
            String parola,
            Long bolumId,
            Integer sinifDuzeyi,
            Integer girisYili,
            String unvan,
            String ofisNo) {
        this.sicil = sicil;
        this.ad = ad;
        this.soyad = soyad;
        this.eposta = eposta;
        this.parola = parola;
        this.bolumId = bolumId;
        this.sinifDuzeyi = sinifDuzeyi;
        this.girisYili = girisYili;
        this.unvan = unvan;
        this.ofisNo = ofisNo;
    }

    public String getSicil() {
        return sicil;
    }

    public void setSicil(String sicil) {
        this.sicil = sicil;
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

    public String getEposta() {
        return eposta;
    }

    public void setEposta(String eposta) {
        this.eposta = eposta;
    }

    public String getParola() {
        return parola;
    }

    public void setParola(String parola) {
        this.parola = parola;
    }

    public Long getBolumId() {
        return bolumId;
    }

    public void setBolumId(Long bolumId) {
        this.bolumId = bolumId;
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
}
