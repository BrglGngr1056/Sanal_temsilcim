package com.sanaltemsilcim.gorev4_academic.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name="kullanici")
@Getter @Setter
public class AcademicUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="kullanici_id") private Long id;
    @Column(name="okul_no_veya_sicil") private String sicil;
    private String ad;
    private String soyad;
    @Column(name="kurumsal_eposta") private String eposta;
    @Column(name="sifre_hash") private String sifreHash;
    @Column(name="aktif_mi") private boolean aktif = true;
}
