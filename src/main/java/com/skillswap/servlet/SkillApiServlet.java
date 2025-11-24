package com.skillswap.servlet;

import com.google.gson.Gson;
import com.skillswap.model.Skill;
import com.skillswap.model.User;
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
import java.util.stream.Collectors;
import com.skillswap.util.RatingStore;

@WebServlet(urlPatterns = {"/api/skills/*"})
public class SkillApiServlet extends HttpServlet {
    private final Gson gson = new Gson();

    // Using global SkillStore for in-memory storage

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo(); // /{id} or null
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (pathInfo == null || pathInfo.equals("/")) {
            // list skills, optional query params: category, level, q
            Map<String, String> params = request.getParameterMap().entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue()[0]));
            List<Skill> list = new ArrayList<>(com.skillswap.util.SkillStore.findAll());

            String category = params.get("category");
            String level = params.get("level");
            String q = params.get("q");

                List<Skill> filtered = list.stream()
                        .filter(Skill::isActive)
                        .filter(s -> category == null || s.getCategory().equalsIgnoreCase(category))
                        .filter(s -> level == null || s.getSkillLevel().equalsIgnoreCase(level))
                        .filter(s -> q == null || s.getTitle().toLowerCase().contains(q.toLowerCase()) || s.getDescription().toLowerCase().contains(q.toLowerCase()))
                        .collect(Collectors.toList());

                    // pagination params
                    int page = 1;
                    int pageSize = 9;
                    try {
                        if (params.get("page") != null) page = Integer.parseInt(params.get("page"));
                    } catch (NumberFormatException ignored) {}
                    try {
                        if (params.get("pageSize") != null) pageSize = Integer.parseInt(params.get("pageSize"));
                    } catch (NumberFormatException ignored) {}
                    if (page < 1) page = 1;
                    if (pageSize < 1) pageSize = 9;

                            int total = filtered.size();
                    int totalPages = (int) Math.ceil((double) total / pageSize);
                    int start = (page - 1) * pageSize;
                    int end = Math.min(start + pageSize, total);
                            List<Skill> pageItems = start >= total ? Collections.emptyList() : filtered.subList(start, end);

                    // Enrich skills with rating summary (avg and count)
                    List<Map<String, Object>> enriched = new ArrayList<>();
                    for (Skill s : pageItems) {
                        Map<String, Object> skillMap = gson.fromJson(gson.toJson(s), Map.class);
                        double avg = RatingStore.averageForSkill(s.getId()).orElse(Double.NaN);
                        int count = RatingStore.countForSkill(s.getId());
                        skillMap.put("avgRating", Double.isNaN(avg) ? null : avg);
                        skillMap.put("reviewCount", count);
                        enriched.add(skillMap);
                    }

                    Map<String, Object> res = new HashMap<>();
                    res.put("skills", enriched);
                    res.put("page", page);
                    res.put("pageSize", pageSize);
                    res.put("total", total);
                    res.put("totalPages", totalPages);
                    sendJson(response, res);
        } else {
            String id = pathInfo.substring(1);
            Skill s = com.skillswap.util.SkillStore.findById(id);
            if (s == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendJson(response, Collections.singletonMap("message","Skill not found"));
                return;
            }
            // Enrich single skill with rating summary
            Map<String, Object> skillMap = gson.fromJson(gson.toJson(s), Map.class);
            double avg = RatingStore.averageForSkill(s.getId()).orElse(Double.NaN);
            int count = RatingStore.countForSkill(s.getId());
            skillMap.put("avgRating", Double.isNaN(avg) ? null : avg);
            skillMap.put("reviewCount", count);
            sendJson(response, Collections.singletonMap("skill", skillMap));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            sendJson(response, Collections.singletonMap("message","Not authenticated"));
            return;
        }

        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        Map payload = gson.fromJson(sb.toString(), Map.class);

        String title = (String) payload.get("title");
        String description = (String) payload.get("description");
        String category = (String) payload.get("category");
        Double hourlyRateD = payload.get("hourlyRate") != null ? ((Number) payload.get("hourlyRate")).doubleValue() : 0.0;
        String skillLevel = (String) payload.get("skillLevel");
        String tags = payload.get("tags") != null ? (String) payload.get("tags") : "";

        if (title == null || title.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendJson(response, Collections.singletonMap("message","Title is required"));
            return;
        }

        String id = UUID.randomUUID().toString();
        Skill skill = new Skill(id, title, description, category, hourlyRateD.intValue(), skillLevel, tags, user.getId());
        com.skillswap.util.SkillStore.create(skill);

        response.setStatus(HttpServletResponse.SC_CREATED);
        sendJson(response, Collections.singletonMap("skill", skill));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            sendJson(response, Collections.singletonMap("message","Not authenticated"));
            return;
        }
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendJson(response, Collections.singletonMap("message","Missing skill id"));
            return;
        }
        String id = pathInfo.substring(1);
        Skill s = com.skillswap.util.SkillStore.findById(id);
        if (s == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            sendJson(response, Collections.singletonMap("message","Skill not found"));
            return;
        }
        if (!s.getCreatedByUserId().equals(user.getId())){
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            sendJson(response, Collections.singletonMap("message","Not authorized"));
            return;
        }

        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        Map payload = gson.fromJson(sb.toString(), Map.class);

        if (payload.get("title") != null) s.setTitle((String) payload.get("title"));
        if (payload.get("description") != null) s.setDescription((String) payload.get("description"));
        if (payload.get("category") != null) s.setCategory((String) payload.get("category"));
        if (payload.get("hourlyRate") != null) s.setHourlyRate(((Number)payload.get("hourlyRate")).intValue());
        if (payload.get("skillLevel") != null) s.setSkillLevel((String) payload.get("skillLevel"));
        if (payload.get("tags") != null) s.setTags((String) payload.get("tags"));
        if (payload.get("isActive") != null) s.setActive((Boolean) payload.get("isActive"));
        s.setUpdatedDate(new Date());
        com.skillswap.util.SkillStore.save(s);

        sendJson(response, Collections.singletonMap("skill", s));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = SessionUtil.getCurrentUser(request);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            sendJson(response, Collections.singletonMap("message","Not authenticated"));
            return;
        }
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            sendJson(response, Collections.singletonMap("message","Missing skill id"));
            return;
        }
        String id = pathInfo.substring(1);
        Skill s = com.skillswap.util.SkillStore.findById(id);
        if (s == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            sendJson(response, Collections.singletonMap("message","Skill not found"));
            return;
        }
        if (!s.getCreatedByUserId().equals(user.getId())){
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            sendJson(response, Collections.singletonMap("message","Not authorized"));
            return;
        }
        com.skillswap.util.SkillStore.delete(id);
        sendJson(response, Collections.singletonMap("success", true));
    }

    private void sendJson(HttpServletResponse response, Object obj) throws IOException {
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(obj));
        out.flush();
    }
}
