package com.sanaltemsilcim.gorev3_interaction.request.repository;

import com.sanaltemsilcim.gorev3_interaction.request.entity.RequestStatus;
import com.sanaltemsilcim.gorev3_interaction.request.entity.StudentRequest;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * JpaSpecificationExecutor: studentId / acilanDersId / status filtreleri isteğe bağlı
 * birleşebildiği için (8 farklı türetilmiş metot yazmak yerine) dinamik sorgu Specification ile
 * kurulur.
 */
public interface StudentRequestRepository extends JpaRepository<StudentRequest, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from StudentRequest e where e.id = :id")
    Optional<StudentRequest> findForUpdate(@Param("id") Long id);

    long countByAcilanDersId(Long acilanDersId);

    long countByAcilanDersIdAndStatus(Long acilanDersId, RequestStatus status);

    // Boş bırakılan alanlar filtreyi sınırlamaz. Talep sahibine göre görünürlüğü controller
    // belirler.
    @Query(
            """
            select r from StudentRequest r
            where (:studentId is null or r.studentId = :studentId)
              and (:acilanDersId is null or r.acilanDersId = :acilanDersId)
              and (:status is null or r.status = :status)
            order by r.createdAt desc
            """)
    List<StudentRequest> findRequests(
            @Param("studentId") Long studentId,
            @Param("acilanDersId") Long acilanDersId,
            @Param("status") RequestStatus status);
}
