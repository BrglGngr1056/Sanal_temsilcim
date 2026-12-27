package com.sanaltemsilcim.gorev1_communication.question.service;

import com.sanaltemsilcim.common.ApiProblem;
import com.sanaltemsilcim.gorev1_communication.common.ResourceNotFoundException;
import com.sanaltemsilcim.gorev1_communication.question.dto.*;
import com.sanaltemsilcim.gorev1_communication.question.entity.Question;
import com.sanaltemsilcim.gorev1_communication.question.entity.QuestionAnswer;
import com.sanaltemsilcim.gorev1_communication.question.repository.QuestionAnswerRepository;
import com.sanaltemsilcim.gorev1_communication.question.repository.QuestionRepository;
import com.sanaltemsilcim.gorev1_communication.question.strategy.QuestionSimilarityStrategy;
import com.sanaltemsilcim.gorev4_academic.security.AcademicAccess;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class QuestionService {

    private static final double SIMILARITY_THRESHOLD = 0.4;
    private static final int MAX_SIMILAR_RESULTS = 5;

    private final QuestionRepository questionRepository;
    private final QuestionAnswerRepository answerRepository;
    private final QuestionSimilarityStrategy similarityStrategy;
    private final AcademicAccess access;

    public QuestionService(
            QuestionRepository questionRepository,
            QuestionAnswerRepository answerRepository,
            QuestionSimilarityStrategy similarityStrategy,
            AcademicAccess access) {
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.similarityStrategy = similarityStrategy;
        this.access = access;
    }

    public QuestionResponse createQuestion(CreateQuestionRequest request, boolean onay) {
        long ders = access.course(request.getGroupId());
        access.requireStudent(ders);
        List<QuestionResponse> benzer =
                checkSimilarQuestions(
                        request.getGroupId(), request.getTitle() + " " + request.getContent());
        if (!onay && !benzer.isEmpty())
            throw ApiProblem.conflict(
                    "Benzer sorular bulundu. Önce benzerlik sonuçlarını inceleyin.");
        if (request.getTitle() == null
                || request.getTitle().isBlank()
                || request.getContent() == null
                || request.getContent().isBlank()) {
            throw new IllegalArgumentException("Baslik ve icerik bos olamaz");
        }
        Question question = new Question();
        question.setGroupId(ders);
        question.setUserId(access.userId());
        question.setTitle(request.getTitle().trim());
        question.setContent(request.getContent().trim());
        question.setAnonymous(request.isAnonymous());
        return toResponse(questionRepository.save(question), request.getGroupId());
    }

    public List<QuestionResponse> getQuestionsByGroup(Long groupId) {
        long ders = access.course(groupId);
        access.requireRead(ders);
        List<Question> questions = questionRepository.findByGroupIdOrderByCreatedAtDesc(ders);
        List<QuestionResponse> responses = new ArrayList<>();
        for (Question question : questions) {
            responses.add(toResponse(question, groupId));
        }
        return responses;
    }

    public QuestionDetailResponse getQuestionById(Long questionId) {
        Question question = findQuestion(questionId);
        access.requireRead(question.getGroupId());
        List<QuestionAnswerResponse> answers = new ArrayList<>();
        for (QuestionAnswer answer : answerRepository.findByQuestionId(questionId)) {
            answers.add(toAnswerResponse(answer));
        }
        return new QuestionDetailResponse(
                toResponse(question, access.group(question.getGroupId())), answers);
    }

    public QuestionAnswerResponse answerQuestion(Long questionId, CreateAnswerRequest request) {
        access.requireManage(findQuestion(questionId).getGroupId());
        if (request.getContent() == null || request.getContent().isBlank()) {
            throw new IllegalArgumentException("Cevap bos olamaz");
        }
        QuestionAnswer answer = new QuestionAnswer();
        answer.setQuestionId(questionId);
        answer.setTeacherId(access.userId());
        answer.setContent(request.getContent().trim());
        return toAnswerResponse(answerRepository.save(answer));
    }

    public List<QuestionResponse> checkSimilarQuestions(Long groupId, String content) {
        long ders = access.course(groupId);
        access.requireRead(ders);
        // Strategy: benzerlik hesabını seçilen algoritmaya bırakırız.
        List<QuestionScore> matches = new ArrayList<>();
        for (Question question : questionRepository.findByGroupId(ders)) {
            String questionText = question.getTitle() + " " + question.getContent();
            double score = similarityStrategy.calculateSimilarity(content, questionText);
            if (score >= SIMILARITY_THRESHOLD) {
                matches.add(new QuestionScore(question, score));
            }
        }

        // Eşit puanlı sorular, veritabanından geldikleri sırada kalır.
        Collections.sort(matches);
        List<QuestionResponse> responses = new ArrayList<>();
        for (QuestionScore match : matches) {
            if (responses.size() == MAX_SIMILAR_RESULTS) {
                break;
            }
            responses.add(toResponse(match.getQuestion(), groupId));
        }
        return responses;
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        Question soru = findQuestion(questionId);
        long courseId = soru.getGroupId();
        if (!access.manages(courseId)) {
            long userId = access.userId();
            boolean owner = soru.getUserId() == userId;
            if (!owner || !access.enrolled(courseId, userId)) {
                throw ApiProblem.forbidden();
            }
        }
        // Cevaplar, soru silindiğinde yabancı anahtarın ON DELETE CASCADE kuralıyla silinir.
        questionRepository.deleteById(questionId);
    }

    private Question findQuestion(Long id) {
        Question question = questionRepository.findById(id).orElse(null);
        if (question == null) {
            throw new ResourceNotFoundException("Soru bulunamadi: " + id);
        }
        return question;
    }

    private QuestionResponse toResponse(Question q, long groupId) {
        QuestionResponse result = new QuestionResponse();
        // Grup numarası ve anonimlik, doğrudan kopyalanamayacak iki alandır.
        BeanUtils.copyProperties(q, result, "userId", "groupId");
        result.setGroupId(groupId);
        if (!q.isAnonymous()) {
            result.setUserId(q.getUserId());
        }
        return result;
    }

    private QuestionAnswerResponse toAnswerResponse(QuestionAnswer a) {
        QuestionAnswerResponse result = new QuestionAnswerResponse();
        BeanUtils.copyProperties(a, result);
        return result;
    }
}
