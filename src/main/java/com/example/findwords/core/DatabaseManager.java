package com.example.findwords.core;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DatabaseManager {
    private final String jdbcUrl;

    public DatabaseManager(Path databasePath) {
        loadDriver();
        this.jdbcUrl = "jdbc:sqlite:" + databasePath;
    }

    public void initializeSchema() throws SQLException {
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS word_frequency (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        filename TEXT NOT NULL,
                        word TEXT NOT NULL,
                        count INTEGER NOT NULL,
                        percentage REAL NOT NULL
                    )
                    """);
            statement.execute("""
                    CREATE INDEX IF NOT EXISTS idx_word_frequency_word
                    ON word_frequency(word)
                    """);
        }
    }

    public void saveAnalysisResult(AnalysisResult result) throws SQLException {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement deleteStatement = connection.prepareStatement(
                    "DELETE FROM word_frequency WHERE filename = ?"
            )) {
                deleteStatement.setString(1, result.getFileName());
                deleteStatement.executeUpdate();
            }

            try (PreparedStatement insertStatement = connection.prepareStatement(
                    "INSERT INTO word_frequency(filename, word, count, percentage) VALUES (?, ?, ?, ?)"
            )) {
                for (Map.Entry<String, Integer> entry : result.getFrequencies().entrySet()) {
                    insertStatement.setString(1, result.getFileName());
                    insertStatement.setString(2, entry.getKey());
                    insertStatement.setInt(3, entry.getValue());
                    insertStatement.setDouble(4, result.getPercentage(entry.getKey()));
                    insertStatement.addBatch();
                }
                insertStatement.executeBatch();
            }

            connection.commit();
        }
    }

    public List<SearchResult> searchByWord(String word) throws SQLException {
        List<SearchResult> results = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT filename, word, count, percentage
                     FROM word_frequency
                     WHERE word = ?
                     ORDER BY count DESC, filename ASC
                     """)) {
            statement.setString(1, word.toLowerCase());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    results.add(new SearchResult(
                            resultSet.getString("filename"),
                            resultSet.getString("word"),
                            resultSet.getInt("count"),
                            resultSet.getDouble("percentage")
                    ));
                }
            }
        }
        return results;
    }

    public boolean isEmpty() throws SQLException {
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM word_frequency")) {
            return resultSet.next() && resultSet.getInt(1) == 0;
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    private void loadDriver() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("SQLite JDBC driver not found in classpath", exception);
        }
    }
}
