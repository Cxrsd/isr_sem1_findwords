package com.example.findwords.lab4;

import com.example.findwords.core.AppPaths;
import com.example.findwords.core.DatabaseManager;
import com.example.findwords.core.IndexingService;
import com.example.findwords.core.SearchResult;
import com.example.findwords.core.TextAnalyzer;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/search")
public class SearchServlet extends HttpServlet {
    private DatabaseManager databaseManager;
    private Path filesDirectory;

    @Override
    public void init() throws ServletException {
        try {
            String webInfPath = getServletContext().getRealPath("/WEB-INF/data");
            Path dataDirectory = Path.of(webInfPath);
            filesDirectory = dataDirectory.resolve("files");

            TextAnalyzer analyzer = new TextAnalyzer(dataDirectory.resolve("blacklist.txt"));
            databaseManager = new DatabaseManager(dataDirectory.resolve("words.db"));
            databaseManager.initializeSchema();

            if (databaseManager.isEmpty()) {
                IndexingService indexingService = new IndexingService(analyzer, databaseManager);
                indexingService.indexDirectory(filesDirectory);
            }
        } catch (IOException | SQLException exception) {
            throw new ServletException("Не удалось инициализировать поиск", exception);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String query = request.getParameter("word");

        if (query == null || query.isBlank()) {
            request.setAttribute("query", "");
            request.setAttribute("results", List.of());
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        try {
            List<SearchResult> results = databaseManager.searchByWord(query.toLowerCase());
            request.setAttribute("query", query);
            request.setAttribute("results", results);
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Ошибка при поиске по БД", exception);
        }
    }
}
