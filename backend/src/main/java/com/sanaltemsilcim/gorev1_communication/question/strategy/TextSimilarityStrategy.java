package com.sanaltemsilcim.gorev1_communication.question.strategy;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Jaccard benzerligi: ortak kelime sayisi / toplam benzersiz kelime sayisi. */
@Component
public class TextSimilarityStrategy implements QuestionSimilarityStrategy {

    @Override
    // TASARIM KALIBI | Strategy | Bu uygulama Jaccard yöntemiyle iki metnin ortak kelimelerinden benzerlik puanı üretir.
    public double calculateSimilarity(String firstText, String secondText) {
        Set<String> a = tokenize(firstText);
        Set<String> b = tokenize(secondText);
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return (double) intersection.size() / union.size();
    }

    private Set<String> tokenize(String text) {
        if (text == null) {
            return Set.of();
        }
        String normalized = text
                .toLowerCase(Locale.forLanguageTag("tr-TR"))
                .replaceAll("[^\\p{L}\\p{Nd}\\s]", " ")
                .trim();
        if (normalized.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(Arrays.asList(normalized.split("\\s+")));
    }
}
