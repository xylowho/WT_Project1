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
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@WebServlet(urlPatterns = {"/api/profile"})
public class ProfileApiServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        // Ensure we return the canonical user from store (if available)
        if(user != null){
            User stored = UserStore.findById(user.getId());
            if(stored != null) user = stored;
        }
        Map<String,Object> res = new HashMap<>();
        if(user != null){
            res.put("user", user);
            sendJson(response, res);
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.put("message", "Not authenticated");
            sendJson(response, res);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        Map<String,Object> res = new HashMap<>();
        if(user == null){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.put("success", false);
            res.put("message", "Not authenticated");
            sendJson(response, res);
            return;
        }

        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while((line = reader.readLine()) != null){ sb.append(line); }
        Map payload = gson.fromJson(sb.toString(), Map.class);

        if(payload.get("fullName") != null) user.setFullName((String) payload.get("fullName"));
        if(payload.get("university") != null) user.setUniversity((String) payload.get("university"));
        if(payload.get("bio") != null) user.setBio((String) payload.get("bio"));

    // Update canonical store and session
    UserStore.update(user);
    SessionUtil.setCurrentUser(request, user);

        res.put("success", true);
        res.put("message", "Profile updated");
        sendJson(response, res);
    }

    private void sendJson(HttpServletResponse response, Object obj) throws IOException{
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
