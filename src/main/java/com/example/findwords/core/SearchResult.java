package com.example.findwords.core;

public class SearchResult {
    private final String fileName;
    private final String word;
    private final int count;
    private final double percentage;

    public SearchResult(String fileName, String word, int count, double percentage) {
        this.fileName = fileName;
        this.word = word;
        this.count = count;
        this.percentage = percentage;
    }

    public String getFileName() {
        return fileName;
    }

    public String getWord() {
        return word;
    }

    public int getCount() {
        return count;
    }

    public double getPercentage() {
        return percentage;
    }
}
