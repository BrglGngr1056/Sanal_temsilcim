package com.sanaltemsilcim.gorev1_communication.question.strategy;

// TASARIM KALIBI | Strategy | Soru benzerliği algoritmalarının kullanacağı ortak hesaplama sözleşmesi.
public interface QuestionSimilarityStrategy {

    /** 0.0 (hic benzemiyor) ile 1.0 (ayni) arasinda benzerlik orani doner. */
    double calculateSimilarity(String firstText, String secondText);
}
