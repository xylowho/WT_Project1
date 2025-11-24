package com.skillswap.servlet;

import com.google.gson.Gson;
import com.skillswap.model.User;
import com.skillswap.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@WebServlet(urlPatterns = {"/api/dashboard"})
public class DashboardApiServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        Map<String, Object> result = new HashMap<>();
        if(user != null){
            result.put("user", user);
            sendJson(response, result);
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            result.put("message", "Not authenticated");
            result.put("user", null);
            sendJson(response, result);
        }
    }

    private void sendJson(HttpServletResponse response, Object obj) throws IOException{
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
