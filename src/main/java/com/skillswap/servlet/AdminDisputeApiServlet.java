package com.skillswap.servlet;

import com.google.gson.Gson;
import com.skillswap.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/api/admin/disputes/*"})
public class AdminDisputeApiServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isUserInRole(req, "admin")) { resp.setStatus(HttpServletResponse.SC_FORBIDDEN); return; }
        // No DB: return empty list placeholder
        List<Object> disputes = new ArrayList<>();
        sendJson(resp, disputes);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionUtil.isUserInRole(req, "admin")) { resp.setStatus(HttpServletResponse.SC_FORBIDDEN); return; }
        // Accept updates but do nothing in-memory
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
