package com.skillswap.servlet;

import com.google.gson.Gson;
import com.skillswap.model.Message;
import com.skillswap.model.User;
import com.skillswap.util.MessageStore;
import com.skillswap.util.SessionUtil;
import com.skillswap.util.WebSocketManager;
import com.skillswap.util.NotificationStore;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

@WebServlet(urlPatterns = {"/api/messages/*"})
public class MessageApiServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        if (user == null){ response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); sendJson(response, Collections.singletonMap("message","Not authenticated")); return; }

        String path = request.getPathInfo();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (path == null || path.equals("/")){
            // list conversations
            List<Map<String,Object>> conv = MessageStore.listConversationsForUser(user.getId());
            sendJson(response, Collections.singletonMap("conversations", conv));
            return;
        }

        // thread: /api/messages/{otherUserId}
        String otherUserId = path.substring(1);
        List<Message> thread = MessageStore.findConversation(user.getId(), otherUserId);
        sendJson(response, Collections.singletonMap("messages", thread));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        if (user == null){ response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); sendJson(response, Collections.singletonMap("message","Not authenticated")); return; }

        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        Map payload = gson.fromJson(sb.toString(), Map.class);

        String toUserId = payload.get("toUserId") != null ? (String) payload.get("toUserId") : null;
        String text = payload.get("text") != null ? (String) payload.get("text") : null;

        if (toUserId == null || text == null) { response.setStatus(HttpServletResponse.SC_BAD_REQUEST); sendJson(response, Collections.singletonMap("message","toUserId and text required")); return; }

        Message m = MessageStore.create(user.getId(), toUserId, text);

        // send notification to recipient
        NotificationStore.create(toUserId, "message", "New message", user.getFullName() + ": " + (text.length()>80?text.substring(0,80)+"...":text), "/messages.jsp", m.getId());

        // push via websocket if connected
        try {
            WebSocketManager.getInstance().sendToUser(Integer.parseInt(toUserId), gson.toJson(Map.of("type","MESSAGE","message", m)));
        } catch (NumberFormatException e){ /* ignore if non-int id */ }

        sendJson(response, Collections.singletonMap("message", m));
    }

    private void sendJson(HttpServletResponse response, Object obj) throws IOException{
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
