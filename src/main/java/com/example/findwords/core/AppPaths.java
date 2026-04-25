package com.example.findwords.core;

import java.nio.file.Path;

public final class AppPaths {
    public static final Path DATA_DIR = Path.of("src", "main", "resources", "data");
    public static final Path FILES_DIR = DATA_DIR.resolve("files");
    public static final Path BLACKLIST_FILE = DATA_DIR.resolve("blacklist.txt");
    public static final Path DATABASE_FILE = DATA_DIR.resolve("words.db");

    private AppPaths() {
    }
}
