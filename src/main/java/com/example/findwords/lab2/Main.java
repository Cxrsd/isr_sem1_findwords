package com.example.findwords.lab2;

import com.example.findwords.core.AnalysisResult;
import com.example.findwords.core.AppPaths;
import com.example.findwords.core.TextAnalyzer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            printUsage();
            return;
        }

        String searchWord = args[args.length - 1].toLowerCase();
        ExecutorService executor = Executors.newFixedThreadPool(
                Math.min(args.length - 1, Runtime.getRuntime().availableProcessors())
        );

        try {
            TextAnalyzer analyzer = new TextAnalyzer(AppPaths.BLACKLIST_FILE);
            List<Future<String>> tasks = new ArrayList<>();

            for (int index = 0; index < args.length - 1; index++) {
                String fileName = normalizeFileName(args[index]);
                tasks.add(executor.submit(() -> buildReport(analyzer, fileName, searchWord)));
            }

            for (Future<String> task : tasks) {
                System.out.println(task.get());
            }
        } catch (Exception exception) {
            System.err.println("Ошибка при многопоточной обработке: " + exception.getMessage());
        } finally {
            executor.shutdown();
        }
    }

    private static String buildReport(TextAnalyzer analyzer, String fileName, String searchWord) throws IOException {
        AnalysisResult result = analyzer.analyze(AppPaths.FILES_DIR.resolve(fileName));
        return String.format(
                "Файл: %s%nСлово \"%s\" встречается %d раз(а), %.2f%%%n",
                result.getFileName(),
                searchWord,
                result.getWordCount(searchWord),
                result.getPercentage(searchWord)
        );
    }

    private static String normalizeFileName(String fileName) {
        return fileName.endsWith(".txt") ? fileName : fileName + ".txt";
    }

    private static void printUsage() {
        System.out.println("Использование: java com.example.findwords.lab2.Main <file1> <file2> ... <word>");
        System.out.println("Пример: java com.example.findwords.lab2.Main text1 text2 text3 java");
    }
}
