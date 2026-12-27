package com.sanaltemsilcim.gorev4_academic.profile;

import com.sanaltemsilcim.common.ApiProblem;

import org.springframework.jdbc.core.JdbcTemplate;

final class StudentProfileWriter implements ProfileCreator.ProfileWriter {
    private final JdbcTemplate jdbc;

    StudentProfileWriter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void write(long id, ProfileDetails input) {
        if (input.getBolumId() == null
                || input.getSinifDuzeyi() == null
                || input.getGirisYili() == null) {
            throw ApiProblem.invalid("Öğrenci için bölüm, sınıf düzeyi ve giriş yılı zorunludur.");
        }
        jdbc.update(
                "insert into ogrenci_profil(kullanici_id,bolum_id,sinif_duzeyi,giris_yili)"
                    + " values(?,?,?,?)",
                id,
                input.getBolumId(),
                input.getSinifDuzeyi(),
                input.getGirisYili());
    }
}
