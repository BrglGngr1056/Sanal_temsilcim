package com.sanaltemsilcim.gorev1_communication.question.controller;

import com.sanaltemsilcim.gorev1_communication.facade.CommunicationFacade;
import com.sanaltemsilcim.gorev1_communication.question.dto.*;
import com.sanaltemsilcim.gorev1_communication.question.service.QuestionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class QuestionController {
    private final CommunicationFacade facade;

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService, CommunicationFacade facade) {
        this.questionService = questionService;
        this.facade = facade;
    }

    @PostMapping("/questions")
    public ResponseEntity<QuestionResponse> createQuestion(
            @Valid @RequestBody CreateQuestionRequest request,
            @RequestParam(defaultValue = "false") boolean onay) {
        return ResponseEntity.status(HttpStatus.CREATED)
                // TASARIM KALIBI | Facade | Controller soru oluşturma işini CommunicationFacade
                // üzerinden servise iletir.
                .body(facade.createQuestion(request, onay));
    }

    @GetMapping("/groups/{groupId}/questions")
    public List<QuestionResponse> getQuestionsByGroup(@PathVariable Long groupId) {
        return questionService.getQuestionsByGroup(groupId);
    }

    @GetMapping("/questions/{id}")
    public QuestionDetailResponse getQuestionById(@PathVariable Long id) {
        return questionService.getQuestionById(id);
    }

    @PostMapping("/questions/{id}/answers")
    public ResponseEntity<QuestionAnswerResponse> answerQuestion(
            @PathVariable Long id, @Valid @RequestBody CreateAnswerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                // TASARIM KALIBI | Facade | Controller cevap yazma işini aynı ortak giriş noktasına
                // iletir.
                .body(facade.answerQuestion(id, request));
    }

    @PostMapping("/questions/similarity-check")
    public List<QuestionResponse> checkSimilar(@Valid @RequestBody SimilarityCheckRequest request) {
        return questionService.checkSimilarQuestions(request.getGroupId(), request.getContent());
    }

    @DeleteMapping("/questions/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }
}
