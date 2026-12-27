package com.sanaltemsilcim.gorev4_academic.user;

import com.sanaltemsilcim.gorev4_academic.profile.ProfileDetails;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AccountController {
    private final AccountService accounts;
    private final AcademicAccess access;

    public AccountController(AccountService accounts, AcademicAccess access) {
        this.accounts = accounts;
        this.access = access;
    }

    public static class Login {
        @NotBlank
        @Email
        @Size(max = 150)
        private String eposta;

        @NotBlank
        @Size(max = 72)
        private String parola;

        public Login() {}

        public Login(String eposta, String parola) {
            this.eposta = eposta;
            this.parola = parola;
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
    }

    public static class Name {
        @NotBlank
        @Size(max = 80)
        private String ad;

        @NotBlank
        @Size(max = 80)
        private String soyad;

        public Name() {}

        public Name(String ad, String soyad) {
            this.ad = ad;
            this.soyad = soyad;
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
    }

    public static class Password {
        @NotBlank
        @Size(max = 72)
        private String eski;

        @NotBlank
        @Size(min = 10, max = 72)
        private String yeni;

        public Password() {}

        public Password(String eski, String yeni) {
            this.eski = eski;
            this.yeni = yeni;
        }

        public String getEski() {
            return eski;
        }

        public void setEski(String eski) {
            this.eski = eski;
        }

        public String getYeni() {
            return yeni;
        }

        public void setYeni(String yeni) {
            this.yeni = yeni;
        }
    }

    public static class RoleChange {
        @NotNull private Role rol;
        @Valid private ProfileDetails profil;

        public RoleChange() {}

        public RoleChange(Role rol, ProfileDetails profil) {
            this.rol = rol;
            this.profil = profil;
        }

        public Role getRol() {
            return rol;
        }

        public void setRol(Role rol) {
            this.rol = rol;
        }

        public ProfileDetails getProfil() {
            return profil;
        }

        public void setProfil(ProfileDetails profil) {
            this.profil = profil;
        }
    }

    public static class OfficeUpdate {
        @Size(max = 30)
        private String ofisNo;

        public OfficeUpdate() {}

        public OfficeUpdate(String ofisNo) {
            this.ofisNo = ofisNo;
        }

        public String getOfisNo() {
            return ofisNo;
        }

        public void setOfisNo(String ofisNo) {
            this.ofisNo = ofisNo;
        }
    }

    public enum Role {
        ADMIN,
        AKADEMISYEN,
        OGRENCI
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    AccountResponse.Profile register(@Valid @RequestBody UserInput input) {
        return accounts.create(input, "OGRENCI", null);
    }

    @PostMapping("/auth/login")
    AccountResponse.Login login(@Valid @RequestBody Login input) {
        return accounts.login(input.getEposta(), input.getParola());
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout() {
        accounts.logout(access.userId());
    }

    @GetMapping("/academic/me")
    AccountResponse.Profile me() {
        return accounts.profile(access.userId());
    }

    @PutMapping("/academic/me")
    AccountResponse.Profile update(@Valid @RequestBody Name input) {
        return accounts.update(access.userId(), input.getAd(), input.getSoyad());
    }

    @PutMapping("/academic/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void password(@Valid @RequestBody Password input) {
        accounts.password(access.userId(), input.getEski(), input.getYeni());
    }

    @PostMapping("/academic/users")
    @ResponseStatus(HttpStatus.CREATED)
    AccountResponse.Profile create(@RequestParam Role rol, @Valid @RequestBody UserInput input) {
        access.admin();
        return accounts.create(input, rol.name(), access.userId());
    }

    @GetMapping("/academic/users/{id}")
    AccountResponse.Profile user(@PathVariable long id) {
        access.admin();
        return accounts.profile(id);
    }

    @PatchMapping("/academic/users/{id}/activation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void activate(@PathVariable long id, @RequestParam boolean aktif) {
        access.admin();
        accounts.activation(id, aktif, access.userId());
    }

    @PutMapping("/academic/users/{id}/role")
    AccountResponse.Profile changeRole(
            @PathVariable long id, @Valid @RequestBody RoleChange input) {
        access.admin();
        return accounts.changeRole(id, input.getRol().name(), input.getProfil(), access.userId());
    }

    @PatchMapping("/academic/me/instructor-profile")
    AccountResponse.Profile updateOffice(@Valid @RequestBody OfficeUpdate input) {
        return accounts.updateOffice(
                access.userId(), input.getOfisNo() == null ? null : input.getOfisNo().strip());
    }
}
