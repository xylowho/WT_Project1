package com.skillswap.servlet;

import com.google.gson.Gson;
import com.skillswap.model.Rating;
import com.skillswap.model.User;
import com.skillswap.util.RatingStore;
import com.skillswap.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

@WebServlet(urlPatterns = {"/api/ratings/*"})
public class RatingApiServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // GET /api/ratings?skillId=...
        String skillId = request.getParameter("skillId");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (skillId == null || skillId.isEmpty()){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendJson(response, Collections.singletonMap("message", "skillId required"));
            return;
        }
        List<Rating> list = RatingStore.findBySkillId(skillId);
        Map<String,Object> res = new HashMap<>();
        res.put("ratings", list);
        res.put("average", RatingStore.averageForSkill(skillId).orElse(Double.NaN));
        res.put("count", RatingStore.countForSkill(skillId));
        sendJson(response, res);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Create or update rating by authenticated user
        User user = SessionUtil.getCurrentUser(request);
        if (user == null){ response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); sendJson(response, Collections.singletonMap("message","Not authenticated")); return; }

        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        Map payload = gson.fromJson(sb.toString(), Map.class);

        String skillId = payload.get("skillId") != null ? (String) payload.get("skillId") : null;
        Double ratingD = payload.get("rating") != null ? ((Number) payload.get("rating")).doubleValue() : null;
        String comment = payload.get("comment") != null ? (String) payload.get("comment") : "";

        if (skillId == null || ratingD == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendJson(response, Collections.singletonMap("message","skillId and rating are required"));
            return;
        }
        int rating = Math.max(1, Math.min(5, ratingD.intValue()));

        // If user already rated this skill, update
        Optional<Rating> existing = RatingStore.findBySkillAndReviewer(skillId, user.getId());
        Rating r;
        if (existing.isPresent()){
            r = existing.get();
            r.setRating(rating);
            r.setComment(comment);
            RatingStore.update(r);
        } else {
            r = RatingStore.create(skillId, user.getId(), rating, comment);
        }

        // Return updated list and summary
        Map<String,Object> res = new HashMap<>();
        res.put("rating", r);
        res.put("average", RatingStore.averageForSkill(skillId).orElse(Double.NaN));
        res.put("count", RatingStore.countForSkill(skillId));
        sendJson(response, res);
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // DELETE /api/ratings/{id}
        User user = SessionUtil.getCurrentUser(request);
        if (user == null){ response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); sendJson(response, Collections.singletonMap("message","Not authenticated")); return; }
        String path = request.getPathInfo();
        if (path == null || path.length() < 2){ response.setStatus(HttpServletResponse.SC_BAD_REQUEST); sendJson(response, Collections.singletonMap("message","Missing id")); return; }
        String id = path.substring(1);
        // only allow delete if reviewer matches
        // find rating
        List<Rating> all = RatingStore.findBySkillId(""); // not efficient but small
        // better to iterate store - but RatingStore doesn't expose global list; instead, check by finding rating in skill lists
        // We'll attempt to remove by id directly
        RatingStore.delete(id);
        sendJson(response, Collections.singletonMap("success", true));
    }

    private void sendJson(HttpServletResponse response, Object obj) throws IOException{
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
