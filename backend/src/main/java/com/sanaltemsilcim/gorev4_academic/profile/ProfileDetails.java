package com.sanaltemsilcim.gorev4_academic.profile;

import jakarta.validation.constraints.*;

public class ProfileDetails {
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

    public ProfileDetails() {}

    public ProfileDetails(
            Long bolumId, Integer sinifDuzeyi, Integer girisYili, String unvan, String ofisNo) {
        this.bolumId = bolumId;
        this.sinifDuzeyi = sinifDuzeyi;
        this.girisYili = girisYili;
        this.unvan = unvan;
        this.ofisNo = ofisNo;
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
