package ru.rsatu.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import ru.rsatu.util.PathUtils;
import java.nio.file.Files;
import java.nio.file.Paths;

@MultipartConfig
@WebServlet("/uploadServlet")
public class UploadServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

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

        try {
            Files.createDirectories(Paths.get(uploadPath));
        } catch (IOException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Не удалось создать каталог: " + e.getMessage());
            return;
        }

        // Сохраняем каждый загруженный файл
        for (Part part : req.getParts()) {
            String fileName = part.getSubmittedFileName();
            if (fileName != null && !fileName.isEmpty()) {
                part.write(uploadPath + File.separator + fileName);
            }
        }

        // Формируем ответ
        resp.setContentType("text/html;charset=UTF-8");
        resp.getWriter().write("<html><body>");
        resp.getWriter().write("<h2>Файлы успешно загружены!</h2>");
        resp.getWriter().write("<p>Каталог: " + uploadPath + "</p>");
        resp.getWriter().write("<a href='upload.html'>Загрузить ещё</a>");
        resp.getWriter().write("</body></html>");
    }
}