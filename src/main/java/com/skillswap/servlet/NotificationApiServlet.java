package com.skillswap.servlet;

import com.google.gson.Gson;
import com.skillswap.model.Notification;
import com.skillswap.model.User;
import com.skillswap.util.NotificationStore;
import com.skillswap.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/api/notifications/*"})
public class NotificationApiServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        if(user == null){ response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); sendJson(response, Map.of("message","Not authenticated")); return; }
        List<Notification> list = NotificationStore.findByUserId(user.getId());
        sendJson(response, Map.of("notifications", list));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        if(user == null){ response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); sendJson(response, Map.of("success",false, "message","Not authenticated")); return; }

        String pathInfo = request.getPathInfo(); // /{id}/read or /markAllRead
        if(pathInfo == null){ response.setStatus(HttpServletResponse.SC_BAD_REQUEST); sendJson(response, Map.of("success",false, "message","Missing path")); return; }

        if(pathInfo.startsWith("/markAllRead")){
            NotificationStore.markAllRead(user.getId());
            sendJson(response, Map.of("success",true));
            return;
        }

        String[] parts = pathInfo.substring(1).split("/");
        String id = parts[0];
        String action = parts.length>1 ? parts[1] : null;
        if("read".equalsIgnoreCase(action)){
            NotificationStore.markAsRead(id);
            sendJson(response, Map.of("success",true));
            return;
        }

        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        sendJson(response, Map.of("success",false, "message","Unknown action"));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        if(user == null){ response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); sendJson(response, Map.of("success",false, "message","Not authenticated")); return; }
        String pathInfo = request.getPathInfo(); // /{id}
        if(pathInfo == null || pathInfo.length()<2){ response.setStatus(HttpServletResponse.SC_BAD_REQUEST); sendJson(response, Map.of("success",false, "message","Missing id")); return; }
        String id = pathInfo.substring(1);
        NotificationStore.delete(id);
        sendJson(response, Map.of("success",true));
    }

    private void sendJson(HttpServletResponse response, Object obj) throws IOException{
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
