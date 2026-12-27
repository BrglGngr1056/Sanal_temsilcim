package com.sanaltemsilcim.gorev1_communication.question.service;

import com.sanaltemsilcim.gorev1_communication.question.entity.Question;

// Bir soruyu puanıyla birlikte tutar. Yüksek puan ilk sırada gösterilir.
final class QuestionScore implements Comparable<QuestionScore> {
    private final Question question;
    private final double score;

    QuestionScore(Question question, double score) {
        this.question = question;
        this.score = score;
    }

    Question getQuestion() {
        return question;
    }

    @Override
    public int compareTo(QuestionScore other) {
        return Double.compare(other.score, score);
    }
}
