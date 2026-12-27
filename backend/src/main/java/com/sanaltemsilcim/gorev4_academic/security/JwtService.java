package com.sanaltemsilcim.gorev4_academic.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.Base64;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey key;
    private final JdbcTemplate jdbc;
    public JwtService(@Value("${app.jwt.secret}") String secret, JdbcTemplate jdbc, Environment environment) {
        if (secret.isBlank() && !environment.acceptsProfiles(Profiles.of("local"))) {
            throw new IllegalStateException("ST_JWT_SECRET ayarlanmalıdır.");
        }
        // Yerel Run her başlatmada geçici bir imza anahtarı kullanabilir.
        this.key = secret.isBlank()
                ? Jwts.SIG.HS256.key().build()
                : Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
        this.jdbc = jdbc;
    }
    public String issue(long id, Instant son, UUID oturum) {
        return Jwts.builder().issuer("sanal-temsilcim").subject(Long.toString(id)).id(oturum.toString())
                .issuedAt(new Date()).expiration(Date.from(son)).signWith(key, Jwts.SIG.HS256).compact();
    }
    public boolean active(org.springframework.security.core.Authentication auth) {
        if (auth==null) return false;
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                select exists(select 1 from kullanici_oturum o join kullanici k using(kullanici_id)
                where o.kullanici_id=? and o.oturum_id=? and o.son_tarih>now() and k.aktif_mi)
                """,Boolean.class,Long.parseLong(auth.getName()),auth.getCredentials()));
    }
    public UsernamePasswordAuthenticationToken authenticate(String bearer) {
        if (bearer == null || !bearer.startsWith("Bearer ")) throw new IllegalArgumentException("JWT gerekli.");
        var claims = Jwts.parser().verifyWith(key).requireIssuer("sanal-temsilcim").build()
                .parseSignedClaims(bearer.substring(7)).getPayload();
        long id = Long.parseLong(claims.getSubject());
        UUID oturum = UUID.fromString(claims.getId());
        var roller = jdbc.queryForList("""
                select r.rol_adi from kullanici k join kullanici_rol kr using(kullanici_id)
                join rol r using(rol_id) join kullanici_oturum o using(kullanici_id)
                where k.kullanici_id=? and k.aktif_mi and o.oturum_id=? and o.son_tarih>now()
                """, String.class, id, oturum);
        if (roller.isEmpty()) throw new IllegalArgumentException("Oturum geçersiz.");
        return UsernamePasswordAuthenticationToken.authenticated(Long.toString(id), oturum,
                roller.stream().map(SimpleGrantedAuthority::new).toList());
    }
}
