package com.example.findwords.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class TextAnalyzer {
    private final Set<String> blacklist;

    public TextAnalyzer(Path blacklistPath) throws IOException {
        this.blacklist = loadBlacklist(blacklistPath);
    }

    public AnalysisResult analyze(Path filePath) throws IOException {
        Map<String, Integer> frequencies = new HashMap<>();
        int totalWords = 0;

        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        for (String line : lines) {
            for (String word : splitIntoWords(line)) {
                if (word.isEmpty() || blacklist.contains(word)) {
                    continue;
                }
                frequencies.merge(word, 1, Integer::sum);
                totalWords++;
            }
        }

        return new AnalysisResult(filePath.getFileName().toString(), frequencies, totalWords);
    }

    private Set<String> loadBlacklist(Path blacklistPath) throws IOException {
        Set<String> words = new HashSet<>();
        List<String> lines = Files.readAllLines(blacklistPath, StandardCharsets.UTF_8);
        for (String line : lines) {
            for (String word : splitIntoWords(line)) {
                if (!word.isEmpty()) {
                    words.add(word);
                }
            }
        }
        return words;
    }

    private List<String> splitIntoWords(String line) {
        String normalized = line
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{Nd}]+", " ")
                .trim();
        if (normalized.isEmpty()) {
            return List.of();
        }
        return Arrays.asList(normalized.split("\\s+"));
    }
}
