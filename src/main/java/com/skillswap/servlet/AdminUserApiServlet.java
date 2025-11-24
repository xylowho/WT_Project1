package com.skillswap.servlet;

import com.google.gson.Gson;
import com.skillswap.model.User;
import com.skillswap.util.SessionUtil;
import com.skillswap.util.UserStore;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/api/admin/users/*"})
public class AdminUserApiServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isUserInRole(req, "admin")) { resp.setStatus(HttpServletResponse.SC_FORBIDDEN); return; }
        List<User> users = UserStore.findAll();
        sendJson(resp, users);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isUserInRole(req, "admin")) { resp.setStatus(HttpServletResponse.SC_FORBIDDEN); return; }
        String pathInfo = req.getPathInfo(); // /{id}
        if (pathInfo == null || pathInfo.length() < 2) { resp.setStatus(HttpServletResponse.SC_BAD_REQUEST); return; }
        String id = pathInfo.substring(1);
        Map payload = gson.fromJson(req.getReader(), Map.class);
        if (payload == null) { resp.setStatus(HttpServletResponse.SC_BAD_REQUEST); return; }

        // Support updating role and credits
        if (payload.containsKey("role")) {
            String role = String.valueOf(payload.get("role"));
            User u = UserStore.findById(id);
            if (u != null) { u.setRole(role); UserStore.save(u); }
        }
        if (payload.containsKey("credits")) {
            try {
                int credits = ((Number) payload.get("credits")).intValue();
                User u = UserStore.findById(id);
                if (u != null) { u.setCredits(credits); UserStore.save(u); }
            } catch (Exception ignored) {}
        }

        sendJson(resp, Map.of("success", true));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isUserInRole(req, "admin")) { resp.setStatus(HttpServletResponse.SC_FORBIDDEN); return; }
        String pathInfo = req.getPathInfo(); // /{id}
        if (pathInfo == null || pathInfo.length() < 2) { resp.setStatus(HttpServletResponse.SC_BAD_REQUEST); return; }
        String id = pathInfo.substring(1);
        UserStore.delete(id);
        sendJson(resp, Map.of("success", true));
    }

    private void sendJson(HttpServletResponse resp, Object obj) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
