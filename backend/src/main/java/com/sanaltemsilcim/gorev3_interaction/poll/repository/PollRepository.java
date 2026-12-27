package com.sanaltemsilcim.gorev3_interaction.poll.repository;

import com.sanaltemsilcim.gorev3_interaction.poll.entity.Poll;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PollRepository extends JpaRepository<Poll, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from Poll e where e.id = :id")
    java.util.Optional<Poll> findForUpdate(@org.springframework.data.repository.query.Param("id") Long id);


    @EntityGraph(attributePaths = "options")
    Optional<Poll> findWithOptionsById(Long id);

    @org.springframework.data.jpa.repository.Query(value = """
            select p.* from anket p join acilan_ders d using(acilan_ders_id)
            where (not :activeOnly or p.bitis_zamani > :now)
              and (d.akademisyen_id = :instructorId or fn_aktif_ders_kaydi(d.acilan_ders_id, :studentId))
            order by p.olusturma_tarihi desc
            """, nativeQuery = true)
    List<Poll> findReadable(Long instructorId, Long studentId, boolean activeOnly, Instant now);

    /** Süresi dolmamış (aktif) anketler. */
    @EntityGraph(attributePaths = "options")
    List<Poll> findByExpiresAtAfterOrderByCreatedAtDesc(Instant now);

    @EntityGraph(attributePaths = "options")
    List<Poll> findByAcilanDersIdAndExpiresAtAfterOrderByCreatedAtDesc(Long acilanDersId, Instant now);

    /** Süresi dolmuş olanlar dahil tüm anketler. */
    @EntityGraph(attributePaths = "options")
    List<Poll> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "options")
    List<Poll> findByAcilanDersIdOrderByCreatedAtDesc(Long acilanDersId);
}

