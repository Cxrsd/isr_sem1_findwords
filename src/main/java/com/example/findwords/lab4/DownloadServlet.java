package com.example.findwords.lab4;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@WebServlet("/download")
public class DownloadServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fileName = request.getParameter("file");
        if (fileName == null || fileName.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Файл не указан.");
            return;
        }

        Path filesDirectory = Path.of(getServletContext().getRealPath("/WEB-INF/data/files"));
        Path filePath = filesDirectory.resolve(fileName).normalize();
        if (!filePath.startsWith(filesDirectory) || !Files.exists(filePath)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Файл не найден.");
            return;
        }

        response.setContentType("text/plain; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filePath.getFileName() + "\"");

        try (OutputStream outputStream = response.getOutputStream()) {
            Files.copy(filePath, outputStream);
        }
    }
}
