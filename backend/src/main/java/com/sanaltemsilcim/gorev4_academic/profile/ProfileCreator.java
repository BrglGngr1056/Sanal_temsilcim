package com.sanaltemsilcim.gorev4_academic.profile;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

public abstract class ProfileCreator {
    protected interface ProfileWriter { void write(long id, ProfileDetails input); }
    // TASARIM KALIBI | Factory Method | Alt sınıflar bu metotla öğrenci veya akademisyen profiline uygun yazıcıyı sağlar.
    protected abstract ProfileWriter profileWriter();
    public abstract String role();
    public final void create(long id, ProfileDetails input) { profileWriter().write(id,input); }
}

@Component
// TASARIM KALIBI | Factory Method | Öğrenci profili alanlarını doğrulayan ve öğrenci tablosuna yazan ProfileWriter'ı üretir.
class StudentProfileCreator extends ProfileCreator {
    private final JdbcTemplate jdbc;
    StudentProfileCreator(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    @Override public String role() { return "OGRENCI"; }
    @Override protected ProfileWriter profileWriter() {
        return new StudentProfileWriter(jdbc);
    }
}

@Component
// TASARIM KALIBI | Factory Method | Akademisyen profili alanlarını doğrulayan ve akademisyen tablosuna yazan ProfileWriter'ı üretir.
class InstructorProfileCreator extends ProfileCreator {
    private final JdbcTemplate jdbc;
    InstructorProfileCreator(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    @Override public String role() { return "AKADEMISYEN"; }
    @Override protected ProfileWriter profileWriter() {
        return new InstructorProfileWriter(jdbc);
    }
}
