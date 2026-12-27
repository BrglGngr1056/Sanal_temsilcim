package com.sanaltemsilcim.gorev4_academic.profile;

import com.sanaltemsilcim.common.ApiProblem;

import org.springframework.jdbc.core.JdbcTemplate;

final class InstructorProfileWriter implements ProfileCreator.ProfileWriter {
    private final JdbcTemplate jdbc;

    InstructorProfileWriter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void write(long id, ProfileDetails input) {
        if (input.getBolumId() == null || input.getUnvan() == null || input.getUnvan().isBlank()) {
            throw ApiProblem.invalid("Akademisyen için bölüm ve unvan zorunludur.");
        }
        jdbc.update(
                "insert into akademisyen_profil(kullanici_id,bolum_id,unvan,ofis_no)"
                    + " values(?,?,?,?)",
                id,
                input.getBolumId(),
                input.getUnvan().strip(),
                input.getOfisNo());
    }
}
