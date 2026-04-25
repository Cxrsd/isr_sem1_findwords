<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="com.example.findwords.core.SearchResult" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Поиск слов по файлам</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            max-width: 900px;
            margin: 40px auto;
            line-height: 1.5;
        }
        form {
            display: flex;
            gap: 10px;
            margin-bottom: 24px;
        }
        input {
            flex: 1;
            padding: 10px;
        }
        button {
            padding: 10px 18px;
            cursor: pointer;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 16px;
        }
        th, td {
            border: 1px solid #d0d0d0;
            padding: 10px;
            text-align: left;
        }
        th {
            background: #f2f2f2;
        }
    </style>
</head>
<body>
<h1>Лаб4</h1>
<p>Поиск слова по фильтрам</p>

<form action="search" method="get">
    <input type="text" name="word" required>
    <button type="submit">Искать</button>
</form>

<%
    String query = (String) request.getAttribute("query");
    List<SearchResult> results = (List<SearchResult>) request.getAttribute("results");
%>

<% if (query != null && !query.isBlank()) { %>
    <h2>Результаты для "<%= query %>"</h2>

    <% if (results == null || results.isEmpty()) { %>
        <p>Совпадений не найдено.</p>
    <% } else { %>
        <table>
            <tr>
                <th>Файл</th>
                <th>Количество</th>
                <th>Процент</th>
                <th>Скачать</th>
            </tr>
            <% for (SearchResult result : results) { %>
                <tr>
                    <td><%= result.getFileName() %></td>
                    <td><%= result.getCount() %></td>
                    <td><%= String.format("%.2f%%", result.getPercentage()) %></td>
                    <td><a href="download?file=<%= result.getFileName() %>">Скачать</a></td>
                </tr>
            <% } %>
        </table>
    <% } %>
<% } %>
</body>
</html>
