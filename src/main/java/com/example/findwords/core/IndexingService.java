package com.example.findwords.core;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Path;
import java.sql.SQLException;

public class IndexingService {
    private final TextAnalyzer analyzer;
    private final DatabaseManager databaseManager;

    public IndexingService(TextAnalyzer analyzer, DatabaseManager databaseManager) {
        this.analyzer = analyzer;
        this.databaseManager = databaseManager;
    }

    public void indexDirectory(Path directoryPath) throws IOException, SQLException {
        databaseManager.initializeSchema();
        try (DirectoryStream<Path> stream = java.nio.file.Files.newDirectoryStream(directoryPath, "*.txt")) {
            for (Path filePath : stream) {
                databaseManager.saveAnalysisResult(analyzer.analyze(filePath));
            }
        }
    }
}
