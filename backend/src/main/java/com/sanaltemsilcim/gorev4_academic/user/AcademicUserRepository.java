package com.sanaltemsilcim.gorev4_academic.user;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AcademicUserRepository extends JpaRepository<AcademicUser,Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AcademicUser> findByEposta(String eposta);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from AcademicUser u where u.id = :id")
    Optional<AcademicUser> lockById(@Param("id") long id);
}
