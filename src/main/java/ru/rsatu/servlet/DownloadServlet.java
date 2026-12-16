package ru.rsatu.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import ru.rsatu.util.PathUtils;

@WebServlet("/downloadServlet")
public class DownloadServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idStr = req.getParameter("id");

        if (idStr == null || idStr.isEmpty()) {
            showFileList(resp);
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Номер файла должен быть числом");
            return;
        }
        if (id < 1) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Номер файла должен быть >= 1");
            return;
        }

        String uploadPath;
        try {
            uploadPath = PathUtils.getUploadDir();
        } catch (IllegalStateException e) {
            resp.setContentType("text/html;charset=UTF-8");
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("<html><body>");
            resp.getWriter().write("<h2>Ошибка конфигурации</h2>");
            resp.getWriter().write("<p>" + e.getMessage() + "</p>");
            resp.getWriter().write("</body></html>");
            return;
        }
        Path dirPath = Paths.get(uploadPath);

        if (!Files.exists(dirPath)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Каталог загрузок не найден");
            return;
        }

        List<Path> files;
        try (Stream<Path> stream = Files.list(dirPath)) {
            files = stream
                    .filter(Files::isRegularFile)
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ошибка чтения каталога: " + e.getMessage());
            return;
        }

        if (id > files.size()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Файл с номером " + id + " не найден. Всего файлов: " + files.size());
            return;
        }

        Path filePath = files.get(id - 1);
        String fileName = filePath.getFileName().toString();

        resp.setHeader("Content-Disposition",
                String.format("attachment; filename=\"%s\"", fileName));
        String contentType = getServletContext().getMimeType(fileName);
        if (contentType == null) contentType = "application/octet-stream";
        resp.setContentType(contentType);

        Files.copy(filePath, resp.getOutputStream());
    }

    private void showFileList(HttpServletResponse resp) throws IOException {
        String uploadPath = System.getProperty("jboss.home.dir")
                + File.separator
                + System.getProperty("my-app.upload-dir");
        Path dirPath = Paths.get(uploadPath);

        resp.setContentType("text/html;charset=UTF-8");
        resp.getWriter().write("<html><body>");
        resp.getWriter().write("<h2>Скачивание файла</h2>");

        if (!Files.exists(dirPath)) {
            resp.getWriter().write("<p>Каталог загрузок не найден.</p>");
            resp.getWriter().write("</body></html>");
            return;
        }

        List<Path> files;
        try (Stream<Path> stream = Files.list(dirPath)) {
            files = stream
                    .filter(Files::isRegularFile)
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .collect(Collectors.toList());
        }

        if (files.isEmpty()) {
            resp.getWriter().write("<p>Файлов пока нет");
        } else {
            resp.getWriter().write("<table border='1' cellpadding='5'>");
            resp.getWriter().write("<tr><th>№</th><th>Имя файла</th><th>Действие</th></tr>");
            int i = 1;
            for (Path p : files) {
                String name = p.getFileName().toString();
                resp.getWriter().write("<tr>");
                resp.getWriter().write("<td>" + i + "</td>");
                resp.getWriter().write("<td>" + name + "</td>");
                resp.getWriter().write("<td><a href='downloadServlet?id=" + i + "'>Скачать</a></td>");
                resp.getWriter().write("</tr>");
                i++;
            }
            resp.getWriter().write("</table>");
        }

        resp.getWriter().write("<br><a href='upload.html'>Загрузить файл</a>");
        resp.getWriter().write("</body></html>");
    }
}