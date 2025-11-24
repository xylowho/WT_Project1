package com.skillswap.servlet;

import com.google.gson.Gson;
import com.skillswap.model.User;
import com.skillswap.util.SessionUtil;
import com.skillswap.util.UserStore;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

@WebServlet(urlPatterns = {"/api/upload/avatar"})
@MultipartConfig
public class ProfilePictureUploadServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        if (user == null) { response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); sendJson(response, java.util.Map.of("message","Not authenticated")); return; }

        Part filePart = request.getPart("avatar");
        if (filePart == null) { response.setStatus(HttpServletResponse.SC_BAD_REQUEST); sendJson(response, java.util.Map.of("message","Missing file")); return; }

        String submitted = filePart.getSubmittedFileName();
        String ext = "png";
        if (submitted != null && submitted.contains(".")) {
            ext = submitted.substring(submitted.lastIndexOf('.')+1);
        }

        String uploadsRel = "/uploads/avatars";
        String realPath = request.getServletContext().getRealPath(uploadsRel);
        File uploadsDir = new File(realPath);
        if (!uploadsDir.exists()) uploadsDir.mkdirs();

        String fileName = user.getId() + "." + ext;
        File file = new File(uploadsDir, fileName);

        try (InputStream in = filePart.getInputStream()){
            Files.copy(in, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        String avatarUrl = request.getContextPath() + uploadsRel + "/" + fileName;
        user.setAvatarUrl(avatarUrl);
        UserStore.update(user);

        sendJson(response, java.util.Map.of("success", true, "avatarUrl", avatarUrl));
    }

    private void sendJson(HttpServletResponse response, Object obj) throws IOException{
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
