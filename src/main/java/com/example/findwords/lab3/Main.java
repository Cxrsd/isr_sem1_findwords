package com.example.findwords.lab3;

import com.example.findwords.core.AppPaths;
import com.example.findwords.core.DatabaseManager;
import com.example.findwords.core.IndexingService;
import com.example.findwords.core.SearchResult;
import com.example.findwords.core.TextAnalyzer;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            printUsage();
            return;
        }

        String searchWord = args[0].toLowerCase();

        try {
            TextAnalyzer analyzer = new TextAnalyzer(AppPaths.BLACKLIST_FILE);
            DatabaseManager databaseManager = new DatabaseManager(AppPaths.DATABASE_FILE);
            IndexingService indexingService = new IndexingService(analyzer, databaseManager);

            indexingService.indexDirectory(AppPaths.FILES_DIR);
            List<SearchResult> results = databaseManager.searchByWord(searchWord);

            if (results.isEmpty()) {
                System.out.println("Слово \"" + searchWord + "\" не найдено в базе данных.");
                return;
            }

            System.out.println("Результаты поиска по БД:");
            for (SearchResult result : results) {
                System.out.printf(
                        "%s -> %d раз(а), %.2f%%%n",
                        result.getFileName(),
                        result.getCount(),
                        result.getPercentage()
                );
            }
        } catch (Exception exception) {
            System.err.println("Ошибка при работе с БД: " + exception.getMessage());
        }
    }

    private static void printUsage() {
        System.out.println("Использование: java com.example.findwords.lab3.Main <word>");
        System.out.println("Пример: java com.example.findwords.lab3.Main java");
    }
}
