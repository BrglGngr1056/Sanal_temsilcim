package com.sanaltemsilcim.gorev1_communication.question.repository;

import com.sanaltemsilcim.gorev1_communication.question.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByGroupId(Long groupId);

    List<Question> findByGroupIdOrderByCreatedAtDesc(Long groupId);
}
