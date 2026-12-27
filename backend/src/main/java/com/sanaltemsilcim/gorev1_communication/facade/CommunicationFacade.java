package com.sanaltemsilcim.gorev1_communication.facade;

import com.sanaltemsilcim.gorev1_communication.announcement.dto.AnnouncementResponse;
import com.sanaltemsilcim.gorev1_communication.announcement.dto.CreateAnnouncementRequest;
import com.sanaltemsilcim.gorev1_communication.announcement.service.AnnouncementService;
import com.sanaltemsilcim.gorev1_communication.question.dto.CreateAnswerRequest;
import com.sanaltemsilcim.gorev1_communication.question.dto.CreateQuestionRequest;
import com.sanaltemsilcim.gorev1_communication.question.dto.QuestionAnswerResponse;
import com.sanaltemsilcim.gorev1_communication.question.dto.QuestionResponse;
import com.sanaltemsilcim.gorev1_communication.question.service.QuestionService;
import org.springframework.stereotype.Component;

@Component
// TASARIM KALIBI | Facade | Soru, cevap ve duyuru yazma işlemlerini ilgili servislere yönlendiren ortak giriş noktası.
public class CommunicationFacade {

    private final QuestionService questionService;
    private final AnnouncementService announcementService;

    public CommunicationFacade(QuestionService questionService,
                               AnnouncementService announcementService) {
        this.questionService = questionService;
        this.announcementService = announcementService;
    }

    public QuestionResponse createQuestion(CreateQuestionRequest request, boolean onay) {
        return questionService.createQuestion(request,onay);
    }

    public QuestionAnswerResponse answerQuestion(Long questionId,
                                                 CreateAnswerRequest request) {
        return questionService.answerQuestion(questionId,request);
    }

    public AnnouncementResponse publishAnnouncement(CreateAnnouncementRequest request) {
        return announcementService.createAnnouncement(request);
    }
}
