package com.example.findwords.core;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalysisResult {
    private final String fileName;
    private final Map<String, Integer> frequencies;
    private final int totalWords;

    public AnalysisResult(String fileName, Map<String, Integer> frequencies, int totalWords) {
        this.fileName = fileName;
        this.frequencies = Collections.unmodifiableMap(new LinkedHashMap<>(frequencies));
        this.totalWords = totalWords;
    }

    public String getFileName() {
        return fileName;
    }

    public Map<String, Integer> getFrequencies() {
        return frequencies;
    }

    public int getTotalWords() {
        return totalWords;
    }

    public int getWordCount(String word) {
        if (word == null) {
            return 0;
        }
        return frequencies.getOrDefault(word.toLowerCase(), 0);
    }

    public double getPercentage(String word) {
        if (totalWords == 0) {
            return 0.0;
        }
        return getWordCount(word) * 100.0 / totalWords;
    }

    public Map<String, Integer> getTopWords(int limit) {
        return frequencies.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (left, right) -> left,
                        LinkedHashMap::new
                ));
    }
}
