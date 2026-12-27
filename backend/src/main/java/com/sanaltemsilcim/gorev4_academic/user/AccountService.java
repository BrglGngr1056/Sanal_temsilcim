package com.sanaltemsilcim.gorev4_academic.user;

import static com.sanaltemsilcim.common.ApiProblem.*;

import com.sanaltemsilcim.gorev4_academic.profile.ProfileCreator;
import com.sanaltemsilcim.gorev4_academic.profile.ProfileDetails;
import com.sanaltemsilcim.gorev4_academic.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;

// TASARIM KALIBI | Facade | Hesap, profil, rol, parola ve oturum işlemlerini controller için ortak
// bir girişte toplar.
@Service
public class AccountService {
    private final AcademicUserRepository users;
    private final JdbcTemplate jdbc;
    private final BCryptPasswordEncoder encoder;
    private final JwtService jwt;
    private final List<ProfileCreator> creators;
    private final String dummyHash;

    public AccountService(
            AcademicUserRepository users,
            JdbcTemplate jdbc,
            BCryptPasswordEncoder encoder,
            JwtService jwt,
            List<ProfileCreator> creators) {
        this.users = users;
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.jwt = jwt;
        this.creators = creators;
        this.dummyHash = encoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public AccountResponse.Profile create(UserInput input, String rol, Long admin) {
        AcademicUser user = new AcademicUser();
        user.setSicil(input.getSicil().strip());
        user.setAd(input.getAd().strip());
        user.setSoyad(input.getSoyad().strip());
        user.setEposta(email(input.getEposta()));
        user.setSifreHash(hash(input.getParola()));
        // Kendi kaydını yapan öğrenciyi bir yönetici etkinleştirir.
        user.setAktif(admin != null);
        long id = users.saveAndFlush(user).getId();
        if (!"ADMIN".equals(rol)) {
            createProfile(
                    id,
                    rol,
                    new ProfileDetails(
                            input.getBolumId(),
                            input.getSinifDuzeyi(),
                            input.getGirisYili(),
                            input.getUnvan(),
                            input.getOfisNo()));
        }
        assignRole(id, rol);
        audit(admin, "HESAP_OLUSTUR", id);
        return profile(id);
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public AccountResponse.Login login(String eposta, String parola) {
        AcademicUser user = users.findByEposta(email(eposta)).orElse(null);
        boolean correct =
                parola.getBytes(StandardCharsets.UTF_8).length <= 72
                        && encoder.matches(parola, user == null ? dummyHash : user.getSifreHash());
        boolean basarili = correct && user != null && user.isAktif();
        jdbc.update(
                "insert into giris_gecmisi(kullanici_id,basarili) values(?,?)",
                user == null ? null : user.getId(),
                basarili);
        if (!basarili)
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Giriş bilgileri geçersiz veya hesap pasif.");
        Instant son = Instant.now().plusSeconds(3600);
        UUID oturum = UUID.randomUUID();
        jdbc.update(
                "delete from kullanici_oturum where kullanici_id=? and son_tarih<=now()",
                user.getId());
        jdbc.update(
                "insert into kullanici_oturum values(?,?,?)",
                oturum,
                user.getId(),
                OffsetDateTime.ofInstant(son, ZoneOffset.UTC));
        return new AccountResponse.Login(
                jwt.issue(user.getId(), son, oturum), "Bearer", son, profile(user.getId()));
    }

    public void logout(long id) {
        var oturum = SecurityContextHolder.getContext().getAuthentication().getCredentials();
        jdbc.update(
                "delete from kullanici_oturum where kullanici_id=? and oturum_id=?", id, oturum);
    }

    @Transactional
    public void password(long id, String eski, String yeni) {
        AcademicUser user = users.lockById(id).orElseThrow(() -> missing());
        if (eski.getBytes(StandardCharsets.UTF_8).length > 72
                || !encoder.matches(eski, user.getSifreHash())) {
            throw invalid("Mevcut parola geçersiz.");
        }
        user.setSifreHash(hash(yeni));
        jdbc.update("delete from kullanici_oturum where kullanici_id=?", id);
        audit(id, "PAROLA_DEGISTIR", id);
    }

    @Transactional
    public AccountResponse.Profile update(long id, String ad, String soyad) {
        if (jdbc.update(
                        "update kullanici set ad=?,soyad=? where kullanici_id=?",
                        ad.strip(),
                        soyad.strip(),
                        id)
                == 0) throw missing();
        return profile(id);
    }

    @Transactional
    public void activation(long id, boolean aktif, long admin) {
        lockAdministration(admin);
        if (id == admin && !aktif) throw invalid("Kendi hesabınızı pasifleştiremezsiniz.");
        if (jdbc.update("update kullanici set aktif_mi=? where kullanici_id=?", aktif, id) == 0)
            throw missing();
        if (!aktif) jdbc.update("delete from kullanici_oturum where kullanici_id=?", id);
        audit(admin, aktif ? "HESAP_ETKINLESTIR" : "HESAP_PASIFLESTIR", id);
    }

    public AccountResponse.Profile profile(long id) {
        return jdbc
                .query(
                        """
select k.kullanici_id,k.okul_no_veya_sicil,k.ad,k.soyad,k.kurumsal_eposta,k.aktif_mi,
  coalesce(o.bolum_id,a.bolum_id) bolum_id,o.danisman_id,o.sinif_duzeyi,o.giris_yili,a.unvan,a.ofis_no,
  array(select r.rol_adi from kullanici_rol kr join rol r using(rol_id)
        where kr.kullanici_id=k.kullanici_id order by r.rol_adi) roller
from kullanici k
left join ogrenci_profil o on o.kullanici_id=k.kullanici_id and exists (
    select 1 from kullanici_rol kr join rol r using(rol_id)
    where kr.kullanici_id=k.kullanici_id and r.rol_adi='OGRENCI')
left join akademisyen_profil a on a.kullanici_id=k.kullanici_id and exists (
    select 1 from kullanici_rol kr join rol r using(rol_id)
    where kr.kullanici_id=k.kullanici_id and r.rol_adi='AKADEMISYEN')
where k.kullanici_id=?
""",
                        (rs, row) ->
                                new AccountResponse.Profile(
                                        rs.getLong("kullanici_id"),
                                        rs.getString("okul_no_veya_sicil"),
                                        rs.getString("ad"),
                                        rs.getString("soyad"),
                                        rs.getString("kurumsal_eposta"),
                                        rs.getBoolean("aktif_mi"),
                                        rs.getObject("bolum_id", Long.class),
                                        rs.getObject("danisman_id", Long.class),
                                        rs.getObject("sinif_duzeyi", Integer.class),
                                        rs.getObject("giris_yili", Integer.class),
                                        rs.getString("unvan"),
                                        rs.getString("ofis_no"),
                                        List.of((String[]) rs.getArray("roller").getArray())),
                        id)
                .stream()
                .findFirst()
                .orElseThrow(() -> missing());
    }

    @Transactional
    public AccountResponse.Profile changeRole(
            long id, String rol, ProfileDetails details, long admin) {
        lockAdministration(admin);
        if (id == admin) throw invalid("Kendi rolünüzü değiştiremezsiniz.");
        jdbc.execute("select pg_advisory_xact_lock(41921)");
        users.lockById(id).orElseThrow(() -> missing());
        var onceki = profile(id).getRoller();
        if (onceki.equals(List.of(rol))) return profile(id);
        if (onceki.contains("OGRENCI")
                && !"OGRENCI".equals(rol)
                && exists(
                        """
                        select 1 from ogrenci_ders_kayit where ogrenci_id=? and durum='AKTIF'
                        union all select 1 from sinif_ogrenci where ogrenci_id=?
                        """,
                        id,
                        id))
            throw conflict("Önce öğrencinin etkin ders ve sınıf kayıtlarını sonlandırın.");
        if (onceki.contains("AKADEMISYEN")
                && !"AKADEMISYEN".equals(rol)
                && exists(
                        """
                        select 1 from acilan_ders where akademisyen_id=? and aktif_mi
                        union all select 1 from akademik_sinif where danisman_id=?
                        """,
                        id,
                        id))
            throw conflict("Önce etkin dersleri ve danışmanlığı başka bir akademisyene atayın.");

        boolean existing =
                switch (rol) {
                    case "OGRENCI" ->
                            exists("select 1 from ogrenci_profil where kullanici_id=?", id);
                    case "AKADEMISYEN" ->
                            exists("select 1 from akademisyen_profil where kullanici_id=?", id);
                    case "ADMIN" -> true;
                    default -> throw invalid("Geçersiz rol.");
                };
        if (!existing) {
            if (details == null) throw invalid("Yeni rol için profil bilgileri gereklidir.");
            createProfile(id, rol, details);
        } else if (details != null) {
            throw invalid(
                    "Profil alanları yalnızca yeni bir akademik profil oluşturulurken verilir.");
        }
        jdbc.update("delete from kullanici_rol where kullanici_id=?", id);
        assignRole(id, rol);
        jdbc.update("delete from kullanici_oturum where kullanici_id=?", id);
        jdbc.update(
                """
insert into denetim_kaydi(kullanici_id,islem_tipi,hedef_tablo,hedef_id,eski_deger_json,yeni_deger_json)
values(?,'ROL_DEGISTIR','kullanici',?,jsonb_build_object('roller',string_to_array(cast(? as text),',')),
    jsonb_build_object('roller',jsonb_build_array(cast(? as text))))
""",
                admin,
                id,
                String.join(",", onceki),
                rol);
        return profile(id);
    }

    @Transactional
    public AccountResponse.Profile updateOffice(long id, String ofisNo) {
        users.lockById(id).orElseThrow(() -> missing());
        if (!hasActiveRole(id, "AKADEMISYEN")) throw forbidden();
        jdbc.update("update akademisyen_profil set ofis_no=? where kullanici_id=?", ofisNo, id);
        return profile(id);
    }

    private void createProfile(long id, String rol, ProfileDetails details) {
        // TASARIM KALIBI | Strategy | Kullanıcının rolüne uygun ProfileCreator davranışını seçer ve
        // profil kaydını ona devreder.
        for (ProfileCreator creator : creators) {
            if (creator.role().equals(rol)) {
                creator.create(id, details);
                return;
            }
        }
        throw invalid("Geçersiz rol.");
    }

    private void lockAdministration(long admin) {
        jdbc.execute("select pg_advisory_xact_lock(41922)");
        if (!hasActiveRole(admin, "ADMIN")) throw forbidden();
    }

    private boolean hasActiveRole(long id, String rol) {
        return exists(
                """
select 1 from kullanici_rol join rol using(rol_id) join kullanici using(kullanici_id)
where kullanici_id=? and rol_adi=? and aktif_mi
""",
                id,
                rol);
    }

    private boolean exists(String sql, Object... args) {
        return Boolean.TRUE.equals(
                jdbc.queryForObject("select exists (" + sql + ")", Boolean.class, args));
    }

    @Transactional
    public void bootstrap(String eposta, String parola) {
        jdbc.execute("select pg_advisory_xact_lock(41922)");
        if (Boolean.TRUE.equals(
                jdbc.queryForObject(
                        """
select exists(select 1 from kullanici_rol join rol using(rol_id) where rol_adi='ADMIN')
""",
                        Boolean.class))) return;
        create(
                new UserInput(
                        "ADMIN-001",
                        "Sistem",
                        "Yöneticisi",
                        eposta,
                        parola,
                        null,
                        null,
                        null,
                        null,
                        null),
                "ADMIN",
                null);
        jdbc.update("update kullanici set aktif_mi=true where kurumsal_eposta=?", email(eposta));
    }

    private void assignRole(long id, String rol) {
        int count =
                jdbc.update(
                        "insert into kullanici_rol(kullanici_id,rol_id) select ?,rol_id from rol"
                            + " where rol_adi=?",
                        id,
                        rol);
        if (count != 1) throw invalid("Atanacak rol bulunamadı.");
    }

    private String email(String s) {
        return s.strip().toLowerCase(Locale.ROOT);
    }

    private String hash(String s) {
        if (s.length() < 10 || s.getBytes(StandardCharsets.UTF_8).length > 72)
            throw invalid("Parola en az 10 karakter ve en çok 72 bayt olmalıdır.");
        return encoder.encode(s);
    }

    private void audit(Long actor, String action, long id) {
        jdbc.update(
                "insert into denetim_kaydi(kullanici_id,islem_tipi,hedef_tablo,hedef_id)"
                    + " values(?,?,'kullanici',?)",
                actor,
                action,
                id);
    }
}
