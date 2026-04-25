package com.example.findwords.lab1;

import com.example.findwords.core.AnalysisResult;
import com.example.findwords.core.AppPaths;
import com.example.findwords.core.TextAnalyzer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            printUsage();
            return;
        }

        String fileName = normalizeFileName(args[0]);
        String word = args.length > 1 ? args[1].toLowerCase() : null;

        try {
            TextAnalyzer analyzer = new TextAnalyzer(AppPaths.BLACKLIST_FILE);
            AnalysisResult result = analyzer.analyze(AppPaths.FILES_DIR.resolve(fileName));

            System.out.println("Файл: " + result.getFileName());
            System.out.println("Всего слов без blacklist: " + result.getTotalWords());

            if (word == null || word.isBlank()) {
                System.out.println("Топ-10 слов:");
                for (Map.Entry<String, Integer> entry : result.getTopWords(10).entrySet()) {
                    System.out.printf("%s -> %d%n", entry.getKey(), entry.getValue());
                }
            } else {
                System.out.printf(
                        "Слово \"%s\" встречается %d раз(а), %.2f%%%n",
                        word,
                        result.getWordCount(word),
                        result.getPercentage(word)
                );
            }
        } catch (IOException exception) {
            System.err.println("Ошибка при обработке файла: " + exception.getMessage());
        }
    }

    private static String normalizeFileName(String fileName) {
        return fileName.endsWith(".txt") ? fileName : fileName + ".txt";
    }

    private static void printUsage() {
        System.out.println("Использование: java com.example.findwords.lab1.Main <file> [word]");
        System.out.println("Пример: java com.example.findwords.lab1.Main text1 java");
    }
}
