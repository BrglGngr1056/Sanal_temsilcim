package com.sanaltemsilcim.gorev3_interaction.team.repository;

import com.sanaltemsilcim.gorev3_interaction.team.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {

    boolean existsByTeamIdAndStudentId(Long teamId, Long studentId);

    /** Öğrenci bu derste (herhangi bir) takıma üye mi? */
    boolean existsByAcilanDersIdAndStudentId(Long acilanDersId, Long studentId);

    Optional<TeamMember> findByTeamIdAndStudentId(Long teamId, Long studentId);
}
