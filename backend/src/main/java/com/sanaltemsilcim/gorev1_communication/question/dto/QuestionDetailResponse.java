package com.sanaltemsilcim.gorev1_communication.question.dto;

import java.util.List;

public class QuestionDetailResponse {
    private QuestionResponse question;
    private List<QuestionAnswerResponse> answers;

    public QuestionDetailResponse() {}

    public QuestionDetailResponse(QuestionResponse question, List<QuestionAnswerResponse> answers) {
        this.question = question;
        this.answers = answers;
    }

    public QuestionResponse getQuestion() {
        return question;
    }

    public void setQuestion(QuestionResponse question) {
        this.question = question;
    }

    public List<QuestionAnswerResponse> getAnswers() {
        return answers;
    }

    public void setAnswers(List<QuestionAnswerResponse> answers) {
        this.answers = answers;
    }
}
