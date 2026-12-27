package com.sanaltemsilcim.gorev3_interaction.team.repository;

import com.sanaltemsilcim.gorev3_interaction.team.entity.ProjectTeam;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectTeamRepository extends JpaRepository<ProjectTeam, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from ProjectTeam e where e.id = :id")
    java.util.Optional<ProjectTeam> findForUpdate(@org.springframework.data.repository.query.Param("id") Long id);


    /** Takım adı aynı ders içinde benzersiz olmalıdır (büyük/küçük harf duyarsız). */
    boolean existsByAcilanDersIdAndNameIgnoreCase(Long acilanDersId, String name);

    @EntityGraph(attributePaths = "members")
    Optional<ProjectTeam> findWithMembersById(Long id);

    @EntityGraph(attributePaths = "members")
    List<ProjectTeam> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "members")
    List<ProjectTeam> findByAcilanDersIdOrderByCreatedAtDesc(Long acilanDersId);

    /** Üyelik filtresi alt sorguyla yapılır; böylece dönen takımların üye listesi eksilmez. */
    @EntityGraph(attributePaths = "members")
    @Query("""
            select t from ProjectTeam t
            where exists (select 1 from TeamMember m where m.team = t and m.studentId = :studentId)
            order by t.createdAt desc
            """)
    List<ProjectTeam> findAllByMemberStudentId(@Param("studentId") Long studentId);
}
